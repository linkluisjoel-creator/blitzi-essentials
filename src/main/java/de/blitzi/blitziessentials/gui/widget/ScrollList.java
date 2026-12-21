package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Supplier;

/** Weich scrollende Liste mit eigenen Zeilen (z. B. gespeicherte Themes, Backups). */
public class ScrollList<T> extends AbstractWidget {

    /** Zeichnet eine Zeile. hovered = Maus über der Zeile. */
    public interface RowRenderer<T> {
        void render(GuiGraphics g, T item, int x, int y, int w, int h, boolean hovered, int mouseX, int mouseY);
    }

    /** Klick auf eine Zeile (mx/my relativ zur Zeile). */
    public interface RowClick<T> {
        void click(T item, int index, double mx, double my);
    }

    private final Supplier<List<T>> items;
    private final int rowH;
    private final RowRenderer<T> renderer;
    private final RowClick<T> onClick;
    private final ScrollState scroll = new ScrollState();

    public ScrollList(int x, int y, int w, int h, int rowH, Supplier<List<T>> items, RowRenderer<T> renderer, RowClick<T> onClick) {
        super(x, y, w, h, Component.empty());
        this.items = items;
        this.rowH = rowH;
        this.renderer = renderer;
        this.onClick = onClick;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        List<T> list = items.get();
        scroll.setBounds(list.size() * rowH, getHeight());
        scroll.update();
        float a = BlitziScreen.alpha();
        RenderUtil.roundedRect(g, getX(), getY(), getWidth(), getHeight(), Theme.radius(12), RenderUtil.withAlpha(0x40000000, a));
        g.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());
        int w = getWidth() - (scroll.maxScroll() > 0 ? 6 : 0);
        for (int i = 0; i < list.size(); i++) {
            int ry = getY() + i * rowH - scroll.offset();
            if (ry + rowH < getY() || ry > getY() + getHeight()) continue;
            boolean hov = isMouseOver(mouseX, mouseY) && mouseY >= ry && mouseY < ry + rowH && mouseX < getX() + w;
            renderer.render(g, list.get(i), getX(), ry, w, rowH, hov, mouseX, mouseY);
        }
        g.disableScissor();
        scroll.renderBar(g, getX() + getWidth() - 4, getY(), a);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        List<T> list = items.get();
        int i = (int) ((event.y() - getY() + scroll.offset()) / rowH);
        if (i >= 0 && i < list.size()) {
            onClick.click(list.get(i), i, event.x() - getX(), event.y() - getY() + scroll.offset() - i * rowH);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        scroll.scroll(scrollY);
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
