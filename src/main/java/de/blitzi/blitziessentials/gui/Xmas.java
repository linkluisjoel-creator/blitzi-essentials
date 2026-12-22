package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Weihnachts-Deko für das Theme "Weihnachten": fallender Schnee, Lichterkette,
 * Schneehaube auf den Fenstern und Stechpalmen-Zweige in den Ecken.
 * Alles wird nur aus der Zeit berechnet (kein Zustand), damit es nichts kostet.
 */
public final class Xmas {
    private Xmas() {}

    private static final int SNOW = 0xFFF4F8FF, SNOW_SHADE = 0xFFC9D8EE;
    private static final int[] BULBS = {0xFFFF4040, 0xFFFFD34D, 0xFF3DDC84, 0xFF4DA3FF};

    /** Ist das Weihnachts-Theme aktiv? */
    public static boolean on() {
        return Theme.XMAS;
    }

    /** Fallende Schneeflocken im Bereich (x, y, w, h). */
    public static void snow(GuiGraphics g, int x, int y, int w, int h, int count, float a) {
        if (!Anim.enabled()) return;
        long t = Anim.now();
        for (int i = 0; i < count; i++) {
            float seed = (i * 0.6180339f) % 1f;
            float speed = 0.010f + ((i * 37) % 13) / 1100f;           // Pixel pro ms
            float fy = ((t * speed) + seed * (h + 10)) % (h + 10) - 5;
            float sway = (float) Math.sin(t / 1500.0 + i * 1.3) * 6f;
            float fx = x + ((i * 0.3819660f) % 1f) * w + sway;
            float fade = Math.max(0f, Math.min(1f, Math.min((fy + 5) / 20f, (h - fy) / 20f)));
            float alpha = (0.45f + 0.35f * ((i * 7) % 5) / 4f) * fade * a;
            int c = RenderUtil.withAlpha(SNOW, alpha);
            int px = (int) fx, py = (int) (y + fy);
            if (i % 5 == 0) {
                // größere Flocke: kleines Kreuz
                g.fill(px - 1, py, px + 2, py + 1, c);
                g.fill(px, py - 1, px + 1, py + 2, c);
            } else {
                g.fill(px, py, px + 1 + (i % 3 == 0 ? 1 : 0), py + 1 + (i % 3 == 0 ? 1 : 0), c);
            }
        }
    }

    /** Lichterkette von x1 bis x2: durchhängendes Kabel mit blinkenden bunten Lämpchen. */
    public static void lights(GuiGraphics g, int x1, int x2, int y, float a) {
        int wire = RenderUtil.withAlpha(0xFF1E3B2A, a);
        int span = 34;                                  // Abstand der Aufhängungen
        long t = Anim.enabled() ? Anim.now() : 0;
        for (int x = x1; x < x2; x++) {
            float p = ((x - x1) % span) / (float) span;
            int sag = (int) (Math.sin(p * Math.PI) * 4);
            g.fill(x, y + sag, x + 1, y + sag + 1, wire);
        }
        int n = 0;
        for (int x = x1 + span / 4; x < x2 - 2; x += span / 2, n++) {
            float p = ((x - x1) % span) / (float) span;
            int sag = (int) (Math.sin(p * Math.PI) * 4);
            int c = BULBS[n % BULBS.length];
            // langsames, versetztes Blinken
            float glow = 0.55f + 0.45f * (float) Math.sin(t / 420.0 + n * 1.9);
            int by = y + sag + 1;
            g.fill(x - 1, by + 1, x + 3, by + 6, RenderUtil.withAlpha(c, a * glow * 0.25f)); // Schein
            g.fill(x, by, x + 2, by + 1, RenderUtil.withAlpha(0xFF6B7A70, a));               // Fassung
            g.fill(x, by + 1, x + 2, by + 4, RenderUtil.withAlpha(Anim.lerpColor(0xFF000000 | (c & 0x7F7F7F), c, glow), a));
            g.fill(x, by + 1, x + 1, by + 2, RenderUtil.withAlpha(0xFFFFFFFF, a * glow * 0.7f)); // Glanz
        }
    }

    /** Schneehaube auf der Oberkante eines Fensters: dicke, weiche Schneeschicht mit Hügeln und Eiszapfen. */
    public static void snowCap(GuiGraphics g, int x, int y, int w, int radius, float a) {
        int c = RenderUtil.withAlpha(SNOW, a), shade = RenderUtil.withAlpha(SNOW_SHADE, a);
        int ice = RenderUtil.withAlpha(0xFFDDEBFF, a * 0.85f);
        // Grundschicht: liegt auf dem Rand, an den Ecken abgerundet
        RenderUtil.roundedRect(g, x - 1, y - 3, w + 2, 5, 2, c);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, shade);             // Schatten an der Unterkante
        // Hügel (feste Positionen aus der Breite, damit nichts flackert)
        for (int i = x + 6, k = 0; i < x + w - 12; i += 13 + (k * 7) % 9, k++) {
            int bw = 8 + (k * 5) % 7, bh = 2 + (k % 2);
            RenderUtil.roundedRect(g, i, y - 3 - bh, bw, bh + 2, Math.min(3, bw / 2), c);
            // ab und zu ein Eiszapfen
            if (k % 3 == 1) {
                int ix = i + bw / 2;
                g.fill(ix, y + 3, ix + 2, y + 5, ice);
                g.fill(ix, y + 5, ix + 1, y + 7 + k % 2, ice);
            }
        }
    }

    /** Stechpalme 13×9 (Pixel-Art): G = Blatt, D = dunkle Ader, R = Beere, H = Glanz. */
    private static final String[] HOLLY = {
            "..G.......G..",
            ".GGG.....GGG.",
            "GGDGG...GGDGG",
            ".GGDGG.GGDGG.",
            "..GGDRRRDGG..",
            ".GGGRHRRHGGG.",
            "GGG..RRRR.GGG",
            ".G...RHRR..G.",
            "......RR....."};

    /** Stechpalmen-Zweig mit Beeren; mit right=true gespiegelt. */
    public static void holly(GuiGraphics g, int x, int y, boolean right, float a) {
        holly(g, x, y, right, 1f, a);
    }

    /** Stechpalme in beliebiger Größe (scale 2 = doppelt so groß). */
    public static void holly(GuiGraphics g, int x, int y, boolean right, float scale, float a) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        x = 0;
        y = 0;
        int green = RenderUtil.withAlpha(0xFF2FA35A, a), dark = RenderUtil.withAlpha(0xFF1D6B3A, a);
        int red = RenderUtil.withAlpha(0xFFE0313B, a), hi = RenderUtil.withAlpha(0xFFFFA0A0, a);
        for (int r = 0; r < HOLLY.length; r++) {
            String row = HOLLY[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(right ? row.length() - 1 - c : c);
                if (ch == '.') continue;
                int col = ch == 'G' ? green : ch == 'D' ? dark : ch == 'R' ? red : hi;
                g.fill(x + c, y + r, x + c + 1, y + r + 1, col);
            }
        }
        g.pose().popMatrix();
    }

    /** Christbaumkugel (7×8) an einem goldenen Faden, schaukelt leicht. */
    public static void bauble(GuiGraphics g, int x, int y, int len, int color, int i, float a) {
        float sway = Anim.enabled() ? (float) Math.sin(Anim.now() / 900.0 + i * 2.1) * 1.5f : 0f;
        int sx = Math.round(x + sway);
        g.fill(x, y, x + 1, y + len, RenderUtil.withAlpha(0xFFD9C27A, a * 0.8f));
        int by = y + len;
        int c = RenderUtil.withAlpha(color, a), dark = RenderUtil.withAlpha(Anim.lerpColor(color, 0xFF000000, 0.35f), a);
        g.fill(sx - 1, by, sx + 2, by + 2, RenderUtil.withAlpha(0xFFF2C94C, a));      // Kappe
        g.fill(sx - 2, by + 2, sx + 3, by + 9, c);
        g.fill(sx - 3, by + 3, sx + 4, by + 8, c);
        g.fill(sx - 3, by + 6, sx + 4, by + 8, dark);
        g.fill(sx - 2, by + 8, sx + 3, by + 9, dark);
        g.fill(sx - 2, by + 3, sx, by + 5, RenderUtil.withAlpha(0xFFFFFFFF, a * 0.75f)); // Glanz
    }

    /** Komplette Fenster-Deko: Schneehaube, Stechpalmen in beiden oberen Ecken, zwei Kugeln. */
    public static void window(GuiGraphics g, int x, int y, int w, int radius, float a) {
        snowCap(g, x, y, w, radius, a);
        holly(g, x - 6, y - 9, false, 1.5f, a);
        holly(g, x + w - 14, y - 9, true, 1.5f, a);
        bauble(g, x + 24, y + 2, 6, 0xFFE0313B, 0, a);
        bauble(g, x + 34, y + 2, 11, 0xFFF2C94C, 1, a);
        bauble(g, x + w - 25, y + 2, 9, 0xFF3DA5E0, 2, a);
        bauble(g, x + w - 35, y + 2, 5, 0xFFE0313B, 3, a);
    }
}
