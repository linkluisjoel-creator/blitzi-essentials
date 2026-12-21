package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fullbright.FullbrightController;
import de.blitzi.blitziessentials.sky.SkyManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Custom Sky: Nebelfarbe an den Himmel anpassen (nur an der Luft). Fullbright: Nebel aufhellen. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void blitzi$skyFog(Camera camera, float partial, ClientLevel level, int renderDistance, float darken,
                               CallbackInfoReturnable<Vector4f> cir) {
        BlitziConfig.Sky cfg = BlitziConfig.get().sky;
        if (!cfg.fogMatch || camera.getFluidInCamera() != FogType.NONE || !SkyManager.active(level)) return;
        int c = SkyManager.fogColor(level);
        if (c < 0) return;
        Vector4f v = cir.getReturnValue();
        float rain = SkyManager.isOverworldLike(level) ? 1f - level.getRainLevel(partial) * 0.45f : 1f;
        float k = cfg.brightness * rain;
        float t = 0.85f;
        v.x = v.x + (Math.min(1, ((c >> 16) & 255) / 255f * k) - v.x) * t;
        v.y = v.y + (Math.min(1, ((c >> 8) & 255) / 255f * k) - v.y) * t;
        v.z = v.z + (Math.min(1, (c & 255) / 255f * k) - v.z) * t;
    }

    @Inject(method = "computeFogColor", at = @At("RETURN"))
    private void blitzi$fullbrightFog(Camera camera, float partial, ClientLevel level, int renderDistance, float darken,
                                      CallbackInfoReturnable<Vector4f> cir) {
        float s = FullbrightController.strength();
        if (s <= 0 || camera.getFluidInCamera() == FogType.LAVA) return;
        // wie bei Nachtsicht: Farbe gleichmäßig hochskalieren, bis ein Kanal 1 erreicht (dunkle Nacht -> heller Nebel)
        Vector4f v = cir.getReturnValue();
        float max = Math.max(v.x, Math.max(v.y, v.z));
        if (max <= 0.001f) {
            v.x = v.y = v.z = 0.6f * s;
            return;
        }
        float k = 1f + (1f / max - 1f) * s * 0.85f;
        v.x = Math.min(1, v.x * k);
        v.y = Math.min(1, v.y * k);
        v.z = Math.min(1, v.z * k);
    }
}
