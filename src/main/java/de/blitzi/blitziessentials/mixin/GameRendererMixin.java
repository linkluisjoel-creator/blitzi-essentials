package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.zoom.ZoomController;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom: Sichtfeld verkleinern und optional die Hand ausblenden. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blitzi$zoomFov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting) return; // nur das Welt-Sichtfeld, nicht das der Hand
        ZoomController.update();
        float d = ZoomController.fovDivisor();
        if (d != 1f) cir.setReturnValue(cir.getReturnValue() / d);
    }

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void blitzi$hideHand(float partialTick, boolean sleeping, Matrix4f projection, CallbackInfo ci) {
        if (ZoomController.active() && BlitziConfig.get().zoom.hideHand) ci.cancel();
    }
}
