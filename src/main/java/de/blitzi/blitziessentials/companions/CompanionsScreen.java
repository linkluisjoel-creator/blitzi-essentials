package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Begleiter-Menü: links ein Raster aller Begleiter mit drehender 3D-Vorschau und Seltenheits-Rahmen,
 * rechts die große Vorschau der Auswahl (mit der Maus drehbar), Auswählen und Einstellungen.
 */
public class CompanionsScreen extends BlitziScreen {

    private static final int CARD_W = 62, CARD_H = 74, GAP = 4;

    private final ScrollState scroll = new ScrollState();
    private Species selected;
    private int gridX, gridY, gridW, gridH, columns;
    private int panelX, panelW;
    private float bigYaw = 30f;
    private boolean draggingPreview;

    public CompanionsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.companions.title"), parent);
        Species current = Species.byId(BlitziConfig.get().companions.species);
        selected = current != null ? current : Species.ALL.get(0);
    }

    @Override
    protected String footerId() {
        return "companions";
    }

    @Override
    protected void initContent() {
        BlitziConfig.Companions cfg = BlitziConfig.get().companions;
        panelW = Math.min(170, Math.max(130, width / 3));
        panelX = width - panelW - 10;
        gridX = 10;
        gridY = contentTop();
        gridW = panelX - gridX - 8;
        gridH = contentBottom() - gridY - 2;
        columns = Math.max(1, (gridW - 8) / (CARD_W + GAP));
        int rows = (Species.ALL.size() + columns - 1) / columns;
        scroll.setBounds(rows * (CARD_H + GAP) + 4, gridH);

        int bottom = contentBottom() - 2;
        int x = panelX + 6, w = panelW - 12;
        addRenderableWidget(new RoundedButton(x, bottom - 21, w, 21, Component.translatable("blitziessentials.companions.settings"),
                b -> navigate(new CompanionSettingsScreen(this))).accent(Theme.BLUE));
        boolean isActive = cfg.enabled && selected.id().equals(cfg.species);
        addRenderableWidget(new RoundedButton(x, bottom - 45, w, 21,
                Component.translatable(isActive ? "blitziessentials.companions.active" : "blitziessentials.companions.choose"), b -> {
            if (cfg.enabled && selected.id().equals(cfg.species)) {
                cfg.enabled = false;
            } else {
                cfg.species = selected.id();
                cfg.enabled = true;
            }
            BlitziConfig.save();
            refresh();
        }).accent(Theme.GREEN).selected(isActive));
        addRenderableWidget(new ToggleSwitch(x, bottom - 69, w, 21, Component.translatable("blitziessentials.companions.enabled"),
                () -> cfg.enabled, v -> { cfg.enabled = v; BlitziConfig.save(); refresh(); }));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        float a = alpha();
        float time = (Util.getMillis() % 1_000_000L) / 50f;
        BlitziConfig.Companions cfg = BlitziConfig.get().companions;

        // ---- Raster ----
        RenderUtil.roundedBox(g, gridX, gridY, gridW, gridH, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        g.enableScissor(gridX + 1, gridY + 1, gridX + gridW - 1, gridY + gridH - 1);
        List<Species> all = Species.ALL;
        int startX = gridX + 4 + (gridW - 8 - columns * (CARD_W + GAP) + GAP) / 2;
        for (int i = 0; i < all.size(); i++) {
            Species s = all.get(i);
            int cx = startX + (i % columns) * (CARD_W + GAP);
            int cy = gridY + 4 + (i / columns) * (CARD_H + GAP) - scroll.offset();
            if (cy + CARD_H < gridY || cy > gridY + gridH) continue;
            boolean hov = mouseX >= cx && mouseX < cx + CARD_W && mouseY >= Math.max(cy, gridY) && mouseY < Math.min(cy + CARD_H, gridY + gridH);
            boolean sel = s == selected;
            int frame = s.rarity().color;
            RenderUtil.roundedBox(g, cx, cy, CARD_W, CARD_H, 5, col(sel ? Theme.SELECTED : (hov ? Theme.TILE_HOVER : Theme.TILE)),
                    RenderUtil.withAlpha(frame, a * (sel || hov ? 1f : 0.7f)));
            if (sel) RenderUtil.outline(g, cx - 1, cy - 1, CARD_W + 2, CARD_H + 2, RenderUtil.withAlpha(frame, a));
            // kleiner Leuchtstreifen in Seltenheitsfarbe
            g.fill(cx + 4, cy + CARD_H - 15, cx + CARD_W - 4, cy + CARD_H - 14, RenderUtil.withAlpha(frame, a * 0.8f));
            if (a > 0.3f) {
                float yaw = 30f + time * (hov ? 6f : 2f) + i * 25f;
                CompanionPreview.render(g, s, cx + 2, cy + 2, cx + CARD_W - 2, cy + CARD_H - 16, yaw, cfg.armorColor, time);
            }
            net.minecraft.util.FormattedCharSequence name = RenderUtil.ellipsize(font, s.displayName(), CARD_W - 6);
            g.drawCenteredString(font, name, cx + CARD_W / 2, cy + CARD_H - 11, col(sel ? Theme.ACCENT : Theme.TEXT));
            if (cfg.enabled && s.id().equals(cfg.species)) {
                RenderUtil.roundedRect(g, cx + CARD_W - 12, cy + 3, 9, 9, 4, col(Theme.GREEN));
            }
        }
        g.disableScissor();
        scroll.renderBar(g, gridX + gridW - 6, gridY + 3, a * 0.8f);

        // ---- Detail-Panel ----
        int top = gridY;
        int panelH = contentBottom() - top - 2;
        RenderUtil.roundedBox(g, panelX, top, panelW, panelH, 6, col(Theme.PANEL), RenderUtil.withAlpha(selected.rarity().color, a));
        g.drawCenteredString(font, selected.displayName(), panelX + panelW / 2, top + 6, col(Theme.TEXT));
        g.drawCenteredString(font, selected.rarity().label(), panelX + panelW / 2, top + 17, RenderUtil.withAlpha(selected.rarity().color, a));
        // Eigener Name – nur hier im Menü sichtbar (nicht in der Welt)
        if (!cfg.name.isBlank() && selected.id().equals(cfg.species)) {
            g.drawCenteredString(font, Component.literal("„" + cfg.name + "“"), panelX + panelW / 2, top + 28, col(Theme.ACCENT));
        }
        int previewBottom = contentBottom() - 2 - 72;
        if (!draggingPreview) bigYaw += 0.6f * Math.min(1f, partialTick + 0.5f);
        if (a > 0.3f && previewBottom - (top + 38) > 20) {
            CompanionPreview.render(g, selected, panelX + 6, top + 38, panelX + panelW - 6, previewBottom, bigYaw, cfg.armorColor, time);
        }
        g.drawCenteredString(font, Component.translatable("blitziessentials.companions.drag_hint"), panelX + panelW / 2, previewBottom - 9,
                col(Theme.TEXT_DIM));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), gridX + gridW - 6, gridY + 3)) return true;
        double mx = event.x(), my = event.y();
        if (mx >= gridX && mx < gridX + gridW - 8 && my >= gridY && my < gridY + gridH) {
            int startX = gridX + 4 + (gridW - 8 - columns * (CARD_W + GAP) + GAP) / 2;
            int col = (int) Math.floor((mx - startX) / (CARD_W + GAP));
            int row = (int) Math.floor((my - gridY - 4 + scroll.offset()) / (CARD_H + GAP));
            int i = row * columns + col;
            if (col >= 0 && col < columns && i >= 0 && i < Species.ALL.size()) {
                selected = Species.ALL.get(i);
                if (doubleClick) {
                    BlitziConfig.Companions cfg = BlitziConfig.get().companions;
                    cfg.species = selected.id();
                    cfg.enabled = true;
                    BlitziConfig.save();
                }
                refresh();
                return true;
            }
        }
        if (mx >= panelX && mx < panelX + panelW && my >= gridY + 28 && my < contentBottom() - 68) {
            draggingPreview = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() != null) return super.mouseDragged(event, dx, dy); // offenes Popup hat Vorrang
        if (draggingPreview) {
            bigYaw += (float) dx * 2.5f;
            return true;
        }
        if (scroll.drag(event.y(), gridY + 3)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingPreview = false;
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY); // offenes Popup hat Vorrang
        scroll.scroll(scrollY);
        return true;
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("companions");
    }
}
