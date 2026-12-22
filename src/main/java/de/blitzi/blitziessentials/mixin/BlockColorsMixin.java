package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.colors.WinterWorld;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Winterwelt: alle Blätter (auch Birke/Fichte mit fester Farbe) bekommen Raureif. */
@Mixin(BlockColors.class)
public class BlockColorsMixin {

    @Inject(method = "getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I",
            at = @At("HEAD"), cancellable = true)
    private void blitzi$frost(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tint, CallbackInfoReturnable<Integer> cir) {
        if (level != null && WinterWorld.active() && state.is(BlockTags.LEAVES)) cir.setReturnValue(WinterWorld.FROST);
    }
}
