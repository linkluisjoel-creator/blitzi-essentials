package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Function;
import java.util.function.IntConsumer;

/**
 * Schieberegler für ganze Zahlen (z. B. 150–1000 ms) im abgerundeten Design.
 */
public class RoundedSlider extends AbstractSliderButton {

    private final int min;
    private final int max;
    private final int step;
    private final Function<Integer, Component> label;
    private final IntConsumer onChange;

    /**
     * @param min      kleinster Wert
     * @param max      größter Wert
     * @param step     Schrittweite (z. B. 10 ms)
     * @param current  aktueller Wert
     * @param label    erzeugt den angezeigten Text aus dem Wert
     * @param onChange wird bei jeder Änderung mit dem neuen Wert aufgerufen
     */
    public RoundedSlider(int x, int y, int width, int height, int min, int max, int step, int current,
                         Function<Integer, Component> label, IntConsumer onChange) {
        super(x, y, width, height, Component.empty(), (double) (current - min) / (max - min));
        this.min = min;
        this.max = max;
        this.step = step;
        this.label = label;
        this.onChange = onChange;
        updateMessage();
    }

    /** Wandelt die Reglerposition (0.0–1.0) in den echten Wert um (auf "step" gerundet). */
    public int getIntValue() {
        int raw = (int) Math.round(min + value * (max - min));
        int rounded = Math.round((float) raw / step) * step;
        return Mth.clamp(rounded, min, max);
    }

    @Override
    protected void updateMessage() {
        setMessage(label.apply(getIntValue()));
    }

    @Override
    protected void applyValue() {
        onChange.accept(getIntValue());
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean hovered = isHoveredOrFocused();

        // Hintergrund
        RenderUtil.roundedBox(g, x, y, w, h, 6, hovered ? Theme.BUTTON_HOVER : Theme.BUTTON,
                hovered ? Theme.ACCENT : Theme.BUTTON_BORDER);

        // Gefüllter Teil (Fortschritt) in Akzentfarbe, halb durchsichtig
        int filled = (int) ((w - 4) * value);
        if (filled > 0) {
            RenderUtil.roundedRect(g, x + 2, y + 2, filled, h - 4, 4, RenderUtil.withAlpha(Theme.ACCENT, 0.35f));
        }

        // Griff
        int handleX = x + 2 + (int) ((w - 4 - 6) * value);
        RenderUtil.roundedRect(g, handleX, y + 2, 6, h - 4, 3, Theme.ACCENT);

        // Text zentriert
        int textWidth = font.width(getMessage());
        g.drawString(font, getMessage(), x + (w - textWidth) / 2, y + (h - 8) / 2, Theme.TEXT, true);
    }
}
