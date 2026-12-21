package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.lang.BlitziLang;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nachdem Minecraft seine Sprache (neu) geladen hat, wieder unsere Sprach-Hülle darumlegen. */
@Mixin(LanguageManager.class)
public class LanguageManagerMixin {
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void blitzi$wrapLanguage(ResourceManager manager, CallbackInfo ci) {
        BlitziLang.install();
    }
}
