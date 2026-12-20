package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Weiches Scrollen für Listen und Kachel-Raster inkl. Scrollbalken.
 * Ablauf: setBounds(...) → jedes Bild update() → offset() zum Verschieben benutzen.
 */
public class ScrollState {

    private float target;    // Ziel-Position
    private float current;   // aktuelle (animierte) Position
    private int contentHeight;
    private int viewHeight;
    private boolean dragging;
    private final Anim.Clock clock = new Anim.Clock();

    /** Setzt die Gesamthöhe des Inhalts und die sichtbare Höhe. */
    public void setBounds(int contentHeight, int viewHeight) {
        this.contentHeight = contentHeight;
        this.viewHeight = viewHeight;
        target = clamp(target);
        current = clamp(current);
    }

    public int maxScroll() {
        return Math.max(0, contentHeight - viewHeight);
    }

    private float clamp(float v) {
        return Math.max(0, Math.min(maxScroll(), v));
    }

    /** Pro Bild aufrufen. */
    public void update() {
        current = Anim.approach(current, target, 16f, clock.tick());
    }

    /** Aktuelle Verschiebung in Pixeln. */
    public int offset() {
        return Math.round(current);
    }

    /** Mausrad: amount > 0 = nach oben. */
    public void scroll(double amount) {
        target = clamp(target - (float) amount * 24f);
    }

    /** Scrollt so, dass ein Bereich sichtbar ist. */
    public void ensureVisible(int top, int bottom) {
        if (top < target) target = clamp(top);
        else if (bottom > target + viewHeight) target = clamp(bottom - viewHeight);
    }

    public void reset() {
        target = current = 0;
    }

    // ----- Scrollbalken -----

    /** Zeichnet den Scrollbalken rechts neben dem Bereich (x = linke Kante des Balkens). */
    public void renderBar(GuiGraphics g, int x, int top, float alpha) {
        if (maxScroll() <= 0) return;
        int trackH = viewHeight;
        int thumbH = Math.max(16, (int) ((float) viewHeight / contentHeight * trackH));
        int thumbY = top + (int) ((trackH - thumbH) * (current / maxScroll()));
        RenderUtil.roundedRect(g, x, top, 4, trackH, 2, RenderUtil.withAlpha(0x40FFFFFF, alpha));
        RenderUtil.roundedRect(g, x, thumbY, 4, thumbH, 2, RenderUtil.withAlpha(dragging ? Theme.ACCENT : 0xC0FFFFFF, alpha));
    }

    /** Startet das Ziehen am Scrollbalken, wenn die Maus darauf ist. */
    public boolean startDrag(double mouseX, double mouseY, int barX, int top) {
        if (maxScroll() > 0 && mouseX >= barX - 2 && mouseX <= barX + 6 && mouseY >= top && mouseY <= top + viewHeight) {
            dragging = true;
            dragTo(mouseY, top);
            return true;
        }
        return false;
    }

    public boolean drag(double mouseY, int top) {
        if (!dragging) return false;
        dragTo(mouseY, top);
        return true;
    }

    private void dragTo(double mouseY, int top) {
        float rel = (float) ((mouseY - top) / Math.max(1, viewHeight));
        target = current = clamp(rel * maxScroll());
    }

    public void stopDrag() {
        dragging = false;
    }
}
