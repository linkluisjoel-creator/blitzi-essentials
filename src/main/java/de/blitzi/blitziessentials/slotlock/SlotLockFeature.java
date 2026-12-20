package de.blitzi.blitziessentials.slotlock;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Slot Lock": registriert die Kachel. Die eigentliche Logik steckt in
 * {@link SlotLockHandler} und den Mixins.
 */
public class SlotLockFeature implements BlitziFeature {

    @Override
    public String id() {
        return "slot_lock";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.slot_lock"),
                Component.translatable("blitziessentials.tile.slot_lock.desc"),
                () -> new ItemStack(Items.ELYTRA), Theme.ORANGE, SlotLockScreen::new));
    }
}
