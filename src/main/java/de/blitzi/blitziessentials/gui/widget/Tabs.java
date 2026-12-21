package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.IntConsumer;

/** Reiter-Leiste: der gewählte Reiter ist hervorgehoben, ein Akzent-Strich gleitet weich zum neuen Reiter. */
public class Tabs extends AbstractWidget {

    private final List<Component> labels;
    private final IntConsumer onSelect;
    private int selected;
    private float indicator = -1; // animierte x-Position des Strichs
    private float indicatorW;
    private final Anim.Clock clock = new Anim.Clock();

    public Tabs(int x, int y, int w, int h, List<Component> labels, int selected, IntConsumer onSelect) {
        super(x, y, w, h, Component.empty());
        this.labels = labels;
        this.selected = selected;
        this.onSelect = onSelect;
    }

    private int tabW() {
        return getWidth() / Math.max(1, labels.size());
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int i = (int) ((event.x() - getX()) / tabW());
        if (i >= 0 && i < labels.size() && i != selected) {
            selected = i;
            onSelect.accept(i);
        }
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        float dt = clock.tick();
        int x = getX(), y = getY(), h = getHeight(), tw = tabW();
        RenderUtil.roundedRect(g, x, y, getWidth(), h, Theme.radius(h), RenderUtil.withAlpha(0x50000000, a));
        for (int i = 0; i < labels.size(); i++) {
            int tx = x + i * tw;
            boolean hov = mouseX >= tx && mouseX < tx + tw && mouseY >= y && mouseY < y + h;
            if (i == selected) RenderUtil.roundedRect(g, tx + 1, y + 1, tw - 2, h - 2, Theme.radius(h - 2), RenderUtil.withAlpha(Theme.SELECTED, a));
            else if (hov) RenderUtil.roundedRect(g, tx + 1, y + 1, tw - 2, h - 2, Theme.radius(h - 2), RenderUtil.withAlpha(Theme.BUTTON_HOVER, a));
            var text = RenderUtil.ellipsize(font, labels.get(i), tw - 6);
            int col = i == selected ? Theme.TEXT : Theme.TEXT_DIM;
            g.drawString(font, text, tx + (tw - font.width(text)) / 2, y + (h - 8) / 2, RenderUtil.withAlpha(col, a), false);
        }
        float target = x + selected * tw + tw * 0.2f;
        if (indicator < 0) indicator = target;
        indicator = Anim.approach(indicator, target, 16f, dt);
        indicatorW = tw * 0.6f;
        RenderUtil.roundedRect(g, (int) indicator, y + h - 3, (int) indicatorW, 2, 1, RenderUtil.withAlpha(Theme.ACCENT, a));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
