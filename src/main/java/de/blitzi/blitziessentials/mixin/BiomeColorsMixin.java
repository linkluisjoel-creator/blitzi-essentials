package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.colors.WinterWorld;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Winterwelt: Gras und Blätter werden schneeweiß bzw. bereift (nur bei mir). */
@Mixin(BiomeColors.class)
public class BiomeColorsMixin {

    @Inject(method = "getAverageGrassColor", at = @At("HEAD"), cancellable = true)
    private static void blitzi$snowGrass(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (WinterWorld.active()) cir.setReturnValue(WinterWorld.SNOW);
    }

    @Inject(method = "getAverageFoliageColor", at = @At("HEAD"), cancellable = true)
    private static void blitzi$frostLeaves(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (WinterWorld.active()) cir.setReturnValue(WinterWorld.FROST);
    }

    @Inject(method = "getAverageDryFoliageColor", at = @At("HEAD"), cancellable = true)
    private static void blitzi$frostDry(BlockAndTintGetter level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (WinterWorld.active()) cir.setReturnValue(WinterWorld.FROST);
    }
}
