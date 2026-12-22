package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.colors.SnowTopModel;
import de.blitzi.blitziessentials.colors.WinterWorld;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.IdentityHashMap;
import java.util.Map;

/** Winterwelt: Grasblöcke (und Podsol/Myzel) werden verschneit gezeichnet – oben echte Schnee-Textur. */
@Mixin(BlockRenderDispatcher.class)
public class BlockRenderDispatcherMixin {
    @Shadow @Final private BlockModelShaper blockModelShaper;

    private final Map<BlockState, SnowTopModel> blitzi$cache = new IdentityHashMap<>();

    @Inject(method = "getBlockModel", at = @At("HEAD"), cancellable = true)
    private void blitzi$snowy(BlockState state, CallbackInfoReturnable<BlockStateModel> cir) {
        if (!WinterWorld.active()) return;
        BlockState snowy = WinterWorld.snowy(state);
        if (snowy == state) return;
        BlockStateModel base = blockModelShaper.getBlockModel(snowy);
        BlockStateModel snow = blockModelShaper.getBlockModel(Blocks.SNOW_BLOCK.defaultBlockState());
        synchronized (blitzi$cache) {
            SnowTopModel m = blitzi$cache.get(state);
            // nach einem Ressourcen-Neuladen sind die Modelle neu → Cache auffrischen
            if (m == null || m.base() != base || m.snow() != snow) {
                m = new SnowTopModel(base, snow);
                blitzi$cache.put(state, m);
            }
            cir.setReturnValue(m);
        }
    }
}
