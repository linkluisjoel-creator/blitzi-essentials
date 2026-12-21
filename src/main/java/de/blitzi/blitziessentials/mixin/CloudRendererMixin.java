package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.sky.SkyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Custom Sky: eigene Wolkenfarbe. */
@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int blitzi$cloudColor(int color) {
        BlitziConfig.Sky cfg = BlitziConfig.get().sky;
        if (!cfg.customCloudColor || !SkyManager.active(Minecraft.getInstance().level)) return color;
        // Helligkeit (Tag/Nacht) von Vanilla übernehmen, Farbton aus den Einstellungen
        float lum = Math.max((color >> 16) & 255, Math.max((color >> 8) & 255, color & 255)) / 255f;
        int r = (int) (((cfg.cloudColor >> 16) & 255) * lum), g = (int) (((cfg.cloudColor >> 8) & 255) * lum), b = (int) ((cfg.cloudColor & 255) * lum);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
