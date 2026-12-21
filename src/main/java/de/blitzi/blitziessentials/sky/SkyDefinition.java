package de.blitzi.blitziessentials.sky;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Ein Himmel: liefert für jede Blickrichtung (x, y, z; y = oben, Länge 1) eine Farbe.
 * Daraus werden die 6 Würfelseiten-Texturen erzeugt (siehe {@link SkyTexture}).
 */
public abstract class SkyDefinition {

    private final String id;

    protected SkyDefinition(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Component name() {
        return Component.translatable("blitziessentials.sky.name." + id);
    }

    /** Farbe als 0xAARRGGBB. t = Zeit in Sekunden (nur bei animierten Ebenen wichtig). */
    public abstract int color(float x, float y, float z, float t);

    /** Animierte Ebene über dem Himmel (z. B. Polarlicht) oder null. */
    @Nullable
    public SkyDefinition overlay() {
        return null;
    }

    /** Wird die Ebene laufend neu erzeugt? */
    public boolean animated() {
        return false;
    }

    /** Kantenlänge einer Würfelseite in Pixeln. */
    public int faceSize() {
        return animated() ? 128 : 256;
    }
}
