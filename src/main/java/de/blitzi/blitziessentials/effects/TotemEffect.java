package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.fx.FxEmitter;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.FxRing;
import de.blitzi.blitziessentials.fx.FxText;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** Effekte beim Totem-Pop (für mich und andere Spieler). */
public final class TotemEffect {
    private TotemEffect() {}

    public static BlitziConfig.EffectSettings settings() {
        return BlitziConfig.get().effects.totem;
    }

    /** Soll der Vanilla-Totem-Effekt für dieses Wesen angezeigt werden? */
    public static boolean showVanilla(Entity entity) {
        BlitziConfig.EffectSettings s = settings();
        if (!s.enabled || !appliesTo(entity) || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return true; // unsere Effekte aus → Vanilla bleibt
        return s.parts.getOrDefault("vanilla", true);
    }

    private static boolean appliesTo(Entity entity) {
        if (entity == Minecraft.getInstance().player) return true;
        return BlitziConfig.get().effects.totemOthers && RealPlayers.allowsEffects(entity);
    }

    /** Wird aufgerufen, wenn ein Totem bei diesem Wesen ausgelöst wurde. */
    public static void onTotem(Entity entity) {
        EffectEvents.fireTotem(entity);
        if (!settings().enabled || !appliesTo(entity) || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return;
        play(entity, false);
    }

    /**
     * @param force true = Vorschau (auch wenn ausgeschaltet; zeigt auch den Vanilla-Teil)
     */
    public static void play(Entity entity, boolean force) {
        BlitziConfig.EffectSettings s = settings();
        int color = s.color;
        Vec3 center = entity.position().add(0, entity.getBbHeight() * 0.5, 0);

        if (force && s.parts.getOrDefault("vanilla", true)) {
            // In der Vorschau den Vanilla-Effekt nachstellen
            EffectUtil.burst(ParticleTypes.TOTEM_OF_UNDYING, center, 60, 0.6);
            EffectUtil.sound(s, center, SoundEvents.TOTEM_USE, 1f, 1f);
        }
        if (on(s, "sparks")) {
            EffectUtil.burst(ParticleTypes.ELECTRIC_SPARK, center, 50, 0.5);
            EffectUtil.burst(EffectUtil.dust(0xFFD700, 1.5f), center, 50, 0.4);
            EffectUtil.burst(ParticleTypes.END_ROD, center, 20, 0.25);
            EffectUtil.sound(s, center, SoundEvents.FIREWORK_ROCKET_TWINKLE, 0.8f, 1.3f);
        }
        if (on(s, "spiral")) {
            // Seelen-Wirbel: zwei Spiralen, die um den Spieler nach oben steigen
            FxManager.add(new FxEmitter(30, age -> {
                Vec3 base = entity.position();
                for (int k = 0; k < 2; k++) {
                    double a = age * 0.55 + k * Math.PI;
                    double r = 0.9 - age * 0.015;
                    Vec3 p = base.add(Math.cos(a) * r, age * 0.08, Math.sin(a) * r);
                    EffectUtil.particle(ParticleTypes.SOUL_FIRE_FLAME, p, new Vec3(0, 0.01, 0));
                    if (age % 3 == 0) EffectUtil.particle(ParticleTypes.SOUL, p, new Vec3(0, 0.03, 0));
                }
            }));
            EffectUtil.sound(s, center, SoundEvents.SOUL_ESCAPE.value(), 1f, 1f);
        }
        if (on(s, "shockwave")) {
            FxManager.add(new FxRing(entity::position, 16, 3.5f, 0.45f, color));
        }
        if (on(s, "hearts")) {
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2 * i / 14;
                EffectUtil.particle(ParticleTypes.HEART, center.add(Math.cos(a) * 0.6, 0.3, Math.sin(a) * 0.6),
                        new Vec3(Math.cos(a) * 0.2, 0.15, Math.sin(a) * 0.2));
            }
        }
        if (s.parts.getOrDefault("xmas", false)) XmasFx.tree(s, entity.position(), true);
        if (on(s, "counter")) {
            Map<java.util.UUID, Integer> counts = BlitziConfig.get().effects.popCounts;
            int n = force ? counts.getOrDefault(entity.getUUID(), 0) + 1 : counts.merge(entity.getUUID(), 1, Integer::sum);
            if (force) counts.put(entity.getUUID(), n);
            FxManager.add(new FxText(() -> entity.position().add(0, entity.getBbHeight() + 0.75, 0),
                    Component.translatable("blitziessentials.effects.pop", n), color, 50, 0.035f, 0.6f, false));
        }
    }

    private static boolean on(BlitziConfig.EffectSettings s, String id) {
        return s.parts.getOrDefault(id, true);
    }

    /** Pop-Zähler eines Spielers zurücksetzen (z. B. wenn er stirbt). */
    public static void resetCounter(Entity entity) {
        BlitziConfig.get().effects.popCounts.remove(entity.getUUID());
    }
}
