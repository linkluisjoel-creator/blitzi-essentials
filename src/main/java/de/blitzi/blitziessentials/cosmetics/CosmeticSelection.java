package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.config.BlitziConfig;

import java.util.List;

/** Liest/schreibt das gewählte Rücken-Cosmetic in der Config. */
public final class CosmeticSelection {
    private CosmeticSelection() {}

    // ===================== Anprobe (Maus über einer Karte im Menü) =====================
    /** Bereich ("back", "wings", "trail", "head", "cape", "shoes", "top") und ID, die gerade angeprobt wird. */
    private static String tryKey, tryId;

    public static void tryOn(String key, String id) {
        tryKey = key;
        tryId = id;
    }

    public static void stopTryOn() {
        tryKey = tryId = null;
    }

    private static String pick(String key, String saved) {
        return key.equals(tryKey) ? tryId : saved;
    }

    private static boolean trying(String key) {
        return key.equals(tryKey);
    }

    private static BlitziConfig.Cosmetics cfg() {
        return BlitziConfig.get().cosmetics;
    }

    /** Gewählter Gegenstand oder null. */
    public static CosmeticItem selected() {
        return CosmeticItem.byId(pick("back", cfg().back));
    }

    public static int color() {
        if (trying("back") && selected() != null) return selected().defaultColor();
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
        return CosmeticWings.byId(pick("wings", cfg().wings));
    }

    public static int wingsColor() {
        if (trying("wings") && wings() != null) return wings().defaultColor();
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
        return CosmeticTrail.byId(pick("trail", cfg().trail));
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
        return CosmeticHat.byId(pick("head", cfg().head));
    }

    public static int hatColor() {
        if (trying("head") && hat() != null) return hat().defaultColor();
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

    // ===================== Cape, Schuhe, Oberteil =====================

    public static List<Wearable> catalog(Wearable.Slot slot) {
        return switch (slot) {
            case CAPE -> CosmeticCapes.ALL;
            case SHOES -> CosmeticShoes.ALL;
            case TOP -> CosmeticTops.ALL;
        };
    }

    public static Wearable wearable(Wearable.Slot slot) {
        BlitziConfig.Cosmetics c = cfg();
        return Wearable.byId(catalog(slot), switch (slot) {
            case CAPE -> pick("cape", c.cape);
            case SHOES -> pick("shoes", c.shoes);
            case TOP -> pick("top", c.top);
        });
    }

    public static void selectWearable(Wearable.Slot slot, Wearable w) {
        BlitziConfig.Cosmetics c = cfg();
        String id = w == null ? "" : w.id();
        switch (slot) {
            case CAPE -> c.cape = id;
            case SHOES -> c.shoes = id;
            case TOP -> c.top = id;
        }
        BlitziConfig.save();
    }

    /** Alles ablegen. */
    public static void clearAll() {
        BlitziConfig.Cosmetics c = cfg();
        c.back = c.wings = c.trail = c.head = c.cape = c.shoes = c.top = "";
        BlitziConfig.save();
    }

    /** Gespeicherte Auswahl (ohne Anprobe) – für das Häkchen auf den Karten. */
    public static String savedId(String key) {
        BlitziConfig.Cosmetics c = cfg();
        return switch (key) {
            case "back" -> c.back;
            case "wings" -> c.wings;
            case "trail" -> c.trail;
            case "head" -> c.head;
            case "cape" -> c.cape;
            case "shoes" -> c.shoes;
            default -> c.top;
        };
    }

    /** Ist irgendein Cosmetic aktiv? (für den Punkt im Hauptmenü) */
    public static boolean any() {
        return selected() != null || wings() != null || trail() != null || hat() != null
                || wearable(Wearable.Slot.CAPE) != null || wearable(Wearable.Slot.SHOES) != null || wearable(Wearable.Slot.TOP) != null;
    }
}
