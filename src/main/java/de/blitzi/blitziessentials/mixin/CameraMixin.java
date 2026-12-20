package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.fx.ScreenFx;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kamerawackeln (z. B. beim Mace-Einschlag): verdreht die Kamera nach dem Einrichten ein wenig. */
@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    public abstract float yRot();

    @Shadow
    public abstract float xRot();

    @Inject(method = "setup", at = @At("TAIL"))
    private void blitzi$shake(Level level, Entity entity, boolean detached, boolean mirror, float partialTick, CallbackInfo ci) {
        float[] o = ScreenFx.shakeOffset();
        if (o[0] != 0 || o[1] != 0) {
            setRotation(yRot() + o[0], xRot() + o[1]);
        }
    }
}
