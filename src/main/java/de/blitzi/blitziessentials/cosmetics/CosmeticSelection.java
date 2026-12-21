package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.config.BlitziConfig;

/** Liest/schreibt das gewählte Rücken-Cosmetic in der Config. */
public final class CosmeticSelection {
    private CosmeticSelection() {}

    private static BlitziConfig.Cosmetics cfg() {
        return BlitziConfig.get().cosmetics;
    }

    /** Gewählter Gegenstand oder null. */
    public static CosmeticItem selected() {
        return CosmeticItem.byId(cfg().back);
    }

    public static int color() {
        return cfg().backColor;
    }

    public static void setColor(int rgb) {
        cfg().backColor = rgb;
        BlitziConfig.save();
    }

    /** Auswählen (null = ablegen). Setzt die Farbe auf die Startfarbe des Gegenstands. */
    public static void select(CosmeticItem item) {
        cfg().back = item == null ? "" : item.id();
        if (item != null) {
            cfg().backColor = item.defaultColor();
            cfg().lastBack = item.id();
        }
        BlitziConfig.save();
    }
}
