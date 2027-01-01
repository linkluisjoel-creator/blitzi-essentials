package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.itemdisplay.ItemDisplayLogic;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Items am Boden: Glow-Umriss (Item Glow).
 * Beim Kopieren der Daten in den RenderState setzen wir die Umriss-Farbe –
 * aber nur, wenn man das Item wirklich sieht (sonst würde der Umriss durch Wände leuchten).
 */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {


    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void blitzi$extract(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
        ItemStack stack = entity.getItem();
        int glow = ItemDisplayLogic.glowColor(stack);
        if (glow >= 0 && ItemDisplayLogic.visible(entity, partialTick)) {
            // Umriss-Farbe setzen (ARGB, voll deckend) → Minecraft zeichnet den Glow-Umriss
            state.outlineColor = 0xFF000000 | glow;
        }
    }
}
