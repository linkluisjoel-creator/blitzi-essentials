package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fx.FxCrack;
import de.blitzi.blitziessentials.fx.FxLightning;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxRing;
import de.blitzi.blitziessentials.fx.ScreenFx;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Mace-Effekt bei einem Smash-Treffer (Schlag aus der Luft). */
public final class MaceEffect {
    private MaceEffect() {}

    public static BlitziConfig.EffectSettings settings() {
        return BlitziConfig.get().effects.mace;
    }

    /**
     * Spielt den Effekt ab.
     *
     * @param target Position des getroffenen Ziels (Füße)
     * @param force  true = auch wenn der Effekt ausgeschaltet ist (Vorschau)
     */
    public static void play(Vec3 target, boolean force) {
        BlitziConfig.EffectSettings s = settings();
        if (!force && (!s.enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked())) return;
        ClientLevel level = EffectUtil.level();
        if (level == null) return;
        Vec3 ground = findGround(level, target);
        int color = s.color;

        EffectUtil.sound(s, ground, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.2f, 0.8f);

        if (part(s, "shockwave", force)) {
            FxManager.add(new FxRing(() -> ground, 18, 5.5f, 0.7f, color));
            FxManager.add(new FxRing(() -> ground, 26, 3.5f, 0.35f, EffectUtil.lighten(color, 0.5f)));
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
                EffectUtil.particle(ParticleTypes.CLOUD, ground.add(dir.scale(0.5)).add(0, 0.1, 0), dir.scale(0.45).add(0, 0.02, 0));
            }
        }
        if (part(s, "crack", force)) {
            FxManager.add(new FxCrack(ground, color, 3.5f));
            // Blockpartikel des Untergrunds springen hoch
            BlockState state = level.getBlockState(BlockPos.containing(ground).below());
            if (state.isAir()) state = Blocks.STONE.defaultBlockState();
            BlockParticleOption block = new BlockParticleOption(ParticleTypes.BLOCK, state);
            for (int i = 0; i < 60; i++) {
                double a = EffectUtil.RANDOM.nextDouble() * Math.PI * 2, r = EffectUtil.RANDOM.nextDouble() * 3;
                Vec3 p = ground.add(Math.cos(a) * r, 0.1, Math.sin(a) * r);
                EffectUtil.particle(block, p, new Vec3(0, 0.3 + EffectUtil.RANDOM.nextDouble() * 0.4, 0));
            }
            EffectUtil.burst(ParticleTypes.DUST_PLUME, ground.add(0, 0.2, 0), 15, 0.1);
        }
        if (part(s, "lightning", force)) {
            FxManager.add(new FxLightning(ground, color, 10));
            EffectUtil.sound(s, ground, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.2f);
            EffectUtil.burst(ParticleTypes.ELECTRIC_SPARK, ground.add(0, 0.5, 0), 30, 0.4);
        }
        // Zusätzliche Mace-Effekte (ein eigenes 3D-Effekt-Set)
        float fall = force || net.minecraft.client.Minecraft.getInstance().player == null ? 10f
                : (float) Math.max(2.0, net.minecraft.client.Minecraft.getInstance().player.fallDistance);
        for (var e : s.parts.entrySet()) {
            if (e.getKey().startsWith("x_") && part(s, e.getKey(), force)) {
                de.blitzi.blitziessentials.effects.pro.ProMace.play(e.getKey().substring(2), ground, fall, 1.8f, color);
            }
        }
        if (part(s, "flash", force)) {
            ScreenFx.flash(color, 350);
            ScreenFx.shake(BlitziConfig.get().effects.maceShake, 450);
        }
    }

    private static boolean part(BlitziConfig.EffectSettings s, String id, boolean force) {
        return force ? s.parts.getOrDefault(id, true) : s.part(id);
    }

    /** Sucht den Boden unter einer Position (max. 6 Blöcke tief). */
    static Vec3 findGround(ClientLevel level, Vec3 pos) {
        BlockPos p = BlockPos.containing(pos);
        for (int i = 0; i < 6; i++) {
            if (!level.getBlockState(p.below()).isAir()) return new Vec3(pos.x, p.getY(), pos.z);
            p = p.below();
        }
        return pos;
    }
}
