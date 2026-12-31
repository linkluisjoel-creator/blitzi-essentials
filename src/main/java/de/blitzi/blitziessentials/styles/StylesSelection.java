package de.blitzi.blitziessentials.styles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gewählte Styles: Kategorie → Pack. Gespeichert in config/blitziessentials/styles.json.
 * "applied" ist der Stand, der gerade im Spiel aktiv ist (für den Hinweis "noch nicht angewendet").
 */
public final class StylesSelection {
    private StylesSelection() {}

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("styles.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final class Data {
        public Map<String, String> selected = new LinkedHashMap<>();
        public Map<String, String> applied = new LinkedHashMap<>();
        /** Favoriten als "kategorie|pack" (Pack leer = Standard). */
        public java.util.Set<String> favorites = new java.util.LinkedHashSet<>();
    }

    private static Data data;

    public static Data data() {
        if (data == null) {
            try {
                data = Files.exists(FILE) ? GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class) : null;
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.warn("styles.json konnte nicht gelesen werden", e);
            }
            if (data == null) data = new Data();
            if (data.selected == null) data.selected = new LinkedHashMap<>();
            if (data.applied == null) data.applied = new LinkedHashMap<>();
            if (data.favorites == null) data.favorites = new java.util.LinkedHashSet<>();
        }
        return data;
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data()), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("styles.json konnte nicht gespeichert werden", e);
        }
    }

    /**
     * Entfernte Packs (z. B. nachträglich entfernte Styles) aus der Auswahl streichen. War einer davon aktiv,
     * wird das Styles-Ressourcenpaket ohne ihn neu gebaut. Einmal beim Start.
     */
    public static void cleanupRemoved() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            try {
                if (purge()) StylesApplier.apply(() -> {});
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.warn("Styles-Auswahl konnte nicht bereinigt werden", e);
            }
        });
    }

    /** Streicht Packs, die es nicht mehr gibt. true = einer davon war gerade aktiv (Pack neu bauen). */
    public static boolean purge() {
        Data d = data();
        // nur Packs, die es gar nicht mehr gibt – alles andere bleibt unverändert
        java.util.function.Predicate<Map.Entry<String, String>> gone = e -> StylesData.pack(e.getValue()) == null;
        boolean changed = d.selected.entrySet().removeIf(gone);
        boolean wasApplied = d.applied.entrySet().removeIf(gone);
        changed |= d.favorites.removeIf(f -> {
            String[] kp = f.split("\\|", -1);
            return kp.length == 2 && !kp[1].isEmpty() && StylesData.pack(kp[1]) == null;
        });
        if (changed || wasApplied) save();
        return wasApplied;
    }

    /** Pack-ID oder null (= Standard-Minecraft). */
    public static String get(String category) {
        return data().selected.get(category);
    }

    public static void set(String category, String packId) {
        if (packId == null) data().selected.remove(category);
        else data().selected.put(category, packId);
        save();
    }

    public static boolean favorite(String category, String packId) {
        return data().favorites.contains(category + "|" + (packId == null ? "" : packId));
    }

    public static void toggleFavorite(String category, String packId) {
        String k = category + "|" + (packId == null ? "" : packId);
        if (!data().favorites.remove(k)) data().favorites.add(k);
        save();
    }

    /** Anzahl der aktiven Styles (nur erlaubte Items). */
    public static int appliedCount() {
        return (int) data().applied.keySet().stream().filter(StylesData::allowed).count();
    }

    public static boolean dirty() {
        // ist noch ein altes, nicht erlaubtes Item im Spiel aktiv → einmal neu anwenden
        if (data().applied.keySet().stream().anyMatch(k -> !k.equals("sky") && !StylesData.allowed(k))) return true;
        // nur erlaubte Items zählen (siehe StylesWhitelist)
        Map<String, String> a = new LinkedHashMap<>(data().selected), b = new LinkedHashMap<>(data().applied);
        a.keySet().removeIf(k -> !StylesData.allowed(k));
        b.keySet().removeIf(k -> !StylesData.allowed(k));
        return !a.equals(b);
    }
}
