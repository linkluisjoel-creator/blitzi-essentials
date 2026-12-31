package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.antielytra.AntiElytraFeature;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Anti Elytra: bricht den Rechtsklick auf einen Rüstungsständer mit Elytra ab, bevor er zum Server geht. */
@Mixin(MultiPlayerGameMode.class)
public class AntiElytraMixin {

    @Inject(method = "interactAt", at = @At("HEAD"), cancellable = true)
    private void blitzi$antiElytraAt(Player player, Entity entity, EntityHitResult hit, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (AntiElytraFeature.blocks(player, entity, hand)) cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void blitzi$antiElytra(Player player, Entity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (AntiElytraFeature.blocks(player, entity, hand)) cir.setReturnValue(InteractionResult.FAIL);
    }
}
