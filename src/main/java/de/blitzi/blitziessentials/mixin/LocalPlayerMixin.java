package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fängt das Droppen mit Q bzw. Strg+Q in der Spielwelt ab (ohne geöffnetes Inventar).
 * Minecraft ruft dafür LocalPlayer.drop(boolean ganzerStapel) auf.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void blitzi$onDrop(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (SlotLockHandler.shouldBlockWorldDrop(self.getInventory())) {
            // false = "nichts gedroppt" → Minecraft schwingt auch nicht den Arm
            cir.setReturnValue(false);
        }
    }
}
