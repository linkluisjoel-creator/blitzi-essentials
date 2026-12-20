package de.blitzi.blitziessentials.slotlock;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Zeigt im geöffneten Inventar kurz einen Hinweis oben in der Mitte an,
 * z. B. "Nochmal Q drücken zum Droppen". Blendet sich am Ende sanft aus.
 */
public final class SlotLockHintRenderer {
    private SlotLockHintRenderer() {}

    @Nullable private static Component text;
    private static int color;
    private static long shownAt;
    private static long duration;

    public static void show(Component message, int textColor, long durationMs) {
        text = message;
        color = textColor;
        shownAt = System.currentTimeMillis();
        duration = durationMs;
    }

    public static void clear() {
        text = null;
    }

    /** Wird nach dem Zeichnen jedes Inventar-Fensters aufgerufen. */
    public static void render(Screen screen, GuiGraphics g) {
        if (text == null) return;

        long elapsed = System.currentTimeMillis() - shownAt;
        if (elapsed > duration) {
            text = null;
            return;
        }

        // In den letzten 250 ms ausblenden
        float alpha = Math.min(1f, (duration - elapsed) / 250f);
        if (alpha <= 0.05f) return;

        Font font = Minecraft.getInstance().font;
        int w = font.width(text) + 16;
        int h = 18;
        int x = (screen.width - w) / 2;
        int y = 8;
        if (screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> c) {
            // über der Kit-Anzeige, aber nicht über den Bildschirmrand hinaus
            y = Math.max(2, ((de.blitzi.blitziessentials.mixin.AbstractContainerScreenAccessor) c).blitzi$getTopPos() - 40);
        }

        g.nextStratum(); // über allem anderen zeichnen
        RenderUtil.roundedRect(g, x - 1, y - 1, w + 2, h + 2, 7, RenderUtil.withAlpha(color, alpha * 0.9f));
        RenderUtil.roundedRect(g, x, y, w, h, 6, RenderUtil.withAlpha(Theme.PANEL, alpha));
        g.drawCenteredString(font, text, screen.width / 2, y + 5, RenderUtil.withAlpha(Theme.TEXT, alpha));
    }
}
