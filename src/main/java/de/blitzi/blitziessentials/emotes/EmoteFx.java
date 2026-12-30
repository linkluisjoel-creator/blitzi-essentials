package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.effects.EffectUtil;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxText;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Kleine Partikel-Helfer für Emotes (am eigenen Spieler). */
final class EmoteFx {
    private EmoteFx() {}

    private static boolean ok() {
        return Minecraft.getInstance().player != null && de.blitzi.blitziessentials.config.BlitziConfig.get().emotes.particles;
    }

    private static Vec3 pos() {
        return Minecraft.getInstance().player.position();
    }

    static void around(ParticleOptions o, double r) {
        if (!ok()) return;
        double a = EffectUtil.RANDOM.nextDouble() * Math.PI * 2;
        EffectUtil.particle(o, pos().add(Math.cos(a) * r, 0.3 + EffectUtil.RANDOM.nextDouble() * 1.6, Math.sin(a) * r), new Vec3(0, 0.02, 0));
    }

    static void above(ParticleOptions o) {
        if (!ok()) return;
        EffectUtil.particle(o, pos().add(EffectUtil.RANDOM.nextGaussian() * 0.25, 2.25, EffectUtil.RANDOM.nextGaussian() * 0.25), new Vec3(0, 0.05, 0));
    }

    static void burst(ParticleOptions o, int n) {
        if (!ok()) return;
        EffectUtil.burst(o, pos().add(0, 1.2, 0), n, 0.3);
    }

    /** Vor dem Gesicht (in Blickrichtung). */
    static void front(ParticleOptions o, int n) {
        if (!ok()) return;
        var p = Minecraft.getInstance().player;
        Vec3 f = Vec3.directionFromRotation(0, p.yBodyRot);
        for (int i = 0; i < n; i++)
            EffectUtil.particle(o, pos().add(f.scale(0.8 + i * 0.4)).add(0, 1.7 + i * 0.15, 0), f.scale(0.05));
    }

    static void tears() {
        if (!ok()) return;
        var p = Minecraft.getInstance().player;
        Vec3 f = Vec3.directionFromRotation(0, p.yBodyRot);
        Vec3 side = new Vec3(-f.z, 0, f.x).scale(0.15 * (EffectUtil.RANDOM.nextBoolean() ? 1 : -1));
        EffectUtil.particle(ParticleTypes.FALLING_WATER, pos().add(f.scale(0.32)).add(side).add(0, 1.55, 0), Vec3.ZERO);
    }

    static void text(String s, int rgb) {
        if (!ok()) return;
        Component c = Component.literal(s).withStyle(Style.EMPTY.withBold(true));
        Vec3 base = pos().add(0.3, 2.0, 0);
        FxManager.add(new FxText(() -> base, c, rgb, 40, 0.04f, 0.9f, false));
    }

    static void firework() {
        if (!ok()) return;
        Vec3 p = pos();
        FireworkExplosion boom = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL,
                IntList.of(0xFFD45A, 0xFF4D5E, 0x4DA3FF), IntList.of(0xFFFFFF), false, true);
        var level = Minecraft.getInstance().level;
        if (level != null) level.createFireworks(p.x, p.y + 3, p.z, 0, 0, 0, List.of(boom));
    }
}
