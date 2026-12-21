package de.blitzi.blitziessentials.settings;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.hud.HudConfig;
import de.blitzi.blitziessentials.itemsize.ItemSizes;
import de.blitzi.blitziessentials.kits.KitManager;
import de.blitzi.blitziessentials.lang.BlitziLang;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Config-Profile und automatische Backups.
 *
 * Ein Profil/Backup ist eine JSON-Datei mit dem Inhalt aller Einstellungs-Dateien der Mod
 * (Hauptconfig, HUD, Kits, Item-Größen). Der Lizenz-Key ist absichtlich NIE dabei.
 */
public final class ConfigProfiles {
    private ConfigProfiles() {}

    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir();
    private static final Path PROFILES = CONFIG.resolve("blitziessentials").resolve("profiles");
    private static final Path BACKUPS = CONFIG.resolve("blitziessentials").resolve("backups");
    /** Gesicherte Dateien (relativ zum Config-Ordner). */
    private static final List<String> FILES = List.of(
            "blitziessentials.json", "blitziessentials/hud.json", "blitziessentials/kits.json", "blitziessentials/item_sizes.json");
    private static final int MAX_BACKUPS = 5;
    private static final String PREFIX = "BLITZI-CFG:";
    private static final Gson GSON = new Gson();
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    // ===================== Schnappschuss lesen / schreiben =====================

    /** Inhalt aller Einstellungs-Dateien. */
    public static Map<String, String> snapshot() {
        Map<String, String> map = new LinkedHashMap<>();
        for (String f : FILES) {
            try {
                Path p = CONFIG.resolve(f);
                if (Files.exists(p)) map.put(f, Files.readString(p, StandardCharsets.UTF_8));
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.warn("Konnte {} nicht lesen", f, e);
            }
        }
        return map;
    }

    /** Schreibt einen Schnappschuss zurück und lädt alles neu (fehlende Dateien = Standardwerte). */
    public static void apply(Map<String, String> snap) {
        for (String f : FILES) {
            try {
                Path p = CONFIG.resolve(f);
                String content = snap.get(f);
                if (content != null) {
                    Files.createDirectories(p.getParent());
                    Files.writeString(p, content, StandardCharsets.UTF_8);
                } else {
                    Files.deleteIfExists(p);
                }
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("Konnte {} nicht schreiben", f, e);
            }
        }
        reloadAll();
    }

    /** Alle Einstellungen neu laden. */
    public static void reloadAll() {
        BlitziConfig.load();
        BlitziLang.init();
        HudConfig.load();
        KitManager.load();
        ItemSizes.load();
    }

    /** Alles auf Standard zurücksetzen (der Lizenz-Key bleibt erhalten). */
    public static void resetAll() {
        apply(Map.of());
    }

    // ===================== Profile =====================

    public static List<String> profiles() {
        return listNames(PROFILES, Comparator.naturalOrder());
    }

    public static void saveProfile(String name) {
        write(PROFILES.resolve(safe(name) + ".json"), snapshot());
    }

    public static boolean loadProfile(String name) {
        Map<String, String> snap = read(PROFILES.resolve(safe(name) + ".json"));
        if (snap == null) return false;
        apply(snap);
        BlitziConfig.get().general.profile = name;
        BlitziConfig.save();
        return true;
    }

    public static void deleteProfile(String name) {
        try {
            Files.deleteIfExists(PROFILES.resolve(safe(name) + ".json"));
        } catch (Exception ignored) {
        }
    }

    /** Erlaubte Dateinamen (keine Pfad-Zeichen). */
    public static String safe(String name) {
        return name.trim().replaceAll("[^A-Za-z0-9 _\\-äöüÄÖÜß]", "_");
    }

    // ===================== Teilen: Code =====================

    /** Alle Einstellungen als Code (gzip + Base64). */
    public static String exportCode() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
                gz.write(GSON.toJson(snapshot()).getBytes(StandardCharsets.UTF_8));
            }
            return PREFIX + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }

    /** Code einlesen und übernehmen. false = ungültiger Code. */
    public static boolean importCode(String code) {
        try {
            code = code.trim();
            if (!code.startsWith(PREFIX)) return false;
            byte[] raw = Base64.getDecoder().decode(code.substring(PREFIX.length()));
            String json;
            try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(raw))) {
                json = new String(gz.readAllBytes(), StandardCharsets.UTF_8);
            }
            Map<String, String> snap = GSON.fromJson(json, new TypeToken<Map<String, String>>() {}.getType());
            if (snap == null || !snap.containsKey("blitziessentials.json")) return false;
            snap.keySet().retainAll(FILES); // nur bekannte Dateien, nie Pfade von außen
            apply(snap);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ===================== Backups =====================

    /** Beim Start: aktuellen Stand sichern, nur die letzten 5 behalten. */
    public static void backupOnStart() {
        Map<String, String> snap = snapshot();
        if (snap.isEmpty()) return; // allererster Start: nichts zu sichern
        write(BACKUPS.resolve(LocalDateTime.now().format(STAMP) + ".json"), snap);
        List<String> all = backups();
        for (int i = MAX_BACKUPS; i < all.size(); i++) {
            try {
                Files.deleteIfExists(BACKUPS.resolve(all.get(i) + ".json"));
            } catch (Exception ignored) {
            }
        }
    }

    /** Backups, neuestes zuerst (Name = Zeitstempel). */
    public static List<String> backups() {
        return listNames(BACKUPS, Comparator.reverseOrder());
    }

    public static boolean restoreBackup(String name) {
        Map<String, String> snap = read(BACKUPS.resolve(name + ".json"));
        if (snap == null) return false;
        apply(snap);
        return true;
    }

    /** Lesbarer Zeitstempel "2026-12-21 14:03". */
    public static String pretty(String backup) {
        return backup.length() >= 16 ? backup.substring(0, 10) + " " + backup.substring(11, 16).replace('-', ':') : backup;
    }

    // ===================== Hilfen =====================

    private static List<String> listNames(Path dir, Comparator<String> order) {
        List<String> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> s = Files.list(dir)) {
            s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).sorted(order).forEach(out::add);
        } catch (Exception ignored) {
        }
        return out;
    }

    private static void write(Path file, Map<String, String> snap) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(snap), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("Konnte {} nicht speichern", file, e);
        }
    }

    @Nullable
    private static Map<String, String> read(Path file) {
        try {
            if (!Files.exists(file)) return null;
            Map<String, String> m = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() {}.getType());
            if (m != null) m.keySet().retainAll(FILES);
            return m;
        } catch (Exception e) {
            return null;
        }
    }
}
