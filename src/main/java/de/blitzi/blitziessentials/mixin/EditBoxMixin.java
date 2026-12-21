package de.blitzi.blitziessentials.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import de.blitzi.blitziessentials.gui.widget.BlitziTextField;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Blitzi-Textfelder: eigener, abgerundeter Hintergrund statt des Vanilla-Rahmens. */
@Mixin(EditBox.class)
public abstract class EditBoxMixin {

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void blitzi$background(GuiGraphics g, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h) {
        if ((Object) this instanceof BlitziTextField field) {
            field.drawBackground(g);
        } else {
            g.blitSprite(pipeline, sprite, x, y, w, h);
        }
    }
}
