package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.hitcolor.HitColorController;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hit Color: eigene Treffer-Farbe, Dauer und Umriss für getroffene Wesen. */
@Mixin(LivingEntityRenderer.class)
public abstract class HitColorMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void blitzi$hitExtract(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        // Alte Daten vom letzten Bild löschen (Render-Zustände werden wiederverwendet)
        ((FabricRenderState) state).setData(HitColorController.GROUP, null);
        boolean preview = HitColorController.previewGroup != null;
        if (!HitColorController.active() && !preview) return;
        HitColorController.Group group = preview ? HitColorController.previewGroup : HitColorController.groupOf(entity);
        BlitziConfig.HitTarget t = HitColorController.target(group);
        if (!t.enabled && !preview) return;
        boolean hit = preview ? System.currentTimeMillis() < HitColorController.previewUntil : HitColorController.isHit(entity, t);
        state.hasRedOverlay = hit;
        ((FabricRenderState) state).setData(HitColorController.GROUP, group);
        ((FabricRenderState) state).setData(HitColorController.HEALTH, entity.getMaxHealth() > 0 ? entity.getHealth() / entity.getMaxHealth() : 1f);
        if (hit && t.outline) state.outlineColor = 0xFF000000 | (HitColorController.colorOf(group) & 0xFFFFFF);
    }

    @Inject(method = "getOverlayCoords", at = @At("HEAD"), cancellable = true)
    private static void blitzi$hitOverlay(LivingEntityRenderState state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {
        if (!state.hasRedOverlay) return;
        HitColorController.Group group = ((FabricRenderState) state).getData(HitColorController.GROUP);
        if (group == null) return;
        Float health = ((FabricRenderState) state).getData(HitColorController.HEALTH);
        int row = HitColorController.rowFor(group, health == null ? 1f : health);
        cir.setReturnValue(OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), row));
    }
}
