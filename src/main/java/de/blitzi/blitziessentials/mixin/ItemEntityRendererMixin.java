package de.blitzi.blitziessentials.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.blitzi.blitziessentials.itemdisplay.ItemDisplayLogic;
import de.blitzi.blitziessentials.itemsize.ItemSizeRender;
import de.blitzi.blitziessentials.itemsize.ItemSizes;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Items am Boden: Größe, Höhe und Schweben (Item-Größe) sowie Glow-Umriss (Item Glow).
 *
 * Minecraft 1.21.11 rendert in zwei Schritten:
 *  1. extractRenderState: Daten vom Entity in einen "RenderState" kopieren
 *  2. submit: aus dem RenderState zeichnen
 * Wir merken uns im 1. Schritt die Größe und setzen die Umriss-Farbe,
 * im 2. Schritt skalieren wir die Zeichen-Matrix.
 */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {


    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void blitzi$extract(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
        ItemStack stack = entity.getItem();
        ((FabricRenderState) state).setData(ItemSizeRender.SCALE, ItemSizes.scale(stack));
        ((FabricRenderState) state).setData(ItemSizeRender.OFFSET, ItemSizes.offset(stack));
        // "Schweben/Drehen" aus: Vanilla berechnet Auf-und-Ab und Drehung aus ageInTicks → auf 0 festhalten
        if (!ItemSizes.spin(stack)) state.ageInTicks = 0f;

        int glow = ItemDisplayLogic.glowColor(stack);
        if (glow >= 0) {
            // Umriss-Farbe setzen (ARGB, voll deckend) → Minecraft zeichnet den Glow-Umriss
            state.outlineColor = 0xFF000000 | glow;
        }
    }

    /** Direkt nach dem ersten pushPose() in submit(...) die Größe anwenden. */
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0))
    private void blitzi$scale(ItemEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                              CameraRenderState camera, CallbackInfo ci) {
        Float offset = ((FabricRenderState) state).getData(ItemSizeRender.OFFSET);
        if (offset != null && offset != 0f) {
            poseStack.translate(0f, offset, 0f);
        }
        // Skaliert wird um den Fußpunkt des Items: es bleibt auf dem Boden, der Glow-Umriss wächst automatisch mit
        Float scale = ((FabricRenderState) state).getData(ItemSizeRender.SCALE);
        if (scale != null && scale != 1f) {
            poseStack.scale(scale, scale, scale);
        }
    }
}
