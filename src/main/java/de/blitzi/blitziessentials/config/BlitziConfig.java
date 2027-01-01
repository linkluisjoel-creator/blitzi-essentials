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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    public Emotes emotes = new Emotes();
    public ItemDisplay itemDisplay = new ItemDisplay();
    public Kits kits = new Kits();
    public Effects effects = new Effects();
    public Companions companions = new Companions();
    public Cosmetics cosmetics = new Cosmetics();
    public Zoom zoom = new Zoom();
    public HitColor hitColor = new HitColor();
    public AntiElytra antiElytra = new AntiElytra();
    public InvisItems invisItems = new InvisItems();
    public Nametag nametag = new Nametag();
    public Invsee invsee = new Invsee();
    public HitSounds hitSounds = new HitSounds();
    public Sky sky = new Sky();
    public Fullbright fullbright = new Fullbright();
    public Colors colors = new Colors();
    public de.blitzi.blitziessentials.design.Design design = new de.blitzi.blitziessentials.design.Design();

    /** Allgemeine Einstellungen (Menü-Design usw.). */
    public static class General {
        /** Sprache der Mod ("en" oder "de"), unabhängig von der Minecraft-Sprache. Beim ersten Start Englisch. */
        public String language = "en";
        /** Leistungsmodus: Menü-Animationen, Unschärfe und animierte Himmel aus (für schwache Geräte, z. B. Handy). */
        public boolean performanceMode = false;
        /** Zuletzt geladenes Config-Profil (nur zur Anzeige). */
        public String profile = "";
        /** Ein-/Ausblenden und Hover-Animationen in den Menüs. */
        public boolean animations = true;
        /** Fallende Blütenblätter (Partikel) im Hauptmenü. */
        public boolean menuParticles = true;
        /** Deckkraft des dunklen Menü-Hintergrunds (0.3 – 1.0). */
        public float backgroundOpacity = 0.75f;
        /** Updates automatisch herunterladen und beim Beenden installieren. */
        public boolean autoUpdate = true;
        /** Zuletzt benutzte Farben im Farbwähler (0xRRGGBB, neueste zuerst). */
        public java.util.List<Integer> recentColors = new java.util.ArrayList<>();
        /** Favoriten im Hauptmenü (Funktions-IDs). */
        public java.util.List<String> favorites = new java.util.ArrayList<>();
        /** Zuletzt geänderte Funktionen (neueste zuerst). */
        public java.util.List<String> recentFeatures = new java.util.ArrayList<>();
    }

    /** Slot Lock: gesperrte Inventar-Slots. */
    /** Emotes: Rad (Taste B) und direkte Tasten pro Emote. */
    public static class Emotes {
        public enum Camera { OFF, BACK, FRONT }

        public boolean enabled = true;
        /** Kamera beim Emote automatisch nach außen (nur wenn man in der Ich-Sicht ist). */
        public Camera camera = Camera.FRONT;
        public boolean stopOnMove = true;
        public boolean particles = true;
    }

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
        /** Alt (nicht mehr benutzt). */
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
        /** Alt (nicht mehr benutzt). */
        public float scale = 1.0f;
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

    /**
     * Einstellungen eines einzelnen Effekts (Mace, Totem, Kill).
     * "parts" sind die einzelnen Bestandteile (Schockwelle, Blitz, ...), die man einzeln an/aus schalten kann.
     */
    public static class EffectSettings {
        public boolean enabled = true;
        public int color;
        public float volume = 0.8f;
        public LinkedHashMap<String, Boolean> parts = new LinkedHashMap<>();

        public EffectSettings() {}

        EffectSettings(int color) {
            this.color = color;
        }

        public boolean part(String id) {
            return enabled && parts.getOrDefault(id, Boolean.TRUE);
        }

        /** Fügt fehlende Bestandteile mit Standardwert hinzu und entfernt unbekannte. */
        void ensureParts(Map<String, Boolean> defaults) {
            if (parts == null) parts = new LinkedHashMap<>();
            LinkedHashMap<String, Boolean> fixed = new LinkedHashMap<>();
            defaults.forEach((k, v) -> fixed.put(k, parts.getOrDefault(k, v)));
            parts = fixed;
            volume = clamp(volume, 0f, 1f);
        }
    }

    /** Alle Effekte (nur Partikel, Sound und Grafik – nur ich sehe sie). */
    public static class Effects {
        public EffectSettings mace = new EffectSettings(0x7A5CFF);
        public EffectSettings totem = new EffectSettings(0xFFC21A);
        public EffectSettings kill = new EffectSettings(0xFF5555);
        /** Weihnachts-Effekte (Schneeball-Treffer, Lichterkette, Glöckchen). */
        public EffectSettings xmas = new EffectSettings(0xE0262F);
        /** Treffer-Effekte (Treffer-Marker am Fadenkreuz). */
        public EffectSettings hit = new EffectSettings(0xFFFFFF);
        /** Stärke des Kamerawackelns beim Mace-Einschlag (0 = aus, 1 = stark). */
        public float maceShake = 0.5f;
        /** Totem-Effekte auch bei anderen Spielern anzeigen. */
        public boolean totemOthers = true;
        /** Kill-Effekte: zufällig einen Bestandteil statt aller aktiven zeigen. */
        public boolean killRandom = false;
        /** Effekte nur bei echten Spielern (nicht bei Bots, NPCs und Lobby-Hitboxen). */
        public boolean realPlayersOnly = true;
        /** Pop-Zähler pro Spieler (nicht gespeichert). */
        public transient Map<java.util.UUID, Integer> popCounts = new java.util.HashMap<>();

        public static final Map<String, Boolean> MACE_PARTS = withOff(ordered("shockwave", "crack", "lightning", "flash"),
                "x_ring", "x_crater", "x_lightning", "x_anime", "x_meteor", "x_shatter", "x_gravity", "x_damage");
        public static final Map<String, Boolean> HIT_PARTS = withOff(ordered("marker"), "marker_red", "marker_big");
        public static final Map<String, Boolean> TOTEM_PARTS = withOff(ordered("vanilla", "sparks", "spiral", "shockwave", "hearts", "counter"), "xmas");
        public static final Map<String, Boolean> XMAS_PARTS = ordered("snowhits", "bells", "lights");
        /** Kill-Effekte: die ersten sind an, die neueren zum Ausprobieren erst aus. */
        public static final Map<String, Boolean> KILL_PARTS = withOff(ordered("shockwave", "text67", "lightning", "firework", "souls", "decay", "head"),
                "sakura", "blackhole", "tornado", "pillar", "slash", "ice", "confetti", "ko", "strike", "nova", "gifts", "tree",
                "ascend", "rune_bolt", "phoenix", "spikes", "crescent", "sunbeam", "rift", "lotus", "sword_ring", "cube_burst", "dome", "vortex", "spirit",
                "x_lightning", "x_blacklightning", "x_thunderstorm", "x_frostbolt", "x_sworddrop", "x_shockwave", "x_pillar",
                "x_popup", "x_soul", "x_ufo", "x_blackhole", "x_meteor", "x_grave", "x_snap", "x_rocket", "x_anvil",
                "x_tornado", "x_freeze", "x_dragon", "x_reaper", "x_blades", "x_katana");

        private static Map<String, Boolean> withOff(Map<String, Boolean> base, String... ids) {
            LinkedHashMap<String, Boolean> m = new LinkedHashMap<>(base);
            for (String id : ids) m.put(id, Boolean.FALSE);
            return m;
        }

        private static Map<String, Boolean> ordered(String... ids) {
            LinkedHashMap<String, Boolean> m = new LinkedHashMap<>();
            for (String id : ids) m.put(id, Boolean.TRUE);
            return java.util.Collections.unmodifiableMap(m);
        }
    }

    /** Begleiter (nur gezeichnet, kein echtes Wesen – nur ich sehe ihn). */
    public static class Companions {
        public static final float MIN_SIZE = 0.5f, MAX_SIZE = 2.0f;
        public boolean enabled = false;
        /** ID der gewählten Art (siehe companions.Species). */
        public String species = "samurai";
        /** Eigener Name – wird nur im Menü angezeigt, nicht in der Welt. */
        public String name = "";
        public int armorColor = 0xC0392B;
        public float size = 1.0f;
        /** LEFT, RIGHT oder BEHIND. */
        public String position = "RIGHT";
        public boolean trail = true;
        /** Outfit: NORMAL (Helm, Strohhut …) oder XMAS (Weihnachtsmütze und Schal). */
        public String outfit = "NORMAL";
    }

    /** Rücken-Cosmetic an meinem Spielermodell (nur ich sehe es). Leerer Text = nichts ausgewählt. */
    public static class Cosmetics {
        public String back = "";
        public int backColor = 0xC0392B;
        /** Zuletzt gewähltes Rücken-Item (für den An/Aus-Schalter im Hauptmenü). */
        public String lastBack = "";
        /** Flügel (leer = keine) und ihre Farbe. */
        public String wings = "";
        public int wingsColor = 0xF4F1FF;
        /** Fuß-Spur (leer = keine) und ihre Farbe (nur für "color"). */
        public String trail = "";
        public int trailColor = 0xFF6FB5;
        /** Zuletzt gewählt (für den An/Aus-Schalter im Hauptmenü). */
        public String lastWings = "";
        public String lastTrail = "";
        /** Kopf-Cosmetic (leer = keins), seine Farbe und das zuletzt gewählte. */
        public String head = "";
        public int headColor = 0xD42A2A;
        public String lastHead = "";
        /** Cape, Schuhe und Oberteil (leer = keins) und jeweils das zuletzt gewählte. */
        public String cape = "";
        public String shoes = "";
        public String top = "";
        public String lastCape = "";
        public String lastShoes = "";
        public String lastTop = "";
    }

    /** Farbfilter (Sättigung, Kontrast, Helligkeit, warm/kalt). Werte in Prozent bzw. -100 … 100. */
    public static class Colors {
        public boolean enabled = false;
        public String preset = "VIVID";
        public int saturation = 195;
        public int contrast = 108;
        public int brightness = 108;
        public int warmth = 0;
        /** Winterwelt: Schnee auf Gras, bereifte Blätter, Schneefall (bei "Winter" automatisch an). */
        public boolean snowWorld = false;
    }

    /** Zoom (Taste C). */
    /** Fullbright (über die Lightmap, ohne Nachtsicht oder Gamma). */
    /** Invis Items: Items in der Hand (Ich-Sicht) durchsichtig. */
    public static class InvisItems {
        public boolean enabled = false;
        /** Wie durchsichtig in Prozent (0 = normal, 95 = fast unsichtbar). */
        public int transparency = 50;
        /** Abgewählte Items (IDs wie "minecraft:trident"). */
        public java.util.List<String> off = new java.util.ArrayList<>();
    }

    /** Anti Elytra: keine Elytra aus Versehen auf einen Rüstungsständer legen. */
    public static class AntiElytra {
        public boolean enabled = true;
        /** Meldung über der Hotbar, wenn es verhindert wurde. */
        public boolean message = true;
    }

    /** Nametag: Aussehen des eigenen Namensschilds (nur für einen selbst sichtbar). */
    public static class Nametag {
        public enum Bolt { OFF, LEFT, RIGHT, BOTH }

        public boolean enabled = true;
        /** ID aus NametagStyles. */
        public String style = "blitz";
        /** Blitz neben dem Namen. */
        public Bolt bolt = Bolt.LEFT;
        public boolean bold = false;
        /** Eigenes Schild in F5 anzeigen (normal versteckt Minecraft es). */
        public boolean showOwn = true;

        /** Design: Zeichen neben dem Namen ("style" = das des Stils, "" = keins). */
        public String symbol = "style";
        public Side symbolSide = Side.BOTH;
        /** Farbe des Zeichens, -1 = Farbe des Stils. */
        public int symbolColor = -1;
        public boolean italic = false;
        public boolean underline = false;

        public enum Side { LEFT, RIGHT, BOTH }

        /** Design auf Standard zurücksetzen (Stil bleibt). */
        public void resetDesign() {
            symbol = "style";
            symbolSide = Side.BOTH;
            symbolColor = -1;
            italic = false;
            underline = false;
            bold = false;
            bolt = Bolt.LEFT;
        }
    }

    /** Invsee: Taste drücken, Spieler im Fadenkreuz wird erkannt, Befehl wird geschickt. */
    public static class Invsee {
        public enum Mode { CROSSHAIR, NEAREST }

        public boolean enabled = true;
        /** Befehl ohne "/", {name} wird durch den Spielernamen ersetzt. */
        public String command = "invsee {name}";
        public Mode mode = Mode.CROSSHAIR;
        /** Reichweite in Blöcken. */
        public int range = 32;
        /** Bots und NPCs nicht auswählen. */
        public boolean onlyReal = true;
        public boolean message = true;
    }

    public static class Fullbright {
        /** Hauptschalter: Taste G funktioniert nur, wenn an. */
        public boolean enabled = true;
        /** Aktueller Zustand (Taste G schaltet um). */
        public boolean on = false;
        /** Stufe pro Dimension in Prozent (0 = dort aus). */
        public int overworld = 100;
        public int nether = 100;
        public int end = 100;
        /** Dauer des Überblendens in Millisekunden. */
        public int fadeMs = 300;
        /** Weitere Sicht unter Wasser. */
        public boolean underwater = true;
        /** Meldung "Fullbright an/aus" über der Hotbar. */
        public boolean message = true;
    }

    /** Custom Sky (eigene Himmel). */
    public static class Sky {
        public boolean enabled = false;
        /** FIXED = immer gleicher Himmel, TIME = Wechsel nach Tageszeit. */
        public String mode = "FIXED";
        public String sky = "sunset";
        public String daySky = "clear_day";
        public String sunsetSky = "sunset";
        public String nightSky = "night";
        /** Drehung in Grad pro Minute (0 = steht still). */
        public float rotationSpeed = 1f;
        /** Helligkeit 0.2 – 1.5. */
        public float brightness = 1f;
        public boolean sunMoon = true;
        public boolean clouds = true;
        public boolean customCloudColor = false;
        public int cloudColor = 0xFFFFFF;
        /** Nebelfarbe an den Himmel anpassen. */
        public boolean fogMatch = true;
        public DimSky nether = new DimSky("space");
        public DimSky end = new DimSky("aurora");
    }

    /** Himmel für Nether/End (standardmäßig aus). */
    public static class DimSky {
        public boolean enabled = false;
        public String sky;

        public DimSky() {}

        public DimSky(String sky) {
            this.sky = sky;
        }
    }

    public static class Zoom {
        public boolean enabled = true;
        /** true = Taste gedrückt halten, false = Taste schaltet an/aus. */
        public boolean hold = true;
        /** Zoom-Stärke (2x – 50x). */
        public float strength = 4f;
        /** Stärke mit dem Mausrad ändern, solange gezoomt wird. */
        public boolean scrollAdjust = true;
        /** Per Mausrad geänderte Stärke für das nächste Mal behalten. */
        public boolean rememberStrength = false;
        /** Dauer der Zoom-Animation in Millisekunden (0 = sofort). */
        public int animationMs = 150;
        /** Maus beim Zoomen langsamer machen. */
        public boolean lowerSensitivity = true;
        /** Wie stark die Maus verlangsamt wird (0 – 1). */
        public float sensitivityStrength = 0.8f;
        public boolean hideHand = true;
        public boolean vignette = true;
        public boolean showLevel = true;
    }

    /** Hit Color: eigene Farbe statt des roten Aufblitzens bei Treffern. */
    public static class HitColor {
        public boolean enabled = false;
        public HitTarget others = new HitTarget(0x3DE0FF);
        public HitTarget me = new HitTarget(0xB46CFF);
        public HitTarget mobs = new HitTarget(0xFFC21A);
    }

    /** Einstellungen für eine Gruppe (andere Spieler, ich, Mobs). */
    public static class HitTarget {
        public boolean enabled = true;
        public int color = 0xFF3B30;
        /** Deckkraft 0.05 – 1. */
        public float alpha = 0.7f;
        /** SOLID, RAINBOW, PULSE, HEALTH */
        public String mode = "SOLID";
        /** Wie lange die Farbe sichtbar ist (Vanilla: 500 ms). */
        public int durationMs = 500;
        /** Zusätzlich ein farbiger Umriss. */
        public boolean outline = false;

        public HitTarget() {}

        public HitTarget(int color) {
            this.color = color;
        }
    }

    /** Treffer-Sounds: eigene Sounds für Treffer, Crits, Kills, Totems usw. */
    public static class HitSounds {
        public static final List<String> EVENTS = List.of("hit", "crit", "kill", "enemy_totem", "own_totem", "shield_break", "hurt");

        public boolean enabled = false;
        /** Den normalen Schlag-Sound von Minecraft stummschalten. */
        public boolean muteVanillaHit = false;
        /** Mindestabstand zwischen zwei Sounds in ms (gegen Sound-Spam). */
        public int minGapMs = 60;
        /** Ereignis → Einstellung. */
        public LinkedHashMap<String, SoundSetting> events = new LinkedHashMap<>();

        public SoundSetting get(String event) {
            return events.computeIfAbsent(event, SoundSetting::defaultFor);
        }
    }

    /** Sound für ein Ereignis: "off", eingebauter Name (ding, pling …), "vanilla" oder "file:name.ogg". */
    public static class SoundSetting {
        public String sound = "ding";
        public float volume = 0.8f;
        public float pitch = 1.0f;

        static SoundSetting defaultFor(String event) {
            SoundSetting s = new SoundSetting();
            s.sound = switch (event) {
                case "hit" -> "ding";
                case "crit" -> "pling";
                case "kill" -> "bell";
                case "enemy_totem" -> "coin";
                case "shield_break" -> "bass";
                default -> "off";
            };
            return s;
        }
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
        de.blitzi.blitziessentials.design.Themes.apply(); // Design (Farben, Größe, Effekte) übernehmen
        save();
    }

    public static void save() {
        de.blitzi.blitziessentials.menu.HubFeatures.noteSave(); // "zuletzt geändert" im Hub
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

    /**
     * Setzt einen Bereich auf Standard zurück ("Diese Seite zurücksetzen" in den Menüs).
     * Sprache, Favoriten, Verlauf und Profilname bleiben bei "general" erhalten.
     */
    public void resetSection(String id) {
        switch (id) {
            case "general" -> {
                General old = general;
                general = new General();
                general.language = old.language;
                general.favorites = old.favorites;
                general.recentFeatures = old.recentFeatures;
                general.recentColors = old.recentColors;
                general.profile = old.profile;
            }
            case "slotLock" -> slotLock = new SlotLock();
            case "itemDisplay" -> itemDisplay = new ItemDisplay();
            case "kits" -> kits = new Kits();
            case "effects" -> effects = new Effects();
            case "companions" -> companions = new Companions();
            case "cosmetics" -> cosmetics = new Cosmetics();
            case "zoom" -> zoom = new Zoom();
            case "hitColor" -> hitColor = new HitColor();
            case "hitSounds" -> hitSounds = new HitSounds();
            case "sky" -> sky = new Sky();
            case "fullbright" -> {
                boolean on = fullbright.on; // aktueller An/Aus-Zustand bleibt
                fullbright = new Fullbright();
                fullbright.on = on;
            }
            case "design" -> design = new de.blitzi.blitziessentials.design.Design();
            case "colors" -> colors = new Colors();
            default -> throw new IllegalArgumentException("Unbekannter Bereich: " + id);
        }
        validate();
    }

    /** Repariert ungültige oder fehlende Werte. */
    private void validate() {
        if (general == null) general = new General();
        if (general.recentColors == null) general.recentColors = new java.util.ArrayList<>();
        if (general.favorites == null) general.favorites = new java.util.ArrayList<>();
        if (general.recentFeatures == null) general.recentFeatures = new java.util.ArrayList<>();
        if (design == null) design = new de.blitzi.blitziessentials.design.Design();
        design.fix();
        if (general.language == null || general.language.isBlank()) general.language = "en";
        if (general.profile == null) general.profile = "";
        if (slotLock == null) slotLock = new SlotLock();
        if (itemDisplay == null) itemDisplay = new ItemDisplay();
        if (kits == null) kits = new Kits();
        if (effects == null) effects = new Effects();
        if (companions == null) companions = new Companions();
        if (cosmetics == null) cosmetics = new Cosmetics();
        if (zoom == null) zoom = new Zoom();
        if (colors == null) colors = new Colors();
        if (colors.preset == null) colors.preset = "CUSTOM";
        colors.saturation = Math.max(0, Math.min(300, colors.saturation));
        colors.contrast = Math.max(50, Math.min(150, colors.contrast));
        colors.brightness = Math.max(60, Math.min(140, colors.brightness));
        colors.warmth = Math.max(-100, Math.min(100, colors.warmth));
        if (hitSounds == null) hitSounds = new HitSounds();
        if (hitSounds.events == null) hitSounds.events = new LinkedHashMap<>();
        for (String e : HitSounds.EVENTS) {
            SoundSetting st = hitSounds.get(e);
            if (st.sound == null) st.sound = "off";
            st.volume = clamp(st.volume, 0f, 1f);
            st.pitch = clamp(st.pitch, 0.5f, 2f);
        }
        hitSounds.minGapMs = Math.max(0, Math.min(1000, hitSounds.minGapMs));
        if (fullbright == null) fullbright = new Fullbright();
        fullbright.overworld = Math.max(0, Math.min(100, fullbright.overworld));
        fullbright.nether = Math.max(0, Math.min(100, fullbright.nether));
        fullbright.end = Math.max(0, Math.min(100, fullbright.end));
        fullbright.fadeMs = Math.max(0, Math.min(2000, fullbright.fadeMs));
        if (sky == null) sky = new Sky();
        if (!"TIME".equals(sky.mode)) sky.mode = "FIXED";
        if (sky.sky == null) sky.sky = "sunset";
        if (sky.daySky == null) sky.daySky = "clear_day";
        if (sky.sunsetSky == null) sky.sunsetSky = "sunset";
        if (sky.nightSky == null) sky.nightSky = "night";
        if (sky.nether == null) sky.nether = new DimSky("space");
        if (sky.end == null) sky.end = new DimSky("aurora");
        if (sky.nether.sky == null) sky.nether.sky = "space";
        if (sky.end.sky == null) sky.end.sky = "aurora";
        sky.brightness = clamp(sky.brightness, 0.2f, 1.5f);
        sky.rotationSpeed = clamp(sky.rotationSpeed, 0f, 30f);
        if (hitColor == null) hitColor = new HitColor();
        if (hitColor.others == null) hitColor.others = new HitTarget(0x3DE0FF);
        if (hitColor.me == null) hitColor.me = new HitTarget(0xB46CFF);
        if (hitColor.mobs == null) hitColor.mobs = new HitTarget(0xFFC21A);
        for (HitTarget t : List.of(hitColor.others, hitColor.me, hitColor.mobs)) {
            t.alpha = clamp(t.alpha, 0.05f, 1f);
            t.durationMs = Math.max(50, Math.min(3000, t.durationMs));
            if (!List.of("SOLID", "RAINBOW", "PULSE", "HEALTH").contains(t.mode)) t.mode = "SOLID";
        }
        zoom.strength = clamp(zoom.strength, 2f, 50f);
        zoom.sensitivityStrength = clamp(zoom.sensitivityStrength, 0f, 1f);
        zoom.animationMs = Math.max(0, Math.min(1000, zoom.animationMs));
        if (cosmetics.back == null) cosmetics.back = "";
        companions.size = clamp(companions.size, Companions.MIN_SIZE, Companions.MAX_SIZE);
        if (companions.name == null) companions.name = "";
        if (companions.species == null) companions.species = "samurai";
        if (!java.util.List.of("LEFT", "RIGHT", "BEHIND").contains(companions.position)) companions.position = "RIGHT";
        if (effects.mace == null) effects.mace = new EffectSettings(0x7A5CFF);
        if (effects.totem == null) effects.totem = new EffectSettings(0xFFC21A);
        if (effects.kill == null) effects.kill = new EffectSettings(0xFF5555);
        if (effects.xmas == null) effects.xmas = new EffectSettings(0xE0262F);
        if (effects.hit == null) effects.hit = new EffectSettings(0xFFFFFF);
        if (effects.popCounts == null) effects.popCounts = new java.util.HashMap<>();
        effects.mace.ensureParts(Effects.MACE_PARTS);
        effects.totem.ensureParts(Effects.TOTEM_PARTS);
        effects.kill.ensureParts(Effects.KILL_PARTS);
        effects.xmas.ensureParts(Effects.XMAS_PARTS);
        effects.hit.ensureParts(Effects.HIT_PARTS);
        effects.maceShake = clamp(effects.maceShake, 0f, 1f);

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
