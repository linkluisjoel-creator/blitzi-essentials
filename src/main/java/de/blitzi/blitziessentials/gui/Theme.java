package de.blitzi.blitziessentials.gui;

/**
 * Alle Farben des Designs an einem Ort (Format: 0xAARRGGBB).
 */
public final class Theme {
    private Theme() {}

    /** Hintergrund (Deckkraft wird über die Einstellungen gesteuert). */
    public static final int BACKDROP = 0xFF0B0C10;
    public static final int HEADER_LINE = 0x40FFFFFF;

    /** Panels, Kacheln, Listen. */
    public static final int PANEL = 0xE0181A22;
    public static final int PANEL_BORDER = 0xFF2C2F3B;
    public static final int TILE = 0xFF1C1F29;
    public static final int TILE_HOVER = 0xFF262A38;

    /** Buttons. */
    public static final int BUTTON = 0xFF262935;
    public static final int BUTTON_HOVER = 0xFF323646;
    public static final int BUTTON_DISABLED = 0xFF1E2029;
    public static final int BUTTON_BORDER = 0xFF3A3E50;

    /** Akzent- und Statusfarben. */
    public static final int ACCENT = 0xFFFFC21A;
    public static final int GREEN = 0xFF3DDC84;
    public static final int RED = 0xFFFF5555;
    public static final int ORANGE = 0xFFFF9F1C;
    public static final int BLUE = 0xFF4DA3FF;
    public static final int PURPLE = 0xFFB46CFF;
    public static final int PINK = 0xFFFF6FB5;
    public static final int LOCK = ORANGE;

    /** Texte. */
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFA0A4B8;
    public static final int TEXT_DISABLED = 0xFF5E6273;

    /** Inventar-Slots in eigenen Menüs. */
    public static final int SLOT = 0xFF20232D;
    public static final int SLOT_HOVER = 0xFF2E3242;
    public static final int SLOT_LOCKED = 0xFF3A2A14;

    /** Auswahl in Listen. */
    public static final int SELECTED = 0xFF2F3550;

    /** Farbpalette für Farbwahl-Felder (0xRRGGBB, ohne Alpha). */
    public static final int[] PALETTE = {
            0xFFFFFF, 0xFFC21A, 0xFF9F1C, 0xFF5555, 0xFF6FB5, 0xB46CFF, 0x7A5CFF, 0x4DA3FF,
            0x3DE0FF, 0x3DDC84, 0x9BE15D, 0xFFE066, 0xC08040, 0x8B8B8B, 0x404040, 0x000000
    };
}
