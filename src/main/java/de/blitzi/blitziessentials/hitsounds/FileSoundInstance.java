package de.blitzi.blitziessentials.hitsounds;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;

/**
 * Spielt eine eigene .ogg-Datei aus config/blitziessentials/sounds ab.
 * Minecraft kennt die Datei nicht – darum bauen wir den "Sound" selbst und lesen die Datei
 * im SoundBufferLibraryMixin direkt von der Festplatte.
 */
public class FileSoundInstance extends AbstractSoundInstance {

    public static final String NAMESPACE = "blitzi_custom";

    public FileSoundInstance(String key, float volume, float pitch) {
        super(Identifier.fromNamespaceAndPath(NAMESPACE, key), SoundSource.MASTER, SoundInstance.createUnseededRandom());
        this.volume = volume;
        this.pitch = pitch;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        // stream = true: die Datei wird beim Abspielen gelesen (siehe SoundBufferLibraryMixin)
        this.sound = new Sound(identifier, ConstantFloat.of(1f), ConstantFloat.of(1f), 1, Sound.Type.FILE, true, false, 16);
        WeighedSoundEvents events = new WeighedSoundEvents(identifier, null);
        events.addSound(sound);
        return events;
    }
}
