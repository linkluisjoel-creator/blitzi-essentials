package de.blitzi.blitziessentials.slotlock;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.mixin.SlotWrapperAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Die eigentliche Logik von Slot Lock.
 * Die Mixins rufen diese Methoden auf und brechen den Drop ab, wenn nötig.
 */
public final class SlotLockHandler {
    private SlotLockHandler() {}

    // ----- Zustand für Doppel-Q -----
    private static long lastQTime = 0;
    private static int lastQSlot = -1;

    // ----- Zustand für "Item am Mauszeiger stammt aus einem gesperrten Slot" -----
    private static boolean carriedFromLocked = false;
    private static ItemStack carriedBefore = ItemStack.EMPTY;
    private static boolean carriedFromLockedBefore = false;

    // =====================================================================
    // Q in der Spielwelt (ohne geöffnetes Inventar)
    // =====================================================================

    /** @return true, wenn das Droppen des ausgewählten Hotbar-Items verhindert werden soll. */
    public static boolean shouldBlockWorldDrop(Inventory inventory) {
        BlitziConfig.SlotLock config = BlitziConfig.get().slotLock;
        if (!config.enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return false;

        int selected = inventory.getSelectedSlot();
        if (config.isLocked(selected) && !inventory.getItem(selected).isEmpty()) {
            showActionBar(Component.translatable("blitziessentials.slotlock.blocked"));
            return true;
        }
        return false;
    }

    // =====================================================================
    // Klicks im Inventar
    // =====================================================================

    /**
     * Wird VOR jedem Klick im Inventar aufgerufen.
     *
     * @return true = Klick abbrechen (Item wird nicht gedroppt)
     */
    public static boolean beforeSlotClick(AbstractContainerMenu menu, @Nullable Slot slot, ClickType type) {
        if (!de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return false; // ohne gültigen Key gesperrt
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            carriedFromLocked = false;
        }
        // Zustand merken, um nach dem Klick zu sehen, was sich geändert hat
        carriedBefore = carried.copy();
        carriedFromLockedBefore = carriedFromLocked;

        BlitziConfig.SlotLock config = BlitziConfig.get().slotLock;
        if (!config.enabled) return false;

        // --- Fall 1: Q / Strg+Q über einem Slot (ClickType.THROW) ---
        if (type == ClickType.THROW && slot != null && slot.hasItem()) {
            int index = getLockedIndex(slot);
            if (index >= 0) {
                return !handleDoubleQ(index);
            }
            return false;
        }

        // --- Fall 2: Klick außerhalb des Fensters mit einem Item am Mauszeiger ---
        // (slot == null bedeutet: es wurde neben das Inventar geklickt)
        if (slot == null && type != ClickType.QUICK_CRAFT && !carried.isEmpty() && carriedFromLocked) {
            showHint(Component.translatable("blitziessentials.slotlock.blocked_carried"), 0xFFFF5555);
            return true;
        }

        return false;
    }

    /**
     * Wird NACH einem (nicht abgebrochenen) Klick aufgerufen.
     * Merkt sich, ob das Item am Mauszeiger aus einem gesperrten Slot kommt –
     * damit man es nicht durch "Aufnehmen und neben das Fenster klicken" droppen kann.
     */
    public static void afterSlotClick(AbstractContainerMenu menu, @Nullable Slot slot, ClickType type) {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            carriedFromLocked = false;
            return;
        }
        if (type != ClickType.PICKUP || slot == null) {
            return; // andere Klickarten ändern die Herkunft nicht
        }

        if (getLockedIndex(slot) >= 0) {
            // Item wurde aus einem gesperrten Slot aufgenommen
            carriedFromLocked = true;
        } else {
            // Klick auf einen normalen Slot: Schutz bleibt nur, wenn noch derselbe Item-Stapel
            // am Mauszeiger hängt (z. B. nach dem Ablegen eines einzelnen Items mit Rechtsklick)
            carriedFromLocked = carriedFromLockedBefore && ItemStack.isSameItemSameComponents(carried, carriedBefore);
        }
    }

    /** Beim Schließen/Öffnen eines Inventars alles zurücksetzen. */
    public static void reset() {
        carriedFromLocked = false;
        carriedBefore = ItemStack.EMPTY;
        lastQSlot = -1;
    }

    // =====================================================================
    // Doppel-Q
    // =====================================================================

    /**
     * @return true, wenn dies der zweite Q-Druck innerhalb des Zeitfensters war (→ Droppen erlauben)
     */
    private static boolean handleDoubleQ(int index) {
        long now = System.currentTimeMillis();
        int window = BlitziConfig.get().slotLock.doubleQWindowMs;

        if (lastQSlot == index && now - lastQTime <= window) {
            // Zweiter Druck rechtzeitig → droppen erlauben
            lastQSlot = -1;
            SlotLockHintRenderer.clear();
            return true;
        }

        // Erster Druck → merken und Hinweis anzeigen
        lastQSlot = index;
        lastQTime = now;
        Component key = Minecraft.getInstance().options.keyDrop.getTranslatedKeyMessage();
        // Hinweis etwas länger zeigen als das Zeitfenster, mindestens aber 1 Sekunde
        SlotLockHintRenderer.show(Component.translatable("blitziessentials.slotlock.press_again", key),
                0xFFFFC21A, Math.max(window, 1000));
        return false;
    }

    // =====================================================================
    // Hilfsmethoden
    // =====================================================================

    /**
     * Prüft, ob ein Slot ein gesperrter Spieler-Inventar-Slot ist.
     *
     * @return Inventar-Index (0–35), wenn gesperrt – sonst -1
     */
    public static int getLockedIndex(Slot slot) {
        // Im Kreativ-Inventar sind die Slots "verpackt" (SlotWrapper) → echten Slot auspacken
        if (slot instanceof SlotWrapperAccessor wrapper) {
            slot = wrapper.blitzi$getTarget();
        }
        // Nur Slots des eigenen Spieler-Inventars (nicht Truhen usw.)
        if (!(slot.container instanceof Inventory)) return -1;

        int index = slot.getContainerSlot();
        if (index < 0 || index > 35) return -1; // Rüstung und Zweithand sind nicht sperrbar
        return BlitziConfig.get().slotLock.isLocked(index) ? index : -1;
    }

    private static void showHint(Component text, int color) {
        SlotLockHintRenderer.show(text, color, 1500);
    }

    /** Hilft anderen Funktionen (z. B. Kits): Inventar-Index eines Spieler-Slots, sonst -1. */
    public static int playerInventoryIndex(Slot slot) {
        if (slot instanceof SlotWrapperAccessor wrapper) {
            slot = wrapper.blitzi$getTarget();
        }
        if (!(slot.container instanceof Inventory)) return -1;
        return slot.getContainerSlot();
    }

    private static void showActionBar(Component text) {
        Minecraft.getInstance().gui.setOverlayMessage(text, false);
    }
}
