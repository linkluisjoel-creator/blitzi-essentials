package de.blitzi.blitziessentials.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Alle Einstellungen der Mod, gespeichert in config/blitziessentials.json.
 *
 * Aufbau: Jede Funktion hat einen eigenen Abschnitt (eigene innere Klasse).
 * Für eine neue Funktion (z. B. Effekte, Begleiter, Cosmetics) einfach
 *   1) eine neue innere Klasse mit Standardwerten anlegen und
 *   2) ein Feld dafür in BlitziConfig ergänzen.
 * Alte Config-Dateien bleiben gültig – fehlende Felder bekommen ihre Standardwerte.
 */
public class BlitziConfig {

    /** Aktuelle Version des Config-Formats (für spätere Umstellungen/Migrationen). */
    public static final int CURRENT_VERSION = 2;

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials.json");

    private static BlitziConfig instance = new BlitziConfig();

    // ===================== Abschnitte =====================

    public int configVersion = CURRENT_VERSION;
    public General general = new General();
    public SlotLock slotLock = new SlotLock();
    public ItemDisplay itemDisplay = new ItemDisplay();
    public Kits kits = new Kits();

    /** Allgemeine Einstellungen (Menü-Design usw.). */
    public static class General {
        /** Ein-/Ausblenden und Hover-Animationen in den Menüs. */
        public boolean animations = true;
        /** Deckkraft des dunklen Menü-Hintergrunds (0.3 – 1.0). */
        public float backgroundOpacity = 0.75f;
    }

    /** Slot Lock: gesperrte Inventar-Slots. */
    public static class SlotLock {
        public static final int MIN_DOUBLE_Q_MS = 150;
        public static final int MAX_DOUBLE_Q_MS = 1000;

        public boolean enabled = true;
        /** Inventar-Index: 0–8 = Hotbar 1–9, 9–35 = normales Inventar. */
        public TreeSet<Integer> lockedSlots = new TreeSet<>();
        public int doubleQWindowMs = 300;

        public boolean isLocked(int index) {
            return lockedSlots.contains(index);
        }

        public void toggle(int index) {
            if (!lockedSlots.remove(index)) lockedSlots.add(index);
            save();
        }
    }

    /** Darstellung von Items am Boden (Größe, Glow-Umriss). */
    public static class ItemDisplay {
        public static final float MIN_SCALE = 0.25f;
        public static final float MAX_SCALE = 4.0f;

        public boolean enabled = true;
        /** Größe für alle Items (1.0 = normal). */
        public float globalScale = 1.0f;
        /** Glow-Umriss für alle Items. */
        public boolean glowEnabled = false;
        /** Farbe des Umrisses als 0xRRGGBB. */
        public int glowColor = 0xFFC21A;
        /** Eigene Regeln pro Item (überschreiben die globalen Werte). */
        public List<ItemRule> rules = new ArrayList<>();

        /** Sucht die Regel für eine Item-ID wie "minecraft:elytra" (oder null). */
        public ItemRule findRule(String itemId) {
            for (ItemRule rule : rules) {
                if (rule.item.equals(itemId)) return rule;
            }
            return null;
        }
    }

    /** Regel für ein einzelnes Item. null bei glow/glowColor bedeutet "wie global". */
    public static class ItemRule {
        public String item = "minecraft:elytra";
        public float scale = 1.5f;
        public Boolean glow = null;
        public Integer glowColor = null;

        public ItemRule() {}

        public ItemRule(String item) {
            this.item = item;
        }
    }

    /** Anzeige-Optionen für Inventar-Kits (die Kits selbst liegen in kits.json). */
    public static class Kits {
        public boolean ghostItems = true;
        public boolean header = true;
        public boolean tooltips = true;
    }

    // ===================== Laden / Speichern =====================

    public static BlitziConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                migrate(json);
                BlitziConfig loaded = GSON.fromJson(json, BlitziConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("Config konnte nicht geladen werden, benutze Standardwerte", e);
                instance = new BlitziConfig();
            }
        }
        instance.validate();
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            BlitziEssentialsClient.LOGGER.error("Config konnte nicht gespeichert werden", e);
        }
    }

    /**
     * Wandelt alte Config-Formate in das aktuelle um.
     * Version 1 (erste Version der Mod) hatte die Slot-Lock-Werte direkt oben in der Datei.
     */
    private static void migrate(JsonObject json) {
        if (!json.has("configVersion") && json.has("slotLockEnabled")) {
            JsonObject slotLock = new JsonObject();
            slotLock.add("enabled", json.remove("slotLockEnabled"));
            JsonElement locked = json.remove("lockedSlots");
            slotLock.add("lockedSlots", locked != null ? locked : new JsonArray());
            JsonElement window = json.remove("doubleQWindowMs");
            if (window != null) slotLock.add("doubleQWindowMs", window);
            json.add("slotLock", slotLock);
            BlitziEssentialsClient.LOGGER.info("Config von Version 1 auf {} umgestellt", CURRENT_VERSION);
        }
        json.addProperty("configVersion", CURRENT_VERSION);
    }

    /** Repariert ungültige oder fehlende Werte. */
    private void validate() {
        if (general == null) general = new General();
        if (slotLock == null) slotLock = new SlotLock();
        if (itemDisplay == null) itemDisplay = new ItemDisplay();
        if (kits == null) kits = new Kits();

        general.backgroundOpacity = clamp(general.backgroundOpacity, 0.3f, 1.0f);

        if (slotLock.lockedSlots == null) slotLock.lockedSlots = new TreeSet<>();
        slotLock.lockedSlots.removeIf(i -> i == null || i < 0 || i > 35);
        slotLock.doubleQWindowMs = Math.max(SlotLock.MIN_DOUBLE_Q_MS, Math.min(SlotLock.MAX_DOUBLE_Q_MS, slotLock.doubleQWindowMs));

        if (itemDisplay.rules == null) itemDisplay.rules = new ArrayList<>();
        itemDisplay.rules.removeIf(r -> r == null || r.item == null || r.item.isBlank());
        itemDisplay.globalScale = clamp(itemDisplay.globalScale, ItemDisplay.MIN_SCALE, ItemDisplay.MAX_SCALE);
        for (ItemRule rule : itemDisplay.rules) {
            rule.scale = clamp(rule.scale, ItemDisplay.MIN_SCALE, ItemDisplay.MAX_SCALE);
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
