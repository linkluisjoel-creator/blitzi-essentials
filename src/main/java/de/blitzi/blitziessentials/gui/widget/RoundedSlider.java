package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * Schieberegler im abgerundeten Design für beliebige Zahlenbereiche.
 */
public class RoundedSlider extends AbstractSliderButton {

    private final double min, max, step;
    private final DoubleFunction<Component> label;
    private final DoubleConsumer onChange;
    private final Anim.Clock clock = new Anim.Clock();
    private float hover;

    /**
     * @param step     Schrittweite (z. B. 10 für ms, 0.05 für Größen)
     * @param label    erzeugt den angezeigten Text aus dem Wert
     * @param onChange wird bei jeder Änderung aufgerufen
     */
    public RoundedSlider(int x, int y, int width, int height, double min, double max, double step, double current,
                         DoubleFunction<Component> label, DoubleConsumer onChange) {
        super(x, y, width, height, Component.empty(), (Mth.clamp(current, min, max) - min) / (max - min));
        this.min = min;
        this.max = max;
        this.step = step;
        this.label = label;
        this.onChange = onChange;
        updateMessage();
    }

    /** Ganzzahl-Variante (z. B. Millisekunden). */
    public static RoundedSlider ofInt(int x, int y, int width, int height, int min, int max, int step, int current,
                                      java.util.function.IntFunction<Component> label, java.util.function.IntConsumer onChange) {
        return new RoundedSlider(x, y, width, height, min, max, step, current,
                v -> label.apply((int) Math.round(v)), v -> onChange.accept((int) Math.round(v)));
    }

    public double getRealValue() {
        double raw = min + value * (max - min);
        double rounded = Math.round(raw / step) * step;
        return Mth.clamp(rounded, min, max);
    }

    /** Setzt den Wert von außen (z. B. wenn ein anderes Item ausgewählt wird). */
    public void setRealValue(double v) {
        this.value = (Mth.clamp(v, min, max) - min) / (max - min);
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(label.apply(getRealValue()));
    }

    @Override
    protected void applyValue() {
        onChange.accept(getRealValue());
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        hover = Anim.approach(hover, active && isHoveredOrFocused() ? 1f : 0f, 14f, clock.tick());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        RenderUtil.roundedBox(g, x, y, w, h, Math.min(6, h / 2),
                RenderUtil.withAlpha(active ? Anim.lerpColor(Theme.BUTTON, Theme.BUTTON_HOVER, hover) : Theme.BUTTON_DISABLED, a),
                RenderUtil.withAlpha(active ? Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ACCENT, hover) : Theme.BUTTON_DISABLED, a));

        int filled = (int) ((w - 4) * value);
        if (filled > 0) {
            RenderUtil.roundedRect(g, x + 2, y + 2, filled, h - 4, 4, RenderUtil.withAlpha(Theme.ACCENT, 0.35f * a));
        }
        int handleX = x + 2 + (int) ((w - 4 - 6) * value);
        RenderUtil.roundedRect(g, handleX, y + 2, 6, h - 4, 3, RenderUtil.withAlpha(active ? Theme.ACCENT : Theme.TEXT_DISABLED, a));

        var text = RenderUtil.ellipsize(font, getMessage(), w - 8);
        g.drawString(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2,
                RenderUtil.withAlpha(active ? Theme.TEXT : Theme.TEXT_DISABLED, a), true);
    }
}
