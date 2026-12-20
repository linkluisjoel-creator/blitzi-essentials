package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.hitsounds.HitSoundPlayer;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Treffer-Sounds: normalen Schlag-Sound von Minecraft optional stummschalten. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void blitzi$muteVanillaHit(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        BlitziConfig.HitSounds cfg = BlitziConfig.get().hitSounds;
        if (cfg.enabled && cfg.muteVanillaHit && LicenseManager.unlocked() && HitSoundPlayer.isVanillaHit(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }
}
