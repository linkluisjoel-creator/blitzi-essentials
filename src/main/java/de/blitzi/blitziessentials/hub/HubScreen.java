package de.blitzi.blitziessentials.hub;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Das Hauptmenü (Hub) von Blitzi Essentials – öffnet sich mit Taste M.
 * Zeigt für jede Kategorie aus {@link HubCategories} einen Karten-Button.
 */
public class HubScreen extends BlitziScreen {

    private static final int CARD_WIDTH = 200;
    private static final int CARD_HEIGHT = 36;
    private static final int GAP = 8;

    public HubScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hub.title"), parent);
    }

    @Override
    protected void init() {
        List<HubCategory> categories = HubCategories.all();

        // Anzahl Spalten: 2, wenn genug Platz und mehr als 1 Kategorie, sonst 1
        int columns = (categories.size() > 1 && width >= CARD_WIDTH * 2 + GAP + 40) ? 2 : 1;
        int rows = Math.max(1, (categories.size() + columns - 1) / columns);

        int gridWidth = columns * CARD_WIDTH + (columns - 1) * GAP;
        int gridHeight = rows * CARD_HEIGHT + (rows - 1) * GAP;

        // Panel: Titelbereich (50) + Raster + Schließen-Button (40)
        setPanelSize(Math.max(gridWidth + 40, 260), 60 + gridHeight + 44);

        int startX = (width - gridWidth) / 2;
        int startY = panelY + 60;

        for (int i = 0; i < categories.size(); i++) {
            HubCategory category = categories.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = startX + col * (CARD_WIDTH + GAP);
            int y = startY + row * (CARD_HEIGHT + GAP);

            addRenderableWidget(new RoundedButton(x, y, CARD_WIDTH, CARD_HEIGHT, category.title(),
                    b -> minecraft.setScreen(category.factory().apply(this)))
                    .icon(category.icon())
                    .description(category.description()));
        }

        // Schließen-Button unten
        int closeW = 100;
        addRenderableWidget(new RoundedButton((width - closeW) / 2, panelY + panelHeight - 30, closeW, 20,
                Component.translatable("blitziessentials.hub.close"), b -> onClose()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick); // zeichnet die Buttons
        renderTitle(g, title, panelY + 12, 2.0f);
        g.drawCenteredString(font, Component.translatable("blitziessentials.hub.subtitle"),
                width / 2, panelY + 42, Theme.TEXT_DIM);
    }
}
