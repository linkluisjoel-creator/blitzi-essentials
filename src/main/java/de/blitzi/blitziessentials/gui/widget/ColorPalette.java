package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Farbwahl: Raster aus Farbfeldern (Theme.PALETTE). Die aktuelle Farbe ist weiß umrandet.
 */
public class ColorPalette extends AbstractWidget implements de.blitzi.blitziessentials.gui.BlitziScreen.Tooltipped {

    /** Allgemeiner Tooltip für alle Farbpaletten. */
    @Override
    public net.minecraft.network.chat.Component tooltip() {
        return net.minecraft.network.chat.Component.translatable("blitziessentials.common.palette.tip");
    }


    private static final int COLUMNS = 8;
    private final IntSupplier current;
    private final IntConsumer onPick;

    public ColorPalette(int x, int y, int width, IntSupplier current, IntConsumer onPick) {
        super(x, y, width, rowsHeight(width), Component.empty());
        this.current = current;
        this.onPick = onPick;
    }

    /** Höhe für eine gegebene Breite (2 Reihen à 8 Felder). */
    public static int rowsHeight(int width) {
        int cell = width / COLUMNS;
        return cell * (Theme.PALETTE.length / COLUMNS);
    }

    private int cell() {
        return getWidth() / COLUMNS;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = BlitziScreen.alpha();
        int cell = cell();
        int selected = current.getAsInt() & 0xFFFFFF;
        for (int i = 0; i < Theme.PALETTE.length; i++) {
            int cx = getX() + (i % COLUMNS) * cell;
            int cy = getY() + (i / COLUMNS) * cell;
            boolean hovered = mouseX >= cx && mouseX < cx + cell && mouseY >= cy && mouseY < cy + cell && active;
            int color = Theme.PALETTE[i];
            int border = color == selected ? Theme.TEXT : (hovered ? Theme.ACCENT : Theme.BUTTON_BORDER);
            RenderUtil.roundedBox(g, cx + 1, cy + 1, cell - 2, cell - 2, 3,
                    RenderUtil.withAlpha(RenderUtil.opaque(color), active ? a : a * 0.3f), RenderUtil.withAlpha(border, a));
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int cell = cell();
        int col = (int) ((event.x() - getX()) / cell);
        int row = (int) ((event.y() - getY()) / cell);
        int index = row * COLUMNS + col;
        if (col >= 0 && col < COLUMNS && index >= 0 && index < Theme.PALETTE.length) {
            onPick.accept(Theme.PALETTE[index]);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
