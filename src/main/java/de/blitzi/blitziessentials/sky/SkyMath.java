package de.blitzi.blitziessentials.sky;

/** Kleine Helfer für die Himmel-Erzeugung: Rauschen, Farben, Verläufe. */
public final class SkyMath {
    private SkyMath() {}

    // ===================== Rauschen =====================

    static float hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777215f;
    }

    private static float fade(float t) {
        return t * t * (3 - 2 * t);
    }

    /** Weiches 3D-Rauschen 0 … 1. */
    static float noise(float x, float y, float z) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
        float xf = fade(x - xi), yf = fade(y - yi), zf = fade(z - zi);
        float a = lerp(xf, hash(xi, yi, zi), hash(xi + 1, yi, zi));
        float b = lerp(xf, hash(xi, yi + 1, zi), hash(xi + 1, yi + 1, zi));
        float c = lerp(xf, hash(xi, yi, zi + 1), hash(xi + 1, yi, zi + 1));
        float d = lerp(xf, hash(xi, yi + 1, zi + 1), hash(xi + 1, yi + 1, zi + 1));
        return lerp(zf, lerp(yf, a, b), lerp(yf, c, d));
    }

    /** Mehrere Rausch-Lagen übereinander (für Wolken, Nebel, Milchstraße). */
    static float fbm(float x, float y, float z, int octaves) {
        float sum = 0, amp = 0.5f, norm = 0;
        for (int i = 0; i < octaves; i++) {
            sum += noise(x, y, z) * amp;
            norm += amp;
            x *= 2.03f;
            y *= 2.03f;
            z *= 2.03f;
            amp *= 0.5f;
        }
        return sum / norm;
    }

    // ===================== Zahlen & Farben =====================

    static float lerp(float t, float a, float b) {
        return a + (b - a) * t;
    }

    static float clamp01(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    static float smooth(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3 - 2 * t);
    }

    static int mix(int c1, int c2, float t) {
        t = clamp01(t);
        int r = (int) lerp(t, (c1 >> 16) & 255, (c2 >> 16) & 255);
        int g = (int) lerp(t, (c1 >> 8) & 255, (c2 >> 8) & 255);
        int b = (int) lerp(t, c1 & 255, c2 & 255);
        return (r << 16) | (g << 8) | b;
    }

    /** Addiert eine Farbe mit Stärke (für Leuchten, Sterne). */
    static int add(int c, int glow, float amount) {
        if (amount <= 0) return c;
        int r = Math.min(255, ((c >> 16) & 255) + (int) (((glow >> 16) & 255) * amount));
        int g = Math.min(255, ((c >> 8) & 255) + (int) (((glow >> 8) & 255) * amount));
        int b = Math.min(255, (c & 255) + (int) ((glow & 255) * amount));
        return (r << 16) | (g << 8) | b;
    }

    static int scale(int c, float f) {
        int r = Math.min(255, (int) (((c >> 16) & 255) * f));
        int g = Math.min(255, (int) (((c >> 8) & 255) * f));
        int b = Math.min(255, (int) ((c & 255) * f));
        return (r << 16) | (g << 8) | b;
    }

    /** Farbverlauf: stops = {Position0, Farbe0, Position1, Farbe1, …} (Positionen aufsteigend). */
    static int gradient(float x, float... stops) {
        if (x <= stops[0]) return (int) stops[1];
        for (int i = 2; i < stops.length; i += 2) {
            if (x <= stops[i]) {
                float t = (x - stops[i - 2]) / (stops[i] - stops[i - 2]);
                return mix((int) stops[i - 1], (int) stops[i + 1], t);
            }
        }
        return (int) stops[stops.length - 1];
    }

    // ===================== Sterne =====================

    /**
     * Sterne: Richtung wird in Zellen zerlegt, manche Zellen bekommen einen Stern.
     * Gibt die Helligkeit 0 … 1 zurück.
     */
    static float stars(float x, float y, float z, float cells, float density) {
        float fx = x * cells, fy = y * cells, fz = z * cells;
        int cx = (int) Math.floor(fx), cy = (int) Math.floor(fy), cz = (int) Math.floor(fz);
        float h = hash(cx, cy, cz);
        if (h < 1 - density) return 0;
        // Stern sitzt leicht versetzt in der Zelle
        float ox = 0.25f + hash(cx + 7, cy, cz) * 0.5f, oy = 0.25f + hash(cx, cy + 7, cz) * 0.5f, oz = 0.25f + hash(cx, cy, cz + 7) * 0.5f;
        float dx = fx - cx - ox, dy = fy - cy - oy, dz = fz - cz - oz;
        float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float size = 0.22f + hash(cx + 3, cy + 5, cz + 1) * 0.25f;
        float b = clamp01(1 - d / size);
        return b * b * (0.35f + 0.65f * (h - (1 - density)) / density);
    }
}
