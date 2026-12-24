package de.blitzi.blitziessentials.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HUD-Einstellungen: mehrere Profile (z. B. "PvP", "Clean", "Aufnahme"), jedes mit eigenen Positionen
 * und Optionen pro Element. Gespeichert in config/blitziessentials/hud.json.
 *
 * Positionen sind in Prozent gespeichert (0 = ganz links/oben, 1 = ganz rechts/unten),
 * damit das Layout bei jeder Bildschirmgröße passt.
 */
public final class HudConfig {
    private HudConfig() {}

    /** Eingebaute Vorlagen. Standard ist "Minimal". */
    public static final List<String> BUILTIN = List.of("Minimal", "PvP", "Voll");

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("hud.json");

    /** Einstellungen eines Elements. */
    public static class ElementSettings {
        public boolean enabled;
        public float x, y;
        public float scale = 1f;
        public int color = 0xFFFFFF;
        public boolean background = true;
        /** Deckkraft des Hintergrunds (Standard 60 %). */
        public float bgAlpha = de.blitzi.blitziessentials.gui.Theme.HUD_BG_ALPHA;
        /** Deckkraft des ganzen Elements (Text und Hintergrund). */
        public float opacity = 1f;
        public boolean shadow = true;
        /** LEFT, CENTER, RIGHT */
        public String align = "LEFT";
        /** Element-spezifisch, z. B. Rüstung: NUMBER oder BAR. */
        public String mode = "";

        public ElementSettings() {}

        public ElementSettings(boolean enabled, float x, float y) {
            this.enabled = enabled;
            this.x = x;
            this.y = y;
        }

        ElementSettings copy() {
            ElementSettings c = new ElementSettings(enabled, x, y);
            c.scale = scale;
            c.color = color;
            c.background = background;
            c.bgAlpha = bgAlpha;
            c.opacity = opacity;
            c.shadow = shadow;
            c.align = align;
            c.mode = mode;
            return c;
        }
    }

    public static class Data {
        public boolean enabled = true;
        public String active = "Minimal";
        /** Weiche Animationen im HUD (Einblenden, Breite). */
        public boolean animations = true;
        /** Version der Datei (2 = neues Design mit Vorlagen Minimal/PvP/Voll). */
        public int version = 0;
        public LinkedHashMap<String, LinkedHashMap<String, ElementSettings>> profiles = new LinkedHashMap<>();
    }

    private static Data data = new Data();

    public static Data data() {
        return data;
    }

    /** Layout des aktiven Profils. */
    public static Map<String, ElementSettings> layout() {
        return data.profiles.computeIfAbsent(data.active, k -> defaultLayout(BUILTIN.contains(k) ? k : "Minimal"));
    }

    /** Einstellungen eines Elements im aktiven Profil (wird bei Bedarf angelegt). */
    public static ElementSettings get(HudElement e) {
        return layout().computeIfAbsent(e.id(), k -> e.defaults());
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
                if (d != null) data = d;
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("hud.json konnte nicht gelesen werden – Standard-Layout", e);
            data = new Data();
        }
        if (data.profiles == null) data.profiles = new LinkedHashMap<>();
        if (data.version < 2) migrate();
        for (String p : BUILTIN) data.profiles.computeIfAbsent(p, HudConfig::defaultLayout);
        if (data.active == null || !data.profiles.containsKey(data.active)) data.active = "Minimal";
        for (var layout : data.profiles.values()) {
            layout.values().removeIf(java.util.Objects::isNull);
            for (ElementSettings s : layout.values()) {
                s.x = Mth.clamp(s.x, 0, 1);
                s.y = Mth.clamp(s.y, 0, 1);
                s.scale = Mth.clamp(s.scale, 0.5f, 3f);
                s.bgAlpha = Mth.clamp(s.bgAlpha, 0, 1);
                s.opacity = s.opacity <= 0 ? 1f : Mth.clamp(s.opacity, 0.1f, 1f);
                if (s.align == null) s.align = "LEFT";
                if (s.mode == null) s.mode = "";
            }
        }
        save();
    }

    public static void save() {
        if (de.blitzi.blitziessentials.menu.HubFeatures.noteSave()) de.blitzi.blitziessentials.config.BlitziConfig.save();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("hud.json konnte nicht gespeichert werden", e);
        }
    }

    /**
     * Einmalige Umstellung auf das neue Design (Version 2). Nichts geht verloren:
     *  - die alten Profile "Clean" und "Aufnahme" bleiben als eigene Profile erhalten,
     *  - das alte "PvP"-Profil bleibt als "PvP (alt)", wenn der Spieler es benutzt hat,
     *  - nur der alte, nie geänderte Hintergrund-Standard (35 %) wird zum neuen Standard (60 %).
     */
    private static void migrate() {
        LinkedHashMap<String, LinkedHashMap<String, ElementSettings>> old = data.profiles;
        LinkedHashMap<String, LinkedHashMap<String, ElementSettings>> fresh = new LinkedHashMap<>();
        boolean used = !old.isEmpty();
        for (var en : old.entrySet()) {
            if (en.getValue() == null) continue;
            for (ElementSettings s : en.getValue().values()) {
                if (s != null && Math.abs(s.bgAlpha - 0.35f) < 0.001f) s.bgAlpha = de.blitzi.blitziessentials.gui.Theme.HUD_BG_ALPHA;
            }
            String name = switch (en.getKey()) {
                case "PvP" -> "PvP (alt)";
                case "Minimal", "Voll" -> en.getKey() + " (alt)";
                default -> en.getKey();
            };
            fresh.put(name, en.getValue());
        }
        String act = data.active;
        data.profiles = fresh;
        for (String p : BUILTIN) data.profiles.put(p, defaultLayout(p));
        // Wer schon ein HUD hatte, behält sein Layout aktiv (umbenannt); neue Spieler starten mit "Minimal"
        if (used && act != null) {
            String renamed = "PvP".equals(act) ? "PvP (alt)" : act;
            data.active = data.profiles.containsKey(renamed) ? renamed : "Minimal";
        } else {
            data.active = "Minimal";
        }
        data.version = 2;
    }

    /** Welche Elemente eine Vorlage zeigt. */
    private static final List<String> MINIMAL = List.of("fps", "ping", "totems", "armor");
    private static final List<String> PVP = List.of("fps", "ping", "cps", "totems", "crystals", "pearls", "gapples", "armor", "keystrokes");

    /** Standard-Layout einer Vorlage (Minimal, PvP, Voll). */
    public static LinkedHashMap<String, ElementSettings> defaultLayout(String profile) {
        LinkedHashMap<String, ElementSettings> m = new LinkedHashMap<>();
        for (HudElement e : HudElements.ALL) {
            ElementSettings s = e.defaults();
            s.enabled = switch (profile) {
                case "PvP" -> PVP.contains(e.id());
                case "Voll" -> true;
                default -> MINIMAL.contains(e.id());
            };
            if (e.id().equals("keystrokes") && profile.equals("Voll")) s.mode = "CPS";
            m.put(e.id(), s);
        }
        // Voll: CPS steht schon auf den Tasten → das einzelne CPS-Element entfällt (keine doppelten Infos)
        if (profile.equals("Voll")) m.get("cps").enabled = false;
        return m;
    }

    /** Setzt das aktive Profil auf seine Vorlage zurück (eigene Profile auf "Minimal"). */
    public static void resetActive() {
        String name = data.active;
        data.profiles.put(name, defaultLayout(BUILTIN.contains(name) ? name : "Minimal"));
        save();
    }

    /** Setzt ein einzelnes Element im aktiven Profil auf die Vorlage zurück. */
    public static void resetElement(HudElement e) {
        String name = data.active;
        ElementSettings def = defaultLayout(BUILTIN.contains(name) ? name : "Minimal").get(e.id());
        if (def != null) def.enabled = true; // zurücksetzen heißt nicht ausblenden
        layout().put(e.id(), def != null ? def : e.defaults());
        save();
    }

    // ===================== Text-Code =====================

    private static final String PREFIX = "BLITZI-HUD:";
    private static final Type LAYOUT_TYPE = new TypeToken<LinkedHashMap<String, ElementSettings>>() {}.getType();

    public static String exportActive() {
        String json = new Gson().toJson(layout());
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    @Nullable
    public static LinkedHashMap<String, ElementSettings> parse(String code) {
        try {
            code = code.trim();
            if (!code.startsWith(PREFIX)) return null;
            String json = new String(Base64.getUrlDecoder().decode(code.substring(PREFIX.length())), StandardCharsets.UTF_8);
            LinkedHashMap<String, ElementSettings> m = new Gson().fromJson(json, LAYOUT_TYPE);
            return m;
        } catch (Exception e) {
            return null;
        }
    }

    /** Kopie eines Layouts (für "Profil duplizieren"). */
    public static LinkedHashMap<String, ElementSettings> copy(Map<String, ElementSettings> src) {
        LinkedHashMap<String, ElementSettings> m = new LinkedHashMap<>();
        src.forEach((k, v) -> m.put(k, v.copy()));
        return m;
    }
}
