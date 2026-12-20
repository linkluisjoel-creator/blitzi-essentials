package de.blitzi.blitziessentials.kits;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Vorschau eines Kits im Inventar-Layout: links Rüstung + Zweithand, rechts Inventar und Hotbar.
 * Ist man in einer Welt, zeigen die Rahmen, was im eigenen Inventar schon stimmt.
 */
public class KitPreviewScreen extends BlitziScreen {

    private static final int CELL = 20;
    private static final int STEP = 22;

    private final Kit kit;
    private int gridX, gridY, armorX;

    public KitPreviewScreen(@Nullable Screen parent, Kit kit) {
        super(Component.translatable("blitziessentials.kits.preview_title", kit.name), parent);
        this.kit = kit;
    }

    @Override
    protected void initContent() {
        // Spalten: Zweithand | Rüstung | Inventar
        int totalW = STEP + 4 + STEP + 10 + 9 * STEP;
        int totalH = 3 * STEP + 8 + STEP;
        armorX = (width - totalW) / 2 + STEP + 4;
        gridX = armorX + STEP + 10;
        gridY = Math.max(contentTop() + 14, (contentTop() + contentBottom() - totalH) / 2);
    }

    /** Position eines Kit-Slots (0–40) auf dem Bildschirm. */
    private int[] pos(int slot) {
        if (slot < 9) return new int[]{gridX + slot * STEP, gridY + 3 * STEP + 8};
        if (slot < 36) {
            int i = slot - 9;
            return new int[]{gridX + (i % 9) * STEP, gridY + (i / 9) * STEP};
        }
        if (slot < 40) return new int[]{armorX, gridY + (39 - slot) * STEP + (slot == 36 ? 8 : 0)}; // Helm oben, Schuhe auf Hotbar-Höhe
        return new int[]{armorX - STEP - 4, gridY + 3 * STEP + 8}; // Zweithand links neben den Schuhen
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        int hovered = -1;
        for (int slot = 0; slot < Kit.SLOT_COUNT; slot++) {
            int[] p = pos(slot);
            KitItem item = kit.slots.get(slot);
            boolean hov = mouseX >= p[0] && mouseX < p[0] + CELL && mouseY >= p[1] && mouseY < p[1] + CELL;
            if (hov) hovered = slot;

            int border = Theme.BUTTON_BORDER;
            if (item != null && minecraft.player != null) {
                border = switch (KitManager.compare(item, minecraft.player.getInventory().getItem(slot))) {
                    case CORRECT -> Theme.GREEN;
                    case WRONG_ENCHANTS -> Theme.ORANGE;
                    case WRONG_ITEM -> Theme.RED;
                    default -> Theme.BUTTON_BORDER;
                };
            }
            if (hov) border = Theme.ACCENT;
            RenderUtil.roundedBox(g, p[0], p[1], CELL, CELL, 4, col(slot >= 36 ? 0xFF262033 : Theme.SLOT), col(border));
            if (item != null && a > 0.5f) {
                ItemStack stack = KitManager.toStack(item);
                g.renderItem(stack, p[0] + 2, p[1] + 2);
                g.renderItemDecorations(font, stack, p[0] + 2, p[1] + 2, item.count > 1 ? String.valueOf(item.count) : null);
            }
        }

        g.drawString(font, Component.translatable("blitziessentials.kits.preview_info", kit.slots.size()), gridX, gridY - 12, col(Theme.TEXT_DIM), false);

        if (hovered >= 0) {
            KitItem item = kit.slots.get(hovered);
            if (item != null) {
                ItemStack actual = minecraft.player != null ? minecraft.player.getInventory().getItem(hovered) : ItemStack.EMPTY;
                KitManager.Status status = minecraft.player != null ? KitManager.compare(item, actual) : KitManager.Status.NONE;
                g.setComponentTooltipForNextFrame(font, KitOverlay.tooltipLines(kit, item, actual, status), mouseX, mouseY);
            }
        }
    }
}
