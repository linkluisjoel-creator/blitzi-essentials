package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.zoom.ZoomController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom: Mausrad ändert die Zoom-Stärke statt den Hotbar-Slot. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void blitzi$zoomScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (Minecraft.getInstance().screen == null && ZoomController.onScroll(yOffset)) ci.cancel();
    }
}
