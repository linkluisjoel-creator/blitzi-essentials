package de.blitzi.blitziessentials.design;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.Theme;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fertige Themes und das Übertragen der Design-Einstellungen auf {@link Theme} (live, ohne Neustart).
 */
public final class Themes {
    private Themes() {}

    /** Eingebaute Themes in Anzeige-Reihenfolge. */
    public static final Map<String, Design.Colors> PRESETS = new LinkedHashMap<>();

    static {
        // Clean (Standard): dunkles Anthrazit, eine Akzentfarbe (im Design-Menü einstellbar), dezente Ränder
        PRESETS.put("clean", new Design.Colors(0xFF0E0F12, 0xFF1C1D21, 0xFF4DA3FF, 0xFF4DA3FF, 0xFFFFFFFF, 0xFF2C2E34, 0));
        // Weihnachten: Tannengrün mit Rot und Gold, Schnee und Lichterkette
        PRESETS.put("weihnachten", new Design.Colors(0xFF07140E, 0xFF10261B, 0xFFE8383F, 0xFFF2C94C, 0xFFFFFFFF, 0xFF2E5A42, 1));
        // Sakura: dunkles Violett mit rosa Kirschblüten (Standard), Titel-Verlauf pink → rot
        PRESETS.put("sakura", new Design.Colors(0xFF140E1E, 0xFF2A1F3D, 0xFFFF6FB5, 0xFFFF4D5E, 0xFFFFFFFF, 0xFF5A4580, 1));
        // Blitzi: Weiß-Grün
        PRESETS.put("blitzi", new Design.Colors(0xFF0A100C, 0xFF121B16, 0xFF3DDC84, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF25392D, 1));
        PRESETS.put("dark", new Design.Colors(0xFF0B0C10, 0xFF181A22, 0xFFFFC21A, 0xFFFF9F1C, 0xFFFFFFFF, 0xFF2C2F3B, 0));
        PRESETS.put("light", new Design.Colors(0xFFDDE3EA, 0xFFF7F9FC, 0xFF2F80ED, 0xFF56CCF2, 0xFF1B1F27, 0xFFC3CCD8, 0));
        PRESETS.put("ocean", new Design.Colors(0xFF05121D, 0xFF0B2132, 0xFF2EC4E6, 0xFF1A6FD6, 0xFFE6F6FF, 0xFF184059, 1));
        PRESETS.put("sunset", new Design.Colors(0xFF190D13, 0xFF28141E, 0xFFFF7A45, 0xFFFF3D7F, 0xFFFFF0E6, 0xFF4A2433, 1));
        PRESETS.put("samurai", new Design.Colors(0xFF110606, 0xFF1D0C0C, 0xFFD7263D, 0xFFF2C14E, 0xFFF5EBDD, 0xFF3E1A1A, 0));
    }

    @Nullable
    public static Design.Colors presetOrNull(String id) {
        return PRESETS.get(id);
    }

    public static Design.Colors preset(String id) {
        Design.Colors c = PRESETS.get(id);
        return c != null ? c : PRESETS.get("sakura");
    }

    public static Design design() {
        return BlitziConfig.get().design;
    }

    /** Farben des gewählten Themes. */
    public static Design.Colors active() {
        Design d = design();
        if ("clean".equals(d.theme)) {
            Design.Colors c = PRESETS.get("clean");
            c.accent = c.accent2 = 0xFF000000 | d.accent;
            return c;
        }
        return "custom".equals(d.theme) ? d.custom : preset(d.theme);
    }

    /** Überträgt alles auf Theme/Anim. Wird beim Start und nach jeder Änderung im Design-Menü aufgerufen. */
    public static void apply() {
        Design d = design();
        d.fix();
        Design.Colors c = active();
        int bg = c.background | 0xFF000000, panel = c.panel | 0xFF000000, text = c.text | 0xFF000000, border = c.border | 0xFF000000;
        boolean light = luminance(panel) > 0.6f;

        Theme.BACKDROP = bg;
        Theme.HEADER_LINE = (text & 0xFFFFFF) | 0x40000000;
        Theme.PANEL = ((int) (d.panelOpacity * 255) << 24) | (panel & 0xFFFFFF);
        Theme.PANEL_BORDER = border;
        // Kacheln etwas dunkler als das Panel, beim Hover etwas heller
        Theme.TILE = mix(panel, bg, 0.45f);
        Theme.TILE_HOVER = mix(panel, text, 0.08f);
        Theme.BUTTON = mix(panel, text, 0.08f);
        Theme.BUTTON_HOVER = mix(panel, text, 0.15f);
        Theme.BUTTON_DISABLED = mix(panel, bg, 0.5f);
        Theme.BUTTON_BORDER = mix(border, text, 0.12f);
        Theme.TEXT = text;
        Theme.TEXT_DIM = mix(text, panel, 0.38f);
        Theme.TEXT_DISABLED = mix(text, panel, 0.62f);
        Theme.SLOT = mix(panel, light ? text : bg, 0.25f);
        Theme.SLOT_HOVER = mix(panel, text, 0.14f);
        Theme.FIELD = light ? mix(panel, bg, 0.6f) : mix(bg, panel, 0.35f);
        Theme.SELECTED = mix(panel, c.accent | 0xFF000000, 0.28f);
        Theme.ACCENT_BASE = c.accent | 0xFF000000;
        Theme.ACCENT = Theme.ACCENT_BASE;
        Theme.ACCENT_2 = c.accent2 | 0xFF000000;
        Theme.ACCENT_MODE = 0; // nur eine Akzentfarbe: kein Verlauf, kein Regenbogen
        // Deko: im Sakura-Theme klassisches Kirschblüten-Rosa, sonst ein heller Ton der Akzentfarbe
        Theme.DECO = "sakura".equals(d.theme) ? 0xFFF4A7C3 : mix(c.accent | 0xFF000000, 0xFFFFFFFF, 0.35f);
        Theme.XMAS = "weihnachten".equals(d.theme);
        Theme.RAINBOW_SPEED = c.rainbowSpeed;
        Theme.TEXT_ON_ACCENT = luminance(Theme.ACCENT_BASE) > 0.55f ? 0xFF111111 : 0xFFFFFFFF;
        Theme.RADIUS = Theme.RADIUS_STD; // überall gleich (4 px)
        Theme.SPACING = d.compact ? 2 : Theme.GAP;
        // HUD im selben Look wie die Menüs: Panel-Farbe mit 60 % Deckkraft, Werte in Textfarbe, Beschriftungen gedämpft
        Theme.HUD_BG = 0x99000000 | (panel & 0xFFFFFF);
        Theme.HUD_VALUE = text;
        Theme.HUD_LABEL = mix(text, panel, 0.3f);

        Anim.SPEED = d.animSpeed;
        Anim.HOVER = d.hover;
    }

    /** Helligkeit einer Farbe (0 … 1). */
    public static float luminance(int c) {
        return (0.299f * ((c >> 16) & 255) + 0.587f * ((c >> 8) & 255) + 0.114f * (c & 255)) / 255f;
    }

    private static int mix(int a, int b, float t) {
        return Anim.lerpColor(a | 0xFF000000, b | 0xFF000000, t);
    }

    // ===================== Teilen: Export / Import =====================

    private static final String PREFIX = "BLITZI-THEME:";
    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();

    /** Code zum Teilen der aktuellen Farben. */
    public static String export(Design.Colors c) {
        String json = GSON.toJson(c);
        return PREFIX + java.util.Base64.getEncoder().encodeToString(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** Liest einen geteilten Code (oder null bei Fehler). */
    @Nullable
    public static Design.Colors parse(String code) {
        try {
            code = code.trim();
            if (!code.startsWith(PREFIX)) return null;
            String json = new String(java.util.Base64.getDecoder().decode(code.substring(PREFIX.length())), java.nio.charset.StandardCharsets.UTF_8);
            Design.Colors c = GSON.fromJson(json, Design.Colors.class);
            if (c == null) return null;
            if (c.accentMode < 0 || c.accentMode > 2) c.accentMode = 0;
            if (c.rainbowSpeed <= 0) c.rainbowSpeed = 1f;
            return c;
        } catch (Exception e) {
            return null;
        }
    }
}
