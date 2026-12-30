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

    /** Gewählter Reiter: 0 = Rücken, 1 = Flügel, 2 = Fuß-Spuren, 3 = Kopf (gemerkt, solange das Spiel läuft). */
    private static int tab;

    @Override
    protected void initContent() {
        int top = contentTop();
        previewW = Math.max(130, Math.min(240, width * 2 / 5));
        previewX = 10;
        panelX = previewX + previewW + 8;
        panelW = width - panelX - 10;

        addRenderableWidget(new de.blitzi.blitziessentials.gui.widget.Tabs(panelX, top, Math.min(panelW, 300), 18, List.of(
                Component.translatable("blitziessentials.cosmetics.tab.back"),
                Component.translatable("blitziessentials.cosmetics.tab.wings"),
                Component.translatable("blitziessentials.cosmetics.tab.trails"),
                Component.translatable("blitziessentials.cosmetics.tab.head")), tab, i -> {
            tab = i;
            refresh();
        }));

        // Karten mit Symbol; ein Klick auf das aktive Teil legt es ab
        List<Card> cards = cards();
        int cols = panelW >= 240 ? 3 : 2;
        int bw = (panelW - (cols - 1) * 4) / cols;
        int y = top + 24;
        int rows = Math.max(1, (cards.size() + cols - 1) / cols);
        int rowH = Mth.clamp((contentBottom() - 2 - 30 - y) / rows, 23, 26); // mind. 20 px hohe Knöpfe
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            int x = panelX + (i % cols) * (bw + 4);
            int yy = y + (i / cols) * rowH;
            addRenderableWidget(new RoundedButton(x, yy, bw, rowH - 3, c.name(), b -> {
                c.toggle().run();
                refresh();
            }).accent(Theme.PINK).icon(() -> new net.minecraft.world.item.ItemStack(c.icon())).selected(c.selected()));
        }
        y += rows * rowH + 4;

        // Farbe des aktuellen Reiters (bei Spuren nur für "Eigene Farbe")
        CosmeticTrail tr = CosmeticSelection.trail();
        if (tab == 0) addRenderableWidget(new ColorPalette(panelX, y, Math.min(panelW, 128), CosmeticSelection::color, CosmeticSelection::setColor));
        else if (tab == 1) addRenderableWidget(new ColorPalette(panelX, y, Math.min(panelW, 128), CosmeticSelection::wingsColor, CosmeticSelection::setWingsColor));
        else if (tab == 3) addRenderableWidget(new ColorPalette(panelX, y, Math.min(panelW, 128), CosmeticSelection::hatColor, CosmeticSelection::setHatColor));
        else if (tr != null && tr.colorable()) addRenderableWidget(new ColorPalette(panelX, y, Math.min(panelW, 128), CosmeticSelection::trailColor, CosmeticSelection::setTrailColor));

        // Alles ablegen (unter der Vorschau)
        RoundedButton clear = new RoundedButton(previewX + 6, contentBottom() - 24, previewW - 12, 18,
                Component.translatable("blitziessentials.cosmetics.clear_all"), b -> {
            CosmeticSelection.select(null);
            CosmeticSelection.selectWings(null);
            CosmeticSelection.selectTrail(null);
            CosmeticSelection.selectHat(null);
            refresh();
        });
        clear.active = CosmeticSelection.any();
        addRenderableWidget(clear);
    }

    /** Eine Karte im Raster (Rücken-Item, Flügel oder Spur). */
    private record Card(Component name, net.minecraft.world.item.Item icon, boolean selected, Runnable toggle) {}

    private static List<Card> cards() {
        List<Card> out = new java.util.ArrayList<>();
        switch (tab) {
            case 1 -> {
                CosmeticWings cur = CosmeticSelection.wings();
                for (CosmeticWings w : CosmeticWings.ALL)
                    out.add(new Card(w.displayName(), w.icon(), w == cur, () -> CosmeticSelection.selectWings(w == cur ? null : w)));
            }
            case 2 -> {
                CosmeticTrail cur = CosmeticSelection.trail();
                for (CosmeticTrail t : CosmeticTrail.ALL)
                    out.add(new Card(t.displayName(), t.icon(), t == cur, () -> CosmeticSelection.selectTrail(t == cur ? null : t)));
            }
            case 3 -> {
                CosmeticHat cur = CosmeticSelection.hat();
                for (CosmeticHat h : CosmeticHat.ALL)
                    out.add(new Card(h.displayName(), h.icon(), h == cur, () -> CosmeticSelection.selectHat(h == cur ? null : h)));
            }
            default -> {
                CosmeticItem cur = CosmeticSelection.selected();
                for (CosmeticItem it : CosmeticItem.ALL)
                    out.add(new Card(it.displayName(), it.icon(), it == cur, () -> CosmeticSelection.select(it == cur ? null : it)));
            }
        }
        return out;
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
        if (tr != null) names.add(tr.displayName().getString());
        Component loadout = names.isEmpty() ? Component.translatable("blitziessentials.cosmetics.nothing") : Component.literal(String.join(" · ", names));
        g.drawCenteredString(font, RenderUtil.ellipsize(font, loadout, previewW - 10), cx, top + 5, col(Theme.ACCENT));
        g.drawCenteredString(font, Component.translatable("blitziessentials.companions.drag_hint"), cx, py + 12, col(Theme.TEXT_DIM));
        if (tab == 2) g.drawString(font, Component.translatable("blitziessentials.cosmetics.trail_hint"), panelX, contentBottom() - 12, col(Theme.TEXT_DISABLED), false);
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

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("cosmetics");
    }
}
