package de.blitzi.blitziessentials.sky;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Himmel-Auswahl mit Vorschaubildern (Rundumblick). Klick = auswählen und zurück. */
public class SkyPickerScreen extends BlitziScreen {

    private static final int GAP = 8;
    private final Supplier<String> current;
    private final Consumer<String> onPick;
    private final ScrollState scroll = new ScrollState();
    private List<SkyDefinition> skies = List.of();
    private int cols, cardW, cardH, left;

    public SkyPickerScreen(@Nullable Screen parent, Component title, Supplier<String> current, Consumer<String> onPick) {
        super(title, parent);
        this.current = current;
        this.onPick = onPick;
    }

    @Override
    protected void initContent() {
        skies = SkyManager.all();
        int avail = Math.min(width - 24, 560);
        cols = Math.max(1, Math.min(4, (avail + GAP) / (120 + GAP)));
        cardW = (avail - (cols - 1) * GAP) / cols;
        cardH = cardW / 2 + 16;
        left = (width - (cols * cardW + (cols - 1) * GAP)) / 2;
        int rows = (skies.size() + cols - 1) / cols;
        scroll.setBounds(rows * (cardH + GAP), contentBottom() - contentTop() - 4);
    }

    private int cardX(int i) {
        return left + (i % cols) * (cardW + GAP);
    }

    private int cardY(int i) {
        return contentTop() + 4 + (i / cols) * (cardH + GAP) - scroll.offset();
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        float a = alpha();
        int top = contentTop(), bottom = contentBottom();
        g.enableScissor(0, top, width, bottom);
        for (int i = 0; i < skies.size(); i++) {
            SkyDefinition d = skies.get(i);
            int x = cardX(i), y = cardY(i);
            if (y + cardH < top || y > bottom) continue;
            boolean sel = d.id().equals(current.get());
            boolean hover = mouseX >= x && mouseX < x + cardW && mouseY >= y && mouseY < y + cardH && mouseY >= top && mouseY < bottom;
            int border = sel ? Theme.GREEN : hover ? Theme.ACCENT : Theme.PANEL_BORDER;
            RenderUtil.roundedBox(g, x, y, cardW, cardH, 5, RenderUtil.withAlpha(hover ? Theme.TILE_HOVER : Theme.TILE, a), RenderUtil.withAlpha(border, a));
            int pw = cardW - 6, ph = cardW / 2 - 6;
            Identifier prev = SkyManager.preview(d);
            if (prev != null) {
                g.blit(RenderPipelines.GUI_TEXTURED, prev, x + 3, y + 3, 0, 0, pw, ph, SkyManager.PREVIEW_W, SkyManager.PREVIEW_H,
                        SkyManager.PREVIEW_W, SkyManager.PREVIEW_H, RenderUtil.withAlpha(0xFFFFFFFF, a));
            } else {
                g.fill(x + 3, y + 3, x + 3 + pw, y + 3 + ph, RenderUtil.withAlpha(0x202430, a));
                g.drawCenteredString(font, "…", x + cardW / 2, y + ph / 2, RenderUtil.withAlpha(Theme.TEXT_DIM, a));
            }
            var name = RenderUtil.ellipsize(font, d.name(), cardW - 8);
            g.drawString(font, name, x + (cardW - font.width(name)) / 2, y + cardH - 12,
                    RenderUtil.withAlpha(sel ? Theme.GREEN : Theme.TEXT, a), false);
        }
        g.disableScissor();
        if (skies.size() == 0) g.drawCenteredString(font, "-", width / 2, top + 20, Theme.TEXT_DIM);
        scroll.renderBar(g, width - 6, top, a);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        if (my < contentTop() || my >= contentBottom()) return false;
        for (int i = 0; i < skies.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + cardW && my >= y && my < y + cardH) {
                onPick.accept(skies.get(i).id());
                SkyManager.warmUp(skies.get(i).id());
                onClose();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY); // offenes Popup hat Vorrang
        scroll.scroll(scrollY);
        return true;
    }
}
