package de.blitzi.blitziessentials.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Tooltips im Blitzi-Design (abgerundetes Panel, umgebrochen). Ein Menü setzt pro Bild höchstens einen
 * Tooltip mit {@link #set}; {@link BlitziScreen} zeichnet ihn ganz oben – nach kurzer Verzögerung und weich eingeblendet.
 */
public final class Tooltips {
    private Tooltips() {}

    private static final int MAX_W = 200;
    @Nullable private static Component pending;
    @Nullable private static String shownKey;
    private static long since;

    /** Tooltip für dieses Bild (Text an Mausposition). */
    public static void set(@Nullable Component text) {
        if (text != null) pending = text;
    }

    /** Wurde in diesem Bild schon ein Tooltip gesetzt? */
    public static boolean has() {
        return pending != null;
    }

    public static void render(GuiGraphics g, int mouseX, int mouseY, int screenW, int screenH) {
        Component text = pending;
        pending = null;
        if (text == null) {
            shownKey = null;
            return;
        }
        String key = text.getString();
        if (!key.equals(shownKey)) {
            shownKey = key;
            since = Anim.now();
        }
        long age = Anim.now() - since;
        if (age < 250) return; // kurze Verzögerung, damit beim Drüberfahren nichts flackert
        float a = Anim.easeOutCubic((age - 250) / 150f);

        Font font = Minecraft.getInstance().font;
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(text, MAX_W));
        int w = 0;
        for (FormattedCharSequence l : lines) w = Math.max(w, font.width(l));
        w += 12;
        int h = lines.size() * 10 + 8;
        int x = mouseX + 10, y = mouseY + 12;
        if (x + w > screenW - 4) x = Math.max(4, mouseX - w - 6);
        if (y + h > screenH - 4) y = Math.max(4, mouseY - h - 6);
        g.nextStratum();
        UI.shadow(g, x, y, w, h, a);
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(0xF0101218, a), RenderUtil.withAlpha(Theme.ACCENT, a * 0.8f));
        int ty = y + 5;
        for (FormattedCharSequence l : lines) {
            g.drawString(font, l, x + 6, ty, RenderUtil.withAlpha(Theme.TEXT, a), false);
            ty += 10;
        }
    }
}
