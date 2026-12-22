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

    // ===================== Flügel =====================

    public static CosmeticWings wings() {
        return CosmeticWings.byId(cfg().wings);
    }

    public static int wingsColor() {
        return cfg().wingsColor;
    }

    public static void setWingsColor(int rgb) {
        cfg().wingsColor = rgb;
        BlitziConfig.save();
    }

    public static void selectWings(CosmeticWings w) {
        cfg().wings = w == null ? "" : w.id();
        if (w != null) cfg().wingsColor = w.defaultColor();
        BlitziConfig.save();
    }

    // ===================== Fuß-Spur =====================

    public static CosmeticTrail trail() {
        return CosmeticTrail.byId(cfg().trail);
    }

    public static int trailColor() {
        return cfg().trailColor;
    }

    public static void setTrailColor(int rgb) {
        cfg().trailColor = rgb;
        BlitziConfig.save();
    }

    public static void selectTrail(CosmeticTrail t) {
        cfg().trail = t == null ? "" : t.id();
        if (t != null) cfg().trailColor = t.defaultColor();
        BlitziConfig.save();
    }

    // ===================== Kopf =====================

    public static CosmeticHat hat() {
        return CosmeticHat.byId(cfg().head);
    }

    public static int hatColor() {
        return cfg().headColor;
    }

    public static void setHatColor(int rgb) {
        cfg().headColor = rgb;
        BlitziConfig.save();
    }

    public static void selectHat(CosmeticHat h) {
        cfg().head = h == null ? "" : h.id();
        if (h != null) cfg().headColor = h.defaultColor();
        BlitziConfig.save();
    }

    /** Ist irgendein Cosmetic aktiv? (für den Punkt im Hauptmenü) */
    public static boolean any() {
        return selected() != null || wings() != null || trail() != null || hat() != null;
    }
}
