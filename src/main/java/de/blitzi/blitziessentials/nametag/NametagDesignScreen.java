package de.blitzi.blitziessentials.nametag;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Design-Menü für den gewählten Nametag-Stil: Zeichen neben dem Namen, Seite, Farbe des Zeichens,
 * Schrift (fett, kursiv, unterstrichen) und Blitz. Oben eine große Live-Vorschau.
 */
public class NametagDesignScreen extends OptionsScreen {

    private static final int PREVIEW_H = 44;

    public NametagDesignScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.nametag.design"), parent);
    }

    private static BlitziConfig.Nametag c() {
        return BlitziConfig.get().nametag;
    }

    private static NametagStyles.NStyle style() {
        NametagStyles.NStyle st = NametagStyles.byId(c().style);
        return st != null ? st : NametagStyles.ALL.get(0);
    }

    @Override
    protected int topReserved() {
        return PREVIEW_H;
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Nametag c = c();

        b.header("blitziessentials.nametag.symbol.header");
        b.tip("blitziessentials.nametag.side.tip").cycle(BlitziConfig.Nametag.Side.values(), () -> c.symbolSide, v -> c.symbolSide = v,
                v -> Component.translatable("blitziessentials.nametag.side", Component.translatable("blitziessentials.nametag.side." + v.name().toLowerCase(java.util.Locale.ROOT))));
        b.tip("blitziessentials.nametag.bolt.tip").cycle(BlitziConfig.Nametag.Bolt.values(), () -> c.bolt, v -> c.bolt = v,
                v -> Component.translatable("blitziessentials.nametag.bolt", Component.translatable("blitziessentials.nametag.bolt." + v.name().toLowerCase(java.util.Locale.ROOT))));
        // "Vom Stil" und "Kein Zeichen" als Knöpfe, alle anderen Zeichen im Raster
        String d = style().deco();
        Component fromStyle = Component.translatable("blitziessentials.nametag.symbol.style", d.isEmpty() ? "–" : d);
        b.button("style".equals(c.symbol) ? Component.literal("✔ ").append(fromStyle) : fromStyle, btn -> pick("style"));
        Component none = Component.translatable("blitziessentials.nametag.symbol.none");
        b.button(c.symbol.isEmpty() ? Component.literal("✔ ").append(none) : none, btn -> pick(""));
        int gw = b.colWidth() * 2 + 8;
        b.newLine();
        SymbolGrid grid = new SymbolGrid(gw);
        b.wide(grid);
        b.space(grid.getHeight() - widgetH());
        b.header("blitziessentials.nametag.symbol.color");
        b.tip("blitziessentials.nametag.symbol.color.default.tip").button(
                Component.translatable(c.symbolColor < 0 ? "blitziessentials.nametag.symbol.color.default.on" : "blitziessentials.nametag.symbol.color.default"),
                btn -> {
                    c.symbolColor = -1;
                    changed();
                    refresh();
                });
        b.newLine();
        int w = b.colWidth();
        b.tall(new ColorPalette(0, 0, w, () -> c.symbolColor < 0 ? 0 : (0xFF000000 | c.symbolColor), rgb -> {
            c.symbolColor = rgb & 0xFFFFFF;
            changed();
        }), ColorPalette.rowsHeight(w));

        b.header("blitziessentials.nametag.font");
        b.toggle("blitziessentials.nametag.bold", () -> c.bold, v -> c.bold = v);
        b.toggle("blitziessentials.nametag.italic", () -> c.italic, v -> c.italic = v);
        b.toggle("blitziessentials.nametag.underline", () -> c.underline, v -> c.underline = v);
        b.add(new RoundedButton(0, 0, w, widgetH(), Component.translatable("blitziessentials.nametag.reset"), btn -> {
            c.resetDesign();
            changed();
            refresh();
        }));
    }

    private void pick(String sym) {
        c().symbol = sym;
        changed();
        refresh();
    }

    /** Raster mit allen Zeichen; das gewählte ist mit dem Akzent umrandet. */
    private class SymbolGrid extends net.minecraft.client.gui.components.AbstractWidget {
        private static final int COLS = 13;
        private final java.util.List<String> syms = NametagStyles.SYMBOLS.subList(2, NametagStyles.SYMBOLS.size());

        SymbolGrid(int w) {
            super(0, 0, w, ((syms().size() + COLS - 1) / COLS) * (w / COLS), Component.empty());
        }

        private static java.util.List<String> syms() {
            return NametagStyles.SYMBOLS.subList(2, NametagStyles.SYMBOLS.size());
        }

        private int cell() {
            return getWidth() / COLS;
        }

        @Override
        public void setHeight(int h) {
            super.setHeight(((syms.size() + COLS - 1) / COLS) * cell());
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float pt) {
            int cs = cell();
            for (int i = 0; i < syms.size(); i++) {
                int x = getX() + (i % COLS) * cs, y = getY() + (i / COLS) * cs;
                boolean sel = syms.get(i).equals(c().symbol);
                boolean hov = mouseX >= x && mouseX < x + cs && mouseY >= y && mouseY < y + cs;
                RenderUtil.roundedRect(g, x + 1, y + 1, cs - 2, cs - 2, Theme.RADIUS, col(hov ? Theme.TILE_HOVER : Theme.PANEL));
                if (sel) RenderUtil.roundedOutline(g, x + 1, y + 1, cs - 2, cs - 2, Theme.RADIUS, col(Theme.ACCENT));
                String s = syms.get(i);
                g.pose().pushMatrix();
                g.pose().translate(x + cs / 2f - font.width(s), y + cs / 2f - 8);
                g.pose().scale(2f, 2f);
                g.drawString(font, s, 0, 0, col(sel ? Theme.ACCENT : 0xFFFFFFFF), false);
                g.pose().popMatrix();
            }
        }

        @Override
        public void onClick(net.minecraft.client.input.MouseButtonEvent e, boolean dbl) {
            int cs = cell();
            int i = (int) ((e.y() - getY()) / cs) * COLS + (int) ((e.x() - getX()) / cs);
            if (i >= 0 && i < syms.size() && e.x() - getX() < COLS * cs) pick(syms.get(i));
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {
        }
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // große Live-Vorschau oben
        int top = contentTop() + 2;
        int w = Math.min(width - 24, 440);
        int x = (width - w) / 2;
        RenderUtil.roundedRect(g, x, top, w, PREVIEW_H - 8, Theme.RADIUS, col(0xA0000000));
        var p = Minecraft.getInstance().player;
        String name = p != null ? p.getName().getString() : Minecraft.getInstance().getUser().getName();
        Component tag = NametagStyles.build(name, style());
        float s = 2f;
        g.pose().pushMatrix();
        g.pose().translate(width / 2f - font.width(tag) * s / 2f, top + (PREVIEW_H - 8) / 2f - 4 * s);
        g.pose().scale(s, s);
        g.drawString(font, tag, 0, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
        g.drawString(font, style().title(), x + 6, top + 4, col(Theme.TEXT_DIM), false);
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
