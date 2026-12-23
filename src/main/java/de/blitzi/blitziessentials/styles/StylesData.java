package de.blitzi.blitziessentials.styles;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.lang.BlitziLang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Inhalt von Blitzi Styles (assets/blitziessentials/styles/index.json, erzeugt von tools/styles_build.py).
 *
 * Jede Kategorie (z. B. "Enderperle") hat pro Pack eine Liste von Dateien:
 * [Datei im Ordner b/, Zielpfad im Ressourcenpack]. Gleiche Dateien liegen nur einmal in der Mod.
 */
public final class StylesData {
    private StylesData() {}

    private static final String ROOT = "/assets/blitziessentials/styles/";

    public record PackInfo(String id, String name, int format, boolean old, boolean hasIcon) {}

    /** Eine Datei: blob = Name in b/, dest = Pfad unter assets/ (bzw. "sky/north.png" für Himmel). */
    public record FileRef(String blob, String dest) {}

    public record Category(String id, String section, String de, String en, String icon,
                           Map<String, List<FileRef>> packs, Map<String, String> preview) {
        public String name() {
            return "de".equals(BlitziLang.code()) ? de : en;
        }

        public ItemStack iconStack() {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(icon));
            return new ItemStack(item == Items.AIR ? Items.PAINTING : item);
        }
    }

    private static final Map<String, PackInfo> PACKS = new LinkedHashMap<>();
    /** Nur die erlaubten Kategorien, in der Reihenfolge von {@link StylesWhitelist#ITEMS}. */
    private static final Map<String, Category> CATEGORIES = new LinkedHashMap<>();
    /** Alles aus index.json (nur zum Aufbauen der Whitelist). */
    private static final Map<String, Category> ALL = new LinkedHashMap<>();
    private static final List<String> SECTIONS = new ArrayList<>();
    private static boolean loaded;

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try (InputStream in = StylesData.class.getResourceAsStream(ROOT + "index.json")) {
            if (in == null) return;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (JsonElement e : root.getAsJsonArray("packs")) {
                JsonObject p = e.getAsJsonObject();
                PACKS.put(p.get("id").getAsString(), new PackInfo(p.get("id").getAsString(), p.get("name").getAsString(),
                        p.get("format").getAsInt(), p.get("old").getAsBoolean(), p.get("icon").getAsBoolean()));
            }
            for (JsonElement e : root.getAsJsonArray("sections")) SECTIONS.add(e.getAsString());
            for (JsonElement e : root.getAsJsonArray("categories")) {
                JsonObject c = e.getAsJsonObject();
                Map<String, List<FileRef>> packs = new LinkedHashMap<>();
                for (var pe : c.getAsJsonObject("packs").entrySet()) {
                    List<FileRef> files = new ArrayList<>();
                    for (JsonElement fe : pe.getValue().getAsJsonArray()) {
                        JsonArray a = fe.getAsJsonArray();
                        files.add(new FileRef(a.get(0).getAsString(), a.get(1).getAsString()));
                    }
                    packs.put(pe.getKey(), files);
                }
                Map<String, String> preview = new LinkedHashMap<>();
                for (var pe : c.getAsJsonObject("preview").entrySet()) preview.put(pe.getKey(), pe.getValue().getAsString());
                ALL.put(c.get("id").getAsString(), new Category(c.get("id").getAsString(), c.get("section").getAsString(),
                        c.get("de").getAsString(), c.get("en").getAsString(), c.get("icon").getAsString(), packs, preview));
            }
            applyWhitelist();
            BlitziEssentialsClient.LOGGER.info("Blitzi Styles: {} Packs, {} Kategorien (Whitelist)", PACKS.size(), CATEGORIES.size());
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("Blitzi Styles: index.json konnte nicht gelesen werden", e);
        }
    }

    /**
     * Übernimmt nur die Items aus {@link StylesWhitelist} – genau in deren Reihenfolge.
     * Fehlende Items (nicht in Minecraft oder ohne Textur in einem Pack) werden übersprungen.
     * Bereiche und Packs ohne erlaubte Items werden ausgeblendet.
     */
    private static void applyWhitelist() {
        List<String> missing = new ArrayList<>();
        for (String itemId : StylesWhitelist.ITEMS) {
            Identifier id = Identifier.tryParse(itemId);
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
                missing.add(itemId + " (gibt es nicht)");
                continue;
            }
            Category c = ALL.get(StylesWhitelist.categoryId(itemId));
            if (c == null || c.packs().isEmpty()) {
                missing.add(itemId + " (kein Style vorhanden)");
                continue;
            }
            // im Bereich der Whitelist-Gruppe anzeigen (z. B. Speere unter "Waffen")
            String sec = StylesWhitelist.sectionOf(itemId);
            if (sec != null && !sec.equals(c.section())) c = new Category(c.id(), sec, c.de(), c.en(), c.icon(), c.packs(), c.preview());
            CATEGORIES.putIfAbsent(c.id(), c);
        }
        ALL.clear();
        // Bereiche in der Reihenfolge der Whitelist, leere ausblenden
        SECTIONS.clear();
        for (Category c : CATEGORIES.values()) if (!SECTIONS.contains(c.section())) SECTIONS.add(c.section());
        // Packs ohne erlaubtes Item ausblenden
        PACKS.keySet().removeIf(pid -> CATEGORIES.values().stream().noneMatch(c -> c.packs().containsKey(pid)));
        if (!missing.isEmpty()) BlitziEssentialsClient.LOGGER.warn("Blitzi Styles: übersprungen: {}", missing);
    }

    /** Ist diese Kategorie im Menü erlaubt? (gespeicherte Styles mit anderen Items werden ignoriert) */
    public static boolean allowed(String categoryId) {
        ensureLoaded();
        return CATEGORIES.containsKey(categoryId);
    }

    public static boolean available() {
        ensureLoaded();
        return !CATEGORIES.isEmpty();
    }

    public static List<String> sections() {
        ensureLoaded();
        return SECTIONS;
    }

    public static List<Category> categories() {
        ensureLoaded();
        return List.copyOf(CATEGORIES.values());
    }

    @Nullable
    public static Category category(String id) {
        ensureLoaded();
        return CATEGORIES.get(id);
    }

    public static List<PackInfo> packs() {
        ensureLoaded();
        return List.copyOf(PACKS.values());
    }

    @Nullable
    public static PackInfo pack(String id) {
        ensureLoaded();
        return PACKS.get(id);
    }

    /** Wie viele Kategorien deckt ein Pack ab? */
    public static int coverage(String packId) {
        ensureLoaded();
        int n = 0;
        for (Category c : CATEGORIES.values()) if (c.packs().containsKey(packId)) n++;
        return n;
    }

    @Nullable
    public static InputStream blob(String name) {
        return StylesData.class.getResourceAsStream(ROOT + "b/" + name);
    }

    @Nullable
    public static InputStream icon(String packId) {
        return StylesData.class.getResourceAsStream(ROOT + "icons/" + packId + ".png");
    }
}
