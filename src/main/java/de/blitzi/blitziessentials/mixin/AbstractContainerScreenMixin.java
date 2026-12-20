package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fängt Klicks in allen Inventar-Fenstern ab (Spieler-Inventar, Truhen, Öfen, …).
 *
 * slotClicked(...) wird bei JEDER Aktion aufgerufen:
 *  - Q / Strg+Q über einem Slot      → ClickType.THROW
 *  - Klick außerhalb des Fensters     → slot == null
 *  - normales Verschieben, Shift-Klick, Zifferntasten → andere ClickTypes (werden NICHT blockiert)
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void blitzi$beforeSlotClicked(@Nullable Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (SlotLockHandler.beforeSlotClick(self.getMenu(), slot, type)) {
            ci.cancel(); // Klick abbrechen → kein Drop
        }
    }

    @Inject(method = "slotClicked", at = @At("RETURN"))
    private void blitzi$afterSlotClicked(@Nullable Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        SlotLockHandler.afterSlotClick(self.getMenu(), slot, type);
    }
}
