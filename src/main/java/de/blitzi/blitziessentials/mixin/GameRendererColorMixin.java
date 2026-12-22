package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.colors.ColorGrade;
import net.minecraft.client.DeltaTracker;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Farbfilter nach der Welt, aber vor HUD und Menüs anwenden. */
@Mixin(GameRenderer.class)
public class GameRendererColorMixin {
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V", shift = At.Shift.AFTER))
    private void blitzi$colorGrade(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        ColorGrade.apply(resourcePool);
    }
}
