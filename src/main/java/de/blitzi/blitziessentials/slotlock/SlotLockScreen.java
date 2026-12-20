package de.blitzi.blitziessentials.slotlock;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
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
 * Untermenü "Slot Lock".
 * Zeigt ein Raster wie das Spieler-Inventar. Ein Klick auf einen Slot sperrt/entsperrt ihn.
 */
public class SlotLockScreen extends BlitziScreen {

    /** Größe eines Slots und Abstand zwischen den Slots (in Pixeln). */
    private static final int CELL = 20;
    private static final int SPACING = 2;
    private static final int STEP = CELL + SPACING;
    private static final int GRID_WIDTH = 9 * STEP - SPACING;

    /** Positionen (werden in init() berechnet). */
    private int gridX;
    private int mainGridY;   // 3 Reihen normales Inventar (Slots 9–35)
    private int hotbarY;     // Hotbar (Slots 0–8)

    private RoundedButton toggleButton;

    public SlotLockScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.slotlock.title"), parent);
    }

    @Override
    protected void init() {
        BlitziConfig config = BlitziConfig.get();
        setPanelSize(240, 228);

        int contentX = panelX + 20;
        int contentW = panelWidth - 40;
        gridX = (width - GRID_WIDTH) / 2;

        // --- Schalter "Slot Lock an/aus" ---
        toggleButton = addRenderableWidget(new RoundedButton(contentX, panelY + 32, contentW, 18,
                toggleLabel(), b -> {
                    config.slotLockEnabled = !config.slotLockEnabled;
                    BlitziConfig.save();
                    b.setMessage(toggleLabel());
                }));

        // --- Raster-Positionen ---
        mainGridY = panelY + 66;
        hotbarY = mainGridY + 3 * STEP + 14;

        // --- Schieberegler für die Doppel-Q-Zeit ---
        addRenderableWidget(new RoundedSlider(contentX, panelY + 180, contentW, 18,
                BlitziConfig.MIN_DOUBLE_Q_MS, BlitziConfig.MAX_DOUBLE_Q_MS, 10, config.doubleQWindowMs,
                value -> Component.translatable("blitziessentials.slotlock.window", value),
                value -> {
                    config.doubleQWindowMs = value;
                    BlitziConfig.save();
                }));

        // --- Untere Buttons: "Alle entsperren" und "Zurück" ---
        int halfW = (contentW - 6) / 2;
        addRenderableWidget(new RoundedButton(contentX, panelY + 202, halfW, 18,
                Component.translatable("blitziessentials.slotlock.unlock_all"), b -> {
                    config.lockedSlots.clear();
                    BlitziConfig.save();
                }).accent(Theme.RED));
        addRenderableWidget(createBackButton(contentX + contentW - halfW, panelY + 202, halfW, 18));
    }

    /** Text für den An/Aus-Schalter, z. B. "Slot Lock: AN" (grün) oder "AUS" (rot). */
    private Component toggleLabel() {
        boolean on = BlitziConfig.get().slotLockEnabled;
        Component state = on
                ? Component.translatable("blitziessentials.common.on").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                : Component.translatable("blitziessentials.common.off").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
        return Component.translatable("blitziessentials.slotlock.toggle", state);
    }

    // ===================== Zeichnen =====================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick); // Buttons & Slider
        renderTitle(g, title, panelY + 8, 1.5f);

        // Überschriften über den Rastern (+ kurzer Hilfetext rechtsbündig)
        g.drawString(font, Component.translatable("blitziessentials.slotlock.inventory"), gridX, mainGridY - 11, Theme.TEXT_DIM, false);
        Component help = Component.translatable("blitziessentials.slotlock.help");
        g.drawString(font, help, gridX + GRID_WIDTH - font.width(help), mainGridY - 11, Theme.ACCENT, false);
        g.drawString(font, Component.translatable("blitziessentials.slotlock.hotbar"), gridX, hotbarY - 11, Theme.TEXT_DIM, false);

        int hovered = getSlotAt(mouseX, mouseY);

        // Alle 36 Slots zeichnen
        for (int index = 0; index < 36; index++) {
            int[] pos = slotPosition(index);
            renderSlot(g, index, pos[0], pos[1], index == hovered);
        }

        // Tooltip für den Slot unter der Maus
        if (hovered >= 0) {
            List<Component> lines = new ArrayList<>();
            lines.add(slotName(hovered).copy().withStyle(ChatFormatting.WHITE));
            boolean locked = BlitziConfig.get().isLocked(hovered);
            lines.add(Component.translatable(locked ? "blitziessentials.slotlock.locked" : "blitziessentials.slotlock.unlocked")
                    .withStyle(locked ? ChatFormatting.GOLD : ChatFormatting.GRAY));
            ItemStack stack = getStack(hovered);
            if (!stack.isEmpty()) {
                lines.add(stack.getHoverName().copy().withStyle(ChatFormatting.DARK_GRAY));
            }
            g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }

    private void renderSlot(GuiGraphics g, int index, int x, int y, boolean hovered) {
        boolean locked = BlitziConfig.get().isLocked(index);
        boolean enabled = BlitziConfig.get().slotLockEnabled;

        // Hintergrund und Rahmen: gesperrte Slots bekommen einen orangen Rahmen
        int fill = locked ? Theme.SLOT_LOCKED : (hovered ? Theme.SLOT_HOVER : Theme.SLOT);
        int border = locked ? (enabled ? Theme.LOCK : Theme.TEXT_DISABLED)
                : (hovered ? Theme.ACCENT : Theme.BUTTON_BORDER);
        RenderUtil.roundedBox(g, x, y, CELL, CELL, 4, fill, border);
        if (locked) {
            // doppelter Rahmen, damit gesperrte Slots deutlich auffallen
            RenderUtil.roundedBox(g, x + 1, y + 1, CELL - 2, CELL - 2, 3, fill, border);
        }

        // Item aus dem echten Inventar anzeigen
        ItemStack stack = getStack(index);
        if (!stack.isEmpty()) {
            g.renderItem(stack, x + 2, y + 2);
            g.renderItemDecorations(font, stack, x + 2, y + 2);
        }

        // Schloss-Symbol oben rechts
        if (locked) {
            g.nextStratum(); // über dem Item zeichnen
            RenderUtil.lockIcon(g, x + CELL - 8, y + 1, enabled ? Theme.LOCK : Theme.TEXT_DISABLED);
        }

        // Hotbar-Nummern 1–9 unter den Hotbar-Slots
        if (index < 9) {
            String number = String.valueOf(index + 1);
            g.drawString(font, number, x + (CELL - font.width(number)) / 2, y + CELL + 2, Theme.TEXT_DIM, false);
        }
    }

    // ===================== Maus =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = getSlotAt(event.x(), event.y());
        if (index >= 0 && event.button() == 0) {
            BlitziConfig.get().toggleLocked(index);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    // ===================== Hilfsmethoden =====================

    /** Bildschirmposition eines Slots (Inventar-Index 0–35). */
    private int[] slotPosition(int index) {
        if (index < 9) {
            // Hotbar
            return new int[]{gridX + index * STEP, hotbarY};
        }
        // Normales Inventar: Index 9 ist oben links, 35 unten rechts
        int i = index - 9;
        return new int[]{gridX + (i % 9) * STEP, mainGridY + (i / 9) * STEP};
    }

    /** Gibt den Inventar-Index unter der Maus zurück, oder -1. */
    private int getSlotAt(double mouseX, double mouseY) {
        for (int index = 0; index < 36; index++) {
            int[] pos = slotPosition(index);
            if (mouseX >= pos[0] && mouseX < pos[0] + CELL && mouseY >= pos[1] && mouseY < pos[1] + CELL) {
                return index;
            }
        }
        return -1;
    }

    private ItemStack getStack(int index) {
        if (minecraft == null || minecraft.player == null) return ItemStack.EMPTY;
        return minecraft.player.getInventory().getItem(index);
    }

    private static Component slotName(int index) {
        if (index < 9) {
            return Component.translatable("blitziessentials.slotlock.slot_hotbar", index + 1);
        }
        return Component.translatable("blitziessentials.slotlock.slot_main", index - 8);
    }
}
