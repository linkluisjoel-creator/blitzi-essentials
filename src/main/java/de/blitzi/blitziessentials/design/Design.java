package de.blitzi.blitziessentials.design;

import java.util.ArrayList;
import java.util.List;

/**
 * Einstellungen des Design-Menüs (wird in config/blitziessentials.json unter "design" gespeichert).
 */
public class Design {

    /** Farben eines Themes (0xAARRGGBB). */
    public static class Colors {
        public int background, panel, accent, accent2, text, border;
        /** 0 = einfarbig, 1 = Verlauf (accent → accent2), 2 = Regenbogen. */
        public int accentMode;
        public float rainbowSpeed = 1f;

        public Colors() {}

        public Colors(int background, int panel, int accent, int accent2, int text, int border, int accentMode) {
            this.background = background;
            this.panel = panel;
            this.accent = accent;
            this.accent2 = accent2;
            this.text = text;
            this.border = border;
            this.accentMode = accentMode;
        }

        public Colors copy() {
            Colors c = new Colors(background, panel, accent, accent2, text, border, accentMode);
            c.rainbowSpeed = rainbowSpeed;
            return c;
        }
    }

    /** Ein gespeichertes eigenes Theme. */
    public static class Saved {
        public String name = "";
        public Colors colors = new Colors();

        public Saved() {}

        public Saved(String name, Colors colors) {
            this.name = name;
            this.colors = colors;
        }
    }

    /** Gewähltes Theme: "sakura", "blitzi", "dark", "light", "ocean", "sunset", "samurai" oder "custom". */
    public String theme = "clean";
    /** Wurde der alte Standard ("blitzi") schon einmalig auf "sakura" umgestellt? */
    public boolean sakuraDefault = false;
    /** Wurde einmalig von Sakura auf das Weihnachts-Theme umgestellt? */
    public boolean xmasDefault = false;
    /** Akzentfarbe des Standard-Designs "Clean" (0xRRGGBB). */
    public int accent = 0x4DA3FF;
    /** Wurde einmalig auf das neue ruhige Standard-Design "Clean" umgestellt? */
    public boolean cleanDefault = false;
    /** Farben von "Eigenes". */
    public Colors custom = Themes.preset("sakura").copy();
    public List<Saved> saved = new ArrayList<>();

    // Layout
    /** Größe aller Blitzi-Menüs (0.75 – 1.25). */
    public float uiScale = 1f;
    /** Ecken-Radius (0 = eckig). */
    public int radius = 4;
    /** Kompakt: weniger Abstand zwischen den Optionen. */
    public boolean compact = false;
    /** Feste Buttons unten (Einstellungen, Begleiter) anzeigen. */
    public boolean showFixedButtons = true;

    // Effekte
    public boolean blur = false;
    /** Stärke der Unschärfe (1 – 10). */
    public int blurStrength = 5;
    /** Deckkraft der Panels (0.4 – 1.0). */
    public float panelOpacity = 0.85f;
    /** Tempo der Animationen (0.5 – 2.0). */
    public float animSpeed = 1f;
    /** Hover-Effekt (Hervorheben beim Draufzeigen). */
    public boolean hover = true;
    /** Übergang beim Öffnen/Schließen: SLIDE (gleiten + blenden), FADE (nur blenden), NONE. */
    public String transition = "SLIDE";

    /** Fehlende Werte (alte Config) ergänzen. */
    public void fix() {
        if (theme == null || (!theme.equals("custom") && Themes.presetOrNull(theme) == null)) theme = "sakura";
        // Einmalig: wer noch den alten Standard hatte, bekommt das neue Standard-Theme Sakura
        if (!sakuraDefault) {
            if ("blitzi".equals(theme)) theme = "sakura";
            sakuraDefault = true;
        }
        // Einmalig: Standard-Theme Sakura wird zum Weihnachts-Theme (im Design-Menü jederzeit zurückstellbar)
        if (!xmasDefault) {
            if ("sakura".equals(theme)) theme = "weihnachten";
            xmasDefault = true;
        }
        // Einmalig: neues, ruhiges Standard-Design "Clean" (Anthrazit + eine Akzentfarbe).
        // Die bisherige Akzentfarbe wird übernommen, alle anderen Themes bleiben im Design-Menü wählbar.
        if (!cleanDefault) {
            Colors old = "custom".equals(theme) && custom != null ? custom : Themes.presetOrNull(theme);
            if (old != null) accent = old.accent & 0xFFFFFF;
            theme = "clean";
            cleanDefault = true;
        }
        if (custom == null) custom = Themes.preset("sakura").copy();
        if (saved == null) saved = new ArrayList<>();
        saved.removeIf(s -> s == null || s.colors == null || s.name == null);
        if (transition == null || !List.of("SLIDE", "FADE", "NONE").contains(transition)) transition = "SLIDE";
        uiScale = Math.max(0.75f, Math.min(1.25f, uiScale == 0 ? 1f : uiScale));
        blurStrength = Math.max(1, Math.min(10, blurStrength));
        panelOpacity = Math.max(0.4f, Math.min(1f, panelOpacity == 0 ? 0.85f : panelOpacity));
        animSpeed = Math.max(0.5f, Math.min(2f, animSpeed == 0 ? 1f : animSpeed));
        radius = Math.max(0, Math.min(10, radius));
    }
}
