package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.companions.CompanionRenderInfo;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Für Begleiter: Einfärben (Roter Panda, Phönix) und Ausblenden des Trägermodells
 * (beim Drachenbaby wird nur unser eigenes Modell gezeichnet).
 */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    private void blitzi$tint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        CompanionRenderInfo info = ((FabricRenderState) state).getData(CompanionRenderInfo.KEY);
        if (info != null && info.species().tint() != -1) {
            cir.setReturnValue(ARGB.multiply(cir.getReturnValue(), 0xFF000000 | info.species().tint()));
        }
    }

    @Inject(method = "isBodyVisible", at = @At("HEAD"), cancellable = true)
    private void blitzi$hideCarrier(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        CompanionRenderInfo info = ((FabricRenderState) state).getData(CompanionRenderInfo.KEY);
        if (info != null && info.species().customModel()) cir.setReturnValue(false);
    }
}
