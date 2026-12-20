package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Kleine Zeichen-Helfer für abgerundete Rechtecke.
 * Minecraft kann von Haus aus nur eckige Rechtecke füllen – die Ecken werden hier
 * Zeile für Zeile "angeschrägt", sodass ein runder Eindruck entsteht.
 */
public final class RenderUtil {
    private RenderUtil() {}

    /** Gefülltes Rechteck mit abgerundeten Ecken (Radius r in Pixeln). */
    public static void roundedRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));

        // Mittelteil (ohne die oberen/unteren r Zeilen)
        g.fill(x, y + r, x + w, y + h - r, color);

        // Obere und untere Zeilen mit eingerückten Ecken (Kreisformel)
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);                 // oben
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);         // unten
        }
    }

    /**
     * Abgerundetes Rechteck mit Rahmen.
     * Zuerst wird die Rahmenfarbe gezeichnet, darüber (1 px kleiner) die Füllfarbe.
     * Funktioniert am schönsten mit undurchsichtigen Farben.
     */
    public static void roundedBox(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
        roundedRect(g, x, y, w, h, r, border);
        roundedRect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    /** Ändert die Deckkraft einer Farbe (alpha 0.0 – 1.0). */
    public static int withAlpha(int color, float alpha) {
        int a = (int) (((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, alpha)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Zeichnet ein kleines Schloss-Symbol (ca. 7×8 Pixel) an Position x/y. */
    public static void lockIcon(GuiGraphics g, int x, int y, int color) {
        // Bügel
        g.fill(x + 2, y, x + 5, y + 1, color);
        g.fill(x + 1, y + 1, x + 2, y + 4, color);
        g.fill(x + 5, y + 1, x + 6, y + 4, color);
        // Körper
        g.fill(x, y + 3, x + 7, y + 8, color);
        // Schlüsselloch
        g.fill(x + 3, y + 5, x + 4, y + 7, 0xFF000000);
    }
}
