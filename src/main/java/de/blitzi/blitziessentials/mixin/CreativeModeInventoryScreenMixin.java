package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Das Kreativ-Inventar überschreibt slotClicked(...) komplett.
 * Deshalb braucht es einen eigenen Mixin mit derselben Logik wie im normalen Inventar.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void blitzi$beforeSlotClicked(@Nullable Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        if (SlotLockHandler.beforeSlotClick(self.getMenu(), slot, type)) {
            ci.cancel();
        }
    }

    @Inject(method = "slotClicked", at = @At("RETURN"))
    private void blitzi$afterSlotClicked(@Nullable Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        SlotLockHandler.afterSlotClick(self.getMenu(), slot, type);
    }
}
