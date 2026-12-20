package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.awt.Color;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Farbkreis: Winkel = Farbton, Abstand zur Mitte = Sättigung. Rechts daneben ein senkrechter Helligkeits-Balken.
 * Liefert Farben als 0xRRGGBB.
 */
public class ColorWheel extends AbstractWidget {

    private static final int CELL = 2;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private float hue, sat, val = 1f;
    private int lastColor = -1;
    private int dragging; // 0 = nein, 1 = Kreis, 2 = Helligkeit

    public ColorWheel(int x, int y, int width, int height, IntSupplier getter, IntConsumer setter) {
        super(x, y, width, height, Component.empty());
        this.getter = getter;
        this.setter = setter;
        syncFromColor();
    }

    /** Liest die aktuelle Farbe (z. B. nach Eingabe im Hex-Feld). */
    private void syncFromColor() {
        int c = getter.getAsInt();
        if (c == lastColor) return;
        float[] hsv = Color.RGBtoHSB((c >> 16) & 255, (c >> 8) & 255, c & 255, null);
        // Farbton/Sättigung bei Grau oder Schwarz nicht verlieren
        if (hsv[1] > 0.001f && hsv[2] > 0.001f) hue = hsv[0];
        if (hsv[2] > 0.001f) sat = hsv[1];
        val = hsv[2];
        lastColor = c;
    }

    private int diameter() {
        return Math.min(getHeight(), getWidth() - 16);
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        syncFromColor();
        float a = BlitziScreen.alpha();
        int d = diameter();
        int r = d / 2;
        int cx = getX() + r, cy = getY() + r;
        // Kreis aus kleinen Quadraten
        for (int py = -r; py < r; py += CELL) {
            for (int px = -r; px < r; px += CELL) {
                float dist = (float) Math.sqrt((px + 1) * (px + 1) + (py + 1) * (py + 1));
                if (dist > r) continue;
                float h = (float) (Math.atan2(py + 1, px + 1) / (Math.PI * 2));
                if (h < 0) h += 1;
                int rgb = Color.HSBtoRGB(h, dist / r, val) & 0xFFFFFF;
                g.fill(cx + px, cy + py, cx + px + CELL, cy + py + CELL, RenderUtil.withAlpha(0xFF000000 | rgb, a));
            }
        }
        // Markierung der aktuellen Farbe
        double ang = hue * Math.PI * 2;
        int mx = cx + (int) (Math.cos(ang) * sat * r), my = cy + (int) (Math.sin(ang) * sat * r);
        RenderUtil.outline(g, mx - 2, my - 2, 5, 5, RenderUtil.withAlpha(val > 0.5f ? 0xFF000000 : 0xFFFFFFFF, a));

        // Helligkeits-Balken
        int bx = getX() + d + 6, bw = 8;
        int top = Color.HSBtoRGB(hue, sat, 1f) & 0xFFFFFF;
        g.fillGradient(bx, getY(), bx + bw, getY() + d, RenderUtil.withAlpha(0xFF000000 | top, a), RenderUtil.withAlpha(0xFF000000, a));
        RenderUtil.outline(g, bx - 1, getY() - 1, bw + 2, d + 2, RenderUtil.withAlpha(Theme.BUTTON_BORDER, a));
        int vy = getY() + (int) ((1 - val) * (d - 2));
        g.fill(bx - 2, vy, bx + bw + 2, vy + 2, RenderUtil.withAlpha(0xFFFFFFFF, a));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int d = diameter();
        dragging = event.x() >= getX() + d + 3 ? 2 : 1;
        pick(event.x(), event.y());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        pick(event.x(), event.y());
    }

    private void pick(double x, double y) {
        int d = diameter();
        int r = d / 2;
        if (dragging == 2) {
            val = Mth.clamp(1f - (float) ((y - getY()) / d), 0f, 1f);
        } else {
            double px = x - (getX() + r), py = y - (getY() + r);
            float h = (float) (Math.atan2(py, px) / (Math.PI * 2));
            hue = h < 0 ? h + 1 : h;
            sat = Mth.clamp((float) (Math.sqrt(px * px + py * py) / r), 0f, 1f);
        }
        int rgb = Color.HSBtoRGB(hue, sat, val) & 0xFFFFFF;
        lastColor = rgb;
        setter.accept(rgb);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
