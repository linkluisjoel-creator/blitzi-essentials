package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

/**
 * Treffer-Effekt: ein kurzes X am Fadenkreuz, wenn du jemanden triffst.
 * Bestandteile: "marker" (normal), "marker_red" (rot statt eigener Farbe), "marker_big" (größer).
 */
public final class HitMarker {
    private HitMarker() {}

    private static final long LIFE_MS = 260;
    private static long hitAt;

    public static BlitziConfig.EffectSettings settings() {
        return BlitziConfig.get().effects.hit;
    }

    public static void init() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "hit_marker"), HitMarker::render);
    }

    /** Ein Treffer von mir (nur echte Spieler, das prüft der Aufrufer). */
    public static void onHit() {
        hitAt = System.currentTimeMillis();
    }

    /** Vorschau aus dem Menü. */
    public static void preview() {
        hitAt = System.currentTimeMillis() + 150;
    }

    private static void render(GuiGraphics g, DeltaTracker delta) {
        BlitziConfig.EffectSettings s = settings();
        if (!s.part("marker") || !LicenseManager.unlocked()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen)) return;
        float t = (System.currentTimeMillis() - hitAt) / (float) LIFE_MS;
        if (t < 0f || t >= 1f) return;
        int rgb = s.part("marker_red") ? 0xE83A4F : (s.color & 0xFFFFFF);
        int col = Math.round(255 * (1f - t)) << 24 | rgb;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        boolean big = s.part("marker_big");
        int r0 = big ? 4 : 3, r1 = big ? 9 : 6;
        // vier kurze Schrägstriche um das Fadenkreuz
        for (int k = r0; k <= r1; k++) {
            g.fill(cx + k, cy + k, cx + k + 1, cy + k + 1, col);
            g.fill(cx - k - 1, cy + k, cx - k, cy + k + 1, col);
            g.fill(cx + k, cy - k - 1, cx + k + 1, cy - k, col);
            g.fill(cx - k - 1, cy - k - 1, cx - k, cy - k, col);
        }
    }
}
