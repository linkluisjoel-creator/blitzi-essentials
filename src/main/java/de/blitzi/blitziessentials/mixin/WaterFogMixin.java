package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fullbright.FullbrightController;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fullbright: bessere Sicht unter Wasser (Nebel weiter weg). */
@Mixin(WaterFogEnvironment.class)
public abstract class WaterFogMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void blitzi$clearWater(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker delta, CallbackInfo ci) {
        float s = FullbrightController.strength();
        if (s <= 0 || !BlitziConfig.get().fullbright.underwater) return;
        float far = Math.max(fog.environmentalEnd, Math.min(renderDistance, 160f));
        fog.environmentalEnd = fog.environmentalEnd + (far - fog.environmentalEnd) * s;
        fog.environmentalStart = Math.min(fog.environmentalStart, -8f);
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }
}
