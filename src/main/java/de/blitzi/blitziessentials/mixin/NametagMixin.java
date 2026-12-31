package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.nametag.NametagStyles;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nametag: ersetzt das eigene Namensschild durch den gewählten Stil (nur für einen selbst sichtbar). */
@Mixin(AvatarRenderer.class)
public class NametagMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void blitzi$nametag(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || entity != mc.player) return;
        BlitziConfig.Nametag c = BlitziConfig.get().nametag;
        if (!c.enabled) return;
        NametagStyles.NStyle st = NametagStyles.byId(c.style);
        if (st == null) return;
        if (state.nameTag == null) {
            // eigenes Schild ist normal versteckt: in F5 zeigen, wenn gewünscht
            if (!c.showOwn || mc.options.getCameraType() == CameraType.FIRST_PERSON || entity.isInvisible()) return;
            state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
            if (state.nameTagAttachment == null) return;
        }
        state.nameTag = NametagStyles.build(entity.getName().getString(), st);
    }
}
