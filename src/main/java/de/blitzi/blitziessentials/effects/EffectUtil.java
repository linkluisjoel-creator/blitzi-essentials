package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Kleine Helfer für Sounds und Partikel der Effekte. */
public final class EffectUtil {
    private EffectUtil() {}

    public static final RandomSource RANDOM = RandomSource.create();

    public static ClientLevel level() {
        return Minecraft.getInstance().level;
    }

    /** Spielt einen Sound nur für mich, mit der Lautstärke des Effekts. */
    public static void sound(BlitziConfig.EffectSettings s, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        ClientLevel level = level();
        if (level == null || s.volume <= 0.001f) return;
        level.playLocalSound(pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, volume * s.volume, pitch, false);
    }

    public static void particle(ParticleOptions type, Vec3 pos, Vec3 vel) {
        ClientLevel level = level();
        if (level != null) level.addParticle(type, true, true, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
    }

    /** Partikel-Explosion in alle Richtungen. */
    public static void burst(ParticleOptions type, Vec3 pos, int count, double speed) {
        for (int i = 0; i < count; i++) {
            Vec3 dir = new Vec3(RANDOM.nextGaussian(), RANDOM.nextGaussian(), RANDOM.nextGaussian()).normalize();
            particle(type, pos, dir.scale(speed * (0.5 + RANDOM.nextDouble())));
        }
    }

    public static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(rgb & 0xFFFFFF, size);
    }

    /** Position 5 Blöcke vor mir auf Bodenhöhe (für die Vorschau). */
    public static Vec3 previewPos() {
        Player p = Minecraft.getInstance().player;
        if (p == null) return Vec3.ZERO;
        Vec3 look = p.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1e-4) flat = new Vec3(0, 0, 1);
        return p.position().add(flat.normalize().scale(5));
    }

    public static int darken(int rgb, float f) {
        int r = (int) (((rgb >> 16) & 0xFF) * f), g = (int) (((rgb >> 8) & 0xFF) * f), b = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (g << 8) | b;
    }

    public static int lighten(int rgb, float f) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        r += (int) ((255 - r) * f);
        g += (int) ((255 - g) * f);
        b += (int) ((255 - b) * f);
        return (r << 16) | (g << 8) | b;
    }
}
