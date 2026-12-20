package de.blitzi.blitziessentials.gui;

/**
 * Alle Farben des Designs an einem Ort (Format: 0xAARRGGBB).
 * Wer das Aussehen ändern möchte, muss nur hier die Werte anpassen.
 */
public final class Theme {
    private Theme() {}

    /** Abdunklung über der Spielwelt. */
    public static final int BACKDROP = 0xB0000000;
    /** Hintergrund des großen Panels. */
    public static final int PANEL = 0xF0181A22;
    public static final int PANEL_BORDER = 0xFF2C2F3B;

    /** Buttons. */
    public static final int BUTTON = 0xFF262935;
    public static final int BUTTON_HOVER = 0xFF323646;
    public static final int BUTTON_DISABLED = 0xFF1E2029;
    public static final int BUTTON_BORDER = 0xFF3A3E50;

    /** Akzentfarbe (Blitz-Gelb) und Statusfarben. */
    public static final int ACCENT = 0xFFFFC21A;
    public static final int GREEN = 0xFF3DDC84;
    public static final int RED = 0xFFFF5555;
    public static final int LOCK = 0xFFFF9F1C;

    /** Texte. */
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFA0A4B8;
    public static final int TEXT_DISABLED = 0xFF5E6273;

    /** Inventar-Slots im Slot-Lock-Menü. */
    public static final int SLOT = 0xFF20232D;
    public static final int SLOT_HOVER = 0xFF2E3242;
    public static final int SLOT_LOCKED = 0xFF3A2A14;
}
