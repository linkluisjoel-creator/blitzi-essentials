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

    /** Platzhalter mittig (mit Lupe davor) statt links; null = normal links. */
    @org.jetbrains.annotations.Nullable private Component centeredHint;

    public SearchField(Font font, int x, int y, int width, int height, Component hint) {
        super(font, x, y, width, height, hint);
        setHint(Component.literal("    ").append(hint).withStyle(s -> s.withColor(Theme.TEXT_DIM & 0xFFFFFF)));
        setMaxLength(64);
    }

    /** Platzhalter mittig anzeigen (Hauptmenü). */
    public SearchField centerHint(Component hint) {
        this.centeredHint = hint;
        setHint(Component.empty());
        return this;
    }

    @Override
    protected void drawExtras(GuiGraphics g) {
        float a = BlitziScreen.alpha();
        int c = RenderUtil.withAlpha(Theme.TEXT_DIM, a);
        var font = net.minecraft.client.Minecraft.getInstance().font;
        int cx = getX() + 6, cy = getY() + getHeight() / 2 - 3;
        if (centeredHint != null) {
            if (!getValue().isEmpty()) return; // beim Tippen: kein Platzhalter, keine Lupe (cleaner)
            // Lupe + Platzhalter zusammen mittig
            int tw = font.width(centeredHint);
            int start = getX() + (getWidth() - (tw + 11)) / 2;
            cx = start;
            g.drawString(font, centeredHint, start + 11, getY() + (getHeight() - 8) / 2, c, false);
        }
        // Lupe (Kreis + Stiel)
        g.fill(cx + 1, cy, cx + 4, cy + 1, c);
        g.fill(cx + 1, cy + 4, cx + 4, cy + 5, c);
        g.fill(cx, cy + 1, cx + 1, cy + 4, c);
        g.fill(cx + 4, cy + 1, cx + 5, cy + 4, c);
        g.fill(cx + 4, cy + 4, cx + 5, cy + 5, c);
        g.fill(cx + 5, cy + 5, cx + 7, cy + 7, c);
        if (!getValue().isEmpty()) {
            g.drawString(font, "×", getX() + getWidth() - 10, getY() + (getHeight() - 8) / 2, c, false);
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
