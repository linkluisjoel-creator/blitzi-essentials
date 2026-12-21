package de.blitzi.blitziessentials.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * Etwas, das über allem anderen liegt (aufgeklapptes Dropdown, Farbwähler-Popup, Bestätigung).
 * Ein {@link BlitziScreen} hat höchstens ein Overlay; es bekommt Maus und Tastatur zuerst.
 * Klick daneben schließt es.
 */
public interface Overlay {

    void render(GuiGraphics g, int mouseX, int mouseY, float partialTick);

    /** true = Klick gehört zum Overlay. false = Klick war daneben (Overlay wird geschlossen). */
    boolean mouseClicked(MouseButtonEvent event, boolean doubleClick);

    default boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return false;
    }

    default boolean mouseReleased(MouseButtonEvent event) {
        return false;
    }

    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return true;
    }

    default boolean keyPressed(KeyEvent event) {
        return false;
    }

    default boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        return false;
    }

    /** Wird beim Schließen aufgerufen. */
    default void onClose() {
    }
}
