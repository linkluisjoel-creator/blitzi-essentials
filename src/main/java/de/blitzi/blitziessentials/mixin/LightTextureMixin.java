package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.fullbright.FullbrightController;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fullbright über die Lightmap: Das "Grundlicht" (AmbientLightFactor) wird Richtung 1 angehoben
 * und die Grundlicht-Farbe Richtung Weiß – so wird jeder Lichtwert heller, ohne Effekte oder Gamma.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    @Shadow private boolean updateLightTexture;

    private float blitzi$strength;

    @Inject(method = "updateLightTexture", at = @At("HEAD"))
    private void blitzi$fade(float partialTick, CallbackInfo ci) {
        // während des Überblendens jedes Bild neu berechnen (sonst nur 20x pro Sekunde)
        if (FullbrightController.fading()) updateLightTexture = true;
        if (updateLightTexture) blitzi$strength = FullbrightController.update();
    }

    /** 1. Wert im Lightmap-Puffer: AmbientLightFactor. */
    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 0))
    private float blitzi$ambient(float ambient) {
        float s = blitzi$strength;
        return s <= 0 ? ambient : ambient + (1f - ambient) * s;
    }

    /** 2. Vec3: AmbientColor (Farbe des Grundlichts) → Richtung Weiß. */
    @ModifyArg(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 1))
    private Vector3fc blitzi$ambientColor(Vector3fc color) {
        float s = blitzi$strength;
        if (s <= 0) return color;
        return new Vector3f(color).lerp(new Vector3f(1f, 1f, 1f), s);
    }
}
