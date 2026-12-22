package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fx.FxEmitter;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxRing;
import de.blitzi.blitziessentials.gui.Xmas;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Weihnachts-Effekte:
 *  - Schneeball-Treffer: beim Zuschlagen platzt Schnee am Gegner
 *  - Glöckchen: leises Klingeln bei jedem Treffer
 *  - Lichterkette: bunte Lämpchen oben am Bildschirmrand
 * Dazu die Kill-Effekte "Geschenke" und "Weihnachtsbaum" und der Totem-Effekt "Weihnachtsbaum".
 */
public final class XmasFx {
    private XmasFx() {}

    public static BlitziConfig.EffectSettings settings() {
        return BlitziConfig.get().effects.xmas;
    }

    public static void init() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "xmas_lights"), XmasFx::renderHud);
    }

    private static boolean active(String part) {
        return settings().part(part) && LicenseManager.unlocked();
    }

    /** Ich schlage zu (aus dem MultiPlayerGameModeMixin). */
    public static void onAttack(Player me, Entity target) {
        if (!(target instanceof Player)) return;
        Vec3 at = target.position().add(0, target.getBbHeight() * 0.6, 0);
        if (active("snowhits")) snowHit(at);
        if (active("bells")) EffectUtil.sound(settings(), at, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.6f, 1.6f + EffectUtil.RANDOM.nextFloat() * 0.3f);
    }

    /** Schnee platzt an der Trefferstelle. */
    public static void snowHit(Vec3 at) {
        EffectUtil.burst(new ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(Items.SNOWBALL)), at, 14, 0.18);
        EffectUtil.burst(ParticleTypes.SNOWFLAKE, at, 8, 0.08);
        EffectUtil.sound(settings(), at, SoundEvents.SNOW_BREAK, 0.7f, 1.3f);
    }

    /** Lichterkette oben am Bildschirm (nicht über Menüs, nicht bei F1). */
    private static void renderHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !active("lights")) return;
        Xmas.lights(g, -6, g.guiWidth() + 6, 1, 1f);
    }

    // ======================== Kill-Effekte ========================

    /** Geschenke-Explosion: bunte Päckchen fliegen auf, Konfetti in Rot/Grün/Gold, Glöckchen. */
    static void gifts(BlitziConfig.EffectSettings s, Vec3 pos) {
        Vec3 c = pos.add(0, 1, 0);
        int[] papers = {0xE0262F, 0x2BB673, 0x3B7BE0, 0xF2C23A, 0xFFFFFF};
        FxManager.add(new de.blitzi.blitziessentials.fx.FxGifts(c, papers, 50));
        FxManager.add(new FxRing(() -> pos, 18, 4.5f, 0.5f, 0xF2C23A));
        int[] conf = {0xE0262F, 0x2BB673, 0xF2C23A, 0xFFFFFF};
        for (int i = 0; i < 50; i++) {
            EffectUtil.particle(EffectUtil.dust(conf[i % conf.length], 1.1f), c,
                    new Vec3(EffectUtil.RANDOM.nextGaussian() * 0.25, 0.2 + EffectUtil.RANDOM.nextDouble() * 0.3, EffectUtil.RANDOM.nextGaussian() * 0.25));
        }
        EffectUtil.burst(ParticleTypes.SNOWFLAKE, c, 30, 0.25);
        EffectUtil.sound(s, pos, SoundEvents.FIREWORK_ROCKET_BLAST, 0.7f, 1.2f);
        FxManager.add(new FxEmitter(14, age -> {
            if (age % 4 == 0) EffectUtil.sound(s, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8f, 1.4f + age * 0.03f);
        }));
    }

    /** Weihnachtsbaum: ein Baum aus Lichtern wächst, oben leuchtet ein Stern, dann rieselt Schnee. */
    static void tree(BlitziConfig.EffectSettings s, Vec3 pos, boolean small) {
        double height = small ? 2.4 : 3.4, radius = small ? 0.9 : 1.3;
        int grow = 22;
        int[] baubles = {0xE0262F, 0xF2C23A, 0x3B7BE0, 0xFF6FB5};
        EffectUtil.sound(s, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 1.2f);
        FxManager.add(new FxEmitter(grow + 40, age -> {
            double top = height * Math.min(1, age / (double) grow);
            // Tannen-Spirale aus grünen Punkten, nach oben enger
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i < 6; i++) {
                    double h = EffectUtil.RANDOM.nextDouble() * top;
                    double r = radius * (1 - h / height) + 0.05;
                    double a = h * 9 + k * Math.PI + age * 0.08;
                    Vec3 p = pos.add(Math.cos(a) * r, h, Math.sin(a) * r);
                    EffectUtil.particle(EffectUtil.dust(i % 3 == 0 ? 0x1E8A4C : 0x2BB673, 1.1f), p, Vec3.ZERO);
                }
            }
            // Kugeln
            if (age % 2 == 0) {
                double h = EffectUtil.RANDOM.nextDouble() * top;
                double r = radius * (1 - h / height);
                double a = EffectUtil.RANDOM.nextDouble() * Math.PI * 2;
                EffectUtil.particle(EffectUtil.dust(baubles[age / 2 % baubles.length], 1.5f), pos.add(Math.cos(a) * r, h, Math.sin(a) * r), Vec3.ZERO);
            }
            if (age >= grow) {
                Vec3 star = pos.add(0, height + 0.15, 0);
                EffectUtil.particle(EffectUtil.dust(0xFFE066, 2f), star, Vec3.ZERO);
                if (age % 3 == 0) EffectUtil.particle(ParticleTypes.END_ROD, star, new Vec3(EffectUtil.RANDOM.nextGaussian() * 0.03, 0.02, EffectUtil.RANDOM.nextGaussian() * 0.03));
                if (age % 2 == 0) EffectUtil.particle(ParticleTypes.SNOWFLAKE,
                        pos.add(EffectUtil.RANDOM.nextGaussian() * 1.5, height + 0.8, EffectUtil.RANDOM.nextGaussian() * 1.5), new Vec3(0, -0.04, 0));
            }
            if (age == grow) {
                EffectUtil.burst(ParticleTypes.END_ROD, pos.add(0, height + 0.15, 0), 16, 0.15);
                EffectUtil.sound(s, pos, SoundEvents.PLAYER_LEVELUP, 0.5f, 1.6f);
                EffectUtil.sound(s, pos, SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f, 1.2f);
            }
        }));
    }
}
