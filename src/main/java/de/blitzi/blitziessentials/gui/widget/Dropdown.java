package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.Overlay;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.UI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Auswahl-Liste: zeigt den aktuellen Wert, Klick klappt die Liste auf (als Overlay über allem). */
public class Dropdown<T> extends AbstractButton implements BlitziScreen.Tooltipped {

    private static final int ROW = 16, MAX_ROWS = 8;
    private final Supplier<List<T>> values;
    private final Supplier<T> get;
    private final Consumer<T> set;
    private final Function<T, Component> label;
    @Nullable private final Component prefix;
    @Nullable private Component tooltip;
    private final Anim.Clock clock = new Anim.Clock();
    private float hover;
    private boolean open;

    public Dropdown(int x, int y, int w, int h, @Nullable Component prefix, Supplier<List<T>> values, Supplier<T> get, Consumer<T> set,
                    Function<T, Component> label) {
        super(x, y, w, h, Component.empty());
        this.prefix = prefix;
        this.values = values;
        this.get = get;
        this.set = set;
        this.label = label;
    }

    public Dropdown<T> tooltip(@Nullable Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    @Nullable
    public Component tooltip() {
        return tooltip;
    }

    private Component text() {
        Component v = label.apply(get.get());
        return prefix == null ? v : Component.empty().append(prefix).append(": ").append(v);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        BlitziScreen screen = BlitziScreen.current();
        if (screen == null) return;
        open = true;
        screen.openOverlay(new ListOverlay());
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        hover = Anim.approach(hover, active && (isHoveredOrFocused() || open) ? 1f : 0f, 14f, clock.tick());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(Anim.lerpColor(Theme.BUTTON, Theme.BUTTON_HOVER, hover), a),
                RenderUtil.withAlpha(Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ACCENT, hover), a));
        g.drawString(font, RenderUtil.ellipsize(font, text(), w - 20), x + 6, y + (h - 8) / 2, RenderUtil.withAlpha(Theme.TEXT, a), false);
        // Pfeil
        int ax = x + w - 11, ay = y + h / 2 - 1;
        int c = RenderUtil.withAlpha(Theme.TEXT_DIM, a);
        if (open) {
            g.fill(ax + 2, ay - 1, ax + 3, ay, c);
            g.fill(ax + 1, ay, ax + 4, ay + 1, c);
            g.fill(ax, ay + 1, ax + 5, ay + 2, c);
        } else {
            g.fill(ax, ay - 1, ax + 5, ay, c);
            g.fill(ax + 1, ay, ax + 4, ay + 1, c);
            g.fill(ax + 2, ay + 1, ax + 3, ay + 2, c);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    /** Die aufgeklappte Liste. */
    private final class ListOverlay implements Overlay {
        private final long openedAt = Anim.now();
        private int scroll;

        private int listY(int screenH, int count) {
            int h = Math.min(count, MAX_ROWS) * ROW + 4;
            int below = getY() + getHeight() + 2;
            return below + h > screenH - 4 ? Math.max(4, getY() - h - 2) : below;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            Font font = Minecraft.getInstance().font;
            List<T> list = values.get();
            int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int rows = Math.min(list.size(), MAX_ROWS);
            int x = getX(), w = getWidth(), y = listY(screenH, list.size()), h = rows * ROW + 4;
            float a = Anim.easeOutCubic((Anim.now() - openedAt) / 120f);
            int shown = (int) (h * (Anim.enabled() ? a : 1f));
            UI.shadow(g, x, y, w, shown, a);
            RenderUtil.roundedBox(g, x, y, w, shown, Theme.radius(ROW), RenderUtil.withAlpha(Theme.FIELD, a), RenderUtil.withAlpha(Theme.ACCENT, a));
            g.enableScissor(x, y, x + w, y + shown);
            T cur = get.get();
            for (int i = 0; i < rows; i++) {
                int idx = i + scroll;
                if (idx >= list.size()) break;
                T v = list.get(idx);
                int ry = y + 2 + i * ROW;
                boolean hov = mouseX >= x && mouseX < x + w && mouseY >= ry && mouseY < ry + ROW;
                if (hov) RenderUtil.roundedRect(g, x + 2, ry, w - 4, ROW, Theme.radius(ROW), Theme.BUTTON_HOVER);
                boolean sel = v.equals(cur);
                g.drawString(font, RenderUtil.ellipsize(font, label.apply(v), w - 16), x + 8, ry + 4, sel ? Theme.ACCENT : Theme.TEXT, false);
                if (sel) RenderUtil.roundedRect(g, x + 3, ry + 5, 2, 6, 1, Theme.ACCENT);
            }
            g.disableScissor();
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            List<T> list = values.get();
            int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int rows = Math.min(list.size(), MAX_ROWS);
            int x = getX(), w = getWidth(), y = listY(screenH, list.size());
            if (event.x() < x || event.x() >= x + w || event.y() < y || event.y() >= y + rows * ROW + 4) return false;
            int i = (int) ((event.y() - y - 2) / ROW) + scroll;
            if (i >= 0 && i < list.size()) {
                set.accept(list.get(i));
                BlitziScreen s = BlitziScreen.current();
                if (s != null) s.closeOverlay();
            }
            return true;
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
            int max = Math.max(0, values.get().size() - MAX_ROWS);
            scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
            return true;
        }

        @Override
        public void onClose() {
            open = false;
        }
    }
}
