package de.blitzi.blitziessentials.slotlock;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Untermenü "Slot Lock": Inventar-Raster zum Sperren/Entsperren von Slots, rechts daneben die Einstellungen.
 */
public class SlotLockScreen extends BlitziScreen {

    private static final int CELL = 20;
    private static final int SPACING = 2;
    private static final int STEP = CELL + SPACING;
    private static final int GRID_W = 9 * STEP - SPACING;
    private static final int GRID_H = 11 + 3 * STEP + 14 + CELL + 10;
    private static final int SIDE_W = 150;

    private int gridX, mainGridY, hotbarY;

    public SlotLockScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.slot_lock"), parent);
    }

    @Override
    protected void initContent() {
        BlitziConfig.SlotLock cfg = BlitziConfig.get().slotLock;

        boolean sideBySide = width >= GRID_W + SIDE_W + 40;
        int controlsH = 18 * 3 + 8 * 2;
        int blockH = sideBySide ? GRID_H : GRID_H + 10 + controlsH;
        int top = Math.max(contentTop() + 4, (contentTop() + contentBottom() - blockH) / 2);

        int totalW = sideBySide ? GRID_W + 16 + SIDE_W : GRID_W;
        gridX = (width - totalW) / 2;
        mainGridY = top + 11;
        hotbarY = mainGridY + 3 * STEP + 14;

        int cx = sideBySide ? gridX + GRID_W + 16 : gridX;
        int cw = sideBySide ? SIDE_W : GRID_W;
        int cy = sideBySide ? top + 11 + (GRID_H - 11 - controlsH) / 2 : top + GRID_H + 10;

        addRenderableWidget(new ToggleSwitch(cx, cy, cw, 18, Component.translatable("blitziessentials.slotlock.enabled"),
                () -> cfg.enabled, v -> {
                    cfg.enabled = v;
                    BlitziConfig.save();
                }));
        addRenderableWidget(RoundedSlider.ofInt(cx, cy + 26, cw, 18,
                BlitziConfig.SlotLock.MIN_DOUBLE_Q_MS, BlitziConfig.SlotLock.MAX_DOUBLE_Q_MS, 10, cfg.doubleQWindowMs,
                v -> Component.translatable("blitziessentials.slotlock.window", v),
                v -> {
                    cfg.doubleQWindowMs = v;
                    BlitziConfig.save();
                }));
        addRenderableWidget(new RoundedButton(cx, cy + 52, cw, 18, Component.translatable("blitziessentials.slotlock.unlock_all"), b -> {
            cfg.lockedSlots.clear();
            BlitziConfig.save();
        }).accent(Theme.RED).confirm(Component.translatable("blitziessentials.common.sure")));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawString(font, Component.translatable("blitziessentials.slotlock.inventory"), gridX, mainGridY - 11, col(Theme.TEXT_DIM), false);
        Component help = Component.translatable("blitziessentials.slotlock.help");
        g.drawString(font, help, gridX + GRID_W - font.width(help), mainGridY - 11, col(Theme.ACCENT), false);
        g.drawString(font, Component.translatable("blitziessentials.slotlock.hotbar"), gridX, hotbarY - 11, col(Theme.TEXT_DIM), false);

        int hovered = getSlotAt(mouseX, mouseY);
        for (int index = 0; index < 36; index++) {
            int[] pos = slotPosition(index);
            renderSlot(g, index, pos[0], pos[1], index == hovered);
        }

        if (hovered >= 0) {
            List<Component> lines = new ArrayList<>();
            lines.add(slotName(hovered).copy().withStyle(ChatFormatting.WHITE));
            boolean locked = BlitziConfig.get().slotLock.isLocked(hovered);
            lines.add(Component.translatable(locked ? "blitziessentials.slotlock.locked" : "blitziessentials.slotlock.unlocked")
                    .withStyle(locked ? ChatFormatting.GOLD : ChatFormatting.GRAY));
            ItemStack stack = getStack(hovered);
            if (!stack.isEmpty()) lines.add(stack.getHoverName().copy().withStyle(ChatFormatting.DARK_GRAY));
            g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }

    private void renderSlot(GuiGraphics g, int index, int x, int y, boolean hovered) {
        BlitziConfig.SlotLock cfg = BlitziConfig.get().slotLock;
        boolean locked = cfg.isLocked(index);
        int fill = locked ? Theme.SLOT_LOCKED : (hovered ? Theme.SLOT_HOVER : Theme.SLOT);
        int border = locked ? (cfg.enabled ? Theme.LOCK : Theme.TEXT_DISABLED) : (hovered ? Theme.ACCENT : Theme.BUTTON_BORDER);
        RenderUtil.roundedBox(g, x, y, CELL, CELL, 4, col(fill), col(border));
        if (locked) RenderUtil.roundedBox(g, x + 1, y + 1, CELL - 2, CELL - 2, 3, col(fill), col(border));

        ItemStack stack = getStack(index);
        if (!stack.isEmpty() && alpha() > 0.5f) {
            g.renderItem(stack, x + 2, y + 2);
            g.renderItemDecorations(font, stack, x + 2, y + 2);
        }
        // Schloss wird nach dem Item gezeichnet und liegt deshalb darüber
        if (locked) RenderUtil.lockIcon(g, x + CELL - 8, y + 1, col(cfg.enabled ? Theme.LOCK : Theme.TEXT_DISABLED));
        if (index < 9) {
            String n = String.valueOf(index + 1);
            g.drawString(font, n, x + (CELL - font.width(n)) / 2, y + CELL + 2, col(Theme.TEXT_DIM), false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        int index = getSlotAt(event.x(), event.y());
        if (index >= 0 && event.button() == 0) {
            BlitziConfig.get().slotLock.toggle(index);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private int[] slotPosition(int index) {
        if (index < 9) return new int[]{gridX + index * STEP, hotbarY};
        int i = index - 9;
        return new int[]{gridX + (i % 9) * STEP, mainGridY + (i / 9) * STEP};
    }

    private int getSlotAt(double mx, double my) {
        for (int index = 0; index < 36; index++) {
            int[] p = slotPosition(index);
            if (mx >= p[0] && mx < p[0] + CELL && my >= p[1] && my < p[1] + CELL) return index;
        }
        return -1;
    }

    private ItemStack getStack(int index) {
        if (minecraft == null || minecraft.player == null) return ItemStack.EMPTY;
        return minecraft.player.getInventory().getItem(index);
    }

    private static Component slotName(int index) {
        if (index < 9) return Component.translatable("blitziessentials.slotlock.slot_hotbar", index + 1);
        return Component.translatable("blitziessentials.slotlock.slot_main", index - 8);
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("slotLock");
    }
}
