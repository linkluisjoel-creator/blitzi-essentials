package de.blitzi.blitziessentials.mixin;

import com.mojang.blaze3d.platform.Window;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * UI-Größe der Blitzi-Menüs: Ist ein Blitzi-Menü offen und die Größe ≠ 100 %, wird die Mausposition
 * passend umgerechnet – so stimmen Klicks, Ziehen, Hover und Tooltips mit dem vergrößerten Bild überein.
 */
@Mixin(MouseHandler.class)
public class MouseHandlerScaleMixin {

    private static float blitzi$scale() {
        return Minecraft.getInstance().screen instanceof BlitziScreen ? BlitziScreen.uiScale() : 1f;
    }

    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true)
    private static void blitzi$scaleX(Window window, double pos, CallbackInfoReturnable<Double> cir) {
        float s = blitzi$scale();
        if (s != 1f) cir.setReturnValue(cir.getReturnValue() / s);
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true)
    private static void blitzi$scaleY(Window window, double pos, CallbackInfoReturnable<Double> cir) {
        float s = blitzi$scale();
        if (s != 1f) cir.setReturnValue(cir.getReturnValue() / s);
    }
}
