package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fx.FxEmitter;
import de.blitzi.blitziessentials.fx.FxLightning;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxNova;
import de.blitzi.blitziessentials.fx.FxRing;
import de.blitzi.blitziessentials.fx.ScreenFx;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * Weitere Kill-Effekte (eigene Umsetzung, nur aus Partikeln, Ringen und Lichtblitzen):
 * Goldener Aufstieg, Runen-Blitz, Phönix, Smaragd-Krone, Blutmond-Sichel, Himmelsstrahl,
 * Dimensionsriss, Lotus, Schwerterkreis, Lichtwürfel, Kuppel, Windwirbel und Geist.
 */
public final class KillFxNeu {
    private KillFxNeu() {}

    /** Alle IDs dieser Datei (in der Reihenfolge im Menü). */
    public static final String[] IDS = {"ascend", "rune_bolt", "phoenix", "spikes", "crescent", "sunbeam", "rift",
            "lotus", "sword_ring", "cube_burst", "dome", "vortex", "spirit"};

    /** Spielt einen Effekt ab. false = unbekannte ID. */
    public static boolean play(String id, BlitziConfig.EffectSettings s, Vec3 pos) {
        Vec3 center = pos.add(0, 1, 0);
        switch (id) {
            case "ascend" -> ascend(s, pos, center);
            case "rune_bolt" -> runeBolt(s, pos, center);
            case "phoenix" -> phoenix(s, pos, center);
            case "spikes" -> spikes(s, pos);
            case "crescent" -> crescent(s, center);
            case "sunbeam" -> sunbeam(s, pos);
            case "rift" -> rift(s, pos, center);
            case "lotus" -> lotus(s, pos);
            case "sword_ring" -> swordRing(s, pos);
            case "cube_burst" -> cubeBurst(s, pos, center);
            case "dome" -> dome(s, pos);
            case "vortex" -> vortex(s, pos);
            case "spirit" -> spirit(s, pos, center);
            default -> {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ Hilfen

    private static double rnd() {
        return EffectUtil.RANDOM.nextDouble();
    }

    private static double gauss() {
        return EffectUtil.RANDOM.nextGaussian();
    }

    private static void p(ParticleOptions o, Vec3 at) {
        EffectUtil.particle(o, at, Vec3.ZERO);
    }

    /** Leuchtender Kreis am Boden aus Staub-Punkten. */
    private static void circle(Vec3 pos, double r, int points, int rgb, float size, double phase) {
        for (int i = 0; i < points; i++) {
            double a = phase + i * Math.PI * 2 / points;
            p(EffectUtil.dust(rgb, size), pos.add(Math.cos(a) * r, 0.05, Math.sin(a) * r));
        }
    }

    /** Linie aus Staub von a nach b. */
    private static void line(Vec3 a, Vec3 b, int rgb, float size, double step) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        for (double t = 0; t <= len; t += step) p(EffectUtil.dust(rgb, size), a.add(d.scale(t / len)));
    }

    /** Runenkreis: zwei Ringe und ein Stern dazwischen (dreht sich langsam). */
    private static void runeCircle(Vec3 pos, double r, int rgb, double phase) {
        circle(pos, r, 40, rgb, 0.9f, phase);
        circle(pos, r * 0.78, 30, rgb, 0.7f, -phase);
        for (int i = 0; i < 5; i++) {
            double a1 = phase + i * Math.PI * 2 / 5, a2 = phase + (i + 2) * Math.PI * 2 / 5;
            line(pos.add(Math.cos(a1) * r * 0.78, 0.05, Math.sin(a1) * r * 0.78),
                    pos.add(Math.cos(a2) * r * 0.78, 0.05, Math.sin(a2) * r * 0.78), rgb, 0.6f, 0.25);
        }
    }

    // ------------------------------------------------------------------ Effekte

    /** Goldener Aufstieg: goldenes Licht umhüllt den Gegner, steigt auf und zerspringt in Goldfunken. */
    private static void ascend(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        int life = 34;
        FxManager.add(new FxRing(() -> pos, 26, 2.2f, 0.4f, 0xFFD45A));
        EffectUtil.sound(s, pos, SoundEvents.BEACON_ACTIVATE, 0.9f, 1.8f);
        FxManager.add(new FxEmitter(life + 2, age -> {
            double rise = Math.min(age, 24) * 0.045;
            if (age < 26) {
                for (int i = 0; i < 6; i++) {
                    Vec3 q = pos.add(gauss() * 0.22, rise + rnd() * 1.9, gauss() * 0.22);
                    p(EffectUtil.dust(i % 3 == 0 ? 0xFFFFFF : 0xFFC93C, 1.3f), q);
                }
                if (age % 3 == 0) p(ParticleTypes.END_ROD, pos.add(gauss() * 0.6, rise, gauss() * 0.6));
            }
            if (age == 26) {
                Vec3 c = center.add(0, rise, 0);
                FxManager.add(new FxNova(c, 0xFFD45A, 16));
                EffectUtil.burst(EffectUtil.dust(0xFFE38A, 1.4f), c, 60, 0.45);
                EffectUtil.burst(ParticleTypes.END_ROD, c, 25, 0.25);
                EffectUtil.burst(ParticleTypes.WAX_ON, c, 30, 0.6);
                EffectUtil.sound(s, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, 1f, 1.2f);
                EffectUtil.sound(s, pos, SoundEvents.PLAYER_LEVELUP, 0.5f, 1.6f);
            }
        }));
    }

    /** Runen-Blitz: ein lila Runenkreis lädt sich auf, dann schlägt ein violetter Blitz ein. */
    private static void runeBolt(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        int hit = 16;
        EffectUtil.sound(s, pos, SoundEvents.BEACON_POWER_SELECT, 0.8f, 0.7f);
        FxManager.add(new FxEmitter(hit + 20, age -> {
            if (age % 2 == 0 && age < hit + 14) runeCircle(pos, 2.0, 0xC23BFF, age * 0.05);
            if (age < hit && age % 2 == 0) {
                Vec3 q = pos.add(gauss() * 1.4, 0.1, gauss() * 1.4);
                EffectUtil.particle(ParticleTypes.ELECTRIC_SPARK, q, pos.subtract(q).scale(0.12));
            }
            if (age == hit) {
                FxManager.add(new FxLightning(pos, 0xD24BFF, 12));
                FxManager.add(new FxRing(() -> pos, 18, 4.5f, 0.6f, 0xD24BFF));
                ScreenFx.flash(0xE6B3FF, 200);
                EffectUtil.burst(ParticleTypes.ELECTRIC_SPARK, center, 50, 0.6);
                EffectUtil.burst(EffectUtil.dust(0xFF4BF5, 1.4f), center, 40, 0.5);
                EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.5f, 1.5f);
                EffectUtil.sound(s, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, 1f, 1f);
            }
        }));
    }

    /** Phönix: Flammenflügel breiten sich aus, schlagen und der Phönix steigt in einem Feuerring auf. */
    private static void phoenix(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        Vec3 look = mc.player != null ? mc.player.getLookAngle() : new Vec3(0, 0, 1);
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        Vec3 r = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 back = look.multiply(1, 0, 1).normalize().scale(0.25);
        FxManager.add(new FxRing(() -> pos, 30, 3.5f, 0.6f, 0xFF7A1A));
        EffectUtil.sound(s, pos, SoundEvents.BLAZE_SHOOT, 1f, 0.6f);
        EffectUtil.sound(s, pos, SoundEvents.ENDER_DRAGON_FLAP, 1f, 1.2f);
        FxManager.add(new FxEmitter(40, age -> {
            double open = Math.min(1, age / 10.0);
            double flap = Math.sin(age * 0.45) * 0.25;
            double lift = Math.max(0, age - 20) * 0.06;
            Vec3 root = center.add(0, 0.4 + lift, 0).add(back);
            for (int side = -1; side <= 1; side += 2) {
                // Flügel: mehrere Federn als Bögen nach außen
                for (int f = 0; f < 6; f++) {
                    double len = (1.0 + f * 0.25) * open;
                    for (double t = 0.15; t <= 1; t += 0.12) {
                        double x = t * len * 1.6;
                        double y = Math.sin(t * Math.PI * 0.8) * (0.9 - f * 0.12) + flap * t - f * 0.16;
                        Vec3 q = root.add(r.scale(side * x)).add(0, y, 0);
                        int c = t > 0.75 ? 0xFFE27A : (f % 2 == 0 ? 0xFF6A00 : 0xFF9A1F);
                        p(EffectUtil.dust(c, 1.1f), q);
                    }
                }
            }
            // Kopf und Schweif
            if (age % 2 == 0) {
                p(ParticleTypes.FLAME, root.add(gauss() * 0.15, 0.7, gauss() * 0.15));
                for (int i = 0; i < 3; i++) p(ParticleTypes.FLAME, root.add(gauss() * 0.2, -0.3 - rnd() * 1.0, gauss() * 0.2));
            }
            if (age == 30) {
                EffectUtil.burst(ParticleTypes.FLAME, root, 50, 0.35);
                EffectUtil.burst(ParticleTypes.LAVA, root, 10, 0.3);
                EffectUtil.sound(s, pos, SoundEvents.FIRECHARGE_USE, 1f, 0.8f);
            }
        }));
    }

    /** Smaragd-Krone: grüne Kristallspitzen schießen im Kreis aus dem Boden. */
    private static void spikes(BlitziConfig.EffectSettings s, Vec3 pos) {
        int n = 12;
        double[] h = new double[n];
        for (int i = 0; i < n; i++) h[i] = 1.2 + rnd() * 1.3;
        FxManager.add(new FxRing(() -> pos, 20, 2.6f, 0.5f, 0x3DFF7A));
        EffectUtil.sound(s, pos, SoundEvents.AMETHYST_BLOCK_BREAK, 1f, 0.7f);
        EffectUtil.sound(s, pos, SoundEvents.POINTED_DRIPSTONE_LAND, 1f, 0.8f);
        FxManager.add(new FxEmitter(36, age -> {
            double grow = Math.min(1, age / 6.0) * (age > 28 ? Math.max(0, 1 - (age - 28) / 8.0) : 1);
            if (age % 2 != 0) return;
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                Vec3 base = pos.add(Math.cos(a) * 1.3, 0, Math.sin(a) * 1.3);
                Vec3 tip = pos.add(Math.cos(a) * 0.8, h[i] * grow, Math.sin(a) * 0.8);
                line(base, tip, i % 2 == 0 ? 0x3DFF7A : 0x9BFFB8, 0.9f, 0.18);
            }
            circle(pos, 1.6, 30, 0x2EE86A, 0.8f, age * 0.08);
            if (age == 30) EffectUtil.burst(EffectUtil.dust(0x9BFFB8, 1.2f), pos.add(0, 1, 0), 40, 0.4);
        }));
    }

    /** Blutmond-Sichel: eine riesige rote Sichel schneidet waagerecht um den Gegner. */
    private static void crescent(BlitziConfig.EffectSettings s, Vec3 center) {
        EffectUtil.sound(s, center, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 0.6f);
        EffectUtil.sound(s, center, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8f, 1.4f);
        FxManager.add(new FxEmitter(14, age -> {
            if (age > 9) return;
            double start = -1.2 + age * 0.55;
            for (double a = start; a < start + 1.6; a += 0.04) {
                double t = (a - start) / 1.6;
                double thick = Math.sin(t * Math.PI);
                double rr = 1.7 + thick * 0.15;
                Vec3 q = center.add(Math.cos(a) * rr, -0.1 + t * 0.35, Math.sin(a) * rr);
                p(EffectUtil.dust(thick > 0.6 ? 0xFFFFFF : 0xFF1F4D, (float) (0.6 + thick * 1.6)), q);
            }
            if (age == 9) {
                EffectUtil.burst(EffectUtil.dust(0xFF1F4D, 1.3f), center, 40, 0.5);
                EffectUtil.burst(ParticleTypes.CRIT, center, 30, 0.6);
                p(ParticleTypes.END_ROD, center);
            }
        }));
    }

    /** Himmelsstrahl: ein goldener Lichtstrahl fällt vom Himmel auf den Gegner. */
    private static void sunbeam(BlitziConfig.EffectSettings s, Vec3 pos) {
        FxManager.add(new FxRing(() -> pos, 30, 3.2f, 0.7f, 0xFFE45C));
        EffectUtil.sound(s, pos, SoundEvents.BEACON_ACTIVATE, 1f, 1.2f);
        EffectUtil.sound(s, pos, SoundEvents.BELL_RESONATE, 0.6f, 1.6f);
        FxManager.add(new FxEmitter(34, age -> {
            double top = Math.max(0, 22 - age * 2.2);
            for (int i = 0; i < 26; i++) {
                double y = top + rnd() * (22 - top + 0.01);
                double rr = 0.35 + (age < 10 ? 0 : 0.15);
                Vec3 q = pos.add(gauss() * rr * 0.5, y, gauss() * rr * 0.5);
                p(EffectUtil.dust(i % 4 == 0 ? 0xFFFFFF : 0xFFE45C, 1.6f), q);
            }
            if (age % 3 == 0) circle(pos, 1.0 + (age % 9) * 0.15, 24, 0xFFF2A8, 0.9f, 0);
            if (age == 10) {
                EffectUtil.burst(ParticleTypes.END_ROD, pos.add(0, 0.5, 0), 30, 0.3);
                ScreenFx.flash(0xFFF2A8, 180);
            }
        }));
    }

    /** Dimensionsriss: ein lila Riss reißt senkrecht durch die Luft und zieht Funken an. */
    private static void rift(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        Vec3 look = mc.player != null ? mc.player.getLookAngle() : new Vec3(0, 0, 1);
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        Vec3 r = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        int segs = 10;
        double[] off = new double[segs + 1];
        for (int i = 0; i <= segs; i++) off[i] = (i % 2 == 0 ? 1 : -1) * (0.15 + rnd() * 0.35);
        EffectUtil.sound(s, pos, SoundEvents.ENDERMAN_TELEPORT, 1f, 0.5f);
        EffectUtil.sound(s, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.8f, 1.2f);
        FxManager.add(new FxEmitter(40, age -> {
            double open = Math.min(1, age / 8.0) * (age > 32 ? Math.max(0, 1 - (age - 32) / 8.0) : 1);
            for (int i = 0; i < segs; i++) {
                Vec3 a = pos.add(r.scale(off[i] * open)).add(0, i * 0.32, 0);
                Vec3 b = pos.add(r.scale(off[i + 1] * open)).add(0, (i + 1) * 0.32, 0);
                line(a, b, 0x2A0A4A, 1.4f, 0.12);
                line(a.add(r.scale(0.08)), b.add(r.scale(0.08)), 0xB04BFF, 0.7f, 0.15);
            }
            if (age % 2 == 0) {
                Vec3 q = center.add(gauss() * 1.6, gauss() * 1.2, gauss() * 1.6);
                EffectUtil.particle(ParticleTypes.REVERSE_PORTAL, q, center.subtract(q).scale(0.08));
                EffectUtil.particle(ParticleTypes.ELECTRIC_SPARK, center.add(gauss() * 0.3, gauss() * 1.0, gauss() * 0.3), Vec3.ZERO);
            }
            if (age == 2) FxManager.add(new FxRing(() -> pos, 26, 2.5f, 0.5f, 0xB04BFF));
        }));
    }

    /** Lotus: rosa Blütenblätter öffnen sich in Schichten um die Füße, in der Mitte leuchtet es. */
    private static void lotus(BlitziConfig.EffectSettings s, Vec3 pos) {
        FxManager.add(new FxRing(() -> pos, 30, 3f, 0.7f, 0xFF5FA8));
        EffectUtil.sound(s, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 1.2f);
        EffectUtil.sound(s, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8f, 1.8f);
        FxManager.add(new FxEmitter(40, age -> {
            if (age % 2 != 0) return;
            double open = Math.min(1, age / 14.0);
            for (int layer = 0; layer < 3; layer++) {
                int petals = 8 - layer * 2 + 2;
                double len = (1.6 - layer * 0.4);
                double tilt = (0.2 + layer * 0.35) + (1 - open) * 1.0;   // aufrecht -> geöffnet
                for (int k = 0; k < petals; k++) {
                    double a = k * Math.PI * 2 / petals + layer * 0.3;
                    for (double t = 0.1; t <= 1; t += 0.1) {
                        double w = Math.sin(t * Math.PI) * 0.22 * len;
                        double d = t * len * Math.cos(tilt * 0.9);
                        double y = 0.15 + t * len * Math.sin(tilt * 0.9) * 0.8;
                        for (int sd = -1; sd <= 1; sd += 2) {
                            double aa = a + sd * w / Math.max(0.2, d + 0.2);
                            p(EffectUtil.dust(layer == 2 ? 0xFFD1E6 : (layer == 1 ? 0xFF8FC4 : 0xFF4F96), 0.8f),
                                    pos.add(Math.cos(aa) * d, y, Math.sin(aa) * d));
                        }
                    }
                }
            }
            p(EffectUtil.dust(0xFFFFFF, 2.2f), pos.add(0, 0.5, 0));
            if (age == 20) EffectUtil.burst(ParticleTypes.END_ROD, pos.add(0, 0.6, 0), 25, 0.25);
        }));
    }

    /** Schwerterkreis: acht leuchtende Schwerter fallen im Kreis vom Himmel und stecken im Boden. */
    private static void swordRing(BlitziConfig.EffectSettings s, Vec3 pos) {
        int n = 8;
        EffectUtil.sound(s, pos, SoundEvents.TRIDENT_THROW.value(), 1f, 0.8f);
        FxManager.add(new FxEmitter(44, age -> {
            for (int i = 0; i < n; i++) {
                int start = i * 2;
                if (age < start) continue;
                double fall = Math.max(0, 8 - (age - start) * 1.2);   // Höhe über dem Boden
                double a = i * Math.PI * 2 / n;
                Vec3 base = pos.add(Math.cos(a) * 1.8, fall, Math.sin(a) * 1.8);
                Vec3 side = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.3);
                int blade = i % 2 == 0 ? 0xFFD45A : 0xE8F4FF;
                line(base.add(0, -0.4, 0), base.add(0, 1.4, 0), blade, 0.9f, 0.12);               // Klinge
                line(base.add(0, 1.4, 0).subtract(side), base.add(0, 1.4, 0).add(side), 0xFF4040, 0.9f, 0.1); // Parierstange
                line(base.add(0, 1.45, 0), base.add(0, 1.8, 0), 0x6B3A1A, 0.9f, 0.12);            // Griff
                if (fall <= 0 && age == start + 7) {
                    EffectUtil.burst(EffectUtil.dust(blade, 1.2f), base, 12, 0.2);
                    EffectUtil.sound(s, base, SoundEvents.ANVIL_LAND, 0.25f, 1.8f);
                }
            }
            if (age % 3 == 0) circle(pos, 1.8, 36, 0xFFD45A, 0.7f, age * 0.05);
        }));
    }

    /** Lichtwürfel: ein greller Würfel aus Licht blitzt auf und dehnt sich aus. */
    private static void cubeBurst(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        EffectUtil.sound(s, pos, SoundEvents.BEACON_DEACTIVATE, 1f, 1.8f);
        EffectUtil.sound(s, pos, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.7f, 1.2f);
        FxManager.add(new FxNova(center, 0xE07BFF, 18));
        FxManager.add(new FxEmitter(22, age -> {
            double h = 0.5 + age * 0.06;
            int c = age < 6 ? 0xFFFFFF : 0xE07BFF;
            Vec3[] v = new Vec3[8];
            for (int i = 0; i < 8; i++) v[i] = center.add((i & 1) == 0 ? -h : h, (i & 2) == 0 ? -h : h, (i & 4) == 0 ? -h : h);
            int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
            if (age % 2 == 0) for (int[] e : edges) line(v[e[0]], v[e[1]], c, 0.9f, 0.2 + age * 0.01);
            if (age == 0) {
                ScreenFx.flash(0xFFFFFF, 160);
                EffectUtil.burst(ParticleTypes.END_ROD, center, 30, 0.35);
            }
        }));
    }

    /** Kuppel: eine türkise Lichtkuppel wölbt sich über den Gegner und verblasst. */
    private static void dome(BlitziConfig.EffectSettings s, Vec3 pos) {
        FxManager.add(new FxRing(() -> pos, 30, 3.0f, 0.8f, 0x4DF2FF));
        EffectUtil.sound(s, pos, SoundEvents.CONDUIT_ACTIVATE, 1f, 1.4f);
        FxManager.add(new FxEmitter(36, age -> {
            if (age % 2 != 0) return;
            double r = Math.min(2.6, 0.5 + age * 0.15);
            for (int i = 0; i < 90; i++) {
                double u = rnd() * Math.PI * 2, v = Math.acos(rnd());   // nur obere Halbkugel
                Vec3 q = pos.add(Math.sin(v) * Math.cos(u) * r, Math.cos(v) * r, Math.sin(v) * Math.sin(u) * r);
                p(EffectUtil.dust(i % 5 == 0 ? 0xFFFFFF : 0x4DF2FF, 0.8f), q);
            }
            circle(pos, r, 40, 0xB07BFF, 1.0f, age * 0.1);
            if (age == 12) EffectUtil.burst(ParticleTypes.GLOW, pos.add(0, 1, 0), 25, 0.3);
        }));
    }

    /** Windwirbel: weiße Windbänder wirbeln um den Gegner, darunter ein dunkler Runenkreis. */
    private static void vortex(BlitziConfig.EffectSettings s, Vec3 pos) {
        EffectUtil.sound(s, pos, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1f, 0.8f);
        EffectUtil.sound(s, pos, SoundEvents.ELYTRA_FLYING, 0.5f, 1.4f);
        FxManager.add(new FxEmitter(40, age -> {
            if (age % 2 == 0) runeCircle(pos, 1.8, 0x3A3F5C, age * 0.04);
            for (int band = 0; band < 3; band++) {
                for (int k = 0; k < 10; k++) {
                    double t = k / 10.0;
                    double y = (t * 3.0 + age * 0.08 + band) % 3.0;
                    double a = age * 0.4 + band * 2.094 + t * 4.5;
                    double r = 0.6 + y * 0.25;
                    p(EffectUtil.dust(0xF2F6FF, 1.0f), pos.add(Math.cos(a) * r, y, Math.sin(a) * r));
                }
            }
            if (age % 4 == 0) {
                double a = rnd() * Math.PI * 2;
                EffectUtil.particle(ParticleTypes.GUST, pos.add(Math.cos(a) * 1.2, 0.3 + rnd() * 1.5, Math.sin(a) * 1.2), Vec3.ZERO);
            }
        }));
    }

    /** Geist: die Seele steigt als türkise Gestalt auf, Lichtkugeln kreisen um sie. */
    private static void spirit(BlitziConfig.EffectSettings s, Vec3 pos, Vec3 center) {
        FxManager.add(new FxRing(() -> pos, 28, 2.6f, 0.6f, 0x4DFFE0));
        EffectUtil.sound(s, pos, SoundEvents.SOUL_ESCAPE.value(), 1.5f, 1.0f);
        EffectUtil.sound(s, pos, SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 0.8f, 0.8f);
        FxManager.add(new FxEmitter(44, age -> {
            double lift = age * 0.04;
            Vec3 c = center.add(0, lift, 0);
            // Körper der Seele
            for (int i = 0; i < 8; i++) {
                double y = rnd() * 1.8 - 0.9;
                double w = y > 0.45 ? 0.18 : 0.28;
                p(EffectUtil.dust(i % 3 == 0 ? 0xFFFFFF : 0x4DFFE0, 1.1f), c.add(gauss() * w, y, gauss() * w * 0.6));
            }
            // kreisende Lichtkugeln
            for (int k = 0; k < 3; k++) {
                double a = age * 0.3 + k * 2.094;
                Vec3 o = c.add(Math.cos(a) * 1.0, Math.sin(a * 0.7) * 0.4, Math.sin(a) * 1.0);
                p(EffectUtil.dust(0xA8FFF2, 1.8f), o);
                if (age % 2 == 0) p(ParticleTypes.SOUL_FIRE_FLAME, o);
            }
            if (age == 40) {
                EffectUtil.burst(ParticleTypes.SOUL, c, 20, 0.2);
                EffectUtil.burst(EffectUtil.dust(0x4DFFE0, 1.3f), c, 30, 0.35);
            }
        }));
    }
}
