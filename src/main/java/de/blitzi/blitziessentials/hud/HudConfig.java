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

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("hud.json");

    /** Einstellungen eines Elements. */
    public static class ElementSettings {
        public boolean enabled;
        public float x, y;
        public float scale = 1f;
        public int color = 0xFFFFFF;
        public boolean background = true;
        public float bgAlpha = 0.35f;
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
            c.shadow = shadow;
            c.align = align;
            c.mode = mode;
            return c;
        }
    }

    public static class Data {
        public boolean enabled = true;
        public String active = "PvP";
        public LinkedHashMap<String, LinkedHashMap<String, ElementSettings>> profiles = new LinkedHashMap<>();
    }

    private static Data data = new Data();

    public static Data data() {
        return data;
    }

    /** Layout des aktiven Profils. */
    public static Map<String, ElementSettings> layout() {
        return data.profiles.computeIfAbsent(data.active, k -> defaultLayout("PvP"));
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
        for (String p : List.of("PvP", "Clean", "Aufnahme")) data.profiles.computeIfAbsent(p, HudConfig::defaultLayout);
        if (data.active == null || !data.profiles.containsKey(data.active)) data.active = "PvP";
        for (var layout : data.profiles.values()) {
            layout.values().removeIf(java.util.Objects::isNull);
            for (ElementSettings s : layout.values()) {
                s.x = Mth.clamp(s.x, 0, 1);
                s.y = Mth.clamp(s.y, 0, 1);
                s.scale = Mth.clamp(s.scale, 0.5f, 3f);
                s.bgAlpha = Mth.clamp(s.bgAlpha, 0, 1);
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

    /** Standard-Layout eines eingebauten Profils. */
    public static LinkedHashMap<String, ElementSettings> defaultLayout(String profile) {
        LinkedHashMap<String, ElementSettings> m = new LinkedHashMap<>();
        for (HudElement e : HudElements.ALL) {
            ElementSettings s = e.defaults();
            s.enabled = switch (profile) {
                case "Clean" -> List.of("fps", "coords").contains(e.id());
                case "Aufnahme" -> List.of("keystrokes", "cps").contains(e.id());
                default -> s.enabled;
            };
            m.put(e.id(), s);
        }
        return m;
    }

    /** Setzt das aktive Profil auf sein Standard-Layout zurück. */
    public static void resetActive() {
        String name = data.active;
        data.profiles.put(name, defaultLayout(List.of("PvP", "Clean", "Aufnahme").contains(name) ? name : "PvP"));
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
