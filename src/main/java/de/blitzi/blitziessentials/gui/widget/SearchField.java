package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Suchfeld: Lupe links, Platzhalter-Text, "×" rechts zum Leeren. */
public class SearchField extends BlitziTextField {

    public SearchField(Font font, int x, int y, int width, int height, Component hint) {
        super(font, x, y, width, height, hint);
        setHint(Component.literal("    ").append(hint).withStyle(s -> s.withColor(Theme.TEXT_DIM & 0xFFFFFF)));
        setMaxLength(64);
    }

    @Override
    protected void drawExtras(GuiGraphics g) {
        float a = BlitziScreen.alpha();
        int c = RenderUtil.withAlpha(Theme.TEXT_DIM, a);
        // Lupe (Kreis + Stiel)
        int cx = getX() + 6, cy = getY() + getHeight() / 2 - 3;
        g.fill(cx + 1, cy, cx + 4, cy + 1, c);
        g.fill(cx + 1, cy + 4, cx + 4, cy + 5, c);
        g.fill(cx, cy + 1, cx + 1, cy + 4, c);
        g.fill(cx + 4, cy + 1, cx + 5, cy + 4, c);
        g.fill(cx + 4, cy + 4, cx + 5, cy + 5, c);
        g.fill(cx + 5, cy + 5, cx + 7, cy + 7, c);
        if (!getValue().isEmpty()) {
            g.drawString(net.minecraft.client.Minecraft.getInstance().font, "×", getX() + getWidth() - 10, getY() + (getHeight() - 8) / 2, c, false);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (!getValue().isEmpty() && event.x() >= getX() + getWidth() - 12) {
            setValue("");
            return;
        }
        super.onClick(event, doubleClick);
    }
}
