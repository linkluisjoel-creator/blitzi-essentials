package de.blitzi.blitziessentials.hitcolor;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.mixin.OverlayTextureAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Hit Color – so funktioniert es:
 * Minecraft färbt getroffene Wesen über eine kleine "Overlay-Textur" (16×16) rot ein. Die oberen 8 Zeilen sind rot.
 * Wir färben einige dieser Zeilen in unseren Farben ein und sagen jedem getroffenen Wesen, welche Zeile es benutzen soll:
 *   Zeile 0 = andere Spieler, 1 = ich, 2 = Mobs, 3 = bleibt Vanilla-rot, 4–7 = Farben nach Leben (grün → rot).
 */
public final class HitColorController {
    private HitColorController() {}

    public enum Group { OTHERS, ME, MOBS }

    public static final int ROW_VANILLA = 3;
    private static final int[] HEALTH_COLORS = {0x3DDC84, 0xFFE14D, 0xFF9F1C, 0xFF3B30};

    /** Daten im Render-Zustand: Gruppe (null = Hit Color aus) und Leben 0–1. */
    public static final RenderStateDataKey<Group> GROUP = RenderStateDataKey.create(() -> "blitziessentials:hit_group");
    public static final RenderStateDataKey<Float> HEALTH = RenderStateDataKey.create(() -> "blitziessentials:hit_health");

    /** Zeitpunkt des letzten Treffers pro Wesen (für die einstellbare Dauer). */
    private static final Map<LivingEntity, Long> LAST_HIT = new WeakHashMap<>();
    private static final Map<LivingEntity, Integer> LAST_HURT_TIME = new WeakHashMap<>();

    /** Vorschau im Menü: diese Gruppe wird gezeigt, solange previewUntil in der Zukunft liegt. */
    @Nullable public static Group previewGroup;
    public static long previewUntil;

    private static long lastUpload;

    public static boolean active() {
        return BlitziConfig.get().hitColor.enabled && LicenseManager.unlocked();
    }

    public static BlitziConfig.HitTarget target(Group g) {
        BlitziConfig.HitColor c = BlitziConfig.get().hitColor;
        return switch (g) {
            case OTHERS -> c.others;
            case ME -> c.me;
            case MOBS -> c.mobs;
        };
    }

    public static Group groupOf(LivingEntity e) {
        if (e == Minecraft.getInstance().player) return Group.ME;
        return e instanceof Player ? Group.OTHERS : Group.MOBS;
    }

    /** Soll das Wesen gerade eingefärbt sein? (mit eigener Dauer statt der festen Vanilla-Dauer) */
    public static boolean isHit(LivingEntity e, BlitziConfig.HitTarget t) {
        if (e.deathTime > 0) return true;
        long now = System.currentTimeMillis();
        int prev = LAST_HURT_TIME.getOrDefault(e, 0);
        if (e.hurtTime > prev || (e.hurtTime > 0 && !LAST_HIT.containsKey(e))) LAST_HIT.put(e, now); // neuer Treffer
        LAST_HURT_TIME.put(e, e.hurtTime);
        Long t0 = LAST_HIT.get(e);
        return t0 != null && now - t0 < t.durationMs;
    }

    /** Zeile in der Overlay-Textur für diese Gruppe. */
    public static int rowFor(Group g, float health) {
        BlitziConfig.HitTarget t = target(g);
        if (!t.enabled) return ROW_VANILLA;
        if (t.mode.equals("HEALTH")) {
            int bucket = Mth.clamp((int) ((1f - health) * 4f), 0, 3);
            return 4 + bucket;
        }
        return g.ordinal();
    }

    /** Aktuelle Farbe (ARGB) einer Gruppe – mit Regenbogen/Pulsieren. */
    public static int colorOf(Group g) {
        BlitziConfig.HitTarget t = target(g);
        float time = (System.currentTimeMillis() % 100_000L) / 1000f;
        int rgb = t.color;
        float alpha = t.alpha;
        switch (t.mode) {
            case "RAINBOW" -> rgb = Color.HSBtoRGB((time * 0.5f) % 1f, 0.85f, 1f) & 0xFFFFFF;
            case "PULSE" -> alpha *= 0.45f + 0.55f * (0.5f + 0.5f * Mth.sin(time * 9f));
            default -> {
            }
        }
        return ((int) (alpha * 255) << 24) | rgb;
    }

    /** Färbt die Zeilen der Overlay-Textur neu ein (bis zu 30-mal pro Sekunde). */
    public static void updateTexture() {
        long now = System.currentTimeMillis();
        if (now - lastUpload < 33) return;
        lastUpload = now;
        OverlayTexture overlay = Minecraft.getInstance().gameRenderer.overlayTexture();
        DynamicTexture tex = ((OverlayTextureAccessor) overlay).blitzi$texture();
        var pixels = tex.getPixels();
        if (pixels == null) return;
        int red = 0xB2FF0000; // Vanilla-Rot
        boolean on = active() || previewUntil > now;
        for (Group g : Group.values()) fillRow(pixels, g.ordinal(), on ? colorOf(g) : red);
        fillRow(pixels, ROW_VANILLA, red);
        float a = on ? BlitziConfig.get().hitColor.others.alpha : 0.7f;
        for (int i = 0; i < 4; i++) fillRow(pixels, 4 + i, on ? ((int) (a * 255) << 24) | HEALTH_COLORS[i] : red);
        tex.upload();
    }

    private static void fillRow(com.mojang.blaze3d.platform.NativeImage img, int row, int argb) {
        for (int x = 0; x < 16; x++) img.setPixel(x, row, argb);
    }
}
