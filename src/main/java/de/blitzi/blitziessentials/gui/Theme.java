package de.blitzi.blitziessentials.gui;

/**
 * Zentrales Theme: alle Farben, Ecken-Radius, Abstände und Schriftgröße an einem Ort (Farben: 0xAARRGGBB).
 *
 * Die Werte sind absichtlich nicht final: Das Design-Menü ändert sie live (siehe {@link de.blitzi.blitziessentials.design}),
 * alle Widgets lesen sie bei jedem Bild neu.
 */
public final class Theme {
    private Theme() {}

    /** Hintergrund (Deckkraft wird über die Einstellungen gesteuert). */
    public static int BACKDROP = 0xFF0B0C10;
    public static int HEADER_LINE = 0x40FFFFFF;

    /** Panels, Kacheln, Listen. */
    public static int PANEL = 0xE0181A22;
    public static int PANEL_BORDER = 0xFF2C2F3B;
    public static int TILE = 0xFF1C1F29;
    public static int TILE_HOVER = 0xFF262A38;

    /** Buttons. */
    public static int BUTTON = 0xFF262935;
    public static int BUTTON_HOVER = 0xFF323646;
    public static int BUTTON_DISABLED = 0xFF1E2029;
    public static int BUTTON_BORDER = 0xFF3A3E50;

    /** Akzent- und Statusfarben. */
    public static int ACCENT = 0xFFFFC21A;
    public static int GREEN = 0xFF3DDC84;
    public static int RED = 0xFFFF5555;
    public static int ORANGE = 0xFFFF9F1C;
    public static int BLUE = 0xFF4DA3FF;
    public static int PURPLE = 0xFFB46CFF;
    public static int PINK = 0xFFFF6FB5;
    public static int LOCK = ORANGE;

    /** Texte. */
    public static int TEXT = 0xFFFFFFFF;
    public static int TEXT_DIM = 0xFFA0A4B8;
    public static int TEXT_DISABLED = 0xFF5E6273;

    /** Inventar-Slots in eigenen Menüs. */
    public static int SLOT = 0xFF20232D;
    public static int SLOT_HOVER = 0xFF2E3242;
    public static int SLOT_LOCKED = 0xFF3A2A14;

    /** Eingabefelder (Text, HEX, Dropdown-Liste). */
    public static int FIELD = 0xFF101218;

    /** Deko (Kirschblüten-Zweige, fallende Blütenblätter im Hauptmenü). */
    public static int DECO = 0xFFF4A7C3;
    /** Weihnachts-Theme aktiv: Schnee, Lichterkette und Stechpalmen statt Kirschblüten. */
    public static boolean XMAS = false;

    /** Auswahl in Listen. */
    public static int SELECTED = 0xFF2F3550;

    /** Status: "an" (Schalter), Gefahr (Löschen, Zurücksetzen). */
    public static int ON = 0xFF3DDC84;
    public static int DANGER = 0xFFFF5555;
    /** Text auf Akzent-Flächen (z. B. Akzent-Button). */
    public static int TEXT_ON_ACCENT = 0xFF111111;

    /** Zweite Akzentfarbe für Verläufe und Akzent-Modus (0 = einfarbig, 1 = Verlauf, 2 = Regenbogen). */
    public static int ACCENT_2 = 0xFFFF9F1C;
    public static int ACCENT_MODE = 0;
    public static float RAINBOW_SPEED = 1f;
    /** Grundfarbe des Akzents (ACCENT wird im Regenbogen-Modus pro Bild daraus berechnet). */
    public static int ACCENT_BASE = ACCENT;

    /** Form und Abstände. */
    public static int RADIUS = 6;
    public static int SPACING = 4;
    public static float FONT_SCALE = 1f;

    /** Textschatten nur bei heller Schrift (auf hellen Themes sieht ein Schatten unsauber aus). */
    public static boolean shadow() {
        int c = TEXT;
        return (0.299f * ((c >> 16) & 255) + 0.587f * ((c >> 8) & 255) + 0.114f * (c & 255)) / 255f > 0.5f;
    }

    /** Ecken-Radius für ein Element der Höhe h. */
    public static int radius(int h) {
        return Math.max(0, Math.min(RADIUS, h / 2));
    }

    /** Wird einmal pro Bild aufgerufen: Regenbogen-Akzent weiterdrehen. */
    public static void tick() {
        if (ACCENT_MODE == 2) {
            float hue = (Anim.now() % 100000L) / 1000f * 0.08f * RAINBOW_SPEED;
            ACCENT = 0xFF000000 | (java.awt.Color.HSBtoRGB(hue % 1f, 0.65f, 1f) & 0xFFFFFF);
        } else {
            ACCENT = ACCENT_BASE;
        }
    }

    /** Akzentfarbe an Position t (0 … 1), z. B. für Verläufe über eine Fläche. */
    public static int accentAt(float t) {
        return switch (ACCENT_MODE) {
            case 1 -> Anim.lerpColor(ACCENT_BASE, ACCENT_2, t);
            case 2 -> 0xFF000000 | (java.awt.Color.HSBtoRGB(((Anim.now() % 100000L) / 1000f * 0.08f * RAINBOW_SPEED + t * 0.35f) % 1f, 0.65f, 1f) & 0xFFFFFF);
            default -> ACCENT;
        };
    }

    /** Farbpalette für Farbwahl-Felder (0xRRGGBB, ohne Alpha). */
    public static final int[] PALETTE = {
            0xFFFFFF, 0xFFC21A, 0xFF9F1C, 0xFF5555, 0xFF6FB5, 0xB46CFF, 0x7A5CFF, 0x4DA3FF,
            0x3DE0FF, 0x3DDC84, 0x9BE15D, 0xFFE066, 0xC08040, 0x8B8B8B, 0x404040, 0x000000
    };
}
