package de.blitzi.blitziessentials.gui;

import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * Baukasten für Einstellungs-Menüs: Unterklassen beschreiben nur ihre Optionen in {@link #build(Builder)},
 * Anordnung (zwei Spalten auf breiten Bildschirmen, eine auf schmalen), Scrollen und Tooltips macht diese Klasse.
 *
 * Beispiel:
 * <pre>
 *   b.header("Allgemein");
 *   b.toggle("An", () -> cfg.enabled, v -> cfg.enabled = v);
 *   b.slider(1, 50, 0.5, () -> cfg.strength, v -> cfg.strength = v, v -> Component.literal(v + "x"));
 * </pre>
 */
public abstract class OptionsScreen extends BlitziScreen {

    /** Zeilenhöhe (kompakter Modus im Design-Menü: weniger Abstand). */
    protected static int row() {
        return de.blitzi.blitziessentials.config.BlitziConfig.get().design.compact ? 22 : 26;
    }

    /** Höhe eines Widgets in einer Zeile (groß genug zum Antippen auf dem Handy). */
    protected static int widgetH() {
        return row() - 4;
    }

    /** Eine Zeile im Menü (Widget oder Überschrift) mit ihrer Position ohne Scrollen. */
    private record Row(@Nullable AbstractWidget widget, @Nullable Component header, int x, int baseY, int w, @Nullable Component tooltip) {}

    private final List<Row> rows = new ArrayList<>();
    private final ScrollState scroll = new ScrollState();
    private int areaTop, areaBottom, contentH;

    protected OptionsScreen(Component title, @Nullable Screen parent) {
        super(title, parent);
    }

    /** Hier die Optionen eintragen. */
    protected abstract void build(Builder b);

    /** Wird nach jeder Änderung aufgerufen (z. B. Config speichern). */
    protected abstract void changed();

    /** Platz oben für eigenen Inhalt (z. B. eine Vorschau) – Standard: keiner. */
    protected int topReserved() {
        return 0;
    }

    /** Breite für eigenen Inhalt rechts (z. B. Vorschau) – Standard: keiner. */
    protected int rightReserved() {
        return 0;
    }

    @Override
    protected void initContent() {
        rows.clear();
        areaTop = contentTop() + topReserved();
        areaBottom = contentBottom() - 2;
        int usable = Math.min(width - 24 - rightReserved(), 440);
        int left = (width - rightReserved() - usable) / 2;
        Builder b = new Builder(left, usable, usable >= 300);
        build(b);
        b.finish();
        contentH = b.height();
        scroll.setBounds(contentH, areaBottom - areaTop);
        for (Row r : rows) if (r.widget != null) addRenderableWidget(r.widget);
        applyHighlight();
        layout();
        initExtra();
    }

    // ===================== Globale Suche: Optionen finden und hervorheben =====================

    /** Name einer Option ohne den Wert ("Stärke: 4.0x" → "Stärke"). */
    private static String labelOf(Row r) {
        return r.widget != null ? searchLabel(r.widget) : r.header != null ? r.header.getString() : "";
    }

    /** Springt zur gesuchten Option (gesetzt von der globalen Suche im Hub) und hebt sie hervor. */
    private void applyHighlight() {
        if (pendingHighlight == null) return;
        String want = pendingHighlight;
        for (Row r : rows) {
            if (r.widget != null && labelOf(r).equalsIgnoreCase(want)) {
                pendingHighlight = null;
                highlight(r.widget);
                scroll.reset();
                scroll.ensureVisible(Math.max(0, r.baseY - 20), r.baseY + r.widget.getHeight() + 20);
                return;
            }
        }
    }

    /** Eigene, nicht scrollende Widgets (z. B. Reiter oder Vorschau-Buttons). */
    protected void initExtra() {
    }

    /** Setzt die Widgets passend zum Scrollstand und blendet verdeckte aus. */
    private void layout() {
        for (Row r : rows) {
            if (r.widget == null) continue;
            int y = areaTop + r.baseY - scroll.offset();
            r.widget.setY(y);
            r.widget.visible = y >= areaTop - 2 && y + r.widget.getHeight() <= areaBottom + 2;
        }
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        layout();
        for (Row r : rows) {
            int y = areaTop + r.baseY - scroll.offset();
            if (r.header != null && y >= areaTop - 4 && y + 10 <= areaBottom) {
                g.drawString(font, r.header, r.x, y + 4, col(Theme.ACCENT), false);
                g.fill(r.x + font.width(r.header) + 6, y + 8, r.x + r.w, y + 9, col(Theme.HEADER_LINE));
            }
            if (r.widget != null && r.widget.visible && r.widget.isHovered()) {
                Component tip = r.tooltip != null ? r.tooltip : autoTip(r.widget);
                if (tip != null) de.blitzi.blitziessentials.gui.Tooltips.set(tip);
            }
        }
        scroll.renderBar(g, width - rightReserved() - 8, areaTop, alpha() * 0.8f);
        renderExtra(g, mouseX, mouseY, partialTick);
    }

    /** Eigener Inhalt (Vorschau usw.). */
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY); // offenes Popup hat Vorrang
        if (mouseX < width - rightReserved() && mouseY >= areaTop && mouseY < areaBottom && scroll.maxScroll() > 0) {
            scroll.scroll(scrollY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), width - rightReserved() - 8, areaTop)) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() != null) return super.mouseDragged(event, dx, dy);
        if (scroll.drag(event.y(), areaTop)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    // ===================== Builder =====================

    /** Ordnet Optionen in einer oder zwei Spalten an. Überschriften gehen immer über die volle Breite. */
    public class Builder {
        private final int left, width;
        private final boolean twoCols;
        private final int colW;
        private int y;
        private int col;
        @Nullable private Component nextTooltip;

        Builder(int left, int width, boolean twoCols) {
            this.left = left;
            this.width = width;
            this.twoCols = twoCols;
            this.colW = twoCols ? (width - 8) / 2 : width;
        }

        int height() {
            return y + 4;
        }

        /** Breite einer Spalte (für eigene Widgets wie die Farbpalette). */
        public int colWidth() {
            return colW;
        }

        void finish() {
            if (col != 0) {
                col = 0;
                y += row() + pendingExtra;
                pendingExtra = 0;
            }
        }

        /** Tooltip für die nächste Option. */
        public Builder tip(Component tooltip) {
            nextTooltip = tooltip;
            return this;
        }

        public Builder tip(String key) {
            return tip(Component.translatable(key));
        }

        public void header(Component text) {
            finish();
            if (y > 0) y += 4;
            rows.add(new Row(null, text, left, y, width, null));
            y += 14;
        }

        public void header(String key) {
            header(Component.translatable(key));
        }

        /** Fügt ein beliebiges Widget in die nächste freie Zelle ein (Breite/Höhe werden gesetzt). */
        public <W extends AbstractWidget> W add(W widget) {
            return place(widget, false);
        }

        /** Widget über die volle Breite. */
        public <W extends AbstractWidget> W wide(W widget) {
            return place(widget, true);
        }

        private <W extends AbstractWidget> W place(W widget, boolean full) {
            if (full || !twoCols) finish();
            int x = left + (full || !twoCols ? 0 : col * (colW + 8));
            widget.setX(x);
            widget.setWidth(full || !twoCols ? width : colW);
            if (widget.getHeight() < widgetH()) widget.setHeight(widgetH());
            rows.add(new Row(widget, null, x, y, widget.getWidth(), nextTooltip));
            nextTooltip = null;
            if (full || !twoCols) {
                y += row();
            } else if (++col == 2) {
                col = 0;
                y += row() + pendingExtra;
                pendingExtra = 0;
            }
            return widget;
        }

        public ToggleSwitch toggle(String key, BooleanSupplier get, Consumer<Boolean> set) {
            return add(new ToggleSwitch(0, 0, colW, widgetH(), Component.translatable(key), get, v -> { set.accept(v); changed(); }));
        }

        public RoundedSlider slider(double min, double max, double step, DoubleSupplier get, DoubleConsumer set, DoubleFunction<Component> label) {
            return add(new RoundedSlider(0, 0, colW, widgetH(), min, max, step, get.getAsDouble(), label, v -> { set.accept(v); changed(); }));
        }

        /** Auswahl-Button, der bei jedem Klick zum nächsten Wert springt. */
        public <E> RoundedButton cycle(E[] values, Supplier<E> get, Consumer<E> set, java.util.function.Function<E, Component> label) {
            return add(new RoundedButton(0, 0, colW, widgetH(), label.apply(get.get()), b -> {
                E cur = get.get();
                int i = 0;
                for (int k = 0; k < values.length; k++) if (values[k] == cur) i = k;
                E next = values[(i + 1) % values.length];
                set.accept(next);
                b.setMessage(label.apply(next));
                changed();
            }));
        }

        public RoundedButton button(Component label, Consumer<RoundedButton> action) {
            return add(new RoundedButton(0, 0, colW, widgetH(), label, action));
        }

        /** Hohes Widget in einer Zelle (z. B. Farbkreis); die Zeile wird entsprechend höher. */
        public <W extends AbstractWidget> W tall(W widget, int h) {
            int x = left + (twoCols ? col * (colW + 8) : 0);
            widget.setX(x);
            widget.setWidth(colW);
            widget.setHeight(h);
            rows.add(new Row(widget, null, x, y, colW, nextTooltip));
            nextTooltip = null;
            pendingExtra = Math.max(pendingExtra, h - row() + 4);
            if (!twoCols || ++col == 2) {
                col = 0;
                y += row() + pendingExtra;
                pendingExtra = 0;
            }
            return widget;
        }

        private int pendingExtra;

        /** Leere Zelle (z. B. damit die nächste Option links beginnt). */
        public void newLine() {
            finish();
        }

        /** Freier Platz für eigenen Inhalt; gibt die y-Position (ohne Scrollen, relativ) zurück. */
        public int space(int h) {
            finish();
            int at = y;
            y += h;
            return at;
        }
    }

    /** Oberkante des scrollbaren Bereichs. */
    protected int areaTop() {
        return areaTop;
    }

    protected int scrollOffset() {
        return scroll.offset();
    }
}
