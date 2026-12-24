package de.blitzi.blitziessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.blitzi.blitziessentials.effects.pro.ProKill;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Blitze, die nur als Kill-Effekt erscheinen, bleiben stumm (kein Donner). */
@Mixin(LightningBolt.class)
public class LightningBoltSilentMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private void blitzi$silent(Level level, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch,
                               boolean distance, Operation<Void> original) {
        if (!ProKill.SILENT.contains((Object) this)) original.call(level, x, y, z, sound, source, volume, pitch, distance);
    }
}
