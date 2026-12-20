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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.FireworkExplosion;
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
                default -> {
                }
            }
        }
    }
}
