package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.awt.Color;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Farbwähler: Farbkreis (Farbton + Sättigung), Helligkeit, optional Transparenz, HEX-Feld zum Eintippen
 * und die zuletzt benutzten Farben. Farben als 0xAARRGGBB (ohne Transparenz-Balken immer Alpha FF).
 */
public class ColorPicker extends AbstractWidget implements BlitziScreen.KeyCapture {

    private static final int CELL = 2, BAR = 8, GAP = 4, HEX_H = 14, RECENT = 12;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final boolean alpha;
    private float hue, sat, val = 1f, alphaV = 1f;
    private int lastColor = 0x12345678;
    private int dragging; // 1 Kreis, 2 Helligkeit, 3 Transparenz
    private boolean editingHex;
    private String hexText = "";

    public ColorPicker(int x, int y, int width, int height, boolean alpha, IntSupplier getter, IntConsumer setter) {
        super(x, y, width, height, Component.empty());
        this.getter = getter;
        this.setter = setter;
        this.alpha = alpha;
        sync();
    }

    /** Empfohlene Höhe für eine Breite. */
    public static int heightFor(int width) {
        return Math.min(90, width - 2 * (BAR + GAP)) + GAP + HEX_H + GAP + RECENT;
    }

    private void sync() {
        int c = getter.getAsInt();
        if (!alpha) c |= 0xFF000000;
        if (c == lastColor) return;
        lastColor = c;
        float[] hsb = Color.RGBtoHSB((c >> 16) & 255, (c >> 8) & 255, c & 255, null);
        if (hsb[2] > 0.01f && hsb[1] > 0.01f) hue = hsb[0];
        if (hsb[2] > 0.01f) sat = hsb[1];
        val = hsb[2];
        alphaV = ((c >>> 24) & 255) / 255f;
    }

    private int color() {
        int rgb = Color.HSBtoRGB(hue, sat, val) & 0xFFFFFF;
        return ((alpha ? Math.round(alphaV * 255) : 255) << 24) | rgb;
    }

    private void emit() {
        lastColor = color();
        setter.accept(lastColor);
    }

    // Aufteilung
    private int wheelSize() {
        int bars = alpha ? 2 : 1;
        return Math.max(20, Math.min(getHeight() - GAP - HEX_H - GAP - RECENT, getWidth() - bars * (BAR + GAP)));
    }

    private int barX(int i) {
        return getX() + wheelSize() + GAP + i * (BAR + GAP);
    }

    private int hexY() {
        return getY() + wheelSize() + GAP;
    }

    private int recentY() {
        return hexY() + HEX_H + GAP;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        sync();
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        int x = getX(), y = getY(), s = wheelSize();
        float r = s / 2f;
        // Farbkreis aus kleinen Zellen
        for (int py = 0; py < s; py += CELL) {
            for (int px = 0; px < s; px += CELL) {
                float dx = px + CELL / 2f - r, dy = py + CELL / 2f - r;
                float d = (float) Math.sqrt(dx * dx + dy * dy) / r;
                if (d > 1f) continue;
                float h = (float) (Math.atan2(dy, dx) / (Math.PI * 2) + 1) % 1f;
                int c = Color.HSBtoRGB(h, d, val);
                g.fill(x + px, y + py, x + px + CELL, y + py + CELL, RenderUtil.withAlpha(0xFF000000 | c, a));
            }
        }
        // Markierung
        double ang = hue * Math.PI * 2;
        int mx = x + (int) (r + Math.cos(ang) * sat * r), my = y + (int) (r + Math.sin(ang) * sat * r);
        RenderUtil.outline(g, mx - 2, my - 2, 5, 5, RenderUtil.withAlpha(0xFFFFFFFF, a));
        RenderUtil.outline(g, mx - 3, my - 3, 7, 7, RenderUtil.withAlpha(0xFF000000, a));

        // Helligkeit
        int full = Color.HSBtoRGB(hue, sat, 1f) | 0xFF000000;
        int bx = barX(0);
        g.fillGradient(bx, y, bx + BAR, y + s, RenderUtil.withAlpha(full, a), RenderUtil.withAlpha(0xFF000000, a));
        int vy = y + (int) ((1 - val) * (s - 2));
        g.fill(bx - 1, vy, bx + BAR + 1, vy + 2, RenderUtil.withAlpha(0xFFFFFFFF, a));
        // Transparenz (Schachbrett + Verlauf)
        if (alpha) {
            int ax = barX(1);
            for (int cy = 0; cy < s; cy += 4) {
                for (int cx = 0; cx < BAR; cx += 4) {
                    boolean dark = ((cx + cy) / 4) % 2 == 0;
                    g.fill(ax + cx, y + cy, ax + Math.min(BAR, cx + 4), y + Math.min(s, cy + 4), RenderUtil.withAlpha(dark ? 0xFF808080 : 0xFFC0C0C0, a));
                }
            }
            int rgb = color() & 0xFFFFFF;
            g.fillGradient(ax, y, ax + BAR, y + s, RenderUtil.withAlpha(0xFF000000 | rgb, a), RenderUtil.withAlpha(rgb, a));
            int ay = y + (int) ((1 - alphaV) * (s - 2));
            g.fill(ax - 1, ay, ax + BAR + 1, ay + 2, RenderUtil.withAlpha(0xFFFFFFFF, a));
        }

        // HEX-Feld + Farbvorschau
        int hy = hexY(), w = getWidth();
        RenderUtil.roundedRect(g, x, hy, HEX_H, HEX_H, 3, RenderUtil.withAlpha(color() | (alpha ? 0 : 0xFF000000), a));
        String hex = editingHex ? hexText + ((de.blitzi.blitziessentials.gui.Anim.now() / 400) % 2 == 0 ? "_" : "")
                : (alpha ? String.format("#%08X", color()) : String.format("#%06X", color() & 0xFFFFFF));
        RenderUtil.roundedBox(g, x + HEX_H + 3, hy, w - HEX_H - 3, HEX_H, Theme.radius(HEX_H), RenderUtil.withAlpha(Theme.FIELD, a),
                RenderUtil.withAlpha(editingHex ? Theme.ACCENT : Theme.BUTTON_BORDER, a));
        g.drawString(font, hex, x + HEX_H + 8, hy + 3, RenderUtil.withAlpha(Theme.TEXT, a), false);

        // Zuletzt benutzt
        List<Integer> recent = BlitziConfig.get().general.recentColors;
        int ry = recentY();
        for (int i = 0; i < recent.size() && (i + 1) * (RECENT + 2) <= w; i++) {
            int rx = x + i * (RECENT + 2);
            RenderUtil.roundedRect(g, rx, ry, RECENT, RECENT, 3, RenderUtil.withAlpha(0xFF000000 | recent.get(i), a));
        }
    }

    private void pick(double mx, double my) {
        int s = wheelSize();
        float r = s / 2f;
        switch (dragging) {
            case 1 -> {
                double dx = mx - getX() - r, dy = my - getY() - r;
                hue = (float) ((Math.atan2(dy, dx) / (Math.PI * 2) + 1) % 1);
                sat = (float) Mth.clamp(Math.sqrt(dx * dx + dy * dy) / r, 0, 1);
                if (val < 0.05f) val = 1f;
            }
            case 2 -> val = (float) Mth.clamp(1 - (my - getY()) / s, 0, 1);
            case 3 -> alphaV = (float) Mth.clamp(1 - (my - getY()) / s, 0, 1);
            default -> {
                return;
            }
        }
        emit();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int s = wheelSize();
        editingHex = false;
        if (my < getY() + s) {
            if (mx < getX() + s) dragging = 1;
            else if (mx >= barX(0) && mx < barX(0) + BAR) dragging = 2;
            else if (alpha && mx >= barX(1) && mx < barX(1) + BAR) dragging = 3;
            pick(mx, my);
        } else if (my >= hexY() && my < hexY() + HEX_H) {
            editingHex = true;
            hexText = "";
        } else if (my >= recentY()) {
            int i = (int) ((mx - getX()) / (RECENT + 2));
            List<Integer> recent = BlitziConfig.get().general.recentColors;
            if (i >= 0 && i < recent.size()) {
                int c = recent.get(i);
                lastColor = 0;
                setter.accept((alpha ? (getter.getAsInt() & 0xFF000000) : 0xFF000000) | c);
                sync();
            }
        }
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        pick(event.x(), event.y());
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        if (dragging != 0) remember(color() & 0xFFFFFF);
        dragging = 0;
    }

    /** Merkt sich eine Farbe in "Zuletzt benutzt" (höchstens 10). */
    public static void remember(int rgb) {
        List<Integer> recent = BlitziConfig.get().general.recentColors;
        recent.remove((Integer) rgb);
        recent.add(0, rgb);
        while (recent.size() > 10) recent.remove(recent.size() - 1);
        BlitziConfig.save();
    }

    @Override
    public boolean capturing() {
        return editingHex;
    }

    @Override
    public boolean captureKey(KeyEvent event) {
        switch (event.key()) {
            case 256 -> editingHex = false;
            case 257, 335 -> {
                editingHex = false;
                String t = hexText.replace("#", "");
                try {
                    if (t.length() == 6 || t.length() == 8) {
                        long v = Long.parseLong(t, 16);
                        int c = t.length() == 6 ? (int) (0xFF000000L | v) : (int) v;
                        lastColor = 0;
                        setter.accept(alpha ? c : (c | 0xFF000000));
                        sync();
                        remember(c & 0xFFFFFF);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            case 259 -> {
                if (!hexText.isEmpty()) hexText = hexText.substring(0, hexText.length() - 1);
            }
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!editingHex) return false;
        String c = event.codepointAsString();
        if (c.matches("[0-9a-fA-F#]") && hexText.length() < 9) hexText += c.toUpperCase();
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) editingHex = false;
        super.setFocused(focused);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
