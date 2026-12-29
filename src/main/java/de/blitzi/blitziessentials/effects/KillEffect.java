package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fx.FxCubes;
import de.blitzi.blitziessentials.fx.FxEmitter;
import de.blitzi.blitziessentials.fx.FxHead;
import de.blitzi.blitziessentials.fx.FxLightning;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxRing;
import de.blitzi.blitziessentials.fx.FxText;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Kill-Effekte: wenn ein Spieler stirbt, den ich zuletzt getroffen habe. */
public final class KillEffect {
    private KillEffect() {}

    public static BlitziConfig.EffectSettings settings() {
        return BlitziConfig.get().effects.kill;
    }

    /** Ein Kill wurde erkannt. */
    public static void onKill(Player victim) {
        EffectEvents.fireKill(victim);
        TotemEffect.resetCounter(victim);
        if (!settings().enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return;
        play(victim.position(), victim instanceof AbstractClientPlayer acp ? acp.getSkin().body().texturePath() : null, false);
    }

    /**
     * @param pos  Fußposition des Opfers
     * @param skin Skin des Opfers (für den schwebenden Kopf), darf null sein
     */
    public static void play(Vec3 pos, Identifier skin, boolean force) {
        BlitziConfig.EffectSettings s = settings();
        ClientLevel level = EffectUtil.level();
        if (level == null) return;
        int color = s.color;

        // Alle eingeschalteten Bestandteile sammeln; im Zufallsmodus nur einen davon zeigen
        List<String> parts = new ArrayList<>();
        s.parts.forEach((id, on) -> {
            if (on) parts.add(id);
        });
        if (parts.isEmpty()) return;
        if (BlitziConfig.get().effects.killRandom) {
            String pick = parts.get(EffectUtil.RANDOM.nextInt(parts.size()));
            parts.clear();
            parts.add(pick);
        }

        Vec3 center = pos.add(0, 1, 0);
        for (String part : parts) {
            if (part.startsWith("x_")) {
                // Zusätzliche Kill-Effekte (ein eigenes 3D-Effekt-Set)
                de.blitzi.blitziessentials.effects.pro.ProKill.play(part.substring(2), pos, skin, false, color);
                continue;
            }
            switch (part) {
                case "shockwave" -> {
                    FxManager.add(new FxRing(() -> pos, 20, 6f, 0.8f, color));
                    FxManager.add(new FxRing(() -> pos, 28, 4f, 0.3f, 0xFFFFFF));
                    EffectUtil.sound(s, pos, SoundEvents.GENERIC_EXPLODE.value(), 0.5f, 1.4f);
                }
                case "text67" -> {
                    Component text = Component.literal("67").withStyle(Style.EMPTY.withBold(true));
                    FxManager.add(new FxText(() -> pos.add(0, 2.2, 0), text, color, 70, 0.12f, 2.5f, true));
                    EffectUtil.sound(s, pos, SoundEvents.PLAYER_LEVELUP, 0.6f, 1.5f);
                }
                case "lightning" -> {
                    FxManager.add(new FxLightning(pos, color, 12));
                    EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4f, 1.3f);
                    EffectUtil.burst(ParticleTypes.ELECTRIC_SPARK, center, 30, 0.4);
                }
                case "firework" -> {
                    FireworkExplosion boom = new FireworkExplosion(FireworkExplosion.Shape.LARGE_BALL,
                            IntList.of(color, EffectUtil.lighten(color, 0.5f)), IntList.of(0xFFFFFF), true, true);
                    level.createFireworks(pos.x, pos.y + 2.5, pos.z, 0, 0, 0, List.of(boom));
                    // Der Feuerwerks-Sound kommt von Minecraft selbst
                }
                case "souls" -> {
                    FxManager.add(new FxEmitter(40, age -> {
                        if (age % 2 == 0) {
                            Vec3 p = pos.add(EffectUtil.RANDOM.nextGaussian() * 0.4, 0.2 + age * 0.05, EffectUtil.RANDOM.nextGaussian() * 0.4);
                            EffectUtil.particle(ParticleTypes.SOUL, p, new Vec3(0, 0.08, 0));
                            EffectUtil.particle(ParticleTypes.SCULK_SOUL, p, new Vec3(0, 0.05, 0));
                        }
                    }));
                    EffectUtil.sound(s, pos, SoundEvents.SOUL_ESCAPE.value(), 1.5f, 0.8f);
                }
                case "decay" -> {
                    int[] colors = {color, EffectUtil.darken(color, 0.6f), EffectUtil.lighten(color, 0.4f), 0xC58C6B, 0x3B2A1A, 0x2E5AAC};
                    FxManager.add(new FxCubes(pos, 70, colors, 45));
                    EffectUtil.sound(s, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 0.6f);
                }
                case "head" -> {
                    if (skin != null) FxManager.add(new FxHead(pos.add(0, 2.4, 0), skin, 70));
                }
                case "sakura" -> sakura(s, pos, center);
                case "blackhole" -> blackHole(s, pos, center, color);
                case "strike" -> strike(s, pos, center, color);
                case "nova" -> nova(s, pos, center, color);
                case "tornado" -> tornado(s, pos, color);
                case "pillar" -> pillar(s, pos, color);
                case "slash" -> slash(s, center, color);
                case "ice" -> {
                    EffectUtil.burst(ParticleTypes.SNOWFLAKE, center, 90, 0.45);
                    EffectUtil.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), center, 70, 0.6);
                    EffectUtil.burst(ParticleTypes.END_ROD, center, 15, 0.2);
                    FxManager.add(new FxRing(() -> pos, 18, 4f, 0.6f, 0xBFE9FF));
                    EffectUtil.sound(s, pos, SoundEvents.GLASS_BREAK, 1f, 0.8f);
                    EffectUtil.sound(s, pos, SoundEvents.POWDER_SNOW_BREAK, 1f, 1f);
                }
                case "confetti" -> confetti(s, pos, color);
                case "gifts" -> XmasFx.gifts(s, pos);
                case "tree" -> XmasFx.tree(s, pos, false);
                case "ko" -> {
                    Component text = Component.literal("K.O.").withStyle(Style.EMPTY.withBold(true));
                    FxManager.add(new FxText(() -> pos.add(0, 2.3, 0), text, color, 60, 0.1f, 2.2f, true));
                    EffectUtil.burst(ParticleTypes.CRIT, center, 25, 0.5);
                    EffectUtil.sound(s, pos, SoundEvents.ANVIL_LAND, 0.5f, 1.6f);
                }
                default -> KillFxNeu.play(part, s, pos);
            }
        }
    }

    /** Konfetti-Kanone: bunte Schnipsel fliegen auf, verteilen sich und fallen langsam (selbst animiert). */
    private static void confetti(BlitziConfig.EffectSettings s, Vec3 pos, int color) {
        int[] palette = {0xFF4D5E, 0xFFC21A, 0x3DDC84, 0x4DA3FF, 0xB46CFF, 0xFF6FB5, color};
        int n = 70;
        Vec3[] vel = new Vec3[n];
        for (int i = 0; i < n; i++) {
            vel[i] = new Vec3(EffectUtil.RANDOM.nextGaussian() * 0.12, 0.35 + EffectUtil.RANDOM.nextDouble() * 0.2, EffectUtil.RANDOM.nextGaussian() * 0.12);
        }
        Vec3 start = pos.add(0, 1.2, 0);
        FxManager.add(new FxEmitter(32, age -> {
            if (age % 2 != 0) return;
            for (int i = 0; i < n; i++) {
                double t = age;
                // Wurfbahn mit Luftwiderstand und Schwerkraft
                double drag = (1 - Math.pow(0.9, t)) / 0.1;
                Vec3 p = start.add(vel[i].x * drag, vel[i].y * drag - 0.012 * t * t * 0.5, vel[i].z * drag);
                EffectUtil.particle(EffectUtil.dust(palette[i % palette.length], 1.1f), p, Vec3.ZERO);
            }
        }));
        EffectUtil.sound(s, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.8f, 1.2f);
        EffectUtil.sound(s, pos, SoundEvents.PLAYER_LEVELUP, 0.4f, 1.8f);
    }

    /** Kirschblüten-Explosion: Blüten fliegen auf und rieseln danach sanft herunter. */
    private static void sakura(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        FxManager.add(new FxRing(() -> pos, 22, 5f, 0.6f, 0xFF8FC8));
        for (int i = 0; i < 40; i++) EffectUtil.particle(EffectUtil.dust(i % 2 == 0 ? 0xFFB7DA : 0xFF6FB5, 1.3f), center,
                new Vec3(EffectUtil.RANDOM.nextGaussian() * 0.2, 0.15 + EffectUtil.RANDOM.nextDouble() * 0.25, EffectUtil.RANDOM.nextGaussian() * 0.2));
        FxManager.add(new FxEmitter(50, age -> {
            for (int i = 0; i < 2; i++) {
                Vec3 p = pos.add(EffectUtil.RANDOM.nextGaussian() * 1.3, 2.5 + EffectUtil.RANDOM.nextDouble(), EffectUtil.RANDOM.nextGaussian() * 1.3);
                EffectUtil.particle(ParticleTypes.CHERRY_LEAVES, p, Vec3.ZERO);
            }
        }));
        EffectUtil.sound(s, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, 1f, 1.4f);
        EffectUtil.sound(s, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.7f, 1.6f);
    }

    /** Schwarzes Loch: eine schwarze Kugel mit leuchtender Scheibe saugt alles ein, fällt zusammen, dann ein Knall. */
    private static void blackHole(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center, int color) {
        int life = 46;
        Vec3 c = center.add(0, 0.4, 0);
        FxManager.add(new de.blitzi.blitziessentials.fx.FxBlackHole(c, color, life, 1.3f));
        EffectUtil.sound(s, pos, SoundEvents.ENDERMAN_TELEPORT, 0.9f, 0.5f);
        EffectUtil.sound(s, pos, SoundEvents.BEACON_DEACTIVATE, 1f, 0.6f);
        FxManager.add(new FxEmitter(life + 2, age -> {
            if (age < life - 8) {
                // Teilchen spiralförmig in die Mitte ziehen
                for (int i = 0; i < 4; i++) {
                    double ang = EffectUtil.RANDOM.nextDouble() * Math.PI * 2;
                    double r = 2.4 + EffectUtil.RANDOM.nextDouble() * 0.8;
                    Vec3 p = c.add(Math.cos(ang) * r, EffectUtil.RANDOM.nextGaussian() * 0.35, Math.sin(ang) * r);
                    Vec3 in = c.subtract(p).scale(0.09);
                    Vec3 swirl = new Vec3(-Math.sin(ang), 0, Math.cos(ang)).scale(0.09);
                    EffectUtil.particle(i % 2 == 0 ? ParticleTypes.REVERSE_PORTAL : EffectUtil.dust(color, 0.9f), p, in.add(swirl));
                }
            } else if (age == life - 1) {
                FxManager.add(new de.blitzi.blitziessentials.fx.FxNova(c, color, 18));
                FxManager.add(new FxRing(() -> pos, 18, 5f, 0.6f, color));
                EffectUtil.burst(ParticleTypes.END_ROD, c, 30, 0.35);
                EffectUtil.sound(s, pos, SoundEvents.GENERIC_EXPLODE.value(), 0.5f, 1.8f);
            }
        }));
    }

    /** Blitzi-Einschlag: Zielkreis, dann ein riesiger Blitz mit Nachzucken, Lichtblitz, Wackeln und Brandstern. */
    private static void strike(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center, int color) {
        FxManager.add(new de.blitzi.blitziessentials.fx.FxStrike(pos, color, 70));
        EffectUtil.sound(s, pos, SoundEvents.BEACON_POWER_SELECT, 0.8f, 1.8f);
        int hit = de.blitzi.blitziessentials.fx.FxStrike.CHARGE;
        FxManager.add(new FxEmitter(hit + 12, age -> {
            if (age < hit && age % 2 == 0) {
                // Funken sammeln sich am Ziel
                Vec3 p = pos.add(EffectUtil.RANDOM.nextGaussian() * 1.2, 0.1, EffectUtil.RANDOM.nextGaussian() * 1.2);
                EffectUtil.particle(ParticleTypes.ELECTRIC_SPARK, p, pos.subtract(p).scale(0.15));
            }
            if (age == hit) {
                de.blitzi.blitziessentials.fx.ScreenFx.flash(0xFFFFFF, 260);
                de.blitzi.blitziessentials.fx.ScreenFx.shake(0.35f, 350);
                FxManager.add(new FxRing(() -> pos, 16, 5.5f, 0.7f, color));
                FxManager.add(new FxRing(() -> pos, 24, 3.5f, 0.35f, 0xFFFFFF));
                EffectUtil.burst(ParticleTypes.ELECTRIC_SPARK, center, 60, 0.7);
                EffectUtil.burst(ParticleTypes.END_ROD, center, 20, 0.4);
                EffectUtil.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), pos.add(0, 0.2, 0), 40, 0.5);
                EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7f, 1.1f);
                EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, 1f, 0.9f);
            }
            if (age == hit + 4 || age == hit + 9) EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.6f, 1.4f);
            if (age > hit && age % 2 == 0) EffectUtil.particle(ParticleTypes.SMOKE, pos.add(EffectUtil.RANDOM.nextGaussian() * 0.5, 0.1, EffectUtil.RANDOM.nextGaussian() * 0.5), new Vec3(0, 0.05, 0));
        }));
    }

    /** Supernova: heller Kern mit Lichtstrahlen und sich ausdehnender Lichthülle. */
    private static void nova(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center, int color) {
        FxManager.add(new de.blitzi.blitziessentials.fx.FxNova(center.add(0, 0.3, 0), color, 30));
        FxManager.add(new FxRing(() -> pos, 22, 5f, 0.5f, color));
        EffectUtil.burst(EffectUtil.dust(EffectUtil.lighten(color, 0.4f), 1.2f), center, 40, 0.6);
        EffectUtil.burst(ParticleTypes.END_ROD, center, 25, 0.3);
        EffectUtil.sound(s, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 1f, 1.6f);
        EffectUtil.sound(s, pos, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.7f, 0.8f);
    }

    /** Wirbelsturm: eine Spirale aus Wind dreht sich nach oben. */
    private static void tornado(BlitziConfig.EffectSettings s, Vec3 pos, int color) {
        EffectUtil.sound(s, pos, SoundEvents.ENDER_DRAGON_FLAP, 0.9f, 1.3f);
        FxManager.add(new FxEmitter(45, age -> {
            for (int k = 0; k < 3; k++) {
                double h = ((age + k * 6) % 18) / 18.0 * 3.2;
                double ang = age * 0.55 + k * 2.094;
                double r = 0.25 + h * 0.38;
                Vec3 p = pos.add(Math.cos(ang) * r, h, Math.sin(ang) * r);
                EffectUtil.particle(k == 0 ? EffectUtil.dust(color, 1.2f) : EffectUtil.dust(0xF2F6FF, 1f), p, Vec3.ZERO);
                if (age % 4 == 0) EffectUtil.particle(ParticleTypes.CLOUD, p, new Vec3(0, 0.02, 0));
            }
        }));
    }

    /** Lichtsäule: ein Strahl schießt in den Himmel. */
    private static void pillar(BlitziConfig.EffectSettings s, Vec3 pos, int color) {
        FxManager.add(new FxRing(() -> pos, 24, 3f, 0.5f, color));
        EffectUtil.sound(s, pos, SoundEvents.BEACON_ACTIVATE, 1f, 1.5f);
        FxManager.add(new FxEmitter(30, age -> {
            for (int i = 0; i < 5; i++) {
                double h = age * 0.35 + i * 0.25;
                Vec3 p = pos.add(EffectUtil.RANDOM.nextGaussian() * 0.12, h, EffectUtil.RANDOM.nextGaussian() * 0.12);
                EffectUtil.particle(ParticleTypes.END_ROD, p, new Vec3(0, 0.25, 0));
                EffectUtil.particle(EffectUtil.dust(color, 1.6f), p, Vec3.ZERO);
            }
        }));
    }

    /** Schwerthieb: zwei schnelle Schnitte in X-Form, zu mir gedreht. */
    private static void slash(BlitziConfig.EffectSettings s, Vec3 center, int color) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        Vec3 look = mc.player != null ? mc.player.getLookAngle() : new Vec3(0, 0, 1);
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 r = right;
        FxManager.add(new FxEmitter(8, age -> {
            if (age > 5) return;
            int dir = age < 3 ? 1 : -1;            // erst "/", dann "\"
            double t0 = (age % 3) / 3.0, t1 = t0 + 1 / 3.0;
            for (double t = t0; t < t1; t += 0.012) {
                double u = t * 2 - 1;
                double width = 1 - Math.abs(u);            // in der Mitte am dicksten
                Vec3 p = center.add(r.scale(u * 1.3 * dir)).add(up.scale(u * 1.3));
                EffectUtil.particle(EffectUtil.dust(color, (float) (0.8 + width * 1.4)), p, Vec3.ZERO);
                if ((int) (t * 1000) % 3 == 0) EffectUtil.particle(ParticleTypes.END_ROD, p, Vec3.ZERO);
            }
            if (age == 0 || age == 3) {
                EffectUtil.particle(ParticleTypes.SWEEP_ATTACK, center, Vec3.ZERO);
                EffectUtil.sound(s, center, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, age == 0 ? 1.1f : 1.4f);
            }
        }));
    }
}
