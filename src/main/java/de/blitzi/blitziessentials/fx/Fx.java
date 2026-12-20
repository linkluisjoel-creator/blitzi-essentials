package de.blitzi.blitziessentials.fx;

/**
 * Ein laufender Welt-Effekt (Schockwelle, Blitz, Text, Würfel …).
 * Wird vom {@link FxManager} jeden Tick aktualisiert und jedes Bild gezeichnet.
 */
public interface Fx {

    /** Pro Tick (20× pro Sekunde). @return false, wenn der Effekt fertig ist und entfernt werden soll. */
    boolean tick();

    /** Pro Bild zeichnen. */
    void render(FxContext ctx);
}
