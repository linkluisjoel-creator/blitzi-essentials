package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.emotes.EmotePlayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Emotes: nach der normalen Animation die Emote-Pose auf das eigene Spielermodell legen. */
@Mixin(PlayerModel.class)
public abstract class EmoteModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void blitzi$emote(AvatarRenderState state, CallbackInfo ci) {
        EmotePlayer.apply((PlayerModel) (Object) this, state);
    }
}
