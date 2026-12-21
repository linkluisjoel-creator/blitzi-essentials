package de.blitzi.blitziessentials.styles;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Toasts;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.SearchField;
import de.blitzi.blitziessentials.gui.widget.Tabs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Blitzi Styles: für jedes Item einzeln wählen, aus welchem Texture Pack die Textur kommt.
 *
 * Links: Kategorien des gewählten Abschnitts (z. B. PvP → Enderperle, Totem …).
 * Rechts: alle Packs, die dieses Item haben, mit Vorschau. "Anwenden" baut das Pack und lädt neu.
 * Letzter Reiter "Packs": ein ganzes Pack auf einmal für alle seine Items übernehmen.
 */
public class StylesScreen extends BlitziScreen {

    private static final int ROW = 22, OPT = 28, GAP = 8, TOP_H = 20;

    private final ScrollState leftScroll = new ScrollState();
    private final ScrollState rightScroll = new ScrollState();
    private static int section;              // gemerkt, solange das Spiel läuft
    @Nullable private static String selected; // gewählte Kategorie (bzw. Pack im Reiter "Packs")
    private String query = "";
    @Nullable private SearchField search;

    private List<StylesData.Category> cats = List.of();
    private List<StylesData.PackInfo> packList = List.of();
    private int lx, lw, rx, rw, bodyTop, bodyBottom;

    public StylesScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.styles.title"), parent);
    }

    private boolean packsTab() {
        return section == StylesData.sections().size();
    }

    @Override
    protected void initContent() {
        int w = Math.min(width - 16, 620);
        int x0 = (width - w) / 2;
        int y = contentTop() + 2;

        // Reiter: Abschnitte + "Packs"
        List<Component> labels = new ArrayList<>();
        for (String s : StylesData.sections()) labels.add(Component.translatable("blitziessentials.styles.sec." + s));
        labels.add(Component.translatable("blitziessentials.styles.sec.packs"));
        section = Math.min(section, labels.size() - 1);
        addRenderableWidget(new Tabs(x0, y, w, TOP_H, labels, section, i -> {
            section = i;
            selected = null;
            leftScroll.reset();
            rightScroll.reset();
            rebuild();
        }));
        y += TOP_H + 6;

        // Suche | Zurücksetzen | Anwenden
        int bw = 86;
        search = new SearchField(font, x0, y, w - 2 * (bw + GAP), 18, Component.translatable("blitziessentials.styles.search"));
        search.setValue(query);
        search.setResponder(s -> {
            query = s;
            leftScroll.reset();
            refreshLists();
        });
        addRenderableWidget(search);
        addRenderableWidget(new RoundedButton(x0 + w - 2 * bw - GAP, y, bw, 18, Component.translatable("blitziessentials.styles.reset"), b -> {
            StylesSelection.data().selected.clear();
            StylesSelection.save();
        }).tooltip(Component.translatable("blitziessentials.styles.reset.tip")));
        addRenderableWidget(new RoundedButton(x0 + w - bw, y, bw, 18, Component.translatable("blitziessentials.styles.apply"), b -> apply())
                .primary().tooltip(Component.translatable("blitziessentials.styles.apply.tip")));
        y += 18 + GAP;

        bodyTop = y;
        bodyBottom = contentBottom() - 14;
        lx = x0;
        lw = Math.max(150, (w - GAP) * 9 / 20);
        rx = lx + lw + GAP;
        rw = x0 + w - rx;
        refreshLists();
    }

    private void refreshLists() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (packsTab()) {
            packList = StylesData.packs().stream().filter(p -> q.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(q)).toList();
            leftScroll.setBounds(packList.size() * ROW, bodyBottom - bodyTop - 8);
        } else {
            String sec = StylesData.sections().get(section);
            cats = StylesData.categories().stream()
                    .filter(c -> q.isEmpty() ? c.section().equals(sec) : (c.name().toLowerCase(Locale.ROOT).contains(q) || c.id().contains(q)))
                    .toList();
            leftScroll.setBounds(cats.size() * ROW, bodyBottom - bodyTop - 8);
            if (selected == null && !cats.isEmpty()) selected = cats.get(0).id();
        }
        rightScroll.setBounds(rightCount() * OPT, bodyBottom - bodyTop - 26);
    }

    private int rightCount() {
        if (packsTab()) return 0;
        StylesData.Category c = selected == null ? null : StylesData.category(selected);
        return c == null ? 0 : c.packs().size() + 1;
    }

    private void apply() {
        if (StylesApplier.busy()) return;
        Toasts.show(Component.translatable("blitziessentials.styles.applying"));
        StylesApplier.apply(() -> Toasts.show(Component.translatable("blitziessentials.styles.applied")));
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        leftScroll.update();
        rightScroll.update();
        float a = alpha();
        // Rahmen der beiden Spalten
        RenderUtil.roundedRect(g, lx, bodyTop, lw, bodyBottom - bodyTop, Theme.RADIUS, col(Theme.PANEL));
        RenderUtil.roundedOutline(g, lx, bodyTop, lw, bodyBottom - bodyTop, Theme.RADIUS, RenderUtil.withAlpha(Theme.PANEL_BORDER, a * 0.6f));
        RenderUtil.roundedRect(g, rx, bodyTop, rw, bodyBottom - bodyTop, Theme.RADIUS, col(Theme.PANEL));
        RenderUtil.roundedOutline(g, rx, bodyTop, rw, bodyBottom - bodyTop, Theme.RADIUS, RenderUtil.withAlpha(Theme.PANEL_BORDER, a * 0.6f));

        if (packsTab()) renderPackList(g, mouseX, mouseY, a);
        else renderCategories(g, mouseX, mouseY, a);

        // Status unten
        Component st = StylesApplier.busy() ? Component.translatable("blitziessentials.styles.applying")
                : StylesSelection.dirty() ? Component.translatable("blitziessentials.styles.dirty")
                : Component.translatable("blitziessentials.styles.count", StylesSelection.data().applied.size());
        int sc = StylesApplier.busy() || StylesSelection.dirty() ? Theme.ACCENT : Theme.TEXT_DIM;
        if (StylesSelection.dirty()) sc = RenderUtil.withAlpha(sc, a * (0.7f + 0.3f * (float) Math.sin(Anim.now() / 160.0)));
        else sc = col(sc);
        g.drawCenteredString(font, st, width / 2, bodyBottom + 4, sc);
    }

    private void renderCategories(GuiGraphics g, int mx, int my, float a) {
        int top = bodyTop + 4, bottom = bodyBottom - 4;
        g.enableScissor(lx, top, lx + lw, bottom);
        for (int i = 0; i < cats.size(); i++) {
            int y = top + i * ROW - leftScroll.offset();
            if (y + ROW < top || y > bottom) continue;
            StylesData.Category c = cats.get(i);
            boolean sel = c.id().equals(selected);
            boolean hover = in(mx, my, lx + 4, y, lw - 12, ROW - 2) && my >= top && my < bottom;
            if (sel || hover) RenderUtil.roundedRect(g, lx + 4, y, lw - 12, ROW - 2, 4, col(sel ? Theme.SELECTED : Theme.TILE_HOVER));
            if (sel) g.fill(lx + 4, y + 4, lx + 6, y + ROW - 6, col(Theme.ACCENT));
            g.renderItem(c.iconStack(), lx + 9, y + 2);
            String chosen = StylesSelection.get(c.id());
            StylesData.PackInfo p = chosen == null ? null : StylesData.pack(chosen);
            var name = RenderUtil.ellipsize(font, Component.literal(c.name()), lw - 40);
            g.drawString(font, name, lx + 29, y + (p == null ? 6 : 2), col(Theme.TEXT), false);
            if (p != null) {
                var pn = RenderUtil.ellipsize(font, Component.literal("● " + p.name()), lw - 40);
                g.pose().pushMatrix();
                g.pose().translate(lx + 29, y + 12);
                g.pose().scale(0.75f, 0.75f);
                g.drawString(font, pn, 0, 0, col(Theme.ACCENT), false);
                g.pose().popMatrix();
            }
            // Anzahl Packs rechts
            String n = String.valueOf(c.packs().size());
            g.drawString(font, n, lx + lw - 12 - font.width(n), y + 6, col(Theme.TEXT_DISABLED), false);
        }
        g.disableScissor();
        if (cats.isEmpty()) g.drawCenteredString(font, Component.translatable("blitziessentials.styles.none"), lx + lw / 2, top + 10, col(Theme.TEXT_DIM));
        leftScroll.renderBar(g, lx + lw - 5, top, a);

        StylesData.Category c = selected == null ? null : StylesData.category(selected);
        if (c == null) return;
        // Rechte Spalte: Überschrift + Optionen
        g.renderItem(c.iconStack(), rx + 8, bodyTop + 5);
        g.drawString(font, Component.literal(c.name()), rx + 28, bodyTop + 9, col(Theme.TEXT), true);
        int otop = bodyTop + 24, obottom = bodyBottom - 4;
        g.fill(rx + 8, otop - 2, rx + rw - 8, otop - 1, RenderUtil.withAlpha(Theme.PANEL_BORDER, a));
        g.enableScissor(rx, otop, rx + rw, obottom);
        String cur = StylesSelection.get(c.id());
        List<String> ids = new ArrayList<>();
        ids.add(null);
        ids.addAll(c.packs().keySet());
        int cw = rw - 14;
        for (int i = 0; i < ids.size(); i++) {
            int y = otop + 2 + i * OPT - rightScroll.offset();
            if (y + OPT < otop || y > obottom) continue;
            String pid = ids.get(i);
            boolean sel = pid == null ? cur == null : pid.equals(cur);
            boolean hover = in(mx, my, rx + 6, y, cw, OPT - 3) && my >= otop && my < obottom;
            int border = sel ? Theme.ACCENT : hover ? Anim.lerpColor(Theme.PANEL_BORDER, Theme.ACCENT, 0.5f) : Theme.PANEL_BORDER;
            RenderUtil.roundedBox(g, rx + 6, y, cw, OPT - 3, 4, col(hover ? Theme.TILE_HOVER : Theme.TILE), RenderUtil.withAlpha(border, a));
            // Vorschau
            int px = rx + 9, py = y + 2, ps = OPT - 7;
            g.fill(px, py, px + ps, py + ps, RenderUtil.withAlpha(0x000000, a * 0.35f));
            if (pid == null) {
                g.renderItem(c.iconStack(), px + (ps - 16) / 2, py + (ps - 16) / 2);
            } else {
                String blob = c.preview().get(pid);
                StylesTextures.Tex t = blob == null ? null : StylesTextures.blob(blob);
                if (t != null) {
                    int fw = t.w(), fh = Math.min(t.h(), t.w()); // Animation: nur das erste Bild
                    float s = Math.min(ps / (float) fw, ps / (float) fh);
                    int dw = Math.max(1, Math.round(fw * s)), dh = Math.max(1, Math.round(fh * s));
                    g.blit(RenderPipelines.GUI_TEXTURED, t.id(), px + (ps - dw) / 2, py + (ps - dh) / 2, 0, 0, dw, dh, fw, fh, t.w(), t.h(),
                            RenderUtil.withAlpha(0xFFFFFFFF, a));
                }
            }
            Component label = pid == null ? Component.translatable("blitziessentials.styles.default") : Component.literal(StylesData.pack(pid).name());
            g.drawString(font, RenderUtil.ellipsize(font, label, cw - ps - 50), px + ps + 6, y + 4, col(sel ? Theme.ACCENT : Theme.TEXT), false);
            Component sub = pid == null ? Component.translatable("blitziessentials.styles.default.sub")
                    : StylesData.pack(pid).old() ? Component.translatable("blitziessentials.styles.old")
                    : Component.translatable("blitziessentials.styles.items", StylesData.coverage(pid));
            int subC = pid != null && StylesData.pack(pid).old() ? Theme.ORANGE : Theme.TEXT_DISABLED;
            g.pose().pushMatrix();
            g.pose().translate(px + ps + 6, y + 14);
            g.pose().scale(0.75f, 0.75f);
            g.drawString(font, sub, 0, 0, col(subC), false);
            g.pose().popMatrix();
            if (sel) g.drawString(font, "✔", rx + 6 + cw - 12, y + 8, col(Theme.ACCENT), false);
        }
        g.disableScissor();
        rightScroll.renderBar(g, rx + rw - 5, otop, a);
    }

    private void renderPackList(GuiGraphics g, int mx, int my, float a) {
        int top = bodyTop + 4, bottom = bodyBottom - 4;
        g.enableScissor(lx, top, lx + lw, bottom);
        for (int i = 0; i < packList.size(); i++) {
            int y = top + i * ROW - leftScroll.offset();
            if (y + ROW < top || y > bottom) continue;
            StylesData.PackInfo p = packList.get(i);
            boolean sel = p.id().equals(selected);
            boolean hover = in(mx, my, lx + 4, y, lw - 12, ROW - 2) && my >= top && my < bottom;
            if (sel || hover) RenderUtil.roundedRect(g, lx + 4, y, lw - 12, ROW - 2, 4, col(sel ? Theme.SELECTED : Theme.TILE_HOVER));
            StylesTextures.Tex t = StylesTextures.packIcon(p.id());
            if (t != null) g.blit(RenderPipelines.GUI_TEXTURED, t.id(), lx + 8, y + 2, 0, 0, 16, 16, t.w(), t.h(), t.w(), t.h(), RenderUtil.withAlpha(0xFFFFFFFF, a));
            g.drawString(font, RenderUtil.ellipsize(font, Component.literal(p.name()), lw - 40), lx + 29, y + 6, col(Theme.TEXT), false);
        }
        g.disableScissor();
        leftScroll.renderBar(g, lx + lw - 5, top, a);

        StylesData.PackInfo p = selected == null ? null : StylesData.pack(selected);
        int cx = rx + rw / 2;
        if (p == null) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.styles.pack.pick"), cx, bodyTop + 30, col(Theme.TEXT_DIM));
            return;
        }
        // Größe des Bildes an die verfügbare Höhe anpassen (kleine Fenster)
        int is = iconSize();
        int y = bodyTop + 8;
        StylesTextures.Tex t = StylesTextures.packIcon(p.id());
        if (t != null) g.blit(RenderPipelines.GUI_TEXTURED, t.id(), cx - is / 2, y, 0, 0, is, is, t.w(), t.h(), t.w(), t.h(), RenderUtil.withAlpha(0xFFFFFFFF, a));
        y += is + 5;
        g.drawCenteredString(font, RenderUtil.ellipsize(font, Component.literal(p.name()), rw - 12), cx, y, col(Theme.TEXT));
        Component info = p.old() ? Component.translatable("blitziessentials.styles.old")
                : Component.translatable("blitziessentials.styles.items", StylesData.coverage(p.id()));
        g.drawCenteredString(font, RenderUtil.ellipsize(font, info, rw - 12), cx, y + 11, col(p.old() ? Theme.ORANGE : Theme.TEXT_DIM));
        // Knopf "Ganzes Pack übernehmen" wird als Fläche gezeichnet (Klick in mouseClicked)
        int bw = Math.min(rw - 20, 180), bx = cx - bw / 2, by = packButtonY();
        boolean hover = in(mx, my, bx, by, bw, 20);
        RenderUtil.roundedRect(g, bx, by, bw, 20, 5, col(hover ? Anim.lerpColor(Theme.ACCENT, 0xFFFFFFFF, 0.15f) : Theme.ACCENT));
        Component all = Component.translatable("blitziessentials.styles.pack.all");
        g.drawString(font, all, cx - font.width(all) / 2, by + 6, col(Theme.TEXT_ON_ACCENT), false);
    }

    private int iconSize() {
        return Math.max(16, Math.min(48, bodyBottom - bodyTop - 8 - 5 - 22 - 8 - 20 - 8));
    }

    private int packButtonY() {
        return bodyTop + 8 + iconSize() + 5 + 22 + 6;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick);
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        int top = bodyTop + 4, bottom = bodyBottom - 4;
        if (in(mx, my, lx, top, lw, bottom - top)) {
            int i = (int) ((my - top + leftScroll.offset()) / ROW);
            if (packsTab() ? i >= 0 && i < packList.size() : i >= 0 && i < cats.size()) {
                selected = packsTab() ? packList.get(i).id() : cats.get(i).id();
                rightScroll.reset();
                refreshLists();
                return true;
            }
        }
        if (packsTab()) {
            StylesData.PackInfo p = selected == null ? null : StylesData.pack(selected);
            int bw = Math.min(rw - 20, 180), bx = rx + rw / 2 - bw / 2, by = packButtonY();
            if (p != null && in(mx, my, bx, by, bw, 20)) {
                for (StylesData.Category c : StylesData.categories()) {
                    if (c.packs().containsKey(p.id())) StylesSelection.data().selected.put(c.id(), p.id());
                }
                StylesSelection.save();
                Toasts.show(Component.translatable("blitziessentials.styles.pack.done", p.name()));
                return true;
            }
            return false;
        }
        StylesData.Category c = selected == null ? null : StylesData.category(selected);
        int otop = bodyTop + 24, obottom = bodyBottom - 4;
        if (c != null && in(mx, my, rx + 6, otop, rw - 14, obottom - otop)) {
            int i = (int) ((my - otop - 2 + rightScroll.offset()) / OPT);
            List<String> ids = new ArrayList<>(c.packs().keySet());
            if (i == 0) StylesSelection.set(c.id(), null);
            else if (i - 1 < ids.size() && i > 0) StylesSelection.set(c.id(), ids.get(i - 1));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        if (mouseX >= rx) rightScroll.scroll(scrollY);
        else leftScroll.scroll(scrollY);
        return true;
    }
}
