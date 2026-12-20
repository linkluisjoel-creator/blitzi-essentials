package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Das Hauptmenü (Taste M): große Kacheln aus der {@link MenuRegistry}.
 * Mit dem Mausrad weich scrollen, rechts ein Scrollbalken.
 */
public class HubScreen extends BlitziScreen {

    private static final int TILE_MIN_W = 130;
    private static final int TILE_MAX_W = 180;
    private static final int TILE_H = 72;
    private static final int GAP = 10;

    /** Platz oben im Inhaltsbereich für Hinweise (z. B. Updates). Kann von außen genutzt werden. */
    private static final List<HubBanner> BANNERS = new ArrayList<>();

    private final ScrollState scroll = new ScrollState();
    private List<MenuTile> tiles = List.of();
    private float[] hover = new float[0];
    private final Anim.Clock clock = new Anim.Clock();

    private int columns, tileW, gridX, gridW, areaTop, areaBottom;

    public HubScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hub.title"), parent);
    }

    /** Ein Hinweis-Banner über den Kacheln (z. B. "Update verfügbar"). */
    public interface HubBanner {
        /** Höhe in Pixeln, 0 = nicht anzeigen. */
        int height();

        /** Fügt Widgets hinzu und gibt nichts zurück; y = Oberkante des Banners. */
        void init(HubScreen screen, int x, int y, int width);

        void render(GuiGraphics g, int x, int y, int width, float alpha);
    }

    public static void addBanner(HubBanner banner) {
        BANNERS.add(banner);
    }

    /** Erlaubt Bannern, eigene Buttons hinzuzufügen. */
    public <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> T addBannerWidget(T widget) {
        return addRenderableWidget(widget);
    }

    /** Baut das Menü neu auf (z. B. wenn ein Banner erscheint oder verschwindet). */
    public void relayout() {
        refresh();
    }

    private int bannerHeight() {
        int h = 0;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) h += bh + 4;
        }
        return h;
    }

    @Override
    protected void initContent() {
        tiles = MenuRegistry.visibleTiles();
        hover = new float[tiles.size()];

        int usable = width - 40;
        columns = Math.max(1, Math.min(3, (usable + GAP) / (TILE_MIN_W + GAP)));
        tileW = Math.min(TILE_MAX_W, (usable - (columns - 1) * GAP) / columns);
        gridW = columns * tileW + (columns - 1) * GAP;
        gridX = (width - gridW) / 2;

        // Banner (z. B. Update-Hinweis) oberhalb der Kacheln
        int y = contentTop() + 12;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.init(this, gridX, y, gridW);
                y += bh + 4;
            }
        }

        areaTop = contentTop() + 12 + bannerHeight();
        areaBottom = contentBottom();
        int rows = (tiles.size() + columns - 1) / columns;
        int contentH = rows * TILE_H + Math.max(0, rows - 1) * GAP + 6;
        scroll.setBounds(contentH, areaBottom - areaTop);
    }

    private int tileX(int i) {
        return gridX + (i % columns) * (tileW + GAP);
    }

    private int tileY(int i) {
        return areaTop + 3 + (i / columns) * (TILE_H + GAP) - scroll.offset();
    }

    private int hoveredTile(double mx, double my) {
        if (my < areaTop || my > areaBottom) return -1;
        for (int i = 0; i < tiles.size(); i++) {
            int x = tileX(i), y = tileY(i);
            if (mx >= x && mx < x + tileW && my >= y && my < y + TILE_H) return i;
        }
        return -1;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        float dt = clock.tick();
        scroll.update();

        g.drawCenteredString(font, Component.translatable("blitziessentials.hub.subtitle"), width / 2, contentTop(), col(Theme.TEXT_DIM));

        // Banner zeichnen
        int by = contentTop() + 12;
        for (HubBanner b : BANNERS) {
            int bh = b.height();
            if (bh > 0) {
                b.render(g, gridX, by, gridW, a);
                by += bh + 4;
            }
        }

        int hovered = hoveredTile(mouseX, mouseY);
        g.enableScissor(0, areaTop, width, areaBottom);
        for (int i = 0; i < tiles.size(); i++) {
            hover[i] = Anim.approach(hover[i], i == hovered ? 1f : 0f, 14f, dt);
            renderTile(g, tiles.get(i), tileX(i), tileY(i), hover[i], a);
        }
        g.disableScissor();

        scroll.renderBar(g, gridX + gridW + 6, areaTop, a);
    }

    private void renderTile(GuiGraphics g, MenuTile tile, int x, int y, float h, float a) {
        int lift = Math.round(h * 2);
        y -= lift;
        // Schatten
        RenderUtil.roundedRect(g, x + 1, y + 3 + lift, tileW, TILE_H, 8, RenderUtil.withAlpha(0x60000000, a));
        RenderUtil.roundedBox(g, x, y, tileW, TILE_H, 8,
                RenderUtil.withAlpha(Anim.lerpColor(Theme.TILE, Theme.TILE_HOVER, h), a),
                RenderUtil.withAlpha(Anim.lerpColor(Theme.PANEL_BORDER, tile.accent(), h), a));
        // farbiger Streifen links
        RenderUtil.roundedRect(g, x + 4, y + 10, 3, TILE_H - 20, 1, RenderUtil.withAlpha(tile.accent(), a * (0.5f + 0.5f * h)));

        // Symbol (2× vergrößert, wird beim Hover etwas größer)
        float iconScale = 2f + 0.25f * h;
        if (a > 0.5f) {
            float size = 16 * iconScale;
            RenderUtil.renderItemScaled(g, tile.icon().get(), x + 14 + (32 - size) / 2, y + (TILE_H - size) / 2, iconScale);
        }

        int textX = x + 54;
        int textW = tileW - 58;
        g.drawString(font, RenderUtil.ellipsize(font, tile.title(), textW), textX, y + 14, col(Theme.TEXT), true);
        List<FormattedCharSequence> lines = font.split(tile.description(), textW);
        for (int l = 0; l < Math.min(3, lines.size()); l++) {
            g.drawString(font, lines.get(l), textX, y + 28 + l * 10, col(Theme.TEXT_DIM), false);
        }
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), gridX + gridW + 6, areaTop)) return true;
        int i = hoveredTile(event.x(), event.y());
        if (i >= 0 && event.button() == 0) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            navigate(tiles.get(i).factory().apply(this));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (scroll.drag(event.y(), areaTop)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll.scroll(scrollY);
        return true;
    }
}
