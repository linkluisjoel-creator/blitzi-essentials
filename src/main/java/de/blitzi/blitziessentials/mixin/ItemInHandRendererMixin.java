package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.invis.InvisItems;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Invis Items: Beim Zeichnen des Items in der Hand (Ich-Sicht) wird der "Sammler" ausgetauscht,
 * der die Teile durchsichtig macht.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @ModifyVariable(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
            at = @At("HEAD"), argsOnly = true)
    private SubmitNodeCollector blitzi$invis(SubmitNodeCollector collector, LivingEntity entity, ItemStack stack, ItemDisplayContext context) {
        return InvisItems.wrap(collector, stack, context);
    }
}
