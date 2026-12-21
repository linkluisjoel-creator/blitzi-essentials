package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Unschärfe-Stärke im Blitzi-Menü (Design → Effekte), unabhängig von Minecrafts eigener Einstellung. */
@Mixin(Options.class)
public class OptionsBlurMixin {
    @Inject(method = "getMenuBackgroundBlurriness", at = @At("HEAD"), cancellable = true)
    private void blitzi$blur(CallbackInfoReturnable<Integer> cir) {
        var design = BlitziConfig.get().design;
        if (design.blur && !BlitziConfig.get().general.performanceMode && Minecraft.getInstance().screen instanceof BlitziScreen) cir.setReturnValue(design.blurStrength);
    }
}
