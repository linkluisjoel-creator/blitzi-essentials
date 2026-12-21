package de.blitzi.blitziessentials.sky;

import java.util.List;

import static de.blitzi.blitziessentials.sky.SkyMath.*;

/** Die eingebauten Himmel. Neue Himmel einfach unten in {@link #ALL} eintragen. */
public final class BuiltinSkies {
    private BuiltinSkies() {}

    private static final int OPAQUE = 0xFF000000;

    // ===================== Bausteine =====================

    /** Weiche Wolken über dem Horizont (Projektion auf eine Ebene über dem Spieler). */
    static float clouds(float x, float y, float z, float scale, float cover) {
        if (y < 0.02f) return 0;
        float px = x / (y + 0.12f), pz = z / (y + 0.12f);
        float n = fbm(px * scale, pz * scale, 3.7f, 5);
        float c = smooth(cover, cover + 0.2f, n);
        return c * smooth(0.02f, 0.18f, y); // am Horizont ausblenden
    }

    /** Milchstraße: helles Band mit Staubwolken. */
    static int milkyWay(int base, float x, float y, float z) {
        float nx = 0.35f, ny = 0.6f, nz = 0.72f; // Band-Normale
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        float d = (x * nx + y * ny + z * nz) / len;
        float band = (float) Math.exp(-(d * d) / 0.025f);
        if (band < 0.01f) return base;
        float detail = fbm(x * 4, y * 4, z * 4, 5);
        float dust = smooth(0.52f, 0.68f, fbm(x * 9 + 3, y * 9, z * 9, 4));
        float glow = band * (0.35f + 0.65f * detail) * (1 - dust * 0.7f);
        int c = add(base, 0x9AA8D8, glow * 0.45f);
        c = add(c, 0xFFE6C8, glow * glow * 0.25f);
        // dichtere Sterne im Band
        float s = stars(x, y, z, 900, 0.05f * band);
        return add(c, 0xFFFFFF, s);
    }

    static int starField(int base, float x, float y, float z, float density) {
        float s = stars(x, y, z, 420, density);
        if (s <= 0) return base;
        float tint = hash((int) (x * 420), (int) (y * 420), (int) (z * 420) + 11);
        int col = tint < 0.15f ? 0xA8C8FF : (tint > 0.9f ? 0xFFD8A8 : 0xFFFFFF);
        return add(base, col, s);
    }

    // ===================== Himmel =====================

    public static final SkyDefinition CLEAR_DAY = new SkyDefinition("clear_day") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = y < 0 ? gradient(y, -1, 0x6E8FB5, 0, 0xB9D9F5)
                    : gradient((float) Math.sqrt(y), 0, 0xCFE8FF, 0.35f, 0x8EC1F2, 1, 0x3C78D8);
            float cl = clouds(x, y, z, 1.4f, 0.55f);
            c = mix(c, 0xFFFFFF, cl * 0.9f);
            // leichtes Leuchten Richtung Sonne (Mittag: oben)
            c = add(c, 0xFFF4D6, (float) Math.pow(Math.max(0, y), 30) * 0.4f);
            return OPAQUE | c;
        }
    };

    public static final SkyDefinition SUNSET = new SkyDefinition("sunset") {
        @Override
        public int color(float x, float y, float z, float t) {
            float sx = -0.99f, sy = 0.07f; // Sonne tief im Westen
            float toSun = Math.max(0, x * sx + y * sy);
            int c = y < 0 ? gradient(y, -1, 0x1E1430, -0.1f, 0x3D2140, 0, 0xC8553A)
                    : gradient(y, 0, 0xFF7A3D, 0.08f, 0xFF9E6B, 0.22f, 0xD9668F, 0.5f, 0x6A3F8F, 1, 0x231A4B);
            // Horizont Richtung Sonne wärmer
            c = mix(c, 0xFFB45A, toSun * toSun * smooth(0.45f, 0f, Math.abs(y)) * 0.6f);
            // Wolkenstreifen, von unten angestrahlt
            if (y > 0.01f && y < 0.5f) {
                float px = x / (y + 0.1f), pz = z / (y + 0.1f);
                float n = fbm(px * 0.8f, pz * 3.2f, 1.3f, 5);
                float cl = smooth(0.5f, 0.72f, n) * smooth(0.01f, 0.08f, y) * smooth(0.5f, 0.2f, y);
                int lit = mix(0x7A3A6A, 0xFFC08A, 0.3f + toSun * 0.7f);
                c = mix(c, lit, cl * 0.85f);
            }
            c = add(c, 0xFFD27F, (float) Math.pow(toSun, 8) * 0.55f);
            c = add(c, 0xFFF2D0, (float) Math.pow(toSun, 300) * 1.2f);
            return OPAQUE | c;
        }
    };

    public static final SkyDefinition NIGHT = new SkyDefinition("night") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = y < 0 ? gradient(y, -1, 0x020308, 0, 0x101a30)
                    : gradient((float) Math.sqrt(y), 0, 0x1C2A4A, 0.4f, 0x0D1530, 1, 0x050814);
            if (y > -0.05f) {
                c = starField(c, x, y, z, 0.022f);
                c = milkyWay(c, x, y, z);
            }
            return OPAQUE | c;
        }
    };

    /** Polarlicht-Ebene (animiert, halbdurchsichtig). */
    private static final SkyDefinition AURORA_LAYER = new SkyDefinition("aurora_layer") {
        @Override
        public int color(float x, float y, float z, float t) {
            if (y < -0.02f || y > 0.85f) return 0;
            float horiz = (float) Math.sqrt(x * x + z * z) + 1e-4f;
            float ax = x / horiz, az = z / horiz; // Richtung auf dem Horizont (ohne Naht)
            float n1 = noise(ax * 2.2f + t * 0.06f, az * 2.2f, t * 0.05f);
            float n2 = noise(ax * 5f - t * 0.1f, az * 5f, 3 + t * 0.08f);
            float curtain = smooth(0.42f, 0.72f, n1 * 0.75f + n2 * 0.35f);
            float rays = 0.55f + 0.45f * (float) Math.sin((ax * 37 + az * 53) + n2 * 9 + t * 0.6f);
            float base = 0.10f + 0.1f * n1;
            float vertical = smooth(base - 0.08f, base, y) * (float) Math.exp(-Math.max(0, y - base) / 0.22f);
            float north = 0.35f + 0.65f * Math.max(0, -z / horiz);
            float a = clamp01(curtain * rays * vertical * north * 1.4f);
            if (a < 0.01f) return 0;
            int col = mix(0x3DFF9A, 0x9B5CFF, smooth(base, base + 0.35f, y));
            col = mix(col, 0x7DFFE0, n2 * 0.3f);
            return ((int) (a * 255) << 24) | col;
        }

        @Override
        public boolean animated() {
            return true;
        }
    };

    public static final SkyDefinition AURORA = new SkyDefinition("aurora") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = y < 0 ? gradient(y, -1, 0x020407, 0, 0x0C1A24)
                    : gradient((float) Math.sqrt(y), 0, 0x12303A, 0.45f, 0x0A1828, 1, 0x040810);
            if (y > -0.05f) c = starField(c, x, y, z, 0.018f);
            return OPAQUE | c;
        }

        @Override
        public SkyDefinition overlay() {
            return AURORA_LAYER;
        }
    };

    /** Planet mit Licht und Schatten. Gibt -1 zurück, wenn die Richtung den Planeten nicht trifft. */
    private static int planet(float x, float y, float z, float cx, float cy, float cz, float radius, int c1, int c2, float bands, boolean ring, int base) {
        float len = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
        cx /= len; cy /= len; cz /= len;
        float d = x * cx + y * cy + z * cz;
        // Tangenten-Basis um den Planeten
        float e1x = -cz, e1y = 0, e1z = cx;
        float l1 = (float) Math.sqrt(e1x * e1x + e1z * e1z);
        e1x /= l1; e1z /= l1;
        float e2x = cy * e1z - cz * e1y, e2y = cz * e1x - cx * e1z, e2z = cx * e1y - cy * e1x;
        float sinR = (float) Math.sin(radius);
        float u = (x * e1x + y * e1y + z * e1z) / sinR;
        float v = (x * e2x + y * e2y + z * e2z) / sinR;
        if (d <= 0) return base;
        float rr = (float) Math.sqrt(u * u + v * v);
        int out = base;
        // Ring hinter dem Planeten
        if (ring) out = ring(out, u, v, rr, false);
        if (rr <= 1) {
            float w = (float) Math.sqrt(1 - rr * rr);
            float lx = -0.55f, ly = 0.35f, lz = 0.76f;
            float shade = Math.max(0.04f, u * lx + v * ly + w * lz);
            float n = noise(u * 3 + 10, v * 3, 1);
            int col = mix(c1, c2, 0.5f + 0.5f * (float) Math.sin(v * bands + n * 3));
            col = scale(col, shade * 1.15f);
            float edge = smooth(1f, 0.96f, rr); // weiche Kante
            out = mix(out, col, edge);
        }
        if (ring) out = ring(out, u, v, rr, true);
        return out;
    }

    private static int ring(int c, float u, float v, float rr, boolean front) {
        float rv = v / 0.28f;
        float r2 = (float) Math.sqrt(u * u + rv * rv);
        if (r2 < 1.3f || r2 > 2.1f) return c;
        boolean isFront = v < 0;
        if (isFront != front) return c;
        if (!front && rr <= 1) return c;
        float bandsA = 0.55f + 0.45f * (float) Math.sin(r2 * 38);
        float a = smooth(1.3f, 1.4f, r2) * smooth(2.1f, 1.95f, r2) * 0.75f * bandsA;
        return mix(c, 0xD9C7A0, a);
    }

    public static final SkyDefinition SPACE = new SkyDefinition("space") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = 0x020206;
            float n = fbm(x * 2.5f, y * 2.5f, z * 2.5f, 5);
            float m = fbm(x * 2.5f + 7, y * 2.5f, z * 2.5f + 3, 4);
            int neb = mix(0x3B1E6E, 0x1E4F8F, m);
            c = mix(c, neb, smooth(0.45f, 0.8f, n) * 0.7f);
            c = add(c, 0xE05AA0, smooth(0.62f, 0.85f, m * n * 1.6f) * 0.3f);
            c = starField(c, x, y, z, 0.035f);
            c = planet(x, y, z, 0.6f, 0.35f, -0.7f, 0.2f, 0xC98A4B, 0xE8C39A, 14, true, c);
            c = planet(x, y, z, -0.5f, 0.22f, 0.5f, 0.08f, 0x2E6FD8, 0x6FD39A, 4, false, c);
            c = planet(x, y, z, -0.2f, 0.6f, -0.4f, 0.035f, 0x8A8A90, 0xC8C8CC, 2, false, c);
            return OPAQUE | c;
        }
    };

    public static final SkyDefinition BLITZI = new SkyDefinition("blitzi") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = y < 0 ? gradient(y, -1, 0x9FD9B6, 0, 0xE6FBEE)
                    : gradient((float) Math.sqrt(y), 0, 0xF2FFF6, 0.4f, 0xA8F0C6, 0.75f, 0x5FD896, 1, 0x2FBF71);
            float cl = clouds(x, y, z, 1.2f, 0.52f);
            c = mix(c, 0xFFFFFF, cl * 0.95f);
            // kleine Glitzerpunkte
            c = add(c, 0xFFFFFF, stars(x, y, z, 300, 0.006f) * 0.6f * smooth(0.1f, 0.5f, y));
            return OPAQUE | c;
        }
    };

    public static final SkyDefinition PURPLE_DUSK = new SkyDefinition("purple_dusk") {
        @Override
        public int color(float x, float y, float z, float t) {
            int c = y < 0 ? gradient(y, -1, 0x0E0820, 0, 0x6A2A6E)
                    : gradient(y, 0, 0xF08CC0, 0.12f, 0xB04FA8, 0.4f, 0x5B2A86, 1, 0x170F33);
            if (y > 0.25f) c = starField(c, x, y, z, 0.012f * smooth(0.25f, 0.7f, y));
            float px = x / (y + 0.1f), pz = z / (y + 0.1f);
            if (y > 0.02f) {
                float cl = smooth(0.55f, 0.75f, fbm(px * 0.7f, pz * 2.5f, 9, 5)) * smooth(0.02f, 0.1f, y) * smooth(0.45f, 0.15f, y);
                c = mix(c, 0xFFA3D0, cl * 0.6f);
            }
            return OPAQUE | c;
        }
    };

    public static final List<SkyDefinition> ALL = List.of(SUNSET, NIGHT, AURORA, SPACE, BLITZI, CLEAR_DAY, PURPLE_DUSK);
}
