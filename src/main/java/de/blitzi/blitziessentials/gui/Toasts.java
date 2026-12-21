package de.blitzi.blitziessentials.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Kleine Meldungen oben rechts ("Gespeichert", "Code kopiert" …). Gleiten herein und blenden aus.
 * Werden in allen Blitzi-Menüs und im Spiel (HUD) gezeichnet.
 */
public final class Toasts {
    private Toasts() {}

    public enum Type {
        INFO, SUCCESS, ERROR
    }

    private record Toast(Component text, Type type, long start, long duration) {}

    private static final List<Toast> TOASTS = new ArrayList<>();
    private static final int MAX = 4;

    public static void show(Component text) {
        show(text, Type.INFO);
    }

    public static void success(Component text) {
        show(text, Type.SUCCESS);
    }

    public static void error(Component text) {
        show(text, Type.ERROR);
    }

    public static synchronized void show(Component text, Type type) {
        TOASTS.removeIf(t -> t.text.getString().equals(text.getString())); // gleiche Meldung nicht doppelt
        TOASTS.add(new Toast(text, type, Anim.now(), 2600));
        while (TOASTS.size() > MAX) TOASTS.remove(0);
    }

    private static int color(Type type) {
        return switch (type) {
            case SUCCESS -> Theme.ON;
            case ERROR -> Theme.DANGER;
            default -> Theme.ACCENT;
        };
    }

    public static synchronized void render(GuiGraphics g, int screenW) {
        if (TOASTS.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        long now = Anim.now();
        int y = 6;
        Iterator<Toast> it = TOASTS.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            long age = now - t.start;
            if (age > t.duration) {
                it.remove();
                continue;
            }
            float in = Anim.easeOutCubic(age / 220f);
            float out = 1f - Math.max(0f, (age - (t.duration - 300)) / 300f);
            float a = Math.min(in, out);
            int w = Math.min(screenW - 12, font.width(t.text) + 22);
            int x = screenW - w - 6 + (int) ((1f - in) * 30);
            int h = 18;
            int accent = color(t.type);
            UI.shadow(g, x, y, w, h, a);
            RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(Theme.PANEL | 0xFF000000, a), RenderUtil.withAlpha(Theme.PANEL_BORDER, a));
            RenderUtil.roundedRect(g, x + 4, y + 5, 3, h - 10, 1, RenderUtil.withAlpha(accent, a));
            g.drawString(font, RenderUtil.ellipsize(font, t.text, w - 18), x + 12, y + 5, RenderUtil.withAlpha(Theme.TEXT, a), false);
            y += (int) ((h + 4) * Math.min(1f, out * 2));
        }
    }
}
