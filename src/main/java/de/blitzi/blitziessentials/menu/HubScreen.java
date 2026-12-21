package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Tooltips;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.SearchField;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.menu.HubFeatures.Entry;
import de.blitzi.blitziessentials.update.UpdateChecker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Das Hauptmenü (Taste M) als kompaktes Fenster in der Bildschirmmitte:
 *  - oben Titel, Version und ein Suchfeld über die ganze Breite
 *  - darunter ein Raster aus Kacheln (Symbol oben, Name darunter), jede in ihrer eigenen Farbe
 *  - unten eine Leiste: Einstellungen | Design | Begleiter, darunter der Lizenz-Status
 *  - oben rechts ein X zum Schließen, im Hintergrund fliegen kleine Blitz-Funken
 * Die Suche findet Funktionen UND einzelne Einstellungen, springt hin und hebt sie hervor.
 */
public class HubScreen extends BlitziScreen {

    private static final int GAP = 4;
    private static final int TILE_H = 40;
    private static final int RESULT_H = 18;

    /** Platz für Hinweise (z. B. Updates) zwischen Suche und Kacheln. Kann von außen genutzt werden. */
    private static final List<HubBanner> BANNERS = new ArrayList<>();

    /** Such-Index: Einstellungen je Funktion (wird beim ersten Suchen aufgebaut). */
    @Nullable private static Map<String, List<String>> settingsIndex;
    @Nullable private static String indexLanguage;

    private final ScrollState scroll = new ScrollState();
    private final Anim.Clock clock = new Anim.Clock();
    private final Map<String, Float> anim = new HashMap<>();

    private List<Entry> tiles = List.of();
    private final List<Result> results = new ArrayList<>();
    private String query = "";
    @Nullable private SearchField search;

    // Fenster und Raster
    private int px, py, pw, ph;
    private int cols, tileW, gridX, gridW, areaTop, areaBottom, resultsTop;

    private record Result(Entry entry, String setting) {}

    public HubScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hub.title"), parent);
    }

    // ===================== Banner-API (Update-Hinweis) =====================

    /** Ein Hinweis-Banner über den Kacheln (z. B. "Update verfügbar"). */
    public interface HubBanner {
        /** Höhe in Pixeln, 0 = nicht anzeigen. */
        int height();

        /** Fügt Widgets hinzu; y = Oberkante des Banners. */
        void init(HubScreen screen, int x, int y, int width);

        void render(GuiGraphics g, int x, int y, int width, float alpha);
    }

    public static void addBanner(HubBanner banner) {
        BANNERS.add(banner);
    }

    /** Erlaubt Bannern, eigene Buttons hinzuzufügen. */
    public <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> T addBannerWidget(T widget) {
        return addRenderableWidget(widget);
    }

    /** Baut das Menü neu auf (z. B. wenn ein Banner erscheint oder verschwindet). */
    public void relayout() {
        refresh();
    }

    private int bannerHeight() {
        int h = 0;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) h += bh + 4;
        }
        return h;
    }

    // ===================== Aufbau =====================

    @Override
    protected boolean showFooter() {
        return false; // eigene Leiste im Fenster
    }

    /** Alle Kacheln (Einstellungen und Begleiter haben eigene Buttons unten). */
    private static List<Entry> allTiles() {
        List<Entry> out = new ArrayList<>();
        for (Entry e : HubFeatures.all()) {
            if (!e.id().equals("companions") && !e.id().equals("settings")) out.add(e);
        }
        return out;
    }

    @Override
    protected void initContent() {
        HubFeatures.openFeature = null; // zurück im Hub: keine Funktion mehr "offen"

        pw = Math.min(width - 12, 420);
        cols = pw >= 300 ? 4 : pw >= 220 ? 3 : 2;
        tileW = (pw - 16 - (cols - 1) * GAP) / cols;
        gridW = cols * tileW + (cols - 1) * GAP;
        int rows = Math.max(1, (allTiles().size() + cols - 1) / cols);
        int head = 53 + bannerHeight();
        int foot = 42;
        ph = Math.min(height - 8, head + rows * (TILE_H + GAP) - GAP + 6 + foot);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        gridX = px + (pw - gridW) / 2;

        // X oben rechts
        addRenderableWidget(new RoundedButton(px + pw - 22, py + 6, 16, 16, Component.literal("×"), b -> navigate(parent))
                .tooltip(Component.translatable("blitziessentials.common.close")));

        // EN/DE: schnell die Sprache der Mod umschalten (wechselt zur nächsten Sprache in der Liste)
        var langs = de.blitzi.blitziessentials.lang.BlitziLang.LANGUAGES;
        String code = de.blitzi.blitziessentials.lang.BlitziLang.code();
        addRenderableWidget(new RoundedButton(px + pw - 46, py + 6, 22, 16, Component.literal(code.toUpperCase(Locale.ROOT)), b -> {
            int idx = 0;
            for (int k = 0; k < langs.size(); k++) if (langs.get(k).code().equals(code)) idx = k;
            de.blitzi.blitziessentials.settings.LanguageScreen.switchTo(langs.get((idx + 1) % langs.size()).code());
        }).tooltip(de.blitzi.blitziessentials.settings.LanguageScreen.TITLE));

        // Suchfeld über die ganze Breite
        String old = search != null ? search.getValue() : query;
        boolean focused = search != null && search.isFocused();
        search = new SearchField(font, gridX, py + 33, gridW, 16, Component.translatable("blitziessentials.hub.search.hint"));
        search.setValue(old);
        search.setResponder(v -> {
            String q = v.trim();
            if (!q.equals(query)) {
                query = q;
                scroll.reset();
                updateList();
            }
        });
        addRenderableWidget(search);
        if (focused) setFocused(search);

        // Banner (z. B. Update-Hinweis) zwischen Suche und Kacheln
        int y = py + 53;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.init(this, gridX, y, gridW);
                y += bh + 4;
            }
        }
        areaTop = py + head;
        areaBottom = py + ph - foot;

        // Leiste unten: Einstellungen | Design | Begleiter
        int by = py + ph - 34;
        int bw = (gridW - 2 * 6) / 3;
        addRenderableWidget(new RoundedButton(gridX, by, bw, 18, Component.translatable("blitziessentials.tile.settings"),
                b -> openFixed("settings", MenuRegistry.settingsFactory().apply(this))).accent(0xFF8B93B0));
        addRenderableWidget(new RoundedButton(gridX + bw + 6, by, gridW - 2 * bw - 12, 18, Component.translatable("blitziessentials.hub.cat.design"),
                b -> openFixed("design", new de.blitzi.blitziessentials.design.DesignScreen(this)))
                .accent(Theme.ACCENT));
        addRenderableWidget(new RoundedButton(gridX + gridW - bw, by, bw, 18, Component.translatable("blitziessentials.footer.companions"),
                b -> openFixed("companions", MenuRegistry.companionsFactory().apply(this))).accent(Theme.BLUE));

        updateList();
    }

    private void openFixed(String id, Screen screen) {
        HubFeatures.openFeature = id;
        navigate(screen);
    }

    /** Kacheln (und bei einer Suche die gefundenen Einstellungen) neu bestimmen. */
    private void updateList() {
        results.clear();
        if (query.isEmpty()) {
            tiles = allTiles();
        } else {
            String q = query.toLowerCase(Locale.ROOT);
            List<Entry> found = new ArrayList<>();
            for (Entry e : HubFeatures.all()) {
                if (e.title().getString().toLowerCase(Locale.ROOT).contains(q)
                        || e.description().getString().toLowerCase(Locale.ROOT).contains(q)) found.add(e);
            }
            tiles = found;
            Map<String, List<String>> index = settingsIndex();
            for (Entry e : HubFeatures.all()) {
                for (String label : index.getOrDefault(e.id(), List.of())) {
                    if (label.toLowerCase(Locale.ROOT).contains(q) && results.size() < 40) results.add(new Result(e, label));
                }
            }
        }
        int rows = (tiles.size() + cols - 1) / cols;
        int tilesH = rows * (TILE_H + GAP);
        resultsTop = tilesH;
        int contentH = results.isEmpty() ? tilesH : resultsTop + 13 + results.size() * (RESULT_H + 3);
        if (!query.isEmpty() && tiles.isEmpty() && results.isEmpty()) contentH = 20;
        scroll.setBounds(contentH, areaBottom - areaTop);
    }

    /** Baut den Such-Index auf: jedes Funktions-Menü wird kurz (unsichtbar) aufgebaut und seine Einstellungen gesammelt. */
    private Map<String, List<String>> settingsIndex() {
        String lang = minecraft.getLanguageManager().getSelected();
        if (settingsIndex != null && lang.equals(indexLanguage)) return settingsIndex;
        Map<String, List<String>> map = new LinkedHashMap<>();
        for (Entry e : HubFeatures.all()) {
            try {
                Screen s = e.factory().apply(this);
                if (s instanceof BlitziScreen b && !(s instanceof HubScreen)) {
                    b.init(width, height);
                    map.put(e.id(), b.searchLabels());
                }
            } catch (Throwable t) {
                de.blitzi.blitziessentials.BlitziEssentialsClient.LOGGER.debug("Such-Index für {} übersprungen", e.id(), t);
            }
        }
        settingsIndex = map;
        indexLanguage = lang;
        return map;
    }

    // ===================== Positionen =====================

    private int tileX(int i) {
        return gridX + (i % cols) * (tileW + GAP);
    }

    private int tileY(int i) {
        return areaTop + (i / cols) * (TILE_H + GAP) - scroll.offset();
    }

    private int resultY(int i) {
        return areaTop + resultsTop + 13 + i * (RESULT_H + 3) - scroll.offset();
    }

    private int hoveredTile(double mx, double my) {
        if (my < areaTop || my >= areaBottom) return -1;
        for (int i = 0; i < tiles.size(); i++) {
            if (in(mx, my, tileX(i), tileY(i), tileW, TILE_H)) return i;
        }
        return -1;
    }

    private int hoveredResult(double mx, double my) {
        if (my < areaTop || my >= areaBottom) return -1;
        for (int i = 0; i < results.size(); i++) {
            if (in(mx, my, gridX, resultY(i), gridW, RESULT_H)) return i;
        }
        return -1;
    }

    /** Kleiner An/Aus-Punkt oben rechts auf der Kachel. */
    private boolean onDot(int i, double mx, double my) {
        return tiles.get(i).hasToggle() && in(mx, my, tileX(i) + tileW - 13, tileY(i), 13, 12);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private float anim(String key, boolean target, float speed, float dt) {
        float v = Anim.approach(anim.getOrDefault(key, target ? 1f : 0f), target ? 1f : 0f, speed, dt);
        anim.put(key, v);
        return v;
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderTitle(GuiGraphics g) {
        // Titel wird im Fenster gezeichnet (renderContent)
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        float dt = clock.tick();
        scroll.update();

        renderWindow(g, a);

        // Titel: "Blitzi" in Akzentfarbe, "Essentials" weiß
        Component t1 = Component.literal("Blitzi ");
        Component t2 = Component.literal("Essentials");
        float scale = 1.5f;
        float tw = (font.width(t1) + font.width(t2)) * scale;
        float tx = px + (pw - tw) / 2f;
        RenderUtil.drawScaledLeft(g, font, t1, tx, py + 7, scale, col(Theme.ACCENT));
        RenderUtil.drawScaledLeft(g, font, t2, tx + font.width(t1) * scale, py + 7, scale, col(Theme.TEXT));
        Component sub = Component.translatable("blitziessentials.hub.version", UpdateChecker.currentVersion());
        g.drawCenteredString(font, sub, px + pw / 2, py + 22, col(Theme.TEXT_DIM));

        // Banner
        int by = py + 53;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.render(g, gridX, by, gridW, a);
                by += bh + 4;
            }
        }

        boolean overlayOpen = overlay() != null;
        int mx = overlayOpen ? -1 : mouseX, my = overlayOpen ? -1 : mouseY;
        int hovered = hoveredTile(mx, my);
        g.enableScissor(px, areaTop - 2, px + pw, areaBottom);
        for (int i = 0; i < tiles.size(); i++) {
            int y = tileY(i);
            if (y + TILE_H < areaTop || y > areaBottom) continue;
            float h = anim("tile_" + tiles.get(i).id(), Anim.HOVER && i == hovered, 14f, dt);
            renderTile(g, tiles.get(i), tileX(i), y, h, i == hovered && onDot(i, mx, my), dt, a);
        }
        if (!results.isEmpty()) {
            int hy = areaTop + resultsTop - scroll.offset();
            Component head = Component.translatable("blitziessentials.hub.search.settings");
            g.drawString(font, head, gridX, hy + 1, col(Theme.ACCENT), false);
            g.fill(gridX + font.width(head) + 6, hy + 5, gridX + gridW, hy + 6, col(Theme.PANEL_BORDER));
            int hr = hoveredResult(mx, my);
            for (int i = 0; i < results.size(); i++) {
                renderResult(g, results.get(i), gridX, resultY(i), gridW, anim("res_" + i, i == hr, 14f, dt), a);
            }
        }
        if (!query.isEmpty() && tiles.isEmpty() && results.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.hub.search.none", query), px + pw / 2, areaTop + 6, col(Theme.TEXT_DIM));
        }
        g.disableScissor();
        if (scroll.maxScroll() > 0) scroll.renderBar(g, px + pw - 5, areaTop, a);

        // Lizenz-Status ganz unten
        Component lic = LicenseManager.state() == LicenseManager.State.VALID
                ? Component.translatable("blitziessentials.hub.license.active", LicenseManager.ign())
                : Component.translatable("blitziessentials.hub.license.free");
        int lc = LicenseManager.state() == LicenseManager.State.VALID ? Theme.GREEN : Theme.TEXT_DIM;
        g.drawCenteredString(font, lic, px + pw / 2, py + ph - 12, col(lc));
    }

    /** Fenster mit leichtem Farbverlauf, Akzent-Rahmen und fliegenden Blitz-Funken. */
    private void renderWindow(GuiGraphics g, float a) {
        // Schatten
        for (int i = 1; i <= 4; i++) {
            RenderUtil.roundedRect(g, px - i, py - i + 2, pw + 2 * i, ph + 2 * i, 10 + i, RenderUtil.withAlpha(0x22000000, a));
        }
        RenderUtil.roundedBox(g, px, py, pw, ph, 10, col(Theme.PANEL), col(Anim.lerpColor(Theme.PANEL_BORDER, Theme.ACCENT, 0.35f)));
        // Verlauf von oben (Akzentfarbe) nach unten
        int top = Anim.lerpColor((Theme.PANEL | 0xFF000000), Theme.ACCENT, 0.12f);
        g.fillGradient(px + 2, py + 2, px + pw - 2, py + ph / 2, col(top), col((Theme.PANEL | 0xFF000000)));
        // Akzent-Linie oben
        RenderUtil.roundedRect(g, px + 20, py, pw - 40, 2, 1, col(Theme.ACCENT));

        // Blitz-Funken: fallen langsam durch das Fenster (rein aus der Zeit berechnet, kein Zustand)
        if (Anim.enabled()) {
            long t = Anim.now();
            int[] colors = {Theme.ACCENT, Theme.TEXT, Theme.ACCENT, Theme.ACCENT_2};
            for (int i = 0; i < 18; i++) {
                float seed = (i * 0.6180339f) % 1f;
                float speed = 0.010f + ((i * 37) % 11) / 1100f;
                float fy = ((t * speed / 10f) + seed * ph) % ph;
                float sway = (float) Math.sin(t / 900.0 + i) * 6f;
                int sx = px + 6 + (int) (((i * 0.3819660f) % 1f) * (pw - 12) + sway);
                int sy = py + (int) fy;
                float fade = Math.min(1f, Math.min(fy / 20f, (ph - fy) / 20f));
                int c = RenderUtil.withAlpha(colors[i % colors.length], a * 0.35f * fade);
                if (i % 3 == 0) { // kleiner Zickzack-Blitz
                    g.fill(sx, sy, sx + 1, sy + 2, c);
                    g.fill(sx - 1, sy + 2, sx, sy + 3, c);
                    g.fill(sx, sy + 3, sx + 1, sy + 5, c);
                } else {
                    g.fill(sx, sy, sx + 1, sy + 1, c);
                }
            }
        }
    }

    private void renderTile(GuiGraphics g, Entry tile, int x, int y, float h, boolean dotHover, float dt, float a) {
        int accent = tile.accent();
        int base = Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h);
        // Leuchten beim Hover
        if (h > 0.01f) {
            RenderUtil.roundedRect(g, x - 1, y - 1, tileW + 2, TILE_H + 2, 7, RenderUtil.withAlpha((accent & 0xFFFFFF) | 0x40000000, a * h));
        }
        RenderUtil.roundedBox(g, x, y, tileW, TILE_H, 6, col(base), col(Anim.lerpColor(Anim.lerpColor(Theme.PANEL_BORDER, accent, 0.25f), accent, h)));
        // Farbiger Verlauf von unten (Kachelfarbe) nach oben
        g.fillGradient(x + 1, y + TILE_H / 2, x + tileW - 1, y + TILE_H - 1,
                RenderUtil.withAlpha(base, a), RenderUtil.withAlpha(Anim.lerpColor(base, accent, 0.18f + 0.17f * h), a));
        RenderUtil.roundedRect(g, x + 6, y + TILE_H - 2, tileW - 12, 1, 0, RenderUtil.withAlpha(accent, a * (0.5f + 0.5f * h)));

        // Name (max. 2 Zeilen), Symbol darüber
        List<FormattedCharSequence> lines = font.split(tile.title(), tileW - 6);
        boolean two = lines.size() > 1;
        float iconScale = (two ? 1f : 1.25f) + 0.1f * h;
        float size = 16 * iconScale;
        float iy = y + (two ? 3 : 4);
        if (a > 0.5f) RenderUtil.renderItemScaled(g, tile.icon().get(), x + (tileW - size) / 2f, iy, iconScale);
        int ty = two ? y + 21 : y + 27;
        for (int l = 0; l < Math.min(2, lines.size()); l++) {
            FormattedCharSequence line = lines.get(l);
            g.drawString(font, line, x + (tileW - font.width(line)) / 2, ty + l * 9, col(Theme.TEXT), Theme.shadow());
        }

        // Statuspunkt oben rechts (grün = an), anklickbar
        if (tile.hasToggle()) {
            boolean on = tile.on().getAsBoolean();
            float t = anim("dot_" + tile.id(), on, 12f, dt);
            int dc = Anim.lerpColor(Theme.TEXT_DISABLED, Theme.ON, t);
            int dx = x + tileW - 9, dy = y + 4;
            if (dotHover) RenderUtil.roundedRect(g, dx - 2, dy - 2, 9, 9, 4, col((dc & 0xFFFFFF) | 0x50000000));
            RenderUtil.roundedRect(g, dx, dy, 5, 5, 2, col(dc));
            if (dotHover) Tooltips.set(Component.translatable(on ? "blitziessentials.hub.tip.turn_off" : "blitziessentials.hub.tip.turn_on"));
        }
        if (h > 0.5f && !dotHover) Tooltips.set(tile.description());
    }

    private void renderResult(GuiGraphics g, Result r, int x, int y, int w, float h, float a) {
        Entry e = r.entry();
        RenderUtil.roundedBox(g, x, y, w, RESULT_H, 5,
                col(Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h)), col(Anim.lerpColor(Theme.PANEL_BORDER, e.accent(), 0.4f + 0.6f * h)));
        if (a > 0.5f) RenderUtil.renderItemScaled(g, e.icon().get(), x + 4, y + 1, 1f);
        Component in = Component.translatable("blitziessentials.hub.search.in", e.title());
        int inW = Math.min(font.width(in), w / 2);
        g.drawString(font, RenderUtil.ellipsize(font, Component.literal(r.setting()), w - 34 - inW), x + 24, y + 5, col(Theme.TEXT), false);
        g.drawString(font, RenderUtil.ellipsize(font, in, inW), x + w - inW - 6, y + 5, col(e.accent()), false);
    }

    // ===================== Eingaben =====================

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    /** Öffnet das Menü einer Funktion (optional mit einer Einstellung, die hervorgehoben wird). */
    private void open(Entry e, @Nullable String setting) {
        click();
        HubFeatures.openFeature = e.id();
        BlitziScreen.pendingHighlight = setting;
        navigate(e.factory().apply(this));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick);
        if (event.button() == 0 && scroll.maxScroll() > 0 && scroll.startDrag(event.x(), event.y(), px + pw - 5, areaTop)) return true;
        int i = hoveredTile(event.x(), event.y());
        if (i >= 0 && event.button() == 0) {
            Entry e = tiles.get(i);
            if (onDot(i, event.x(), event.y())) {
                click();
                HubFeatures.toggle(e);
            } else {
                open(e, null);
            }
            return true;
        }
        int r = hoveredResult(event.x(), event.y());
        if (r >= 0 && event.button() == 0) {
            open(results.get(r).entry(), results.get(r).setting());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() == null && scroll.drag(event.y(), areaTop)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        scroll.scroll(scrollY);
        return true;
    }

    /** Escape: erst die Suche leeren, dann schließen. */
    @Override
    public void onClose() {
        if (search != null && !search.getValue().isEmpty()) {
            search.setValue("");
            return;
        }
        super.onClose();
    }
}
