package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.zoom.ZoomController;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Zoom: Mausbewegung meines Spielers beim Zoomen verlangsamen. */
@Mixin(Entity.class)
public abstract class EntityTurnMixin {

    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double blitzi$slowYaw(double value) {
        return isMe() ? value * ZoomController.sensitivityFactor() : value;
    }

    @ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private double blitzi$slowPitch(double value) {
        return isMe() ? value * ZoomController.sensitivityFactor() : value;
    }

    private boolean isMe() {
        return (Object) this == Minecraft.getInstance().player;
    }
}
