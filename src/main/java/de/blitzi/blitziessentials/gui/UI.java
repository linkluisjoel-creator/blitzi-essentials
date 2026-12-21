package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.GuiGraphics;

/** Zeichen-Bausteine im Blitzi-Design: Panels, Karten, Schatten, Trennlinien. */
public final class UI {
    private UI() {}

    /** Weicher Schatten unter einer Fläche. */
    public static void shadow(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        for (int i = 1; i <= 3; i++) {
            int a = (int) ((0x30 - i * 0x0C) * alpha);
            if (a <= 0) continue;
            RenderUtil.roundedRect(g, x - i + 1, y - i + 2, w + i * 2 - 2, h + i * 2 - 1, Theme.radius(h) + i, a << 24);
        }
    }

    /** Panel (große Fläche, z. B. Seitenleiste, Dialog). */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h) + 2, RenderUtil.withAlpha(Theme.PANEL, alpha), RenderUtil.withAlpha(Theme.PANEL_BORDER, alpha));
    }

    /** Karte (z. B. Funktion auf der Startseite), hover = 0 … 1 für die Hervorhebung. */
    public static void card(GuiGraphics g, int x, int y, int w, int h, float hover, float alpha) {
        hover = Anim.hover(hover);
        shadow(g, x, y, w, h, alpha * (0.5f + hover * 0.5f));
        int fill = Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, hover);
        int border = Anim.lerpColor(Theme.PANEL_BORDER, Theme.ACCENT, hover * 0.8f);
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(fill, alpha), RenderUtil.withAlpha(border, alpha));
    }

    /** Waagerechte Trennlinie. */
    public static void separator(GuiGraphics g, int x, int y, int w, float alpha) {
        g.fill(x, y, x + w, y + 1, RenderUtil.withAlpha(Theme.HEADER_LINE, alpha));
    }

    /** Akzent-Linie (einfarbig, Verlauf oder Regenbogen je nach Theme). */
    public static void accentLine(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        if (Theme.ACCENT_MODE == 0) {
            RenderUtil.roundedRect(g, x, y, w, h, h / 2, RenderUtil.withAlpha(Theme.ACCENT, alpha));
            return;
        }
        int steps = Math.max(1, w / 3);
        for (int i = 0; i < steps; i++) {
            int x0 = x + i * w / steps, x1 = x + (i + 1) * w / steps;
            g.fill(x0, y, x1, y + h, RenderUtil.withAlpha(Theme.accentAt(i / (float) Math.max(1, steps - 1)), alpha));
        }
    }
}
