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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.DoubleFunction;

/**
 * Schieberegler im abgerundeten Design für beliebige Zahlenbereiche.
 */
public class RoundedSlider extends AbstractSliderButton implements BlitziScreen.KeyCapture, BlitziScreen.Tooltipped {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+(?:[.,]\\d+)?");

    /** Eingabe direkt im Wert-Feld (Klick auf den Wert). */
    private boolean editing;
    private String editText = "";
    private int pillX, pillW;
    @org.jetbrains.annotations.Nullable private Component tooltip;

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

    public RoundedSlider tooltip(@org.jetbrains.annotations.Nullable Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    @org.jetbrains.annotations.Nullable
    public Component tooltip() {
        return tooltip;
    }

    // ===================== Wert eintippen =====================

    /** Erste Zahl in einem Text (oder NaN). */
    private static double numberIn(String text) {
        Matcher m = NUMBER.matcher(text);
        if (!m.find()) return Double.NaN;
        return Double.parseDouble(m.group().replace(',', '.'));
    }

    /** Teil hinter dem letzten ": " (der angezeigte Wert) oder der ganze Text. */
    private static String valuePart(String text) {
        int i = text.lastIndexOf(": ");
        return i >= 0 ? text.substring(i + 2) : text;
    }

    private void startEdit() {
        double shown = numberIn(valuePart(getMessage().getString()));
        editText = Double.isNaN(shown) ? "" : (shown == Math.rint(shown) ? String.valueOf((long) shown) : String.valueOf(shown));
        editing = true;
    }

    /** Übernimmt die Eingabe. Angezeigte Einheiten (z. B. Prozent) werden aus der Beschriftung zurückgerechnet. */
    private void applyEdit() {
        editing = false;
        double typed = numberIn(editText);
        if (Double.isNaN(typed)) return;
        double dMin = numberIn(valuePart(label.apply(min).getString()));
        double dMax = numberIn(valuePart(label.apply(max).getString()));
        double real = typed;
        if (!Double.isNaN(dMin) && !Double.isNaN(dMax) && Math.abs(dMax - dMin) > 1e-9) {
            real = min + (typed - dMin) / (dMax - dMin) * (max - min);
        }
        setRealValue(Math.round(real / step) * step);
        applyValue();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.x() >= pillX && event.x() < pillX + pillW || doubleClick) {
            if (!editing) startEdit();
            return;
        }
        if (editing) applyEdit();
        super.onClick(event, doubleClick);
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused && editing) applyEdit();
        super.setFocused(focused);
    }

    @Override
    public boolean capturing() {
        return editing;
    }

    @Override
    public boolean captureKey(KeyEvent event) {
        switch (event.key()) {
            case 256 -> editing = false; // Escape: abbrechen
            case 257, 335 -> applyEdit(); // Enter
            case 259 -> {
                if (!editText.isEmpty()) editText = editText.substring(0, editText.length() - 1);
            }
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!editing) return super.charTyped(event);
        String c = event.codepointAsString();
        if (c.matches("[0-9.,\\-]") && editText.length() < 12) editText += c;
        return true;
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        hover = Anim.approach(hover, active && isHoveredOrFocused() ? 1f : 0f, 14f, clock.tick());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h),
                RenderUtil.withAlpha(active ? Anim.lerpColor(Theme.BUTTON, Theme.BUTTON_HOVER, hover) : Theme.BUTTON_DISABLED, a),
                RenderUtil.withAlpha(active ? Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ACCENT, hover) : Theme.BUTTON_DISABLED, a));

        int filled = (int) ((w - 4) * value);
        if (filled > 0) {
            RenderUtil.roundedRect(g, x + 2, y + 2, filled, h - 4, 4, RenderUtil.withAlpha(Theme.ACCENT, 0.35f * a));
        }
        int handleX = x + 2 + (int) ((w - 4 - 6) * value);
        RenderUtil.roundedRect(g, handleX, y + 2, 6, h - 4, 3, RenderUtil.withAlpha(active ? Theme.ACCENT : Theme.TEXT_DISABLED, a));

        // Name links, Wert rechts in einem kleinen Feld (anklickbar zum Eintippen)
        String full = getMessage().getString();
        int sep = full.lastIndexOf(": ");
        int textCol = RenderUtil.withAlpha(active ? Theme.TEXT : Theme.TEXT_DISABLED, a);
        if (sep >= 0 || editing) {
            String name = sep >= 0 ? full.substring(0, sep) : "";
            String value = editing ? editText + ((Anim.now() / 400) % 2 == 0 ? "_" : " ") : full.substring(sep + 2);
            pillW = Math.max(28, font.width(value) + 10);
            pillX = x + w - pillW - 3;
            int pillFill = editing ? Theme.FIELD : 0x60000000;
            RenderUtil.roundedBox(g, pillX, y + 2, pillW, h - 4, Theme.radius(h - 4), RenderUtil.withAlpha(pillFill, a),
                    RenderUtil.withAlpha(editing ? Theme.ACCENT : 0x00000000, a));
            g.drawString(font, value, pillX + (pillW - font.width(value)) / 2, y + (h - 8) / 2, textCol, false);
            var nameText = RenderUtil.ellipsize(font, Component.literal(name), pillX - x - 8);
            g.drawString(font, nameText, x + 6, y + (h - 8) / 2, textCol, Theme.shadow());
        } else {
            pillX = pillW = 0;
            var text = RenderUtil.ellipsize(font, getMessage(), w - 8);
            g.drawString(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, textCol, Theme.shadow());
        }
    }
}
