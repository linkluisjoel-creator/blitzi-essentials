package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * Cosmetics-Menü: links eine große, drehbare 3D-Vorschau meines Skins (aktualisiert sich sofort),
 * rechts drei Reiter (Flügel, Kopf, Rücken) mit Auswahl, Farbe und Ausblend-Option.
 */
public class CosmeticsScreen extends BlitziScreen {

    private static CosmeticItem.Category tab = CosmeticItem.Category.WINGS;
    private static float yaw = 150f; // leicht von hinten, damit man Flügel/Rücken sieht

    private int previewX, previewW, panelX, panelW;
    private boolean dragging;

    public CosmeticsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.cosmetics.title"), parent);
    }

    @Override
    protected String footerId() {
        return "cosmetics";
    }

    @Override
    protected void initContent() {
        BlitziConfig.Cosmetics cfg = BlitziConfig.get().cosmetics;
        int top = contentTop();
        previewW = Math.max(110, Math.min(170, width * 2 / 5));
        previewX = 10;
        panelX = previewX + previewW + 8;
        panelW = width - panelX - 10;

        // Reiter
        CosmeticItem.Category[] cats = CosmeticItem.Category.values();
        int tabW = (panelW - 2 * 4) / 3;
        for (int i = 0; i < cats.length; i++) {
            CosmeticItem.Category c = cats[i];
            addRenderableWidget(new RoundedButton(panelX + i * (tabW + 4), top, tabW, 20, c.label(), b -> {
                tab = c;
                refresh();
            }).accent(Theme.PINK).icon(c::icon).selected(c == tab));
        }

        // Gegenstände als Karten mit Symbol; ein Klick auf den aktiven Gegenstand legt ihn ab
        List<CosmeticItem> items = CosmeticItem.of(tab);
        int cols = panelW >= 240 ? 3 : 2;
        int bw = (panelW - (cols - 1) * 4) / cols;
        int y = top + 26;
        int rowH = 21;
        CosmeticItem current = CosmeticSelection.selected(tab);
        int maxRows = Math.max(2, (contentBottom() - 2 - 44 - y) / rowH);
        if ((items.size() + cols - 1) / cols > maxRows) rowH = 18;
        for (int i = 0; i < items.size(); i++) {
            CosmeticItem item = items.get(i);
            int x = panelX + (i % cols) * (bw + 4);
            int yy = y + (i / cols) * rowH;
            boolean sel = item == current;
            addRenderableWidget(new RoundedButton(x, yy, bw, rowH - 2, item.displayName(), b -> {
                CosmeticSelection.select(tab, sel ? null : item);
                refresh();
            }).accent(Theme.PINK).icon(() -> new net.minecraft.world.item.ItemStack(item.icon())).selected(sel));
        }
        int rows = (items.size() + cols - 1) / cols;
        y += rows * rowH + 4;

        // Farbe
        int palW = Math.min(panelW, 128);
        addRenderableWidget(new ColorPalette(panelX, y, palW, () -> CosmeticSelection.color(tab), c -> CosmeticSelection.setColor(tab, c)));

        // Alles ablegen (unter der Vorschau)
        addRenderableWidget(new RoundedButton(previewX + 6, contentBottom() - 24, previewW - 12, 18,
                Component.translatable("blitziessentials.cosmetics.clear_all"), b -> {
            for (CosmeticItem.Category c : CosmeticItem.Category.values()) CosmeticSelection.select(c, null);
            refresh();
        }).confirm(Component.translatable("blitziessentials.common.sure")));

        // Ausblend-Option
        int optX = panelX + palW + 6;
        int optW = panelW - palW - 6;
        if (optW >= 90) {
            if (tab == CosmeticItem.Category.WINGS) {
                addRenderableWidget(new ToggleSwitch(optX, y, optW, 17, Component.translatable("blitziessentials.cosmetics.hide_elytra"),
                        () -> cfg.hideWingsWithElytra, v -> { cfg.hideWingsWithElytra = v; BlitziConfig.save(); }));
            } else if (tab == CosmeticItem.Category.HAT) {
                addRenderableWidget(new ToggleSwitch(optX, y, optW, 17, Component.translatable("blitziessentials.cosmetics.hide_helmet"),
                        () -> cfg.hideHatWithHelmet, v -> { cfg.hideHatWithHelmet = v; BlitziConfig.save(); }));
            }
        }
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
        // Aktuelle Ausrüstung als kleine Zeile
        StringBuilder sb = new StringBuilder();
        for (CosmeticItem.Category c : CosmeticItem.Category.values()) {
            CosmeticItem it = CosmeticSelection.selected(c);
            if (it != null) {
                if (!sb.isEmpty()) sb.append(" · ");
                sb.append(it.displayName().getString());
            }
        }
        Component loadout = sb.isEmpty() ? Component.translatable("blitziessentials.cosmetics.nothing") : Component.literal(sb.toString());
        g.drawCenteredString(font, RenderUtil.ellipsize(font, loadout, previewW - 10), cx, top + 5, col(Theme.ACCENT));
        g.drawCenteredString(font, Component.translatable("blitziessentials.companions.drag_hint"), cx, py + 12, col(Theme.TEXT_DIM));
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
        float h = 2.4f; // Spieler + Hut/Flügel
        float size = Math.min((y2 - y1) * 0.92f / h, (x2 - x1) * 0.9f / 1.8f);
        Quaternionf pitch = new Quaternionf().rotateX(10f * (float) Math.PI / 180f);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(pitch);
        g.submitEntityRenderState(state, size, new Vector3f(0, 1.05f, 0), rotation, pitch.conjugate(new Quaternionf()), x1, y1, x2, y2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.x() >= previewX && event.x() < previewX + previewW && event.y() >= contentTop() && event.y() < contentBottom() - 28) {
            dragging = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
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
}
