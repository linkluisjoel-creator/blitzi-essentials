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
 * Das Hauptmenü (Taste M) als ruhiges, halbtransparentes Fenster in der Bildschirmmitte (Theme "Sakura"):
 *  - oben großer Titel ("BLZ" in Akzentfarbe, "Essentials" weiß), darunter "by Blitzi · Version"
 *  - Suchleiste über die volle Breite, Platzhalter mittig
 *  - Raster aus 4 gleich großen Kacheln pro Zeile (Symbol oben, Name darunter), scrollbar
 *  - unten drei gleich breite Buttons: Einstellungen | Design | Begleiter, darunter der Lizenz-Status
 *  - Kirschblüten-Zweige in den oberen Ecken, langsam fallende Blütenblätter hinter den Kacheln
 * Alle Abstände folgen einem festen Raster: 12 px Innenrand, 8 px zwischen den Elementen.
 * Die Suche findet Funktionen UND einzelne Einstellungen, springt hin und hebt sie hervor.
 */
public class HubScreen extends BlitziScreen {

    /** Innenrand des Fensters und Abstand zwischen allen Elementen. */
    private static final int PAD = 12;
    private static final int GAP = 8;
    /** Kartenhöhe: normal 38, kompakt 32. Abstand zwischen Karten. */
    private int TILE_H = 38;
    private static final int CGAP = 6;
    /** Zeilenhöhe in der Seitenleiste. */
    private static final int SIDE_ROW = 20;
    private static final int SEARCH_H = 18;
    private static final int BTN_H = 20;
    /** Höhe des unteren Bereichs: Abstand + Buttons + Abstand + Lizenz-Zeile + Rand. */
    private static final int FOOT = GAP + BTN_H + 6 + 9 + PAD - 2;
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

    /** Gewählte Kategorie in der Seitenleiste (null = alle), bleibt gemerkt. */
    @Nullable private static HubFeatures.Category category = null;
    private static final HubFeatures.Category[] SIDE_CATS = {null, HubFeatures.Category.PVP, HubFeatures.Category.OPTIK,
            HubFeatures.Category.HUD, HubFeatures.Category.COSMETICS};
    /** Untere Einträge der Seitenleiste: öffnen eigene Menüs. */
    private static final String[] SIDE_LINKS = {"fov", "settings", "design", "companions"};
    private int sideX, sideW, sideTop, linksTop, headY;

    // Fenster und Raster
    private int px, py, pw, ph;
    private int cols, tileW, gridX, gridW, areaTop, areaBottom, resultsTop;
    /** Titelgröße (2x, auf schmalen Bildschirmen 1.5x) und Oberkante der Suchleiste. */
    private float titleScale = 2f;
    private int searchY;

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
            if (bh > 0) h += bh + GAP;
        }
        return h;
    }

    // ===================== Aufbau =====================

    /** Nur ganz leicht abdunkeln: die Welt soll hinter dem Fenster sichtbar bleiben. */
    @Override
    protected float backdropOpacity() {
        return super.backdropOpacity() * 0.3f;
    }

    private static Component titleA() {
        return Component.literal("BLZ ").withStyle(net.minecraft.ChatFormatting.BOLD);
    }

    private static Component titleB() {
        return Component.literal("Essentials").withStyle(net.minecraft.ChatFormatting.BOLD);
    }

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

        // Fenster: links Seitenleiste mit Kategorien, rechts Karten der gewählten Kategorie
        pw = Math.min(width - 12, 560);
        ph = Math.min(height - 8, 310);
        boolean compact = ph < 260;
        TILE_H = compact ? 32 : 38;
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        int titleW = font.width(titleA()) + font.width(titleB());
        titleScale = !compact && titleW * 2f <= pw - 2 * 70 ? 2f : 1.5f;
        int head = PAD + Math.round(9 * titleScale) + 3 + 9 + GAP;

        sideW = Math.max(92, Math.min(124, pw / 4));
        sideX = px + PAD;
        sideTop = py + head;
        gridX = sideX + sideW + GAP + 4;
        gridW = px + pw - PAD - gridX;
        cols = gridW >= 300 ? 2 : 1;
        tileW = (gridW - (cols - 1) * CGAP) / cols;

        // X oben rechts (quadratisch)
        int topY = py + PAD - 2;
        addRenderableWidget(new RoundedButton(px + pw - PAD - 18, topY, 18, 18, Component.literal("×"), b -> navigate(parent))
                .tooltip(Component.translatable("blitziessentials.common.close")));

        // EN/DE: schnell die Sprache der Mod umschalten (wechselt zur nächsten Sprache in der Liste)
        var langs = de.blitzi.blitziessentials.lang.BlitziLang.LANGUAGES;
        String code = de.blitzi.blitziessentials.lang.BlitziLang.code();
        addRenderableWidget(new RoundedButton(px + pw - PAD - 18 - 4 - 22, topY, 22, 18, Component.literal(code.toUpperCase(Locale.ROOT)), b -> {
            int idx = 0;
            for (int k = 0; k < langs.size(); k++) if (langs.get(k).code().equals(code)) idx = k;
            de.blitzi.blitziessentials.settings.LanguageScreen.switchTo(langs.get((idx + 1) % langs.size()).code());
        }).tooltip(de.blitzi.blitziessentials.settings.LanguageScreen.TITLE));

        // Kopf rechts: Kategorie-Name links, Suchfeld rechts
        headY = sideTop;
        searchY = headY;
        int sw = Math.min(160, gridW / 2);
        String old = search != null ? search.getValue() : query;
        boolean focused = search != null && search.isFocused();
        search = new SearchField(font, gridX + gridW - sw, searchY, sw, SEARCH_H, Component.translatable("blitziessentials.hub.search.hint"));
        search.centerHint(Component.translatable("blitziessentials.hub.search.short"));
        search.tooltip(Component.translatable("blitziessentials.hub.search.short.tip"));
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

        // Banner (z. B. Update-Hinweis) unter dem Kopf
        int y = searchY + SEARCH_H + GAP;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.init(this, gridX, y, gridW);
                y += bh + GAP;
            }
        }
        areaTop = y;
        areaBottom = py + ph - PAD;
        linksTop = areaBottom - 14 - SIDE_LINKS.length * (SIDE_ROW + 2);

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
            tiles = allTiles().stream().filter(e -> category == null || e.category() == category).toList();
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
        int tilesH = rows > 0 ? rows * (TILE_H + CGAP) - CGAP : 0; // kein Abstand nach der letzten Zeile
        resultsTop = rows > 0 ? tilesH + GAP : 0;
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
        return gridX + (i % cols) * (tileW + CGAP);
    }

    private int tileY(int i) {
        return areaTop + (i / cols) * (TILE_H + CGAP) - scroll.offset();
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
        return tiles.get(i).hasToggle() && in(mx, my, tileX(i) + tileW - 32, tileY(i), 32, TILE_H);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private float anim(String key, boolean target, float speed, float dt) {
        float v = Anim.approach(anim.getOrDefault(key, target ? 1f : 0f), target ? 1f : 0f, speed, dt);
        anim.put(key, v);
        return v;
    }

    /** Kopf des Owners (Minecraft-Skin), wird im Hintergrund geladen. */
    private static final net.minecraft.world.item.component.ResolvableProfile OWNER =
            net.minecraft.world.item.component.ResolvableProfile.createUnresolved("Blitzi0702");
    private static final int HEAD = 10;

    /** Unter dem Titel: "by Blitzi  [Kopf]  Version x" – Hover über den Kopf zeigt "Owner of BLZ Essentials". */
    private void renderByline(GuiGraphics g, int mouseX, int mouseY) {
        int cx = px + pw / 2;
        int y = py + PAD + Math.round(9 * titleScale) + 3;
        int hy = y - 1;
        Component by = Component.translatable("blitziessentials.hub.byline.by");
        Component ver = Component.translatable("blitziessentials.hub.byline.version", UpdateChecker.currentVersion());
        int gap = 5;
        g.drawString(font, by, cx - HEAD / 2 - gap - font.width(by), y, col(Theme.TEXT_DIM), false);
        g.drawString(font, ver, cx + HEAD / 2 + gap, y, col(Theme.TEXT_DIM), false);
        int hx = cx - HEAD / 2;
        boolean hover = overlay() == null && mouseX >= hx - 1 && mouseX < hx + HEAD + 1 && mouseY >= hy - 1 && mouseY < hy + HEAD + 1;
        try {
            var skin = net.minecraft.client.Minecraft.getInstance().playerSkinRenderCache().getOrDefault(OWNER).playerSkin();
            if (hover) RenderUtil.roundedRect(g, hx - 2, hy - 2, HEAD + 4, HEAD + 4, 3, col(Theme.ACCENT));
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, skin, hx, hy, HEAD);
        } catch (Exception ignored) {
            // Skin nicht verfügbar → kein Kopf
        }
        if (hover) {
            g.setComponentTooltipForNextFrame(font, java.util.List.of(
                    Component.translatable("blitziessentials.hub.owner.of").withStyle(s -> s.withColor(Theme.TEXT_DIM & 0xFFFFFF)),
                    Component.literal("BLZ Essentials").withStyle(s -> s.withColor(Theme.ACCENT & 0xFFFFFF).withBold(true))), mouseX, mouseY);
        }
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

        // Titel: "Blitzi" im Farbverlauf (Theme-Akzent), "Essentials" weiß – fett, mit leichtem Schatten
        renderTitleText(g);
        renderByline(g, mouseX, mouseY);

        renderSidebar(g, mouseX, mouseY, dt, a);
        renderHead(g);

        // Banner
        int by = searchY + SEARCH_H + GAP;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.render(g, gridX, by, gridW, a);
                by += bh + GAP;
            }
        }

        boolean overlayOpen = overlay() != null;
        int mx = overlayOpen ? -1 : mouseX, my = overlayOpen ? -1 : mouseY;
        int hovered = hoveredTile(mx, my);
        g.enableScissor(gridX - 2, areaTop - 3, px + pw, areaBottom);
        for (int i = 0; i < tiles.size(); i++) {
            int y = tileY(i);
            if (y + TILE_H < areaTop || y > areaBottom) continue;
            float h = anim("tile_" + tiles.get(i).id(), Anim.HOVER && i == hovered, 20f, dt); // ca. 120 ms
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
        if (scroll.maxScroll() > 0) scroll.renderBar(g, px + pw - PAD / 2 - 2, areaTop, a);

        // Lizenz-Status unten in der Seitenleiste, klein und gedämpft
        Component lic = LicenseManager.state() == LicenseManager.State.VALID
                ? Component.translatable("blitziessentials.hub.license.active", LicenseManager.ign())
                : Component.translatable("blitziessentials.hub.license.free");
        g.pose().pushMatrix();
        g.pose().translate(sideX + 2, areaBottom - 7);
        g.pose().scale(0.75f, 0.75f);
        g.drawString(font, RenderUtil.ellipsize(font, lic, (int) ((sideW - 4) / 0.75f)), 0, 0, col(Theme.TEXT_DIM), false);
        g.pose().popMatrix();
    }

    // ===================== Seitenleiste =====================

    private int sideRowY(int i) {
        return sideTop + i * (SIDE_ROW + 2);
    }

    private int linkY(int i) {
        return linksTop + i * (SIDE_ROW + 2);
    }

    private int sideCount(@Nullable HubFeatures.Category c) {
        int n = 0;
        for (Entry e : allTiles()) if (c == null || e.category() == c) n++;
        return n;
    }

    private static Component catTitle(@Nullable HubFeatures.Category c) {
        return c == null ? Component.translatable("blitziessentials.hub.cat.all") : c.title();
    }

    private static ItemStack catIcon(@Nullable HubFeatures.Category c) {
        return c == null ? new ItemStack(Items.NETHER_STAR) : c.icon.get();
    }

    private static ItemStack linkIcon(String id) {
        return switch (id) {
            case "settings" -> new ItemStack(Items.COMPARATOR);
            case "fov" -> new ItemStack(Items.LEVER);
            case "design" -> new ItemStack(Items.BRUSH);
            default -> new ItemStack(Items.BONE);
        };
    }

    private static Component linkTitle(String id) {
        return switch (id) {
            case "settings" -> Component.translatable("blitziessentials.tile.settings");
            case "fov" -> Component.translatable("blitziessentials.fov.title");
            case "design" -> Component.translatable("blitziessentials.hub.cat.design");
            default -> Component.translatable("blitziessentials.footer.companions");
        };
    }

    private void renderSidebar(GuiGraphics g, int mouseX, int mouseY, float dt, float a) {
        // Hintergrund der Seitenleiste und Trennlinie zum Inhalt
        RenderUtil.roundedRect(g, sideX - 4, sideTop - 4, sideW + 8, areaBottom - sideTop + 8, Theme.RADIUS, col((Theme.TILE & 0xFFFFFF) | 0x90000000));
        g.fill(gridX - GAP / 2 - 2, sideTop, gridX - GAP / 2 - 1, areaBottom, col(Theme.PANEL_BORDER));
        boolean searching = !query.isEmpty();
        for (int i = 0; i < SIDE_CATS.length; i++) {
            HubFeatures.Category c = SIDE_CATS[i];
            boolean sel = !searching && c == category;
            boolean hov = overlay() == null && in(mouseX, mouseY, sideX, sideRowY(i), sideW, SIDE_ROW);
            float h = anim("side_" + i, hov, 20f, dt);
            float s = anim("sidesel_" + i, sel, 14f, dt);
            sideRow(g, sideX, sideRowY(i), catIcon(c), catTitle(c), String.valueOf(sideCount(c)), h, s, a);
        }
        g.fill(sideX + 4, linksTop - 5, sideX + sideW - 4, linksTop - 4, col(Theme.PANEL_BORDER));
        for (int i = 0; i < SIDE_LINKS.length; i++) {
            boolean hov = overlay() == null && in(mouseX, mouseY, sideX, linkY(i), sideW, SIDE_ROW);
            float h = anim("link_" + i, hov, 20f, dt);
            sideRow(g, sideX, linkY(i), linkIcon(SIDE_LINKS[i]), linkTitle(SIDE_LINKS[i]), "›", h, 0f, a);
        }
    }

    /** Eine Zeile der Seitenleiste: Symbol, Name, rechts Anzahl; gewählt = Akzent-Balken links. */
    private void sideRow(GuiGraphics g, int x, int y, ItemStack icon, Component name, String right, float hover, float sel, float a) {
        int bg = Anim.lerpColor(Anim.lerpColor(Theme.PANEL, Theme.TILE_HOVER, hover * 0.8f), Theme.SELECTED, sel);
        if (hover > 0.01f || sel > 0.01f) RenderUtil.roundedRect(g, x, y, sideW, SIDE_ROW, 5, col(bg));
        if (sel > 0.01f) RenderUtil.roundedRect(g, x, y + 4, 2, SIDE_ROW - 8, 1, RenderUtil.withAlpha(Theme.ACCENT, a * sel));
        if (a > 0.5f) RenderUtil.renderItemScaled(g, icon, x + 5, y + 2, 1f);
        int rw = font.width(right);
        int tc = Anim.lerpColor(Theme.TEXT_DIM, Theme.TEXT, Math.max(hover, sel));
        g.drawString(font, RenderUtil.ellipsize(font, name, sideW - 30 - rw), x + 25, y + 6, col(tc), false);
        g.drawString(font, right, x + sideW - rw - 6, y + 6, col(sel > 0.5f ? Theme.ACCENT : Theme.TEXT_DISABLED), false);
    }

    /** Kopf rechts: Name der Kategorie groß, darunter die Anzahl. */
    private void renderHead(GuiGraphics g) {
        Component name = query.isEmpty() ? catTitle(category) : Component.translatable("blitziessentials.hub.search.short");
        RenderUtil.drawScaledLeft(g, font, name, gridX, headY + 1, 1.25f, col(Theme.TEXT));
        int n = tiles.size();
        Component sub = Component.translatable("blitziessentials.hub.count", n);
        int nx = gridX + Math.round(font.width(name) * 1.25f) + 6;
        g.drawString(font, sub, nx, headY + 4, col(Theme.TEXT_DIM), false);
        g.fill(gridX, headY + SEARCH_H + 3, gridX + gridW, headY + SEARCH_H + 4, col((Theme.PANEL_BORDER & 0xFFFFFF) | 0x80000000));
    }

    /** Großer Titel: jeder Buchstabe von "Blitzi" bekommt seine Farbe aus dem Akzent-Verlauf. */
    private void renderTitleText(GuiGraphics g) {
        Component a1 = titleA(), a2 = titleB();
        String word = a1.getString();
        float s = titleScale;
        float tw = (font.width(a1) + font.width(a2)) * s;
        float x = px + (pw - tw) / 2f;
        float y = py + PAD;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(s, s);
        int cx = 0;
        int n = Math.max(1, word.trim().length() - 1);
        for (int i = 0; i < word.length(); i++) {
            Component ch = Component.literal(String.valueOf(word.charAt(i))).withStyle(net.minecraft.ChatFormatting.BOLD);
            int c = Anim.lerpColor(Theme.ACCENT, Theme.ACCENT_2, Theme.ACCENT_MODE == 0 ? 0f : i / (float) n);
            if (Theme.ACCENT_MODE == 2) c = Theme.accentAt(i / (float) n);
            g.drawString(font, ch, cx, 0, col(c), true);
            cx += font.width(ch);
        }
        g.drawString(font, a2, cx, 0, col(Theme.TEXT), true);
        g.pose().popMatrix();
    }

    /** Fenster: abgerundet, halbtransparent, feiner Rand, weicher Schatten, Kirschblüten-Deko. */
    private void renderWindow(GuiGraphics g, float a) {
        int r = Theme.RADIUS;
        // weicher Schatten außen (mehrere, nach außen schwächer werdende Lagen)
        for (int i = 6; i >= 1; i--) {
            RenderUtil.roundedRect(g, px - i, py - i + 3, pw + 2 * i, ph + 2 * i, r + i, RenderUtil.withAlpha(0xFF000000, a * 0.06f * (7 - i) / 6f));
        }
        RenderUtil.roundedRect(g, px, py, pw, ph, r, col(Theme.PANEL));
        RenderUtil.roundedOutline(g, px, py, pw, ph, r, RenderUtil.withAlpha(Theme.PANEL_BORDER, a * 0.6f));

        if (de.blitzi.blitziessentials.gui.Xmas.on()) {
            // Weihnachten: Schnee im Fenster, Schneehaube, Stechpalmen, Kugeln
            if (de.blitzi.blitziessentials.config.BlitziConfig.get().general.menuParticles) {
                g.enableScissor(px + 1, py + 1, px + pw - 1, py + ph - 1);
                de.blitzi.blitziessentials.gui.Xmas.snow(g, px, py, pw, ph, 40, a);
                g.disableScissor();
            }
            de.blitzi.blitziessentials.gui.Xmas.window(g, px, py, pw, r, a);
            return;
        }
        // fallende Blütenblätter: im Panel, hinter Kacheln und Texten
        if (Anim.enabled() && de.blitzi.blitziessentials.config.BlitziConfig.get().general.menuParticles) {
            g.enableScissor(px + 1, py + 1, px + pw - 1, py + ph - 1);
            renderPetals(g, a);
            g.disableScissor();
        }
        // Kirschblüten-Zweige in den oberen Ecken
        renderBranch(g, a, false);
        renderBranch(g, a, true);
    }

    /** 14 Blütenblätter, rein aus der Zeit berechnet (kein Zustand): fallen langsam, schaukeln und drehen sich. */
    private void renderPetals(GuiGraphics g, float a) {
        long t = Anim.now();
        for (int i = 0; i < 14; i++) {
            float seed = (i * 0.6180339f) % 1f;
            float speed = 0.0065f + ((i * 37) % 11) / 2200f;      // Pixel pro ms
            float fy = ((t * speed) + seed * (ph + 20)) % (ph + 20) - 10;
            float sway = (float) Math.sin(t / 1300.0 + i * 1.7) * 9f;
            float fx = px + 8 + ((i * 0.3819660f) % 1f) * (pw - 16) + sway;
            float fade = Math.max(0f, Math.min(1f, Math.min((fy + 10) / 30f, (ph - fy) / 30f)));
            float alpha = (0.4f + 0.2f * ((i * 7) % 5) / 4f) * fade * a;   // 40–60 % Deckkraft
            int c = RenderUtil.withAlpha(Theme.DECO, alpha);
            int tip = RenderUtil.withAlpha(Anim.lerpColor(Theme.DECO, 0xFFFFFFFF, 0.45f), alpha);
            float angle = (float) (t / (900.0 + i * 70) + i);
            g.pose().pushMatrix();
            g.pose().translate(fx, py + fy);
            g.pose().rotate(angle);
            // kleines ovales Blatt (4×3) mit hellerer Spitze
            g.fill(-1, -1, 1, 0, c);
            g.fill(-2, 0, 2, 1, c);
            g.fill(-1, 1, 1, 2, c);
            g.fill(1, 0, 2, 1, tip);
            g.pose().popMatrix();
        }
    }

    /** Blüte 7×7 (Pixel-Art): P = Blatt, L = hellere Innenseite, C = Mitte. */
    private static final String[] FLOWER = {
            ".PP.PP.",
            "PPLPLPP",
            "PLLLLLP",
            ".PLCLP.",
            "PLLLLLP",
            "PPLPLPP",
            ".PP.PP."};
    /** Kleine Blüte 5×5. */
    private static final String[] FLOWER_S = {
            ".P.P.",
            "PLLLP",
            ".LCL.",
            "PLLLP",
            ".P.P."};

    /** Kirschblüten-Zweig in der linken bzw. (gespiegelt) rechten oberen Ecke, sitzt auf dem Fensterrand. */
    private void renderBranch(GuiGraphics g, float a, boolean right) {
        int wood = col(Anim.lerpColor(Theme.DECO, 0xFF3A1E2C, 0.55f));
        // Ast: am Eck 2 px dick, nach innen dünner, mit kleinem Seitenzweig
        int[][] branch = {{-4, 5, 6, 2}, {2, 4, 6, 2}, {8, 3, 7, 1}, {15, 2, 7, 1}, {22, 1, 6, 1}, {28, 0, 4, 1}, {10, 4, 2, 1}, {12, 5, 2, 1}};
        for (int[] seg : branch) bx(g, right, seg[0], seg[1], seg[2], seg[3], wood);
        flower(g, right, FLOWER, -5, -1);
        flower(g, right, FLOWER, 11, -4);
        flower(g, right, FLOWER_S, 13, 5);
        flower(g, right, FLOWER_S, 24, -3);
        bx(g, right, 32, -2, 2, 2, col(Theme.DECO)); // Knospe
    }

    /** Rechteck relativ zur linken (bzw. gespiegelt zur rechten) oberen Ecke des Fensters. */
    private void bx(GuiGraphics g, boolean right, int rx, int ry, int w, int h, int color) {
        int x = right ? px + pw - rx - w : px + rx;
        g.fill(x, py + ry, x + w, py + ry + h, color);
    }

    private void flower(GuiGraphics g, boolean right, String[] pattern, int ox, int oy) {
        int petal = col(Theme.DECO);
        int inner = col(Anim.lerpColor(Theme.DECO, 0xFFFFFFFF, 0.45f));
        int core = col(0xFFFFE27A);
        for (int r = 0; r < pattern.length; r++) {
            for (int c = 0; c < pattern[r].length(); c++) {
                char ch = pattern[r].charAt(c);
                if (ch == '.') continue;
                bx(g, right, ox + c, oy + r, 1, 1, ch == 'P' ? petal : ch == 'L' ? inner : core);
            }
        }
    }

    private void renderTile(GuiGraphics g, Entry tile, int x, int y0, float h, boolean dotHover, float dt, float a) {
        // Hover: ganz leicht anheben, etwas heller, Rand in Akzentfarbe
        float lift = 1f * h;
        g.pose().pushMatrix();
        g.pose().translate(0, -lift);
        int y = y0;
        boolean on = tile.hasToggle() && tile.on().getAsBoolean();
        int base = Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h);
        int border = Anim.lerpColor(Anim.lerpColor(Theme.TILE, Theme.PANEL_BORDER, 0.7f), tile.accent(), h);
        RenderUtil.roundedBox(g, x, y, tileW, TILE_H, Theme.RADIUS, col(base), col(border));
        // farbiger Streifen links in der Farbe der Funktion
        RenderUtil.roundedRect(g, x + 2, y + 5, 2, TILE_H - 10, 1, col(Anim.lerpColor(Theme.PANEL_BORDER, tile.accent(), on || !tile.hasToggle() ? 1f : 0.35f)));

        // Symbol links in einem runden Feld
        int box = TILE_H - 12;
        int bx = x + 8, byy = y + 6;
        RenderUtil.roundedRect(g, bx, byy, box, box, 5, col(Anim.lerpColor(Theme.FIELD, tile.accent(), 0.12f + 0.1f * h)));
        float iconScale = box >= 24 ? 1.25f : 1f;
        float size = 16 * iconScale;
        if (a > 0.5f) RenderUtil.renderItemScaled(g, tile.icon().get(), bx + (box - size) / 2f, byy + (box - size) / 2f, iconScale);

        // Name und kurze Beschreibung
        int tx = bx + box + 7;
        int rightW = tile.hasToggle() ? 30 : 14;
        int textW = x + tileW - rightW - tx;
        boolean twoLines = TILE_H >= 36;
        int nameY = twoLines ? y + 8 : y + (TILE_H - 8) / 2;
        g.drawString(font, RenderUtil.ellipsize(font, tile.title(), textW), tx, nameY, col(Theme.TEXT), Theme.shadow());
        if (twoLines) {
            g.pose().pushMatrix();
            g.pose().translate(tx, y + 21);
            g.pose().scale(0.8f, 0.8f);
            g.drawString(font, RenderUtil.ellipsize(font, tile.description(), (int) (textW / 0.8f)), 0, 0, col(Theme.TEXT_DIM), false);
            g.pose().popMatrix();
        }

        // rechts: An/Aus-Schalter (anklickbar) oder Pfeil
        if (tile.hasToggle()) {
            float t = anim("dot_" + tile.id(), on, 12f, dt);
            int sw = 20, sh = 11;
            int sx = x + tileW - sw - 8, sy = y + (TILE_H - sh) / 2;
            int track = Anim.lerpColor(Theme.TEXT_DISABLED, Theme.ON, t);
            if (dotHover) RenderUtil.roundedRect(g, sx - 2, sy - 2, sw + 4, sh + 4, 7, col((track & 0xFFFFFF) | 0x40000000));
            RenderUtil.roundedRect(g, sx, sy, sw, sh, 5, col(track));
            int kx = Math.round(sx + 1 + t * (sw - sh));
            RenderUtil.roundedRect(g, kx, sy + 1, sh - 2, sh - 2, 4, col(0xFFFFFFFF));
            if (dotHover) Tooltips.set(Component.translatable(on ? "blitziessentials.hub.tip.turn_off" : "blitziessentials.hub.tip.turn_on"));
        } else {
            g.drawString(font, "›", x + tileW - 10 + Math.round(h * 2), y + (TILE_H - 8) / 2, col(Anim.lerpColor(Theme.TEXT_DISABLED, Theme.ACCENT, h)), false);
        }
        // Schloss, solange für diese Karte ein extra Key fehlt (Blitzi Styles)
        if (tile.id().equals("styles") && !de.blitzi.blitziessentials.license.LicenseManager.unlocked(de.blitzi.blitziessentials.license.LicenseManager.Product.STYLES)) {
            RenderUtil.lockIcon(g, x + tileW - 22, y + (TILE_H - 9) / 2, col(Theme.ACCENT));
        }
        g.pose().popMatrix();
        if (h > 0.5f && !dotHover && !twoLines) Tooltips.set(tile.description());
    }

    /** Name auf max. 2 Zeilen: lange Wörter lieber am Bindestrich umbrechen ("Treffer-" / "Sounds") als mitten im Wort. */
    private List<FormattedCharSequence> splitName(Component title, int maxW) {
        String t = title.getString();
        int dash = t.indexOf('-');
        if (font.width(t) > maxW && dash > 0 && dash < t.length() - 1 && t.indexOf(' ') < 0) {
            List<FormattedCharSequence> out = new ArrayList<>();
            out.add(RenderUtil.ellipsize(font, Component.literal(t.substring(0, dash + 1)), maxW));
            out.add(RenderUtil.ellipsize(font, Component.literal(t.substring(dash + 1)), maxW));
            return out;
        }
        List<FormattedCharSequence> lines = font.split(title, maxW);
        if (lines.size() > 2) { // mehr als 2 Zeilen: zweite Zeile mit "..." kürzen
            lines = new ArrayList<>(lines.subList(0, 1));
            String first = font.plainSubstrByWidth(t, maxW);
            lines.add(RenderUtil.ellipsize(font, Component.literal(t.substring(Math.min(t.length(), first.length())).trim()), maxW));
        }
        return lines;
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
        if (event.button() == 0 && scroll.maxScroll() > 0 && scroll.startDrag(event.x(), event.y(), px + pw - PAD / 2 - 2, areaTop)) return true;
        if (event.button() == 0) {
            for (int k = 0; k < SIDE_CATS.length; k++) {
                if (in(event.x(), event.y(), sideX, sideRowY(k), sideW, SIDE_ROW)) {
                    click();
                    category = SIDE_CATS[k];
                    if (search != null && !search.getValue().isEmpty()) search.setValue("");
                    scroll.reset();
                    updateList();
                    return true;
                }
            }
            for (int k = 0; k < SIDE_LINKS.length; k++) {
                if (in(event.x(), event.y(), sideX, linkY(k), sideW, SIDE_ROW)) {
                    click();
                    String id = SIDE_LINKS[k];
                    switch (id) {
                        case "settings" -> openFixed(id, MenuRegistry.settingsFactory().apply(this));
                        case "fov" -> openFixed(id, new FovScreen(this));
                        case "design" -> openFixed(id, new de.blitzi.blitziessentials.design.DesignScreen(this));
                        default -> openFixed(id, MenuRegistry.companionsFactory().apply(this));
                    }
                    return true;
                }
            }
        }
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
