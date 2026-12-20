package de.blitzi.blitziessentials.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor für die (nicht öffentliche) Klasse CreativeModeInventoryScreen.SlotWrapper.
 * Damit kommen wir an den "echten" Inventar-Slot, der im Kreativ-Inventar verpackt ist.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public interface SlotWrapperAccessor {

    @Accessor("target")
    Slot blitzi$getTarget();
}
