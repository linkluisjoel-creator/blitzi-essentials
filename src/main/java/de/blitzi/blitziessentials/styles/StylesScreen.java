package de.blitzi.blitziessentials.styles;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Toasts;
import de.blitzi.blitziessentials.gui.widget.Dropdown;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.SearchField;
import de.blitzi.blitziessentials.gui.widget.Tabs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Blitzi Styles: für jedes Item einzeln wählen, aus welchem Texture Pack die Textur kommt.
 *
 * Aufbau (drei Spalten + Leiste unten):
 *  - Links: "Sammlungen" (Kategorien eines Bereichs, z. B. PvP → Enderperle, Totem …) oder "Packs".
 *  - Mitte: oben die "Loadout"-Leiste (alles, was du schon gewählt hast), darunter alle Styles als Karten.
 *  - Rechts: der Inspektor mit großer Vorschau, "Aktiv", Zoom und Favorit.
 *  - Unten: Zurücksetzen, Anwenden, Bedienhinweis und Status.
 * Linksklick auf eine Karte wählt den Style, Rechtsklick zeigt ihn groß (Zoom).
 */
public class StylesScreen extends BlitziScreen {

    private static final int ROW = 20, GAP = 6, CARD_H = 50, CARD_MIN_W = 54, BAR_H = 18;

    private final ScrollState leftScroll = new ScrollState();
    private final ScrollState gridScroll = new ScrollState();
    /** Bereich (Index in sections()); sections().size() = Reiter "Packs". Gemerkt, solange das Spiel läuft. */
    private static int section;
    /** Gewählte Kategorie (bzw. Pack im Reiter "Packs"). */
    @Nullable private static String selected;
    private static boolean onlyFavorites;
    private String query = "";

    /** Eine Karte im Raster: Kategorie + Pack (Pack null = Standard-Minecraft). */
    private record Card(String cat, @Nullable String pack) {}

    private List<StylesData.Category> cats = List.of();
    private List<StylesData.PackInfo> packList = List.of();
    private List<Card> cards = List.of();
    @Nullable private Card hovered;
    @Nullable private Card zoom;

    // Layout
    private int x0, w, lx, lw, gx, gw, ix, iw, top, listTop, gridTop, bodyBottom, barY;
    private int cols, cardW;

    public StylesScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.styles.title"), parent);
    }

    private boolean packsTab() {
        return section == StylesData.sections().size();
    }

    @Override
    protected void initContent() {
        w = Math.min(width - 12, 780);
        x0 = (width - w) / 2;
        top = contentTop() + 2;
        barY = contentBottom() - BAR_H - 2;
        bodyBottom = barY - GAP;
        lw = Math.max(118, Math.min(160, w * 22 / 100));
        iw = Math.max(112, Math.min(170, w * 22 / 100));
        lx = x0;
        gx = lx + lw + GAP;
        ix = x0 + w - iw;
        gw = ix - GAP - gx;
        section = Math.min(section, StylesData.sections().size());

        // Links oben: Sammlungen | Packs
        addRenderableWidget(new Tabs(lx, top, lw, 16, List.of(Component.translatable("blitziessentials.styles.collections"),
                Component.translatable("blitziessentials.styles.sec.packs")), packsTab() ? 1 : 0, i -> {
            if ((i == 1) == packsTab()) return;
            section = i == 1 ? StylesData.sections().size() : 0;
            selected = null;
            leftScroll.reset();
            gridScroll.reset();
            rebuild();
        }));
        int y = top + 20;
        if (!packsTab()) {
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < StylesData.sections().size(); i++) idx.add(i);
            addRenderableWidget(new Dropdown<>(lx, y, lw, 16, null, () -> idx, () -> section, i -> {
                section = i;
                selected = null;
                leftScroll.reset();
                gridScroll.reset();
                refreshLists();
            }, i -> Component.translatable("blitziessentials.styles.sec." + StylesData.sections().get(i))));
            y += 20;
        }
        listTop = y;

        // Mitte oben rechts: Suche
        int sw = Math.min(120, gw / 2);
        SearchField search = new SearchField(font, gx + gw - sw, top + 22, sw, 16, Component.translatable("blitziessentials.styles.search"));
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            leftScroll.reset();
            refreshLists();
        });
        addRenderableWidget(search);
        gridTop = top + 22 + 16 + 14;

        // Leiste unten: Zurücksetzen | Anwenden
        int bw = 80;
        addRenderableWidget(new RoundedButton(x0, barY, bw, BAR_H, Component.translatable("blitziessentials.styles.reset"), b -> {
            StylesSelection.data().selected.clear();
            StylesSelection.save();
        }).tooltip(Component.translatable("blitziessentials.styles.reset.tip")));
        addRenderableWidget(new RoundedButton(x0 + bw + 4, barY, bw, BAR_H, Component.translatable("blitziessentials.styles.apply"), b -> apply())
                .primary().tooltip(Component.translatable("blitziessentials.styles.apply.tip")));
        refreshLists();
    }

    private void refreshLists() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (packsTab()) {
            packList = StylesData.packs().stream().filter(p -> q.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(q)).toList();
            leftScroll.setBounds(packList.size() * ROW, bodyBottom - listTop - 4);
            if (selected == null && !packList.isEmpty()) selected = packList.get(0).id();
        } else {
            String sec = StylesData.sections().get(section);
            cats = StylesData.categories().stream()
                    .filter(c -> q.isEmpty() ? c.section().equals(sec) : (c.name().toLowerCase(Locale.ROOT).contains(q) || c.id().contains(q)))
                    .toList();
            leftScroll.setBounds(cats.size() * ROW, bodyBottom - listTop - 4);
            if (selected == null && !cats.isEmpty()) selected = cats.get(0).id();
        }
        buildCards();
    }

    /** Karten für die Mitte: alle Styles der Kategorie bzw. alle Items des gewählten Packs. */
    private void buildCards() {
        List<Card> out = new ArrayList<>();
        if (packsTab()) {
            if (selected != null && StylesData.pack(selected) != null) {
                for (StylesData.Category c : StylesData.categories()) {
                    if (c.packs().containsKey(selected) && (!onlyFavorites || StylesSelection.favorite(c.id(), selected))) out.add(new Card(c.id(), selected));
                }
            }
        } else {
            StylesData.Category c = selected == null ? null : StylesData.category(selected);
            if (c != null) {
                List<String> ids = new ArrayList<>();
                ids.add(null);
                ids.addAll(c.packs().keySet());
                for (String pid : ids) if (!onlyFavorites || StylesSelection.favorite(c.id(), pid)) out.add(new Card(c.id(), pid));
            }
        }
        cards = out;
        cols = Math.max(1, (gw - 8 + 4) / (CARD_MIN_W + 4));
        cardW = (gw - 8 - (cols - 1) * 4) / cols;
        int rows = (cards.size() + cols - 1) / cols;
        gridScroll.setBounds(rows * (CARD_H + 4), bodyBottom - gridTop - 4);
    }

    private void apply() {
        if (StylesApplier.busy()) return;
        Toasts.show(Component.translatable("blitziessentials.styles.applying"));
        StylesApplier.apply(() -> Toasts.show(Component.translatable("blitziessentials.styles.applied")));
    }

    private int favoriteCount() {
        int n = 0;
        if (packsTab()) {
            if (selected == null) return 0;
            for (StylesData.Category c : StylesData.categories()) if (c.packs().containsKey(selected) && StylesSelection.favorite(c.id(), selected)) n++;
        } else if (selected != null) {
            StylesData.Category sc = StylesData.category(selected);
            for (String k : StylesSelection.data().favorites) {
                if (!k.startsWith(selected + "|") || sc == null) continue;
                String pid = k.substring(selected.length() + 1);
                if (pid.isEmpty() || sc.packs().containsKey(pid)) n++;
            }
        }
        return n;
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        leftScroll.update();
        gridScroll.update();
        float a = alpha();
        int mx = zoom != null ? -1 : mouseX, my = zoom != null ? -1 : mouseY;
        panel(g, lx, listTop - 2, lw, bodyBottom - listTop + 2, a);
        panel(g, gx, gridTop - 2, gw, bodyBottom - gridTop + 2, a);
        panel(g, ix, top, iw, bodyBottom - top, a);

        renderLeft(g, mx, my, a);
        renderLoadout(g, mx, my, a);
        renderHeader(g, mx, my, a);
        renderGrid(g, mx, my, a);
        renderInspector(g, mx, my, a);
        renderBar(g, a);
        if (zoom != null) renderZoom(g, a);
    }

    private void panel(GuiGraphics g, int x, int y, int pw, int ph, float a) {
        RenderUtil.roundedRect(g, x, y, pw, ph, Theme.RADIUS, col(Theme.PANEL));
        RenderUtil.roundedOutline(g, x, y, pw, ph, Theme.RADIUS, RenderUtil.withAlpha(Theme.PANEL_BORDER, a * 0.6f));
    }

    private void renderLeft(GuiGraphics g, int mx, int my, float a) {
        int t = listTop + 2, b = bodyBottom - 2;
        int n = packsTab() ? packList.size() : cats.size();
        g.enableScissor(lx, t, lx + lw, b);
        for (int i = 0; i < n; i++) {
            int y = t + i * ROW - leftScroll.offset();
            if (y + ROW < t || y > b) continue;
            boolean hover = in(mx, my, lx + 3, y, lw - 10, ROW - 2) && my >= t && my < b;
            String id;
            Component name;
            if (packsTab()) {
                StylesData.PackInfo p = packList.get(i);
                id = p.id();
                name = Component.literal(p.name());
            } else {
                StylesData.Category c = cats.get(i);
                id = c.id();
                name = Component.literal(c.name());
            }
            boolean sel = id.equals(selected);
            if (sel || hover) RenderUtil.roundedRect(g, lx + 3, y, lw - 10, ROW - 2, 4, col(sel ? Theme.SELECTED : Theme.TILE_HOVER));
            if (sel) g.fill(lx + 3, y + 4, lx + 5, y + ROW - 6, col(Theme.ACCENT));
            if (packsTab()) {
                StylesTextures.Tex tex = StylesTextures.packIcon(id);
                if (tex != null) g.blit(RenderPipelines.GUI_TEXTURED, tex.id(), lx + 7, y + 1, 0, 0, 16, 16, tex.w(), tex.h(), tex.w(), tex.h(), RenderUtil.withAlpha(0xFFFFFFFF, a));
            } else {
                g.renderItem(cats.get(i).iconStack(), lx + 7, y + 1);
            }
            String count = packsTab() ? String.valueOf(StylesData.coverage(id)) : String.valueOf(cats.get(i).packs().size());
            boolean active = !packsTab() && StylesSelection.get(id) != null;
            g.drawString(font, RenderUtil.ellipsize(font, name, lw - 46 - font.width(count)), lx + 27, y + 5, col(active ? Theme.ACCENT : Theme.TEXT), false);
            g.drawString(font, count, lx + lw - 10 - font.width(count), y + 5, col(sel ? Theme.ACCENT : Theme.TEXT_DISABLED), false);
        }
        g.disableScissor();
        if (n == 0) g.drawCenteredString(font, Component.translatable("blitziessentials.styles.none"), lx + lw / 2, t + 10, col(Theme.TEXT_DIM));
        leftScroll.renderBar(g, lx + lw - 5, t, a);
    }

    /** Oben in der Mitte: kleine Symbole aller Kategorien, die schon einen Style haben. */
    private void renderLoadout(GuiGraphics g, int mx, int my, float a) {
        RenderUtil.drawScaledLeft(g, font, Component.translatable("blitziessentials.styles.loadout"), gx + 2, top + 1, 0.6f, col(Theme.TEXT_DISABLED));
        // nur erlaubte Items, in der Reihenfolge der Whitelist
        List<String> keys = new ArrayList<>();
        for (StylesData.Category cat : StylesData.categories()) if (StylesSelection.get(cat.id()) != null) keys.add(cat.id());
        int x = gx + 2, y = top + 6, max = (gw - 4) / 13;
        if (keys.isEmpty()) {
            RenderUtil.drawScaledLeft(g, font, Component.translatable("blitziessentials.styles.loadout.empty"), x, y + 4, 0.75f, col(Theme.TEXT_DIM));
            return;
        }
        for (int i = 0; i < Math.min(keys.size(), max); i++) {
            StylesData.Category c = StylesData.category(keys.get(i));
            if (c == null) continue;
            int px = x + i * 13;
            boolean hover = in(mx, my, px, y, 12, 12);
            if (hover || keys.get(i).equals(selected) && !packsTab()) RenderUtil.roundedRect(g, px - 1, y - 1, 14, 14, 3, col(Theme.SELECTED));
            RenderUtil.renderItemScaled(g, c.iconStack(), px, y, 0.75f);
            if (hover) {
                StylesData.PackInfo p = StylesData.pack(nz(StylesSelection.get(keys.get(i))));
                g.setTooltipForNextFrame(font, Component.literal(c.name() + (p == null ? "" : " · " + p.name())), mx, my);
            }
        }
        if (keys.size() > max) {
            String more = "+" + (keys.size() - max);
            g.drawString(font, more, x + max * 13 - font.width(more) - 1, y + 2, col(Theme.TEXT_DIM), false);
        }
    }

    /** Überschrift über dem Raster: Name, "N Styles – aktiv", Filter Alle | Favoriten. */
    private void renderHeader(GuiGraphics g, int mx, int my, float a) {
        int y = top + 22;
        Component title, sub;
        if (packsTab()) {
            StylesData.PackInfo p = selected == null ? null : StylesData.pack(selected);
            title = p == null ? Component.translatable("blitziessentials.styles.pack.pick") : Component.literal(p.name());
            sub = Component.translatable("blitziessentials.styles.items", cards.size());
        } else {
            StylesData.Category c = selected == null ? null : StylesData.category(selected);
            title = c == null ? Component.translatable("blitziessentials.styles.none") : Component.literal(c.name());
            StylesData.PackInfo act = c == null ? null : StylesData.pack(nz(StylesSelection.get(c.id())));
            sub = Component.translatable("blitziessentials.styles.header.sub", c == null ? 0 : c.packs().size() + 1,
                    act == null ? Component.translatable("blitziessentials.styles.default") : Component.literal(act.name()));
        }
        int tw = gw - Math.min(120, gw / 2) - 8;
        g.drawString(font, RenderUtil.ellipsize(font, title, tw), gx + 2, y, col(Theme.TEXT), true);
        g.pose().pushMatrix();
        g.pose().translate(gx + 2, y + 11);
        g.pose().scale(0.75f, 0.75f);
        g.drawString(font, RenderUtil.ellipsize(font, sub, (int) (tw / 0.75f)), 0, 0, col(Theme.TEXT_DIM), false);
        g.pose().popMatrix();
        // Filter rechts unter der Suche
        Component all = Component.translatable("blitziessentials.styles.filter.all");
        Component fav = Component.translatable("blitziessentials.styles.filter.fav", favoriteCount());
        int fy = y + 19, fx2 = gx + gw - 2, favW = Math.round(font.width(fav) * 0.75f), allW = Math.round(font.width(all) * 0.75f);
        int favX = fx2 - favW, allX = favX - 8 - allW;
        RenderUtil.drawScaledLeft(g, font, all, allX, fy, 0.75f, col(!onlyFavorites ? Theme.ACCENT : in(mx, my, allX, fy - 1, allW, 9) ? Theme.TEXT : Theme.TEXT_DIM));
        RenderUtil.drawScaledLeft(g, font, fav, favX, fy, 0.75f, col(onlyFavorites ? Theme.ACCENT : in(mx, my, favX, fy - 1, favW, 9) ? Theme.TEXT : Theme.TEXT_DIM));
        if (!onlyFavorites) g.fill(allX, fy + 7, allX + allW, fy + 8, col(Theme.ACCENT));
        else g.fill(favX, fy + 7, favX + favW, fy + 8, col(Theme.ACCENT));
    }

    private void renderGrid(GuiGraphics g, int mx, int my, float a) {
        int t = gridTop + 2, b = bodyBottom - 2;
        hovered = null;
        g.enableScissor(gx, t, gx + gw, b);
        for (int i = 0; i < cards.size(); i++) {
            int cx = gx + 4 + (i % cols) * (cardW + 4);
            int cy = t + 2 + (i / cols) * (CARD_H + 4) - gridScroll.offset();
            if (cy + CARD_H < t || cy > b) continue;
            Card c = cards.get(i);
            boolean sel = Objects.equals(StylesSelection.get(c.cat()), c.pack());
            boolean hover = in(mx, my, cx, cy, cardW, CARD_H) && my >= t && my < b;
            if (hover) hovered = c;
            int border = sel ? Theme.ACCENT : hover ? Anim.lerpColor(Theme.PANEL_BORDER, Theme.ACCENT, 0.5f) : Theme.PANEL_BORDER;
            RenderUtil.roundedBox(g, cx, cy, cardW, CARD_H, 4, col(hover ? Theme.TILE_HOVER : sel ? Theme.SELECTED : Theme.TILE), RenderUtil.withAlpha(border, a));
            drawPreview(g, c, cx + cardW / 2 - 15, cy + 4, 30, a);
            Component label = packsTab() ? Component.literal(StylesData.category(c.cat()).name())
                    : c.pack() == null ? Component.translatable("blitziessentials.styles.default") : Component.literal(StylesData.pack(c.pack()).name());
            var line = RenderUtil.ellipsize(font, label, (int) ((cardW - 4) / 0.75f));
            g.pose().pushMatrix();
            g.pose().translate(cx + cardW / 2f, cy + CARD_H - 11);
            g.pose().scale(0.75f, 0.75f);
            g.drawString(font, line, -font.width(line) / 2, 0, col(sel ? Theme.ACCENT : Theme.TEXT), false);
            g.pose().popMatrix();
            // Kennzeichen: aktiv (Punkt), alt (orange), Favorit (Stern)
            if (sel) RenderUtil.roundedRect(g, cx + 3, cy + 3, 4, 4, 2, col(Theme.GREEN));
            StylesData.PackInfo p = c.pack() == null ? null : StylesData.pack(c.pack());
            if (p != null && p.old()) RenderUtil.drawScaledLeft(g, font, Component.translatable("blitziessentials.styles.badge.old"), cx + 3, cy + 9, 0.6f, col(Theme.ORANGE));
            if (StylesSelection.favorite(c.cat(), c.pack())) g.drawString(font, "★", cx + cardW - 9, cy + 2, col(Theme.ACCENT), false);
        }
        g.disableScissor();
        if (cards.isEmpty()) g.drawCenteredString(font, Component.translatable(onlyFavorites ? "blitziessentials.styles.fav.none" : "blitziessentials.styles.none"),
                gx + gw / 2, t + 16, col(Theme.TEXT_DIM));
        gridScroll.renderBar(g, gx + gw - 5, t, a);
    }

    /** Vorschau einer Karte: Item-Symbol (Standard) oder die Textur aus dem Pack. */
    private void drawPreview(GuiGraphics g, Card c, int x, int y, int size, float a) {
        StylesData.Category cat = StylesData.category(c.cat());
        if (cat == null) return;
        String blob = c.pack() == null ? null : cat.preview().get(c.pack());
        StylesTextures.Tex t = blob == null ? null : StylesTextures.blob(blob);
        if (t == null) {
            float s = size / 16f * 0.8f;
            RenderUtil.renderItemScaled(g, cat.iconStack(), x + (size - 16 * s) / 2, y + (size - 16 * s) / 2, s);
            return;
        }
        int fw = t.w(), fh = Math.min(t.h(), t.w()); // Animation: nur das erste Bild
        float s = Math.min(size / (float) fw, size / (float) fh);
        int dw = Math.max(1, Math.round(fw * s)), dh = Math.max(1, Math.round(fh * s));
        g.blit(RenderPipelines.GUI_TEXTURED, t.id(), x + (size - dw) / 2, y + (size - dh) / 2, 0, 0, dw, dh, fw, fh, t.w(), t.h(),
                RenderUtil.withAlpha(0xFFFFFFFF, a));
    }

    /** Karte, die der Inspektor zeigt: die unter der Maus, sonst die aktive Auswahl. */
    @Nullable
    private Card inspected() {
        if (hovered != null) return hovered;
        if (packsTab() || selected == null || StylesData.category(selected) == null) return null;
        return new Card(selected, StylesSelection.get(selected));
    }

    private void renderInspector(GuiGraphics g, int mx, int my, float a) {
        int x = ix + 6, y = top + 5, iw2 = iw - 12;
        g.drawString(font, Component.translatable("blitziessentials.styles.inspector"), x, y, col(Theme.ACCENT), false);
        g.fill(x, y + 10, x + font.width(Component.translatable("blitziessentials.styles.inspector")), y + 11, col(Theme.ACCENT));
        y += 16;
        int btnY = bodyBottom - 20;
        // Vorschau-Fläche: so groß wie möglich, aber Platz für Text und Knöpfe lassen
        int box = Math.max(32, Math.min(iw2, btnY - y - 44));
        int bx = ix + (iw - box) / 2;
        RenderUtil.roundedBox(g, bx, y, box, box, 4, col(Theme.FIELD), RenderUtil.withAlpha(Theme.ACCENT, a * 0.6f));
        if (packsTab()) {
            StylesData.PackInfo p = selected == null ? null : StylesData.pack(selected);
            Card c = hovered;
            if (c != null) drawPreview(g, c, bx + box / 8, y + box / 8, box * 3 / 4, a);
            else if (p != null) {
                StylesTextures.Tex t = StylesTextures.packIcon(p.id());
                int s = box * 3 / 4;
                if (t != null) g.blit(RenderPipelines.GUI_TEXTURED, t.id(), bx + (box - s) / 2, y + (box - s) / 2, 0, 0, s, s, t.w(), t.h(), t.w(), t.h(), RenderUtil.withAlpha(0xFFFFFFFF, a));
            }
            y += box + 6;
            if (p == null) return;
            g.drawString(font, RenderUtil.ellipsize(font, Component.literal(c != null ? StylesData.category(c.cat()).name() : p.name()), iw2), x, y, col(Theme.TEXT), false);
            Component info = p.old() ? Component.translatable("blitziessentials.styles.old") : Component.translatable("blitziessentials.styles.items", StylesData.coverage(p.id()));
            RenderUtil.drawScaledLeft(g, font, Component.literal(font.substrByWidth(info, (int) (iw2 / 0.75f)).getString()), x, y + 11, 0.75f, col(p.old() ? Theme.ORANGE : Theme.TEXT_DIM));
            // "Ganzes Pack übernehmen" als Knopf unten
            boolean hover = in(mx, my, x, btnY, iw2, 16);
            RenderUtil.roundedRect(g, x, btnY, iw2, 16, 4, col(hover ? Anim.lerpColor(Theme.ACCENT, 0xFFFFFFFF, 0.15f) : Theme.ACCENT));
            var all = RenderUtil.ellipsize(font, Component.translatable("blitziessentials.styles.pack.all"), iw2 - 6);
            g.drawString(font, all, x + iw2 / 2 - font.width(all) / 2, btnY + 4, col(Theme.TEXT_ON_ACCENT), false);
            return;
        }
        Card c = inspected();
        if (c == null) return;
        drawPreview(g, c, bx + box / 8, y + box / 8, box * 3 / 4, a);
        y += box + 6;
        boolean active = Objects.equals(StylesSelection.get(c.cat()), c.pack());
        StylesData.PackInfo p = c.pack() == null ? null : StylesData.pack(c.pack());
        Component chip = Component.translatable(active ? "blitziessentials.styles.active" : "blitziessentials.styles.preview");
        int cw = Math.round(font.width(chip) * 0.75f) + 6;
        RenderUtil.roundedRect(g, x, y, cw, 9, 2, col(active ? 0xFF1E5A3C : Theme.SELECTED));
        RenderUtil.drawScaledLeft(g, font, chip, x + 3, y + 2, 0.75f, col(active ? Theme.GREEN : Theme.TEXT_DIM));
        Component name = p == null ? Component.translatable("blitziessentials.styles.default") : Component.literal(p.name());
        g.drawString(font, RenderUtil.ellipsize(font, name, iw2 - cw - 4), x + cw + 4, y + 1, col(Theme.TEXT), false);
        Component sub = p == null ? Component.translatable("blitziessentials.styles.default.sub")
                : p.old() ? Component.translatable("blitziessentials.styles.old")
                : Component.translatable("blitziessentials.styles.items", StylesData.coverage(p.id()));
        RenderUtil.drawScaledLeft(g, font, Component.literal(font.substrByWidth(sub, (int) (iw2 / 0.75f)).getString()), x, y + 13, 0.75f,
                col(p != null && p.old() ? Theme.ORANGE : Theme.TEXT_DIM));
        RenderUtil.drawScaledLeft(g, font, Component.literal(font.substrByWidth(Component.translatable("blitziessentials.styles.inspector.hint"), (int) (iw2 / 0.75f)).getString()),
                x, btnY - 11, 0.75f, col(Theme.TEXT_DISABLED));
        // Zoom | Favorit
        int hw = (iw2 - 4) / 2;
        boolean fav = StylesSelection.favorite(c.cat(), c.pack());
        smallButton(g, x, btnY, hw, Component.translatable("blitziessentials.styles.zoom"), in(mx, my, x, btnY, hw, 16), false);
        smallButton(g, x + hw + 4, btnY, hw, Component.translatable(fav ? "blitziessentials.styles.fav.remove" : "blitziessentials.styles.fav.add"),
                in(mx, my, x + hw + 4, btnY, hw, 16), fav);
    }

    private void smallButton(GuiGraphics g, int x, int y, int bw, Component label, boolean hover, boolean on) {
        int fill = on ? Theme.SELECTED : hover ? Theme.BUTTON_HOVER : Theme.BUTTON;
        RenderUtil.roundedBox(g, x, y, bw, 16, 4, col(fill), col(on || hover ? Theme.ACCENT : Theme.BUTTON_BORDER));
        var l = RenderUtil.ellipsize(font, label, bw - 4);
        g.drawString(font, l, x + bw / 2 - font.width(l) / 2, y + 4, col(on ? Theme.ACCENT : Theme.TEXT), false);
    }

    private void renderBar(GuiGraphics g, float a) {
        int ty = barY + 5;
        Component hint = Component.translatable("blitziessentials.styles.hint");
        int hx = x0 + 168;
        Component st = StylesApplier.busy() ? Component.translatable("blitziessentials.styles.applying")
                : StylesSelection.dirty() ? Component.translatable("blitziessentials.styles.dirty.short")
                : Component.translatable("blitziessentials.styles.count", StylesSelection.appliedCount());
        int sc = StylesApplier.busy() || StylesSelection.dirty() ? Theme.ACCENT : Theme.TEXT_DIM;
        sc = StylesSelection.dirty() ? RenderUtil.withAlpha(sc, a * (0.7f + 0.3f * (float) Math.sin(Anim.now() / 160.0))) : col(sc);
        int sw = font.width(st);
        g.drawString(font, st, x0 + w - sw, ty, sc, false);
        int room = x0 + w - sw - 10 - hx;
        if (room > 40) RenderUtil.drawScaledLeft(g, font, Component.literal(font.substrByWidth(hint, (int) (room / 0.75f)).getString()), hx, ty + 1, 0.75f, col(Theme.TEXT_DISABLED));
    }

    /** Rechtsklick/Zoom: die Textur groß in der Mitte, Klick schließt. */
    private void renderZoom(GuiGraphics g, float a) {
        g.fill(0, 0, width, height, RenderUtil.withAlpha(0x000000, a * 0.75f));
        int s = Math.max(64, Math.min(height - 70, Math.min(width - 40, 256)));
        int x = (width - s) / 2, y = (height - s) / 2 - 8;
        RenderUtil.roundedBox(g, x - 6, y - 6, s + 12, s + 12, 8, col(Theme.PANEL), col(Theme.ACCENT));
        drawPreview(g, zoom, x, y, s, a);
        StylesData.Category c = StylesData.category(zoom.cat());
        StylesData.PackInfo p = zoom.pack() == null ? null : StylesData.pack(zoom.pack());
        String name = (c == null ? "" : c.name()) + " · " + (p == null ? Component.translatable("blitziessentials.styles.default").getString() : p.name());
        g.drawCenteredString(font, name, width / 2, y + s + 12, col(Theme.TEXT));
        RenderUtil.drawScaledCentered(g, font, Component.translatable("blitziessentials.styles.zoom.close"), width / 2f, y + s + 24, 0.75f, col(Theme.TEXT_DIM), false);
    }

    private static String nz(@Nullable String s) {
        return s == null ? "" : s;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (zoom != null) {
            zoom = null;
            return true;
        }
        if (overlay() != null) return super.mouseClicked(event, doubleClick);
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        boolean right = event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT;

        // Linke Liste
        int t = listTop + 2, b = bodyBottom - 2;
        if (in(mx, my, lx, t, lw, b - t)) {
            int i = (int) ((my - t + leftScroll.offset()) / ROW);
            if (packsTab() ? i >= 0 && i < packList.size() : i >= 0 && i < cats.size()) {
                selected = packsTab() ? packList.get(i).id() : cats.get(i).id();
                gridScroll.reset();
                buildCards();
                return true;
            }
        }
        // Loadout-Leiste: springt zur Kategorie
        List<String> keys = new ArrayList<>(StylesSelection.data().selected.keySet());
        int max = (gw - 4) / 13;
        for (int i = 0; i < Math.min(keys.size(), max); i++) {
            if (in(mx, my, gx + 2 + i * 13, top + 6, 12, 12)) {
                StylesData.Category c = StylesData.category(keys.get(i));
                if (c == null) return true;
                section = StylesData.sections().indexOf(c.section());
                selected = c.id();
                query = "";
                rebuild();
                return true;
            }
        }
        // Filter Alle | Favoriten
        int fy = top + 22 + 19;
        if (in(mx, my, gx + gw / 2, fy - 2, gw / 2, 11)) {
            Component fav = Component.translatable("blitziessentials.styles.filter.fav", favoriteCount());
            int favX = gx + gw - 2 - Math.round(font.width(fav) * 0.75f);
            boolean f = mx >= favX - 4;
            if (f != onlyFavorites) {
                onlyFavorites = f;
                gridScroll.reset();
                buildCards();
            }
            return true;
        }
        // Karten
        int gt = gridTop + 2, gb = bodyBottom - 2;
        if (in(mx, my, gx + 4, gt, gw - 8, gb - gt)) {
            int col = (int) ((mx - gx - 4) / (cardW + 4));
            int row = (int) ((my - gt - 2 + gridScroll.offset()) / (CARD_H + 4));
            int i = row * cols + col;
            if (col >= 0 && col < cols && i >= 0 && i < cards.size()) {
                Card c = cards.get(i);
                if (right) zoom = c;
                else if (packsTab() && Objects.equals(StylesSelection.get(c.cat()), c.pack())) StylesSelection.set(c.cat(), null);
                else StylesSelection.set(c.cat(), c.pack());
                return true;
            }
        }
        // Inspektor-Knöpfe
        int x = ix + 6, iw2 = iw - 12, btnY = bodyBottom - 20;
        if (in(mx, my, x, btnY, iw2, 16)) {
            if (packsTab()) {
                StylesData.PackInfo p = selected == null ? null : StylesData.pack(selected);
                if (p == null) return true;
                for (StylesData.Category c : StylesData.categories()) {
                    if (c.packs().containsKey(p.id())) StylesSelection.data().selected.put(c.id(), p.id());
                }
                StylesSelection.save();
                Toasts.show(Component.translatable("blitziessentials.styles.pack.done", p.name()));
                return true;
            }
            Card c = inspected();
            if (c == null) return true;
            if (mx < x + (iw2 - 4) / 2 + 2) zoom = c;
            else {
                StylesSelection.toggleFavorite(c.cat(), c.pack());
                if (onlyFavorites) buildCards();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (zoom != null && event.key() == GLFW.GLFW_KEY_ESCAPE) {
            zoom = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (zoom != null) return true;
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        if (mouseX >= gx && mouseX < gx + gw) gridScroll.scroll(scrollY);
        else if (mouseX < gx) leftScroll.scroll(scrollY);
        return true;
    }
}
