package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Tooltips;
import de.blitzi.blitziessentials.gui.widget.SearchField;
import de.blitzi.blitziessentials.menu.HubFeatures.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Das Hauptmenü (Taste M): große, farbige Kacheln für jede Funktion.
 *  - jede Kachel leuchtet in ihrer eigenen Farbe (Verlauf, farbiger Symbol-Kreis, Rahmen)
 *  - oben rechts auf der Kachel ein An/Aus-Schalter
 *  - Suchfeld oben: findet Funktionen UND einzelne Einstellungen, springt hin und hebt sie hervor
 * Mit dem Mausrad weich scrollen, rechts ein Scrollbalken.
 */
public class HubScreen extends BlitziScreen {

    private static final int TILE_MIN_W = 130;
    private static final int TILE_MAX_W = 180;
    private static final int TILE_H = 72;
    private static final int GAP = 10;
    private static final int RESULT_H = 20;

    /** Platz oben im Inhaltsbereich für Hinweise (z. B. Updates). Kann von außen genutzt werden. */
    private static final List<HubBanner> BANNERS = new ArrayList<>();

    /** Such-Index: Einstellungen je Funktion (wird beim ersten Suchen aufgebaut). */
    @Nullable private static Map<String, List<String>> settingsIndex;
    @Nullable private static String indexLanguage;

    private final ScrollState scroll = new ScrollState();
    private final Anim.Clock clock = new Anim.Clock();
    private final Map<String, Float> anim = new HashMap<>();

    private List<Entry> tiles = List.of();
    /** Gefundene Einstellungen (Funktion + Name der Einstellung). */
    private final List<Result> results = new ArrayList<>();
    private String query = "";
    @Nullable private SearchField search;

    private int columns, tileW, gridX, gridW, areaTop, areaBottom, resultsTop;

    private record Result(Entry entry, String setting) {}

    public HubScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hub.title"), parent);
    }

    /** Ein Hinweis-Banner über den Kacheln (z. B. "Update verfügbar"). */
    public interface HubBanner {
        /** Höhe in Pixeln, 0 = nicht anzeigen. */
        int height();

        /** Fügt Widgets hinzu und gibt nichts zurück; y = Oberkante des Banners. */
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

    @Override
    protected void initContent() {
        HubFeatures.openFeature = null; // zurück im Hub: keine Funktion mehr "offen"

        int usable = width - 40;
        columns = Math.max(1, Math.min(3, (usable + GAP) / (TILE_MIN_W + GAP)));
        tileW = Math.min(TILE_MAX_W, (usable - (columns - 1) * GAP) / columns);
        gridW = columns * tileW + (columns - 1) * GAP;
        gridX = (width - gridW) / 2;

        // Suchfeld oben in der Mitte
        int sw = Math.min(gridW, 220);
        String old = search != null ? search.getValue() : query;
        boolean focused = search != null && search.isFocused();
        search = new SearchField(font, (width - sw) / 2, contentTop(), sw, 16, Component.translatable("blitziessentials.hub.search.hint"));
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

        // Banner (z. B. Update-Hinweis) oberhalb der Kacheln
        int y = contentTop() + 22;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.init(this, gridX, y, gridW);
                y += bh + 4;
            }
        }

        areaTop = contentTop() + 22 + bannerHeight();
        areaBottom = contentBottom();
        updateList();
    }

    /** Kacheln (und bei einer Suche die gefundenen Einstellungen) neu bestimmen. */
    private void updateList() {
        List<Entry> all = new ArrayList<>();
        for (Entry e : HubFeatures.all()) {
            // Begleiter und Cosmetics haben feste Buttons unten
            if (!e.id().equals("companions") && !e.id().equals("cosmetics")) all.add(e);
        }
        results.clear();
        if (query.isEmpty()) {
            tiles = all;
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
        int rows = (tiles.size() + columns - 1) / columns;
        int tilesH = rows * TILE_H + Math.max(0, rows - 1) * GAP + 6;
        resultsTop = tiles.isEmpty() ? 0 : tilesH + 6;
        int contentH = results.isEmpty() ? tilesH : resultsTop + 14 + results.size() * (RESULT_H + 3);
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
        return gridX + (i % columns) * (tileW + GAP);
    }

    private int tileY(int i) {
        return areaTop + 3 + (i / columns) * (TILE_H + GAP) - scroll.offset();
    }

    private int resultY(int i) {
        return areaTop + resultsTop + 14 + i * (RESULT_H + 3) - scroll.offset();
    }

    private int hoveredTile(double mx, double my) {
        if (my < areaTop || my > areaBottom) return -1;
        for (int i = 0; i < tiles.size(); i++) {
            int x = tileX(i), y = tileY(i);
            if (mx >= x && mx < x + tileW && my >= y && my < y + TILE_H) return i;
        }
        return -1;
    }

    private int hoveredResult(double mx, double my) {
        if (my < areaTop || my > areaBottom || mx < gridX || mx >= gridX + gridW) return -1;
        for (int i = 0; i < results.size(); i++) {
            int y = resultY(i);
            if (my >= y && my < y + RESULT_H) return i;
        }
        return -1;
    }

    // Kleiner An/Aus-Schalter oben rechts auf der Kachel
    private int switchX(int i) {
        return tileX(i) + tileW - 30;
    }

    private int switchY(int i) {
        return tileY(i) + 8;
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

    /** Titel mit farbigem Verlauf-Strich darunter. */
    @Override
    protected void renderTitle(GuiGraphics g) {
        float a = alpha();
        float scale = 1.5f;
        RenderUtil.drawScaledCentered(g, font, title, width / 2f, 9, scale, col(Theme.TEXT), true);
        int lineW = (int) (font.width(title) * scale * 0.7f);
        int x0 = width / 2 - lineW / 2;
        // Verlauf über die Farben der Funktionen
        int[] cols = {Theme.ACCENT, Theme.ORANGE, Theme.PINK, Theme.PURPLE, Theme.BLUE, Theme.GREEN};
        int steps = Math.max(1, lineW / 2);
        long t = Anim.now();
        for (int i = 0; i < steps; i++) {
            float p = (i / (float) steps + t / 4000f) % 1f;
            float f = p * cols.length;
            int c0 = cols[(int) f % cols.length], c1 = cols[((int) f + 1) % cols.length];
            int c = Anim.lerpColor(c0, c1, f - (int) f);
            g.fill(x0 + i * lineW / steps, 26, x0 + (i + 1) * lineW / steps, 28, RenderUtil.withAlpha(c, a));
        }
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        float dt = clock.tick();
        scroll.update();

        // Banner zeichnen
        int by = contentTop() + 22;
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
        g.enableScissor(0, areaTop, width, areaBottom);
        for (int i = 0; i < tiles.size(); i++) {
            float h = anim("tile_" + tiles.get(i).id(), i == hovered, 14f, dt);
            renderTile(g, tiles.get(i), i, tileX(i), tileY(i), h, mx, my, dt, a);
        }
        if (!results.isEmpty()) {
            int hy = areaTop + resultsTop - scroll.offset();
            Component head = Component.translatable("blitziessentials.hub.search.settings");
            g.drawString(font, head, gridX, hy + 2, col(Theme.ACCENT), false);
            g.fill(gridX + font.width(head) + 6, hy + 6, gridX + gridW, hy + 7, col(Theme.PANEL_BORDER));
            int hr = hoveredResult(mx, my);
            for (int i = 0; i < results.size(); i++) {
                renderResult(g, results.get(i), gridX, resultY(i), gridW, anim("res_" + i, i == hr, 14f, dt), a);
            }
        }
        if (!query.isEmpty() && tiles.isEmpty() && results.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.hub.search.none", query), width / 2, areaTop + 8, col(Theme.TEXT_DIM));
        }
        g.disableScissor();

        scroll.renderBar(g, gridX + gridW + 6, areaTop, a);
    }

    private void renderTile(GuiGraphics g, Entry tile, int index, int x, int y, float h, int mx, int my, float dt, float a) {
        int accent = tile.accent();
        int lift = Math.round(h * 2);
        y -= lift;

        // Leuchten in der Kachelfarbe beim Hover
        if (h > 0.01f) {
            for (int i = 1; i <= 3; i++) {
                RenderUtil.roundedRect(g, x - i, y - i, tileW + i * 2, TILE_H + i * 2, 8 + i,
                        RenderUtil.withAlpha((accent & 0xFFFFFF) | 0x18000000, a * h));
            }
        }
        // Schatten
        RenderUtil.roundedRect(g, x + 1, y + 3 + lift, tileW, TILE_H, 8, RenderUtil.withAlpha(0x60000000, a));

        // Grundfläche + farbiger Verlauf von oben (Kachelfarbe) nach unten (dunkel)
        int base = Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h);
        int top = Anim.lerpColor(base, accent, 0.22f + 0.12f * h);
        RenderUtil.roundedBox(g, x, y, tileW, TILE_H, 8, RenderUtil.withAlpha(base, a),
                RenderUtil.withAlpha(Anim.lerpColor(Anim.lerpColor(Theme.PANEL_BORDER, accent, 0.45f), accent, h), a));
        g.fillGradient(x + 2, y + 2, x + tileW - 2, y + TILE_H - 2,
                RenderUtil.withAlpha(top, a), RenderUtil.withAlpha(base, a));
        // farbige Linie oben
        RenderUtil.roundedRect(g, x + 8, y + 1, tileW - 16, 2, 1, RenderUtil.withAlpha(accent, a * (0.6f + 0.4f * h)));

        // Symbol in einem farbigen Kreis (wird beim Hover etwas größer)
        int cx = x + 8, cy = y + (TILE_H - 38) / 2;
        RenderUtil.roundedRect(g, cx, cy, 38, 38, 19, RenderUtil.withAlpha((accent & 0xFFFFFF) | 0x40000000, a));
        RenderUtil.roundedRect(g, cx + 3, cy + 3, 32, 32, 16, RenderUtil.withAlpha((accent & 0xFFFFFF) | 0x30000000, a * (0.5f + 0.5f * h)));
        float iconScale = 1.75f + 0.25f * h;
        if (a > 0.5f) {
            float size = 16 * iconScale;
            RenderUtil.renderItemScaled(g, tile.icon().get(), cx + (38 - size) / 2, cy + (38 - size) / 2, iconScale);
        }

        int textX = x + 52;
        int textW = tileW - 56;
        int titleW = tile.hasToggle() ? textW - 30 : textW;
        g.drawString(font, RenderUtil.ellipsize(font, tile.title(), titleW), textX, y + 12, col(Theme.TEXT), true);
        // kleiner farbiger Strich unter dem Namen
        int underline = Math.min(titleW, font.width(tile.title()));
        RenderUtil.roundedRect(g, textX, y + 22, Math.max(8, Math.round(underline * (0.35f + 0.65f * h))), 1, 0, RenderUtil.withAlpha(accent, a));
        List<FormattedCharSequence> lines = font.split(tile.description(), textW);
        for (int l = 0; l < Math.min(3, lines.size()); l++) {
            g.drawString(font, lines.get(l), textX, y + 28 + l * 10, col(Theme.TEXT_DIM), false);
        }

        // An/Aus-Schalter (animiert, grün = an)
        if (tile.hasToggle()) {
            boolean on = tile.on().getAsBoolean();
            float t = anim("tgl_" + tile.id(), on, 12f, dt);
            int sx = x + tileW - 30, sy = y + 8;
            RenderUtil.roundedRect(g, sx, sy, 22, 12, 6, col(Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ON, t)));
            RenderUtil.roundedRect(g, sx + 1 + Math.round(t * 10), sy + 1, 10, 10, 5, col(0xFFFFFFFF));
            if (in(mx, my, sx - 2, sy - 2 + lift, 26, 16)) {
                Tooltips.set(Component.translatable(on ? "blitziessentials.hub.tip.turn_off" : "blitziessentials.hub.tip.turn_on"));
            }
        }
    }

    private void renderResult(GuiGraphics g, Result r, int x, int y, int w, float h, float a) {
        Entry e = r.entry();
        RenderUtil.roundedBox(g, x, y, w, RESULT_H, 6,
                col(Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h)), col(Anim.lerpColor(Theme.PANEL_BORDER, e.accent(), 0.4f + 0.6f * h)));
        RenderUtil.roundedRect(g, x + 3, y + 5, 2, RESULT_H - 10, 1, col(e.accent()));
        if (a > 0.5f) RenderUtil.renderItemScaled(g, e.icon().get(), x + 8, y + 2, 1f);
        Component in = Component.translatable("blitziessentials.hub.search.in", e.title());
        int inW = Math.min(font.width(in), w / 2);
        g.drawString(font, RenderUtil.ellipsize(font, Component.literal(r.setting()), w - 40 - inW), x + 28, y + 6, col(Theme.TEXT), false);
        g.drawString(font, RenderUtil.ellipsize(font, in, inW), x + w - inW - 8, y + 6, col(e.accent()), false);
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
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), gridX + gridW + 6, areaTop)) return true;
        int i = hoveredTile(event.x(), event.y());
        if (i >= 0 && event.button() == 0) {
            Entry e = tiles.get(i);
            if (e.hasToggle() && in(event.x(), event.y(), switchX(i) - 3, switchY(i) - 3, 28, 18)) {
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

    /** Escape / Schließen: erst die Suche leeren, dann schließen. */
    @Override
    public void onClose() {
        if (search != null && !search.getValue().isEmpty()) {
            search.setValue("");
            return;
        }
        super.onClose();
    }
}
