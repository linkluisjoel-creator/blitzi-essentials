package de.blitzi.blitziessentials.itemsize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.itemdisplay.ItemDisplayLogic;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Item-Größe am Boden: Daten, Speichern und schneller Zugriff beim Zeichnen.
 *
 * Datei: config/blitziessentials/item_sizes.json – es werden NUR geänderte Items gespeichert.
 * Beim Zeichnen wird pro Item nur in einer IdentityHashMap nachgeschaut (sehr schnell).
 */
public final class ItemSizes {
    private ItemSizes() {}

    public static final float MIN = 0.25f, MAX = 5f, STEP = 0.05f;
    public static final float MIN_OFFSET = -0.5f, MAX_OFFSET = 1.5f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("item_sizes.json");

    /** Einstellungen für ein einzelnes Item. */
    public static class Entry {
        /** Eigene Größe (nur aktiv, wenn {@link #custom} an ist). */
        public float size = 1f;
        /** "Eigene Größe benutzen" – aus = globale Größe. */
        public boolean custom = true;
        /** Schweben und Drehen wie normal (aus = liegt still). */
        public boolean spin = true;
        /** Höhe über dem Boden in Blöcken. */
        public float offset = 0f;

        public Entry() {}

        public Entry(float size) {
            this.size = size;
        }

        Entry copy() {
            Entry e = new Entry(size);
            e.custom = custom;
            e.spin = spin;
            e.offset = offset;
            return e;
        }

        /** Ist das ein Standard-Eintrag (= nichts geändert gegenüber der globalen Größe)? */
        boolean isDefault(float global) {
            return (!custom || Math.abs(size - global) < 0.001f) && spin && Math.abs(offset) < 0.001f;
        }
    }

    /** Alles, was gespeichert wird. */
    public static class Data {
        public boolean enabled = true;
        public float global = 1f;
        /** Zusätzlicher Faktor für verzauberte Items (1 = aus). */
        public float enchanted = 1f;
        /** Item-ID → Einstellungen (nur geänderte Items). */
        public LinkedHashMap<String, Entry> items = new LinkedHashMap<>();
        /** Eigene Presets: Name → Code. */
        public LinkedHashMap<String, String> presets = new LinkedHashMap<>();
    }

    private static Data data = new Data();
    @Nullable private static Map<Item, Entry> cache;

    public static Data data() {
        return data;
    }

    // ===================== Laden / Speichern =====================

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
                data = d != null ? d : new Data();
            } else {
                data = new Data();
                migrateOldSizes();
                save();
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("item_sizes.json konnte nicht gelesen werden – Standardwerte", e);
            data = new Data();
        }
        validate();
        cache = null;
    }

    /** Übernimmt Größen aus der alten "Item-Darstellung" (vor dieser Version). */
    private static void migrateOldSizes() {
        BlitziConfig.ItemDisplay old = BlitziConfig.get().itemDisplay;
        data.global = old.globalScale;
        for (BlitziConfig.ItemRule r : old.rules) {
            if (Math.abs(r.scale - 1f) > 0.001f) data.items.put(r.item, new Entry(r.scale));
        }
    }

    private static void validate() {
        if (data.items == null) data.items = new LinkedHashMap<>();
        if (data.presets == null) data.presets = new LinkedHashMap<>();
        data.global = clampSize(data.global);
        data.enchanted = Mth.clamp(data.enchanted, 1f, 3f);
        data.items.entrySet().removeIf(e -> e.getValue() == null || ItemDisplayLogic.parseItem(e.getKey()) == null);
        for (Entry e : data.items.values()) {
            e.size = clampSize(e.size);
            e.offset = Mth.clamp(e.offset, MIN_OFFSET, MAX_OFFSET);
        }
    }

    public static void save() {
        if (de.blitzi.blitziessentials.menu.HubFeatures.noteSave()) de.blitzi.blitziessentials.config.BlitziConfig.save();
        cache = null;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("item_sizes.json konnte nicht gespeichert werden", e);
        }
    }

    public static float clampSize(float v) {
        if (Float.isNaN(v)) return 1f;
        return Math.round(Mth.clamp(v, MIN, MAX) / STEP) * STEP;
    }

    // ===================== Abfragen beim Zeichnen =====================

    private static Map<Item, Entry> cache() {
        Map<Item, Entry> c = cache;
        if (c == null) {
            c = new IdentityHashMap<>();
            for (var e : data.items.entrySet()) {
                Item item = ItemDisplayLogic.parseItem(e.getKey());
                if (item != null) c.put(item, e.getValue());
            }
            cache = c;
        }
        return c;
    }

    private static boolean active() {
        return data.enabled && LicenseManager.unlocked();
    }

    @Nullable
    public static Entry entry(Item item) {
        return cache().get(item);
    }

    /** Größe des Items (ohne Verzauberungs-Bonus). */
    public static float sizeOf(Item item) {
        Entry e = entry(item);
        return e != null && e.custom ? e.size : data.global;
    }

    /** Endgültige Größe beim Zeichnen (1 = normal). */
    public static float scale(ItemStack stack) {
        if (!active()) return 1f;
        float s = sizeOf(stack.getItem());
        if (data.enchanted > 1f && stack.isEnchanted()) s *= data.enchanted;
        return s;
    }

    /** Schweben/Drehen? */
    public static boolean spin(ItemStack stack) {
        if (!active()) return true;
        Entry e = entry(stack.getItem());
        return e == null || e.spin;
    }

    /** Höhen-Versatz in Blöcken. */
    public static float offset(ItemStack stack) {
        if (!active()) return 0f;
        Entry e = entry(stack.getItem());
        return e == null ? 0f : e.offset;
    }

    // ===================== Ändern =====================

    public static boolean isChanged(Item item) {
        return entry(item) != null;
    }

    /** Eintrag holen oder anlegen (zum Bearbeiten). */
    public static Entry edit(Item item) {
        String id = ItemDisplayLogic.idOf(item);
        Entry e = data.items.get(id);
        if (e == null) {
            e = new Entry(data.global);
            data.items.put(id, e);
            cache = null;
        }
        return e;
    }

    /** Nach dem Bearbeiten: Standard-Einträge entfernen und speichern. */
    public static void commit(Item item) {
        String id = ItemDisplayLogic.idOf(item);
        Entry e = data.items.get(id);
        if (e != null && e.isDefault(data.global)) data.items.remove(id);
        save();
    }

    public static void reset(Item item) {
        data.items.remove(ItemDisplayLogic.idOf(item));
        save();
    }

    public static void resetAll() {
        data.items.clear();
        data.global = 1f;
        data.enchanted = 1f;
        save();
    }

    // ===================== Text-Code (Export/Import) =====================

    private static final String PREFIX = "BLITZI-SIZE:";

    /** Aktuelle Größen als kurzer Text-Code. */
    public static String exportCode() {
        Data d = new Data();
        d.enabled = true;
        d.global = data.global;
        d.enchanted = data.enchanted;
        for (var e : data.items.entrySet()) d.items.put(e.getKey(), e.getValue().copy());
        d.presets = null;
        String json = new Gson().toJson(d);
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    /** Liest einen Code (oder null bei Fehler). */
    @Nullable
    public static Data parseCode(String code) {
        try {
            code = code.trim();
            if (!code.startsWith(PREFIX)) return null;
            String json = new String(Base64.getUrlDecoder().decode(code.substring(PREFIX.length())), StandardCharsets.UTF_8);
            Data d = new Gson().fromJson(json, Data.class);
            if (d == null) return null;
            if (d.items == null) d.items = new LinkedHashMap<>();
            return d;
        } catch (Exception e) {
            return null;
        }
    }

    /** Übernimmt Größen aus einem Preset/Code (ersetzt alle Item-Größen). */
    public static void apply(Data d) {
        data.global = clampSize(d.global);
        data.enchanted = Mth.clamp(d.enchanted, 1f, 3f);
        data.items.clear();
        for (var e : d.items.entrySet()) data.items.put(e.getKey(), e.getValue().copy());
        validate();
        save();
    }
}
