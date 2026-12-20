package de.blitzi.blitziessentials.fx;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/**
 * Bildschirm-Effekte: kurzer farbiger Blitz (Flash) und Kamerawackeln (Shake).
 * Das Wackeln wird im CameraMixin angewendet.
 */
public final class ScreenFx {
    private ScreenFx() {}

    private static int flashRgb;
    private static long flashStart;
    private static int flashMs;

    private static float shakeStrength;
    private static long shakeStart;
    private static int shakeMs;
    private static final RandomSource RANDOM = RandomSource.create();

    public static void init() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "screen_flash"), (g, delta) -> {
            if (flashMs <= 0) return;
            float t = (System.currentTimeMillis() - flashStart) / (float) flashMs;
            if (t >= 1f) return;
            float alpha = (1f - t) * (1f - t) * 0.7f;
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), FxDraw.argb(flashRgb, alpha));
        });
    }

    public static void flash(int rgb, int durationMs) {
        flashRgb = rgb;
        flashMs = durationMs;
        flashStart = System.currentTimeMillis();
    }

    /** @param strength 0 – 1 (1 = sehr stark) */
    public static void shake(float strength, int durationMs) {
        if (strength <= 0) return;
        shakeStrength = strength;
        shakeMs = durationMs;
        shakeStart = System.currentTimeMillis();
    }

    /** Aktueller Wackel-Versatz in Grad {yaw, pitch}; {0,0} wenn nicht gewackelt wird. */
    public static float[] shakeOffset() {
        if (shakeMs <= 0 || Minecraft.getInstance().isPaused()) return new float[]{0, 0};
        float t = (System.currentTimeMillis() - shakeStart) / (float) shakeMs;
        if (t >= 1f) return new float[]{0, 0};
        float amp = shakeStrength * 6f * (1f - t);
        return new float[]{(RANDOM.nextFloat() - 0.5f) * amp, (RANDOM.nextFloat() - 0.5f) * amp};
    }
}
