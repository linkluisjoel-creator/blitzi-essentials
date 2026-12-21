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
 * rechts die Rücken-Items (Katana, Rucksack, …) mit Farbauswahl.
 */
public class CosmeticsScreen extends BlitziScreen {

    private static float yaw = 150f; // leicht von hinten, damit man den Rücken sieht

    private int previewX, previewW, panelX, panelW;
    private boolean dragging;

    public CosmeticsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.cosmetics.title"), parent);
    }

    @Override
    protected void initContent() {
        int top = contentTop();
        previewW = Math.max(110, Math.min(170, width * 2 / 5));
        previewX = 10;
        panelX = previewX + previewW + 8;
        panelW = width - panelX - 10;

        // Rücken-Items als Karten mit Symbol; ein Klick auf das aktive Item legt es ab
        List<CosmeticItem> items = CosmeticItem.ALL;
        int cols = panelW >= 240 ? 3 : 2;
        int bw = (panelW - (cols - 1) * 4) / cols;
        int y = top + 14;
        int rows = (items.size() + cols - 1) / cols;
        int rowH = Mth.clamp((contentBottom() - 2 - 30 - y) / rows, 23, 26); // mind. 20 px hohe Knöpfe
        CosmeticItem current = CosmeticSelection.selected();
        for (int i = 0; i < items.size(); i++) {
            CosmeticItem item = items.get(i);
            int x = panelX + (i % cols) * (bw + 4);
            int yy = y + (i / cols) * rowH;
            boolean sel = item == current;
            addRenderableWidget(new RoundedButton(x, yy, bw, rowH - 3, item.displayName(), b -> {
                CosmeticSelection.select(sel ? null : item);
                refresh();
            }).accent(Theme.PINK).icon(() -> new net.minecraft.world.item.ItemStack(item.icon())).selected(sel));
        }
        y += rows * rowH + 4;

        // Farbe
        addRenderableWidget(new ColorPalette(panelX, y, Math.min(panelW, 128), CosmeticSelection::color, CosmeticSelection::setColor));

        // Ablegen (unter der Vorschau)
        RoundedButton clear = new RoundedButton(previewX + 6, contentBottom() - 24, previewW - 12, 18,
                Component.translatable("blitziessentials.cosmetics.clear_all"), b -> {
            CosmeticSelection.select(null);
            refresh();
        });
        clear.active = current != null;
        addRenderableWidget(clear);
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
        // Aktuelles Rücken-Item als kleine Zeile
        CosmeticItem it = CosmeticSelection.selected();
        Component loadout = it == null ? Component.translatable("blitziessentials.cosmetics.nothing") : it.displayName();
        g.drawCenteredString(font, RenderUtil.ellipsize(font, loadout, previewW - 10), cx, top + 5, col(Theme.ACCENT));
        g.drawCenteredString(font, Component.translatable("blitziessentials.companions.drag_hint"), cx, py + 12, col(Theme.TEXT_DIM));
        g.drawString(font, Component.translatable("blitziessentials.cosmetics.tab.back"), panelX, top + 2, col(Theme.ACCENT), false);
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
        float h = 2.25f; // Spieler + Rücken-Item
        float size = Math.min((y2 - y1) * 0.92f / h, (x2 - x1) * 0.9f / 1.8f);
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
