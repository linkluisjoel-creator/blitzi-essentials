package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * Cosmetics-Menü: links eine große, drehbare 3D-Vorschau meines Skins (aktualisiert sich sofort),
 * rechts in Reitern: Rücken-Items (Katana, Rucksack, …), Flügel und Fuß-Spuren – jeweils mit Farbauswahl.
 */
public class CosmeticsScreen extends BlitziScreen {

    private static float yaw = 150f; // leicht von hinten, damit man den Rücken sieht

    private int previewX, previewW, panelX, panelW;
    private boolean dragging;

    public CosmeticsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.cosmetics.title"), parent);
    }

    /** Reiter (Bereiche). key = Name in der Config/Anprobe. */
    private enum Tab {
        WINGS("wings", "blitziessentials.cosmetics.tab.wings"), CAPE("cape", "blitziessentials.cosmetics.tab.cape"),
        HEAD("head", "blitziessentials.cosmetics.tab.head"), SHOES("shoes", "blitziessentials.cosmetics.tab.shoes"),
        TOP("top", "blitziessentials.cosmetics.tab.top"), BACK("back", "blitziessentials.cosmetics.tab.back"),
        TRAIL("trail", "blitziessentials.cosmetics.tab.trails");
        final String key, lang;

        Tab(String key, String lang) {
            this.key = key;
            this.lang = lang;
        }
    }

    /** Gewählter Reiter (gemerkt, solange das Spiel läuft) und Scroll-Position je Reiter. */
    private static Tab tab = Tab.WINGS;
    private static final float[] SCROLL = new float[Tab.values().length];

    /** Eine Karte im Raster. */
    private record Card(String id, Component name, net.minecraft.world.item.ItemStack icon, Rarity rarity, int c1, int c2, Runnable select) {
        Card(String id, Component name, net.minecraft.world.item.Item icon, Rarity rarity, int c1, int c2, Runnable select) {
            this(id, name, dyed(icon, c1), rarity, c1, c2, select);
        }
    }

    /** Leder-Symbole in der Farbe des Cosmetics einfärben (sieht viel besser aus als alle gleich). */
    private static net.minecraft.world.item.ItemStack dyed(net.minecraft.world.item.Item item, int rgb) {
        net.minecraft.world.item.ItemStack st = new net.minecraft.world.item.ItemStack(item);
        if (item == net.minecraft.world.item.Items.LEATHER_CHESTPLATE || item == net.minecraft.world.item.Items.LEATHER_BOOTS
                || item == net.minecraft.world.item.Items.LEATHER_HELMET)
            st.set(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(rgb & 0xFFFFFF));
        return st;
    }

    private List<Card> cards = List.of();
    private final List<int[]> tabRects = new java.util.ArrayList<>();
    private int gridTop, gridBottom, cols, cardW;
    private static final int CARD_H = 60, GAP = 4;
    @Nullable private String hoveredId;

    @Override
    protected void initContent() {
        int top = contentTop();
        previewW = Math.max(130, Math.min(240, width * 2 / 5));
        previewX = 10;
        panelX = previewX + previewW + 8;
        panelW = width - panelX - 10;

        // Reiter (brechen bei wenig Platz in eine zweite Zeile um)
        tabRects.clear();
        int tx = panelX, ty = top;
        for (Tab t : Tab.values()) {
            int w = font.width(Component.translatable(t.lang)) + 14;
            if (tx + w > panelX + panelW) {
                tx = panelX;
                ty += 18;
            }
            tabRects.add(new int[]{tx, ty, w, 15});
            tx += w + 3;
        }
        gridTop = ty + 20;

        cards = cards();
        // Farbauswahl (nur Bereiche mit eigener Farbe) unten im Panel
        boolean colorable = tab == Tab.WINGS || tab == Tab.HEAD || tab == Tab.BACK
                || (tab == Tab.TRAIL && CosmeticSelection.trail() != null && CosmeticSelection.trail().colorable());
        int palW = Math.min(panelW, 128);
        int palH = ColorPalette.rowsHeight(palW);
        gridBottom = contentBottom() - 2 - (colorable ? palH + 6 : 0);
        if (colorable) {
            int py = gridBottom + 4;
            ColorPalette pal = switch (tab) {
                case WINGS -> new ColorPalette(panelX, py, palW, CosmeticSelection::wingsColor, CosmeticSelection::setWingsColor);
                case HEAD -> new ColorPalette(panelX, py, palW, CosmeticSelection::hatColor, CosmeticSelection::setHatColor);
                case BACK -> new ColorPalette(panelX, py, palW, CosmeticSelection::color, CosmeticSelection::setColor);
                default -> new ColorPalette(panelX, py, palW, CosmeticSelection::trailColor, CosmeticSelection::setTrailColor);
            };
            addRenderableWidget(pal);
        }
        cols = Math.max(2, (panelW + GAP) / (62 + GAP));
        cardW = (panelW - (cols - 1) * GAP) / cols;
        clampScroll();

        // Alles ablegen (unter der Vorschau)
        RoundedButton clear = new RoundedButton(previewX + 6, contentBottom() - 24, previewW - 12, 18,
                Component.translatable("blitziessentials.cosmetics.clear_all"), b -> {
            CosmeticSelection.clearAll();
            refresh();
        });
        clear.active = CosmeticSelection.any();
        addRenderableWidget(clear);
    }

    private static List<Card> cards() {
        List<Card> out = new java.util.ArrayList<>();
        switch (tab) {
            case WINGS -> {
                for (CosmeticWings w : CosmeticWings.ALL)
                    out.add(new Card(w.id(), w.displayName(), w.icon(), w.rarity(), w.defaultColor(), w.accent(),
                            () -> CosmeticSelection.selectWings(w.id().equals(CosmeticSelection.savedId("wings")) ? null : w)));
            }
            case HEAD -> {
                for (CosmeticHat h : CosmeticHat.ALL)
                    out.add(new Card(h.id(), h.displayName(), h.icon(), h.rarity(), h.defaultColor(), h.accent(),
                            () -> CosmeticSelection.selectHat(h.id().equals(CosmeticSelection.savedId("head")) ? null : h)));
            }
            case TRAIL -> {
                for (CosmeticTrail t : CosmeticTrail.ALL)
                    out.add(new Card(t.id(), t.displayName(), t.icon(), Rarity.RARE, t.defaultColor(), t.defaultColor(),
                            () -> CosmeticSelection.selectTrail(t.id().equals(CosmeticSelection.savedId("trail")) ? null : t)));
            }
            case BACK -> {
                for (CosmeticItem it : CosmeticItem.ALL)
                    out.add(new Card(it.id(), it.displayName(), it.icon(), Rarity.EPIC, it.defaultColor(), it.defaultColor(),
                            () -> CosmeticSelection.select(it.id().equals(CosmeticSelection.savedId("back")) ? null : it)));
            }
            default -> {
                Wearable.Slot slot = tab == Tab.CAPE ? Wearable.Slot.CAPE : tab == Tab.SHOES ? Wearable.Slot.SHOES : Wearable.Slot.TOP;
                for (Wearable w : CosmeticSelection.catalog(slot))
                    out.add(new Card(w.id(), w.displayName(), slot == Wearable.Slot.TOP ? net.minecraft.world.item.Items.LEATHER_CHESTPLATE
                            : slot == Wearable.Slot.SHOES && w.fx().isEmpty() ? net.minecraft.world.item.Items.LEATHER_BOOTS : w.icon(), w.rarity(), w.c1(), w.c2(),
                            () -> CosmeticSelection.selectWearable(slot, w.id().equals(CosmeticSelection.savedId(tab.key)) ? null : w)));
            }
        }
        return out;
    }

    private int contentHeight() {
        int rows = (cards.size() + cols - 1) / cols;
        return rows * (CARD_H + GAP) - GAP;
    }

    private void clampScroll() {
        int max = Math.max(0, contentHeight() - (gridBottom - gridTop));
        SCROLL[tab.ordinal()] = Mth.clamp(SCROLL[tab.ordinal()], 0, max);
    }

    /** Karte unter der Maus (oder -1). */
    private int cardAt(double mx, double my) {
        if (mx < panelX || mx >= panelX + panelW || my < gridTop || my >= gridBottom) return -1;
        int col = (int) ((mx - panelX) / (cardW + GAP));
        int row = (int) ((my - gridTop + SCROLL[tab.ordinal()]) / (CARD_H + GAP));
        if (col >= cols) return -1;
        int i = row * cols + col;
        return i < cards.size() ? i : -1;
    }

    /** Reiter, Karten-Raster mit Seltenheits-Rahmen, Farbpunkten und Anprobe beim Drüberfahren. */
    private void renderGrid(GuiGraphics g, int mx, int my) {
        // Reiter
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int[] r = tabRects.get(i);
            boolean sel = tabs[i] == tab, hov = mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
            RenderUtil.roundedRect(g, r[0], r[1], r[2], r[3], 4, col(sel ? Theme.PINK : hov ? Theme.BUTTON_HOVER : Theme.BUTTON));
            g.drawCenteredString(font, Component.translatable(tabs[i].lang), r[0] + r[2] / 2, r[1] + 4, col(sel ? Theme.TEXT_ON_ACCENT : Theme.TEXT));
        }
        String saved = CosmeticSelection.savedId(tab.key);
        int hover = overlay() == null ? cardAt(mx, my) : -1;
        // Anprobe
        String newHover = hover >= 0 ? cards.get(hover).id() : null;
        if (!java.util.Objects.equals(newHover, hoveredId)) {
            hoveredId = newHover;
            if (newHover == null) CosmeticSelection.stopTryOn();
            else CosmeticSelection.tryOn(tab.key, newHover);
        }
        float scroll = SCROLL[tab.ordinal()];
        g.enableScissor(panelX - 2, gridTop, panelX + panelW + 2, gridBottom);
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            int x = panelX + (i % cols) * (cardW + GAP);
            int y = gridTop + (i / cols) * (CARD_H + GAP) - Math.round(scroll);
            if (y + CARD_H < gridTop || y > gridBottom) continue;
            boolean sel = c.id().equals(saved), hov = i == hover;
            int rc = c.rarity().color;
            RenderUtil.roundedBox(g, x, y, cardW, CARD_H, 5, col(hov ? Theme.TILE_HOVER : Theme.TILE),
                    col(sel ? Theme.PINK : RenderUtil.withAlpha(rc, hov ? 1f : 0.55f)));
            // Seltenheits-Leiste unten und Schimmer oben
            g.fillGradient(x + 2, y + 2, x + cardW - 2, y + 26, RenderUtil.withAlpha(rc, alpha() * 0.22f), RenderUtil.withAlpha(rc, 0f));
            RenderUtil.roundedRect(g, x + 3, y + CARD_H - 4, cardW - 6, 2, 1, col(RenderUtil.withAlpha(rc, 0.9f)));
            RenderUtil.renderItemScaled(g, c.icon(), x + cardW / 2f - 12, y + 6, hov ? 1.65f : 1.5f);
            // Farbpunkte
            g.fill(x + cardW - 10, y + 4, x + cardW - 4, y + 10, col(0xFF000000 | c.c1()));
            if (c.c2() != c.c1()) g.fill(x + cardW - 10, y + 11, x + cardW - 4, y + 17, col(0xFF000000 | c.c2()));
            if (sel) {
                RenderUtil.roundedRect(g, x + 3, y + 3, 9, 9, 3, col(Theme.PINK));
                g.drawString(font, "✔", x + 4, y + 4, col(Theme.TEXT_ON_ACCENT), false);
            }
            RenderUtil.drawScaledCentered(g, font, Component.literal(shortName(c.name().getString(), cardW - 4)), x + cardW / 2f, y + 34, 0.75f, col(sel ? Theme.PINK : Theme.TEXT), false);
            RenderUtil.drawScaledCentered(g, font, Component.literal(c.rarity().label()), x + cardW / 2f, y + 45, 0.6f, col(rc), false);
        }
        g.disableScissor();
        // Scrollbalken
        int h = gridBottom - gridTop, total = contentHeight();
        if (total > h) {
            int barH = Math.max(16, h * h / total);
            int barY = gridTop + Math.round((h - barH) * (scroll / (total - h)));
            g.fill(panelX + panelW + 3, gridTop, panelX + panelW + 5, gridBottom, col(0x30FFFFFF));
            g.fill(panelX + panelW + 3, barY, panelX + panelW + 5, barY + barH, col(Theme.PINK));
        }
        // Zähler
        long have = cards.stream().filter(c -> c.id().equals(saved)).count();
        String cnt = cards.size() + " " + Component.translatable("blitziessentials.cosmetics.count").getString() + (have > 0 ? " · 1 ✔" : "");
        g.drawString(font, cnt, panelX + panelW - font.width(cnt), contentTop() - 10, col(Theme.TEXT_DIM), false);
        if (hover >= 0) {
            Card c = cards.get(hover);
            g.setTooltipForNextFrame(font, List.of(c.name().getVisualOrderText(),
                    Component.literal(c.rarity().label()).withColor(c.rarity().color & 0xFFFFFF).getVisualOrderText(),
                    Component.translatable(c.id().equals(saved) ? "blitziessentials.cosmetics.click_remove" : "blitziessentials.cosmetics.click_wear")
                            .withColor(0xA0A4B8).getVisualOrderText()), mx, my);
        }
    }

    /** Name kürzen, so dass er (bei 0.75-facher Schrift) in die Karte passt. */
    private String shortName(String n, int w) {
        int max = (int) (w / 0.75f);
        // "Familie · Variante" → nur Variante, wenn zu lang
        if (font.width(n) > max && n.contains(" · ")) n = n.substring(n.indexOf(" · ") + 3);
        if (font.width(n) > max) n = n.replace("-Cape", "").replace(" Cape", "");
        if (font.width(n) > max && n.indexOf(' ') > 0 && !n.startsWith("Court")) n = n.substring(n.indexOf(' ') + 1);
        if (font.width(n) <= max) return n;
        while (n.length() > 1 && font.width(n + "…") > max) n = n.substring(0, n.length() - 1);
        return n + "…";
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (overlay() == null && mx >= panelX && mx < panelX + panelW + 6 && my >= gridTop && my < gridBottom) {
            SCROLL[tab.ordinal()] -= (float) sy * (CARD_H + GAP) * 0.6f;
            clampScroll();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public void removed() {
        CosmeticSelection.stopTryOn();
        super.removed();
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        int top = contentTop();
        int bottom = contentBottom() - 2;
        RenderUtil.roundedBox(g, previewX, top, previewW, bottom - top, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        // weicher Lichtschein hinter der Figur
        g.fillGradient(previewX + 2, top + 2, previewX + previewW - 2, bottom - 40,
                RenderUtil.withAlpha(0xFF2A1F3A, a * 0.0f), RenderUtil.withAlpha(0xFF3A2650, a * 0.9f));
        // Podest
        int cx = previewX + previewW / 2;
        int py = bottom - 52;
        renderGrid(g, mouseX, mouseY);
        RenderUtil.roundedRect(g, cx - 36, py, 72, 8, 4, col(0xFF3A2E4E));
        RenderUtil.roundedRect(g, cx - 30, py + 1, 60, 3, 2, col(0xFF5A4775));
        if (!dragging) yaw += 0.25f;
        if (a > 0.3f) renderPlayer(g, previewX + 4, top + 16, previewX + previewW - 4, py + 4);
        // Spur: kleine Partikel, die über das Podest ziehen (Vorschau)
        CosmeticTrail tr = CosmeticSelection.trail();
        if (tr != null) {
            long now = net.minecraft.util.Util.getMillis();
            for (int i = 0; i < 9; i++) {
                float ph = ((now / 1400f) + i / 9f) % 1f;
                int px = cx - 34 + Math.round(ph * 68);
                int pyy = py - 2 - Math.round((float) Math.sin(ph * Math.PI) * 5) - (i % 3);
                int c = tr.colorable() ? CosmeticSelection.trailColor()
                        : tr.id().equals("rainbow") ? java.awt.Color.HSBtoRGB((ph + i * 0.11f) % 1f, 0.75f, 1f) : tr.defaultColor();
                float fade = (float) Math.sin(ph * Math.PI);
                g.fill(px, pyy, px + 2, pyy + 2, RenderUtil.withAlpha(0xFF000000 | c, a * fade));
            }
        }
        // Aktuelle Auswahl als kleine Zeile
        List<String> names = new java.util.ArrayList<>();
        if (CosmeticSelection.hat() != null) names.add(CosmeticSelection.hat().displayName().getString());
        if (CosmeticSelection.selected() != null) names.add(CosmeticSelection.selected().displayName().getString());
        if (CosmeticSelection.wings() != null) names.add(CosmeticSelection.wings().displayName().getString());
        for (Wearable.Slot sl : Wearable.Slot.values()) {
            Wearable w = CosmeticSelection.wearable(sl);
            if (w != null) names.add(w.displayName().getString());
        }
        if (tr != null) names.add(tr.displayName().getString());
        Component loadout = names.isEmpty() ? Component.translatable("blitziessentials.cosmetics.nothing") : Component.literal(String.join(" · ", names));
        g.drawCenteredString(font, RenderUtil.ellipsize(font, loadout, previewW - 10), cx, top + 5, col(Theme.ACCENT));
        g.drawCenteredString(font, Component.translatable("blitziessentials.companions.drag_hint"), cx, py + 12, col(Theme.TEXT_DIM));
        if (tab == Tab.TRAIL) g.drawString(font, Component.translatable("blitziessentials.cosmetics.trail_hint"), panelX, contentBottom() - 12, col(Theme.TEXT_DISABLED), false);
    }

    /** Zeichnet meinen eigenen Spieler (mit allen Cosmetics) drehbar ins Rechteck. */
    private static void renderPlayer(GuiGraphics g, int x1, int y1, int x2, int y2) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        EntityRenderState state = mc.getEntityRenderDispatcher().getRenderer(mc.player).createRenderState(mc.player, 1f);
        if (!(state instanceof LivingEntityRenderState ls)) return;
        state.lightCoords = LightTexture.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        ls.bodyRot = 180f + yaw;
        ls.yRot = 0;
        ls.xRot = 0;
        float h = 2.45f; // Spieler + Rücken-Item/Flügel
        float size = Math.min((y2 - y1) * 0.92f / h, (x2 - x1) * 0.95f / 2.6f);
        Quaternionf pitch = new Quaternionf().rotateX(10f * (float) Math.PI / 180f);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(pitch);
        g.submitEntityRenderState(state, size, new Vector3f(0, 1.05f, 0), rotation, pitch.conjugate(new Quaternionf()), x1, y1, x2, y2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        for (int i = 0; i < tabRects.size(); i++) {
            int[] r = tabRects.get(i);
            if (event.x() >= r[0] && event.x() < r[0] + r[2] && event.y() >= r[1] && event.y() < r[1] + r[3]) {
                tab = Tab.values()[i];
                CosmeticSelection.stopTryOn();
                hoveredId = null;
                ui(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK);
                refresh();
                return true;
            }
        }
        int ci = cardAt(event.x(), event.y());
        if (ci >= 0) {
            cards.get(ci).select().run();
            ui(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK);
            refresh();
            return true;
        }
        if (event.x() >= previewX && event.x() < previewX + previewW && event.y() >= contentTop() && event.y() < contentBottom() - 28) {
            dragging = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() != null) return super.mouseDragged(event, dx, dy); // offenes Popup hat Vorrang
        if (dragging) {
            yaw += (float) dx * 2.5f;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    private static void ui(net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound) {
        Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(sound, 1f));
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("cosmetics");
    }
}
