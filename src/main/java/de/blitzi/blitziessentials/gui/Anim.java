package de.blitzi.blitziessentials.gui;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.util.Util;

/**
 * Hilfsfunktionen für weiche Animationen (Hover, Scrollen, Ein-/Ausblenden).
 */
public final class Anim {
    private Anim() {}

    /** Aktuelle Zeit in Millisekunden (monoton, unabhängig von der Systemuhr). */
    public static long now() {
        return Util.getMillis();
    }

    /** Tempo-Faktor aller Animationen (Design-Menü: 0.5 = langsam, 2 = schnell). */
    public static float SPEED = 1f;

    /** Hover-Effekte an (Design-Menü → Effekte). */
    public static boolean HOVER = true;

    /** Hover-Wert, der den Hover-Schalter beachtet. */
    public static float hover(float h) {
        return HOVER ? h : 0f;
    }

    /** Sind Animationen in den Einstellungen eingeschaltet? */
    public static boolean enabled() {
        var g = BlitziConfig.get().general;
        return g.animations && !g.performanceMode;
    }

    /**
     * Bewegt einen Wert weich (exponentiell) in Richtung Ziel.
     *
     * @param speed wie schnell (größer = schneller), z. B. 12
     * @param dt    vergangene Zeit seit dem letzten Bild in Sekunden
     */
    public static float approach(float current, float target, float speed, float dt) {
        if (!enabled()) return target;
        float t = 1f - (float) Math.exp(-speed * SPEED * dt);
        float result = current + (target - current) * t;
        return Math.abs(result - target) < 0.001f ? target : result;
    }

    /** Mischt zwei ARGB-Farben (t = 0 → a, t = 1 → b). */
    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Sanfte Kurve: schnell starten, langsam ankommen. */
    public static float easeOutCubic(float t) {
        t = Math.max(0f, Math.min(1f, t));
        float f = 1f - t;
        return 1f - f * f * f;
    }

    /**
     * Kleiner Zeitmesser pro Widget: liefert die Sekunden seit dem letzten Aufruf.
     */
    public static final class Clock {
        private long last = -1;

        public float tick() {
            long now = now();
            float dt = last < 0 ? 0f : (now - last) / 1000f;
            last = now;
            return Math.min(dt, 0.1f); // große Sprünge (z. B. nach Pause) begrenzen
        }
    }
}
