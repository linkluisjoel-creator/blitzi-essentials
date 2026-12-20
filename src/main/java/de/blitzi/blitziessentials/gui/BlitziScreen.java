package de.blitzi.blitziessentials.gui;

import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Basisklasse für alle Menüs von Blitzi Essentials.
 * Kümmert sich um: dunklen Hintergrund, abgerundetes Panel, Titel oben und
 * die Rückkehr zum vorherigen Menü (parent).
 *
 * Neue Untermenüs einfach von dieser Klasse ableiten.
 */
public abstract class BlitziScreen extends Screen {

    /** Das Menü, zu dem "Zurück" bzw. ESC zurückkehrt (null = zurück ins Spiel). */
    @Nullable protected final Screen parent;

    /** Position und Größe des Panels (wird in init() berechnet). */
    protected int panelX, panelY, panelWidth, panelHeight;

    protected BlitziScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    /** Legt die Panelgröße fest und zentriert es auf dem Bildschirm. */
    protected void setPanelSize(int w, int h) {
        panelWidth = Math.min(w, width - 10);
        panelHeight = Math.min(h, height - 10);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
    }

    /** Erstellt einen "Zurück"-Button an der gewünschten Stelle. */
    protected RoundedButton createBackButton(int x, int y, int w, int h) {
        return new RoundedButton(x, y, w, h, Component.translatable("blitziessentials.common.back"), b -> onClose());
    }

    @Override
    public void onClose() {
        // Zurück zum vorherigen Menü (oder ins Spiel, wenn parent == null)
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        // Im Einzelspieler wird das Spiel NICHT pausiert, solange das Menü offen ist
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Spielwelt abdunkeln
        g.fill(0, 0, width, height, Theme.BACKDROP);
        // Panel mit abgerundeten Ecken
        RenderUtil.roundedRect(g, panelX - 1, panelY - 1, panelWidth + 2, panelHeight + 2, 11, Theme.PANEL_BORDER);
        RenderUtil.roundedRect(g, panelX, panelY, panelWidth, panelHeight, 10, Theme.PANEL);
    }

    /** Zeichnet den Titel (groß, zentriert) und eine gelbe Akzentlinie darunter. */
    protected void renderTitle(GuiGraphics g, Component text, int y, float scale) {
        int textWidth = font.width(text);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, -textWidth / 2, 0, Theme.TEXT, true);
        g.pose().popMatrix();

        int lineW = (int) (textWidth * scale * 0.6f);
        int lineY = y + (int) (10 * scale) + 2;
        RenderUtil.roundedRect(g, width / 2 - lineW / 2, lineY, lineW, 2, 1, Theme.ACCENT);
    }
}
