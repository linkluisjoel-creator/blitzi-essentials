package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Tooltips;
import de.blitzi.blitziessentials.gui.UI;
import de.blitzi.blitziessentials.gui.widget.SearchField;
import de.blitzi.blitziessentials.menu.HubFeatures.Category;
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
 * Das Hauptmenü (Taste M) im neuen Design:
 *  - oben eine Leiste mit Logo, globaler Suche und Version
 *  - links eine Seitenleiste mit Kategorien (Start, PvP, Optik, HUD, Begleiter, Cosmetics | Design, Einstellungen)
 *  - rechts Funktions-Karten mit Symbol, Name, Beschreibung, An/Aus-Schalter, Zahnrad und Favoriten-Stern
 *  - Startseite mit Begrüßung, Favoriten-Schnellschaltern und zuletzt geänderten Funktionen
 *  - die Suche findet Funktionen UND einzelne Einstellungen, springt hin und hebt sie hervor
 */
public class HubScreen extends BlitziScreen {

    private static final int TOP_BAR = 28;
    private static final int CARD_H = 46;
    private static final int GAP = 6;

    /** Hinweise oben im Inhaltsbereich (z. B. "Update verfügbar"). Kann von außen genutzt werden. */
    private static final List<HubBanner> BANNERS = new ArrayList<>();

    /** Zuletzt geöffnete Seite – beim nächsten Öffnen wieder dort. */
    private static Category lastPage = Category.START;

    /** Such-Index: Einstellungen je Funktion (wird beim ersten Suchen aufgebaut). */
    @Nullable private static Map<String, List<String>> settingsIndex;
    @Nullable private static String indexLanguage;

    private Category page = lastPage;
    private String query = "";
    @Nullable private SearchField search;

    private final ScrollState scroll = new ScrollState();
    private final Anim.Clock clock = new Anim.Clock();
    private final Map<String, Float> anim = new HashMap<>();
    private float sidebarSel = -1;

    private final List<Item> items = new ArrayList<>();
    private int sidebarW, itemH, areaX, areaW, areaTop, areaBottom;
    private boolean iconOnly;

    public HubScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hub.title"), parent);
    }

    // ===================== Banner-API (Update-Hinweis) =====================

    /** Ein Hinweis-Banner über dem Inhalt (z. B. "Update verfügbar"). */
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
    protected int headerHeight() {
        return TOP_BAR;
    }

    @Override
    protected void initContent() {
        HubFeatures.openFeature = null; // zurück im Hub: keine Funktion mehr "offen"

        // Seitenleiste: auf schmalen Bildschirmen nur Symbole
        iconOnly = width < 400;
        sidebarW = iconOnly ? 28 : 102;
        int sideH = contentBottom() - contentTop() - 8;
        itemH = Math.max(16, Math.min(22, sideH / 9));

        areaX = sidebarW + 10;
        areaW = width - areaX - 12;

        // Globale Suche in der Mitte der oberen Leiste
        int logoW = width < 420 ? 24 : 112;
        int verW = font.width(versionText()) + 10;
        int sw = Math.max(80, Math.min(220, width - logoW - verW - 24));
        int sx = Math.max(logoW + 6, (width - sw) / 2);
        if (sx + sw > width - verW - 6) sx = width - verW - 6 - sw;
        String old = search != null ? search.getValue() : query;
        boolean focused = search != null && search.isFocused();
        search = new SearchField(font, sx, 5, sw, 18, Component.translatable("blitziessentials.hub.search.hint"));
        search.setValue(old);
        search.setResponder(v -> {
            String q = v.trim();
            if (!q.equals(query)) {
                query = q;
                scroll.reset();
                buildItems();
            }
        });
        addRenderableWidget(search);
        if (focused) setFocused(search);

        // Banner (z. B. Update-Hinweis) oben im Inhaltsbereich
        int y = contentTop() + 4;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.init(this, areaX, y, areaW);
                y += bh + 4;
            }
        }
        areaTop = contentTop() + 4 + bannerHeight() + 18; // + Breadcrumb
        areaBottom = contentBottom();
        buildItems();
    }

    private static String versionText() {
        return "v" + UpdateChecker.currentVersion();
    }

    private void setPage(Category c) {
        if (search != null && !search.getValue().isEmpty()) search.setValue("");
        query = "";
        page = c;
        lastPage = c;
        scroll.reset();
        buildItems();
    }

    // ===================== Inhalt: Karten, Chips, Texte =====================

    private enum Kind { TITLE, TEXT, HEADER, CARD, CHIP, RESULT }

    /** Ein Element im scrollbaren Inhaltsbereich (Position ohne Scrollen). */
    private record Item(Kind kind, int x, int y, int w, int h, @Nullable Entry entry, @Nullable Component text, @Nullable String setting) {}

    private void buildItems() {
        items.clear();
        int y = 0;
        if (!query.isEmpty()) {
            y = buildSearch();
        } else if (page == Category.START) {
            y = buildStart();
        } else {
            y = addCards(HubFeatures.inCategory(page), y);
        }
        scroll.setBounds(y + 4, areaBottom - areaTop);
    }

    private int columns() {
        return areaW >= 300 ? 2 : 1;
    }

    private int addCards(List<Entry> list, int y) {
        int cols = columns();
        int cw = (areaW - (cols - 1) * GAP) / cols;
        for (int i = 0; i < list.size(); i++) {
            int x = areaX + (i % cols) * (cw + GAP);
            int cy = y + (i / cols) * (CARD_H + GAP);
            items.add(new Item(Kind.CARD, x, cy, cw, CARD_H, list.get(i), null, null));
        }
        int rows = (list.size() + cols - 1) / cols;
        return y + rows * (CARD_H + GAP);
    }

    /** Fügt einen (umbrechenden) grauen Text hinzu und gibt die neue y-Position zurück. */
    private int addText(Component text, int y, int after) {
        int lines = Math.max(1, font.split(text, areaW).size());
        items.add(new Item(Kind.TEXT, areaX, y, areaW, lines * 10, null, text, null));
        return y + lines * 10 + after;
    }

    private int buildStart() {
        int y = 0;
        String name = minecraft != null ? minecraft.getUser().getName() : "";
        items.add(new Item(Kind.TITLE, areaX, y, areaW, 16, null, Component.translatable("blitziessentials.hub.hello", name), null));
        y += 18;
        y = addText(Component.translatable("blitziessentials.hub.welcome"), y, 6);

        // Favoriten als Schnellschalter
        items.add(new Item(Kind.HEADER, areaX, y, areaW, 12, null, Component.translatable("blitziessentials.hub.favorites"), null));
        y += 14;
        List<Entry> favs = new ArrayList<>();
        for (String id : de.blitzi.blitziessentials.config.BlitziConfig.get().general.favorites) {
            Entry e = HubFeatures.byId(id);
            if (e != null) favs.add(e);
        }
        if (favs.isEmpty()) {
            y = addText(Component.translatable("blitziessentials.hub.favorites.empty"), y, 6);
        } else {
            int x = areaX;
            for (Entry e : favs) {
                int w = Math.min(areaW, 34 + font.width(e.title()));
                if (x + w > areaX + areaW) {
                    x = areaX;
                    y += 24;
                }
                items.add(new Item(Kind.CHIP, x, y, w, 20, e, null, null));
                x += w + 5;
            }
            y += 28;
        }

        // Zuletzt geändert
        items.add(new Item(Kind.HEADER, areaX, y, areaW, 12, null, Component.translatable("blitziessentials.hub.recent"), null));
        y += 14;
        List<Entry> recent = new ArrayList<>();
        for (String id : de.blitzi.blitziessentials.config.BlitziConfig.get().general.recentFeatures) {
            Entry e = HubFeatures.byId(id);
            if (e != null && recent.size() < 4) recent.add(e);
        }
        if (recent.isEmpty()) {
            y = addText(Component.translatable("blitziessentials.hub.recent.empty"), y, 4);
        } else {
            y = addCards(recent, y);
        }
        return y;
    }

    private int buildSearch() {
        String q = query.toLowerCase(Locale.ROOT);
        int y = 0;
        List<Entry> features = new ArrayList<>();
        for (Entry e : HubFeatures.all()) {
            if (e.title().getString().toLowerCase(Locale.ROOT).contains(q)
                    || e.description().getString().toLowerCase(Locale.ROOT).contains(q)
                    || e.category().title().getString().toLowerCase(Locale.ROOT).contains(q)) features.add(e);
        }
        // Einstellungen durchsuchen
        List<Item> settings = new ArrayList<>();
        Map<String, List<String>> index = settingsIndex();
        for (Entry e : HubFeatures.all()) {
            for (String label : index.getOrDefault(e.id(), List.of())) {
                if (label.toLowerCase(Locale.ROOT).contains(q)) settings.add(new Item(Kind.RESULT, areaX, 0, areaW, 20, e, null, label));
            }
        }

        if (features.isEmpty() && settings.isEmpty()) {
            items.add(new Item(Kind.TEXT, areaX, y, areaW, 10, null, Component.translatable("blitziessentials.hub.search.none", query), null));
            return y + 14;
        }
        if (!features.isEmpty()) {
            items.add(new Item(Kind.HEADER, areaX, y, areaW, 12, null, Component.translatable("blitziessentials.hub.search.features"), null));
            y = addCards(features, y + 14);
        }
        if (!settings.isEmpty()) {
            items.add(new Item(Kind.HEADER, areaX, y, areaW, 12, null, Component.translatable("blitziessentials.hub.search.settings"), null));
            y += 14;
            for (Item s : settings.subList(0, Math.min(40, settings.size()))) {
                items.add(new Item(Kind.RESULT, areaX, y, areaW, 20, s.entry(), null, s.setting()));
                y += 22;
            }
        }
        return y;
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

    // ===================== Zeichnen =====================

    @Override
    protected void renderTitle(GuiGraphics g) {
        float a = alpha();
        // Logo: kleiner Blitz + Name
        drawBolt(g, 10, 7, col(Theme.ACCENT));
        if (width >= 420) {
            g.drawString(font, Component.translatable("blitziessentials.hub.title"), 26, 10, col(Theme.TEXT), true);
        }
        String v = versionText();
        g.drawString(font, v, width - font.width(v) - 8, 10, col(Theme.TEXT_DIM), false);
    }

    /** Ein einfacher Blitz aus Rechtecken (Logo). */
    private static void drawBolt(GuiGraphics g, int x, int y, int c) {
        g.fill(x + 5, y, x + 9, y + 2, c);
        g.fill(x + 4, y + 2, x + 8, y + 4, c);
        g.fill(x + 3, y + 4, x + 7, y + 6, c);
        g.fill(x + 2, y + 6, x + 10, y + 8, c);
        g.fill(x + 5, y + 8, x + 9, y + 10, c);
        g.fill(x + 4, y + 10, x + 8, y + 12, c);
        g.fill(x + 3, y + 12, x + 6, y + 14, c);
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        float dt = clock.tick();
        scroll.update();

        renderSidebar(g, mouseX, mouseY, dt, a);

        // Banner
        int by = contentTop() + 4;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.render(g, areaX, by, areaW, a);
                by += bh + 4;
            }
        }

        renderBreadcrumb(g, mouseX, mouseY, by);

        boolean overlayOpen = overlay() != null;
        int mx = overlayOpen ? -1 : mouseX, my = overlayOpen ? -1 : mouseY;
        g.enableScissor(areaX - 4, areaTop - 2, width, areaBottom);
        for (Item it : items) {
            int y = areaTop + it.y() - scroll.offset();
            if (y + it.h() < areaTop - 4 || y > areaBottom + 4) continue;
            boolean inArea = my >= areaTop && my < areaBottom;
            boolean hover = inArea && mx >= it.x() && mx < it.x() + it.w() && my >= y && my < y + it.h();
            renderItem(g, it, y, hover, mx, my, dt, a);
        }
        g.disableScissor();
        scroll.renderBar(g, width - 7, areaTop, a);
    }

    private float anim(String key, boolean target, float speed, float dt) {
        float v = Anim.approach(anim.getOrDefault(key, target ? 1f : 0f), target ? 1f : 0f, speed, dt);
        anim.put(key, v);
        return v;
    }

    // ---------- Seitenleiste ----------

    private List<Category> topCats() {
        return List.of(Category.START, Category.PVP, Category.OPTIK, Category.HUD, Category.COMPANIONS, Category.COSMETICS);
    }

    private int sideY(Category c) {
        if (c.bottom()) {
            int bottom = contentBottom() - 4;
            return c == Category.SETTINGS ? bottom - itemH : bottom - 2 * itemH - 2;
        }
        return contentTop() + 4 + topCats().indexOf(c) * (itemH + 2);
    }

    @Nullable
    private Category sidebarAt(double mx, double my) {
        if (mx < 4 || mx >= 4 + sidebarW) return null;
        for (Category c : Category.values()) {
            int y = sideY(c);
            if (my >= y && my < y + itemH) return c;
        }
        return null;
    }

    private void renderSidebar(GuiGraphics g, int mouseX, int mouseY, float dt, float a) {
        int x = 4, w = sidebarW;
        UI.panel(g, x, contentTop(), w, contentBottom() - contentTop(), a);
        // Trennstrich über Design / Einstellungen
        int sepY = sideY(Category.DESIGN) - 4;
        g.fill(x + 6, sepY, x + w - 6, sepY + 1, col(Theme.PANEL_BORDER));

        // Auswahl-Balken gleitet weich zur aktiven Kategorie
        Category active = query.isEmpty() ? page : null;
        if (active != null) {
            float target = sideY(active);
            sidebarSel = sidebarSel < 0 ? target : sidebarSel + (target - sidebarSel) * Math.min(1f, dt * 16f);
            int sy = Math.round(sidebarSel);
            RenderUtil.roundedRect(g, x + 3, sy, w - 6, itemH, Theme.radius(itemH), col(Theme.SELECTED));
            RenderUtil.roundedRect(g, x + 3, sy + 3, 2, itemH - 6, 1, col(Theme.ACCENT));
        }

        Category hovered = overlay() == null ? sidebarAt(mouseX, mouseY) : null;
        for (Category c : Category.values()) {
            int y = sideY(c);
            float h = anim("side_" + c, c == hovered && c != active, 14f, dt);
            if (h > 0.01f) RenderUtil.roundedRect(g, x + 3, y, w - 6, itemH, Theme.radius(itemH), RenderUtil.withAlpha(Theme.TILE_HOVER, a * h));
            int iy = y + (itemH - 16) / 2;
            if (a > 0.5f) RenderUtil.renderItemScaled(g, c.icon.get(), x + (iconOnly ? (w - 16) / 2f : 7), iy, 1f);
            if (!iconOnly) {
                int tc = c == active ? Theme.TEXT : Anim.lerpColor(Theme.TEXT_DIM, Theme.TEXT, h);
                g.drawString(font, RenderUtil.ellipsize(font, c.title(), w - 29), x + 26, y + (itemH - 8) / 2, col(tc), false);
            } else if (c == hovered) {
                Tooltips.set(c.title());
            }
        }
    }

    // ---------- Breadcrumb mit Zurück-Button ----------

    private boolean hasBack() {
        return !query.isEmpty() || page != Category.START;
    }

    private int backX() {
        return areaX;
    }

    private int crumbY() {
        return areaTop - 16;
    }

    private void renderBreadcrumb(GuiGraphics g, int mouseX, int mouseY, int by) {
        int y = crumbY();
        int x = areaX;
        if (hasBack()) {
            boolean hov = overlay() == null && mouseX >= x && mouseX < x + 14 && mouseY >= y && mouseY < y + 14;
            RenderUtil.roundedBox(g, x, y, 14, 14, 4, col(hov ? Theme.BUTTON_HOVER : Theme.BUTTON), col(Theme.BUTTON_BORDER));
            g.drawString(font, "‹", x + 5, y + 3, col(Theme.TEXT), false);
            if (hov) Tooltips.set(Component.translatable("blitziessentials.common.back"));
            x += 20;
        }
        Component root = Category.START.title();
        Component crumb;
        if (!query.isEmpty()) {
            crumb = Component.translatable("blitziessentials.hub.crumb.search", query);
        } else if (page != Category.START) {
            crumb = page.title();
        } else {
            crumb = null;
        }
        int ty = y + 3;
        g.drawString(font, root, x, ty, col(crumb == null ? Theme.TEXT : Theme.TEXT_DIM), false);
        if (crumb != null) {
            x += font.width(root) + 4;
            g.drawString(font, "›", x, ty, col(Theme.TEXT_DIM), false);
            x += 8;
            g.drawString(font, RenderUtil.ellipsize(font, crumb, areaX + areaW - x), x, ty, col(Theme.TEXT), false);
        }
    }

    // ---------- Elemente ----------

    private void renderItem(GuiGraphics g, Item it, int y, boolean hover, int mx, int my, float dt, float a) {
        switch (it.kind()) {
            case TITLE -> RenderUtil.drawScaledLeft(g, font, it.text(), it.x(), y, 1.5f, col(Theme.TEXT));
            case TEXT -> {
                List<FormattedCharSequence> lines = font.split(it.text(), it.w());
                for (int l = 0; l < lines.size(); l++) g.drawString(font, lines.get(l), it.x(), y + l * 10, col(Theme.TEXT_DIM), false);
            }
            case HEADER -> {
                g.drawString(font, it.text(), it.x(), y + 1, col(Theme.ACCENT), false);
                int lx = it.x() + font.width(it.text()) + 6;
                g.fill(lx, y + 5, it.x() + it.w(), y + 6, col(Theme.PANEL_BORDER));
            }
            case CARD -> renderCard(g, it, y, hover, mx, my, dt, a);
            case CHIP -> renderChip(g, it, y, hover, dt, a);
            case RESULT -> renderResult(g, it, y, hover, dt, a);
        }
    }

    // Positionen der kleinen Knöpfe auf einer Karte
    private static int toggleX(Item it) { return it.x() + it.w() - 30; }
    private static int toggleY(int y) { return y + 7; }
    private static int gearX(Item it) { return it.x() + it.w() - 30; }
    private static int starX(Item it) { return it.x() + it.w() - 16; }
    private static int iconRowY(int y) { return y + 26; }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void renderCard(GuiGraphics g, Item it, int y, boolean hover, int mx, int my, float dt, float a) {
        Entry e = it.entry();
        float h = anim("card_" + e.id() + "_" + it.y(), hover, 14f, dt);
        int x = it.x(), w = it.w();
        UI.card(g, x, y, w, it.h(), h, a);
        // farbiger Streifen links
        RenderUtil.roundedRect(g, x + 3, y + 8, 2, it.h() - 16, 1, RenderUtil.withAlpha(e.accent(), a * (0.5f + 0.5f * h)));

        // Symbol (1,5×)
        float scale = 1.5f + 0.15f * h;
        float size = 16 * scale;
        if (a > 0.5f) RenderUtil.renderItemScaled(g, e.icon().get(), x + 10 + (24 - size) / 2, y + (it.h() - size) / 2, scale);

        int tx = x + 40, tw = w - 40 - 36;
        g.drawString(font, RenderUtil.ellipsize(font, e.title(), tw), tx, y + 8, col(Theme.TEXT), true);
        List<FormattedCharSequence> lines = font.split(e.description(), tw);
        for (int l = 0; l < Math.min(2, lines.size()); l++) {
            FormattedCharSequence line = lines.get(l);
            if (l == 1 && lines.size() > 2) { // zweite Zeile mit "…" kürzen, wenn mehr Text folgt
                StringBuilder sb = new StringBuilder();
                line.accept((i, style, cp) -> { sb.appendCodePoint(cp); return true; });
                String t = sb.toString().stripTrailing();
                line = font.width(t + "...") <= tw ? Component.literal(t + "...").getVisualOrderText()
                        : RenderUtil.ellipsize(font, Component.literal(t + "  ..."), tw);
            }
            g.drawString(font, line, tx, y + 20 + l * 10, col(Theme.TEXT_DIM), false);
        }

        // An/Aus-Schalter (animiert)
        if (e.hasToggle()) {
            boolean on = e.on().getAsBoolean();
            float t = anim("tgl_" + e.id(), on, 12f, dt);
            int sx = toggleX(it), sy = toggleY(y);
            int track = Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ON, t);
            RenderUtil.roundedRect(g, sx, sy, 24, 12, 6, col(track));
            int kx = sx + 1 + Math.round(t * 12);
            RenderUtil.roundedRect(g, kx, sy + 1, 10, 10, 5, col(0xFFFFFFFF));
            if (in(mx, my, sx, sy, 24, 12)) Tooltips.set(Component.translatable(on ? "blitziessentials.hub.tip.turn_off" : "blitziessentials.hub.tip.turn_on"));
        }

        // Zahnrad und Stern
        int iy = iconRowY(y);
        boolean gearHov = in(mx, my, gearX(it) - 2, iy - 2, 13, 13);
        boolean starHov = in(mx, my, starX(it) - 2, iy - 2, 13, 13);
        g.drawString(font, "⚙", gearX(it), iy, col(gearHov ? Theme.TEXT : Theme.TEXT_DIM), false);
        boolean fav = HubFeatures.isFavorite(e.id());
        g.drawString(font, fav ? "★" : "☆", starX(it), iy, col(fav ? Theme.ACCENT : starHov ? Theme.TEXT : Theme.TEXT_DIM), false);
        if (gearHov) Tooltips.set(Component.translatable("blitziessentials.hub.tip.settings"));
        if (starHov) Tooltips.set(Component.translatable(fav ? "blitziessentials.hub.tip.unfavorite" : "blitziessentials.hub.tip.favorite"));
    }

    private void renderChip(GuiGraphics g, Item it, int y, boolean hover, float dt, float a) {
        Entry e = it.entry();
        float h = anim("chip_" + e.id(), hover, 14f, dt);
        boolean on = e.hasToggle() && e.on().getAsBoolean();
        float t = anim("chipon_" + e.id(), on, 12f, dt);
        int fill = Anim.lerpColor(Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h), Theme.SELECTED, t * 0.6f);
        int border = Anim.lerpColor(Theme.PANEL_BORDER, Theme.ON, t);
        RenderUtil.roundedBox(g, it.x(), y, it.w(), it.h(), Theme.radius(it.h()), col(fill), col(border));
        if (a > 0.5f) RenderUtil.renderItemScaled(g, e.icon().get(), it.x() + 3, y + 2, 1f);
        g.drawString(font, RenderUtil.ellipsize(font, e.title(), it.w() - 32), it.x() + 21, y + 6, col(Theme.TEXT), false);
        // Statuspunkt
        int dot = e.hasToggle() ? Anim.lerpColor(Theme.TEXT_DISABLED, Theme.ON, t) : Theme.ACCENT;
        RenderUtil.roundedRect(g, it.x() + it.w() - 9, y + 8, 4, 4, 2, col(dot));
        if (hover) Tooltips.set(Component.translatable(e.hasToggle() ? "blitziessentials.hub.tip.chip" : "blitziessentials.hub.tip.settings"));
    }

    private void renderResult(GuiGraphics g, Item it, int y, boolean hover, float dt, float a) {
        Entry e = it.entry();
        float h = anim("res_" + e.id() + "_" + it.setting(), hover, 14f, dt);
        RenderUtil.roundedBox(g, it.x(), y, it.w(), it.h(), Theme.radius(it.h()),
                col(Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h)), col(Anim.lerpColor(Theme.PANEL_BORDER, Theme.ACCENT, h)));
        if (a > 0.5f) RenderUtil.renderItemScaled(g, e.icon().get(), it.x() + 4, y + 2, 1f);
        Component in = Component.translatable("blitziessentials.hub.search.in", e.title());
        int inW = Math.min(font.width(in), it.w() / 2);
        g.drawString(font, RenderUtil.ellipsize(font, Component.literal(it.setting()), it.w() - 34 - inW), it.x() + 24, y + 6, col(Theme.TEXT), false);
        g.drawString(font, RenderUtil.ellipsize(font, in, inW), it.x() + it.w() - inW - 8, y + 6, col(Theme.TEXT_DIM), false);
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
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
            if (scroll.startDrag(mx, my, width - 7, areaTop)) return true;

            // Seitenleiste
            Category c = sidebarAt(mx, my);
            if (c != null) {
                click();
                switch (c) {
                    case COMPANIONS -> open(HubFeatures.byId("companions"), null);
                    case COSMETICS -> open(HubFeatures.byId("cosmetics"), null);
                    case SETTINGS -> {
                        Entry s = HubFeatures.byId("settings");
                        if (s != null) open(s, null);
                    }
                    case DESIGN -> navigate(new ComingSoonScreen(this, Category.DESIGN.title(), () -> new ItemStack(Items.BRUSH), null));
                    default -> setPage(c);
                }
                return true;
            }

            // Zurück-Button im Breadcrumb
            if (hasBack() && in((int) mx, (int) my, backX(), crumbY(), 14, 14)) {
                click();
                onClose();
                return true;
            }
        }

        if (my >= areaTop && my < areaBottom) {
            for (Item it : items) {
                int y = areaTop + it.y() - scroll.offset();
                if (!in((int) mx, (int) my, it.x(), y, it.w(), it.h()) || it.entry() == null) continue;
                Entry e = it.entry();
                if (event.button() == 1 && it.kind() != Kind.RESULT) { // Rechtsklick = Favorit
                    HubFeatures.toggleFavorite(e.id());
                    click();
                    if (page == Category.START && query.isEmpty()) buildItems();
                    return true;
                }
                if (event.button() != 0) return true;
                switch (it.kind()) {
                    case CARD -> {
                        int imx = (int) mx;
                        if (e.hasToggle() && in(imx, (int) my, toggleX(it) - 2, toggleY(y) - 2, 28, 16)) {
                            click();
                            HubFeatures.toggle(e);
                        } else if (in(imx, (int) my, starX(it) - 2, iconRowY(y) - 2, 13, 13)) {
                            click();
                            HubFeatures.toggleFavorite(e.id());
                            if (page == Category.START && query.isEmpty()) buildItems();
                        } else {
                            open(e, null);
                        }
                    }
                    case CHIP -> {
                        if (e.hasToggle()) {
                            click();
                            HubFeatures.toggle(e);
                        } else {
                            open(e, null);
                        }
                    }
                    case RESULT -> open(e, it.setting());
                    default -> {
                    }
                }
                return true;
            }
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

    /** Escape / Zurück: erst die Suche leeren, dann zur Startseite, dann schließen. */
    @Override
    public void onClose() {
        if (!query.isEmpty() || (search != null && !search.getValue().isEmpty())) {
            if (search != null) search.setValue("");
            query = "";
            buildItems();
            return;
        }
        if (page != Category.START) {
            setPage(Category.START);
            return;
        }
        super.onClose();
    }
}
