package de.blitzi.blitziessentials.hitsounds;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** Spielt Treffer-Sounds ab (eingebaut, Vanilla oder eigene .ogg-Dateien). */
public final class HitSoundPlayer {
    private HitSoundPlayer() {}

    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("sounds");

    /** Eingebaute Sounds in der Reihenfolge im Menü. */
    public static final List<String> BUILTIN = List.of("off", "ding", "pling", "click", "bell", "bass", "laser", "coin", "pop", "jingle", "snow", "vanilla");

    /** Eigene Dateien: Schlüssel (nur Kleinbuchstaben, für Minecraft) → Datei. */
    private static final Map<String, Path> FILES = new LinkedHashMap<>();
    private static long lastPlay;

    /** Liest den Sound-Ordner neu ein. Gibt die Anzahl der gefundenen Dateien zurück. */
    public static int reload() {
        FILES.clear();
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> s = Files.list(DIR)) {
                for (Path p : s.sorted().toList()) {
                    String name = p.getFileName().toString();
                    if (!name.toLowerCase(Locale.ROOT).endsWith(".ogg")) continue;
                    String key = name.substring(0, name.length() - 4).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
                    FILES.put(key, p);
                }
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("Sound-Ordner konnte nicht gelesen werden", e);
        }
        return FILES.size();
    }

    /** Datei zu einem Schlüssel (für den SoundBufferLibraryMixin). */
    @Nullable
    public static Path fileFor(String key) {
        return FILES.get(key);
    }

    /** Alle Auswahl-Möglichkeiten: eingebaute + "file:<name>". */
    public static List<String> options() {
        List<String> l = new ArrayList<>(BUILTIN);
        for (String k : FILES.keySet()) l.add("file:" + k);
        return l;
    }

    /** Ein Ereignis ist passiert (hit, crit, kill …). */
    public static void fire(String event) {
        BlitziConfig.HitSounds cfg = BlitziConfig.get().hitSounds;
        if (!cfg.enabled || !LicenseManager.unlocked()) return;
        BlitziConfig.SoundSetting s = cfg.get(event);
        if (s.sound.equals("off")) return;
        long now = System.currentTimeMillis();
        if (now - lastPlay < cfg.minGapMs) return;
        lastPlay = now;
        play(event, s.sound, s.volume, s.pitch);
    }

    /** Spielt einen Sound sofort (auch für die Vorschau im Menü). */
    public static void play(String event, String sound, float volume, float pitch) {
        if (sound.equals("off") || volume <= 0) return;
        SoundInstance inst;
        if (sound.startsWith("file:")) {
            String key = sound.substring(5);
            if (!FILES.containsKey(key)) return;
            inst = new FileSoundInstance(key, volume, pitch);
        } else {
            SoundEvent ev = builtin(sound, event);
            if (ev == null) return;
            inst = new OwnSimpleSound(ev, volume, pitch * basePitch(sound));
        }
        try {
            Minecraft.getInstance().getSoundManager().play(inst);
        } catch (Throwable t) {
            // ein Sound darf nie das Spiel abstürzen lassen
        }
    }

    private static float basePitch(String sound) {
        return switch (sound) {
            case "pling" -> 1.5f;
            case "laser" -> 2.0f;
            case "bass" -> 0.8f;
            case "jingle" -> 1.7f;
            case "snow" -> 1.3f;
            default -> 1f;
        };
    }

    @Nullable
    private static SoundEvent builtin(String sound, String event) {
        return switch (sound) {
            case "ding" -> SoundEvents.ARROW_HIT_PLAYER;
            case "pling" -> SoundEvents.NOTE_BLOCK_PLING.value();
            case "click" -> SoundEvents.UI_BUTTON_CLICK.value();
            case "bell" -> SoundEvents.BELL_BLOCK;
            case "bass" -> SoundEvents.NOTE_BLOCK_BASEDRUM.value();
            case "laser" -> SoundEvents.NOTE_BLOCK_BIT.value();
            case "coin" -> SoundEvents.EXPERIENCE_ORB_PICKUP;
            case "pop" -> SoundEvents.ITEM_PICKUP;
            case "jingle" -> SoundEvents.NOTE_BLOCK_CHIME.value();
            case "snow" -> SoundEvents.SNOW_BREAK;
            case "vanilla" -> switch (event) {
                case "crit" -> SoundEvents.PLAYER_ATTACK_CRIT;
                case "kill" -> SoundEvents.PLAYER_LEVELUP;
                case "enemy_totem", "own_totem" -> SoundEvents.TOTEM_USE;
                case "shield_break" -> SoundEvents.SHIELD_BREAK.value();
                case "hurt" -> SoundEvents.PLAYER_HURT;
                default -> SoundEvents.PLAYER_ATTACK_STRONG;
            };
            default -> null;
        };
    }

    /** Markiert eigene Sounds, damit "Vanilla-Schlag stumm" sie nicht mit stummschaltet. */
    public static final class OwnSimpleSound extends net.minecraft.client.resources.sounds.SimpleSoundInstance {
        // Werte direkt übergeben: getVolume()/getPitch() einer noch nicht geladenen Instanz würden abstürzen
        OwnSimpleSound(SoundEvent ev, float volume, float pitch) {
            super(ev.location(), net.minecraft.sounds.SoundSource.UI, volume, pitch, SoundInstance.createUnseededRandom(),
                    false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        }
    }

    /** Ist das ein normaler Schlag-Sound von Minecraft? */
    public static boolean isVanillaHit(SoundInstance inst) {
        if (inst instanceof OwnSimpleSound) return false;
        String path = inst.getIdentifier().getPath();
        return path.startsWith("entity.player.attack.");
    }
}
