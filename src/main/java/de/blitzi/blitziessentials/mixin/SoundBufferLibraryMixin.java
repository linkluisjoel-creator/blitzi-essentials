package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.hitsounds.FileSoundInstance;
import de.blitzi.blitziessentials.hitsounds.HitSoundPlayer;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.BufferedInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Eigene .ogg-Dateien (Treffer-Sounds) direkt aus dem Config-Ordner lesen. */
@Mixin(SoundBufferLibrary.class)
public abstract class SoundBufferLibraryMixin {

    @Inject(method = "getStream", at = @At("HEAD"), cancellable = true)
    private void blitzi$customStream(Identifier location, boolean looping, CallbackInfoReturnable<CompletableFuture<AudioStream>> cir) {
        if (!location.getNamespace().equals(FileSoundInstance.NAMESPACE)) return;
        // Pfad ist "sounds/<name>.ogg"
        String path = location.getPath();
        String key = path.substring(path.lastIndexOf('/') + 1).replaceFirst("\\.ogg$", "");
        Path file = HitSoundPlayer.fileFor(key);
        cir.setReturnValue(CompletableFuture.supplyAsync(() -> {
            try {
                if (file == null) throw new IllegalStateException("Sound-Datei fehlt: " + key);
                return (AudioStream) new JOrbisAudioStream(new BufferedInputStream(Files.newInputStream(file)));
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, Util.nonCriticalIoPool()));
    }
}
