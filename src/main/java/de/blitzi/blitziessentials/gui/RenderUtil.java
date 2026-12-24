package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Zeichen-Helfer: abgerundete Rechtecke, Symbole, gekürzte Texte, skalierte Items.
 */
public final class RenderUtil {
    private RenderUtil() {}

    /**
     * Einheitlicher Radius: jeder "normale" Radius (ab 3 px) wird zum Standard-Radius des Themes (4 px).
     * Kleine Radien (Balken, Punkte) bleiben, wie sie sind.
     */
    public static int norm(int r) {
        return r >= 3 ? Theme.RADIUS : r;
    }

    /** Gefülltes Rechteck mit abgerundeten Ecken (Radius r, siehe {@link #norm}). */
    public static void roundedRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        rawRect(g, x, y, w, h, norm(r), color);
    }

    private static void rawRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0 || ((color >>> 24) & 0xFF) == 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Abgerundetes Rechteck mit 1-Pixel-Rahmen (am schönsten mit undurchsichtigen Farben). */
    public static void roundedBox(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
        r = norm(r);
        rawRect(g, x, y, w, h, r, border);
        rawRect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    /**
     * Nur der 1-Pixel-Rand eines abgerundeten Rechtecks (ohne Füllung).
     * Für halbtransparente Panels: Rand und Füllung überlagern sich so nicht.
     */
    public static void roundedOutline(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 2 || h <= 2 || ((color >>> 24) & 0xFF) == 0) return;
        r = norm(r);
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        int[] inset = new int[r + 1];
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            inset[i] = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
        }
        inset[r] = 0;
        // oben und unten: volle Linie
        g.fill(x + inset[0], y, x + w - inset[0], y + 1, color);
        g.fill(x + inset[0], y + h - 1, x + w - inset[0], y + h, color);
        // Ecken: pro Zeile das Stück bis zum Einzug der nächsten Zeile
        for (int i = 1; i < r; i++) {
            int a = inset[i];
            int len = Math.max(1, inset[i - 1] - a);
            g.fill(x + a, y + i, x + a + len, y + i + 1, color);
            g.fill(x + w - a - len, y + i, x + w - a, y + i + 1, color);
            g.fill(x + a, y + h - i - 1, x + a + len, y + h - i, color);
            g.fill(x + w - a - len, y + h - i - 1, x + w - a, y + h - i, color);
        }
        // Seiten
        g.fill(x, y + r, x + 1, y + h - r, color);
        g.fill(x + w - 1, y + r, x + w, y + h - r, color);
    }

    /** Nur ein Rahmen (eckig), z. B. um Inventar-Slots. */
    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.renderOutline(x, y, w, h, color);
    }

    /** Multipliziert die Deckkraft einer Farbe mit alpha (0.0 – 1.0). */
    public static int withAlpha(int color, float alpha) {
        int a = (int) (((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, alpha)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Macht aus 0xRRGGBB eine undurchsichtige Farbe 0xFFRRGGBB. */
    public static int opaque(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    /** Kleines Schloss-Symbol (7×8 Pixel). */
    public static void lockIcon(GuiGraphics g, int x, int y, int color) {
        g.fill(x + 2, y, x + 5, y + 1, color);
        g.fill(x + 1, y + 1, x + 2, y + 4, color);
        g.fill(x + 5, y + 1, x + 6, y + 4, color);
        g.fill(x, y + 3, x + 7, y + 8, color);
        g.fill(x + 3, y + 5, x + 4, y + 7, 0xFF000000);
    }

    /** Kürzt einen Text mit "...", wenn er breiter als maxWidth ist. */
    public static FormattedCharSequence ellipsize(Font font, Component text, int maxWidth) {
        if (font.width(text) <= maxWidth) return text.getVisualOrderText();
        FormattedText cut = font.substrByWidth(text, Math.max(0, maxWidth - font.width("...")));
        return Language.getInstance().getVisualOrder(FormattedText.composite(cut, FormattedText.of("...")));
    }

    /** Zeichnet ein Item vergrößert/verkleinert (scale 2 = 32×32 Pixel). */
    public static void renderItemScaled(GuiGraphics g, ItemStack stack, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.renderItem(stack, 0, 0);
        g.pose().popMatrix();
    }

    /** Text zentriert mit Skalierung (z. B. für große Überschriften). */
    public static void drawScaledCentered(GuiGraphics g, Font font, Component text, float cx, float y, float scale, int color, boolean shadow) {
        g.pose().pushMatrix();
        g.pose().translate(cx, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, -font.width(text) / 2, 0, color, shadow);
        g.pose().popMatrix();
    }

    /** Text linksbündig mit Skalierung. */
    public static void drawScaledLeft(GuiGraphics g, Font font, Component text, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, 0, 0, color, Theme.shadow());
        g.pose().popMatrix();
    }

    /** Farbe als "#RRGGBB". */
    public static String toHex(int rgb) {
        return String.format("#%06X", rgb & 0xFFFFFF);
    }

    /** Liest "#RRGGBB" oder "RRGGBB" ein; bei Fehler -1. */
    public static int parseHex(String text) {
        String s = text.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() != 6) return -1;
        try {
            return Integer.parseInt(s, 16);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
