package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.hud.CpsTracker;
import de.blitzi.blitziessentials.zoom.ZoomController;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom: Mausrad ändert die Zoom-Stärke statt den Hotbar-Slot. HUD: Klicks für den CPS-Zähler. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void blitzi$zoomScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (Minecraft.getInstance().screen == null && ZoomController.onScroll(yOffset)) ci.cancel();
    }

    @Inject(method = "onButton", at = @At("HEAD"))
    private void blitzi$cps(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (action == 1 && Minecraft.getInstance().screen == null) CpsTracker.click(info.button());
    }
}
