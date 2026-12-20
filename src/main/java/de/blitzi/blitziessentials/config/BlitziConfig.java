package de.blitzi.blitziessentials.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;

/**
 * Speichert alle Einstellungen der Mod in config/blitziessentials.json.
 *
 * Die Felder werden von Gson automatisch in JSON umgewandelt und zurück.
 * Neue Einstellungen einfach als neues Feld (mit Standardwert) hinzufügen –
 * alte Config-Dateien funktionieren dann weiterhin.
 */
public class BlitziConfig {

    /** Grenzen für den Schieberegler der Doppel-Q-Zeit. */
    public static final int MIN_DOUBLE_Q_MS = 150;
    public static final int MAX_DOUBLE_Q_MS = 1000;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials.json");

    /** Die aktuell geladene Konfiguration. */
    private static BlitziConfig instance = new BlitziConfig();

    // ===================== Einstellungen =====================

    /** Slot Lock komplett an/aus. */
    public boolean slotLockEnabled = true;

    /**
     * Gesperrte Slots als Index im Spieler-Inventar:
     * 0–8   = Hotbar-Slots 1–9
     * 9–35  = normale Inventar-Slots (3 Reihen à 9)
     */
    public TreeSet<Integer> lockedSlots = new TreeSet<>();

    /** Zeitfenster für Doppel-Q in Millisekunden. */
    public int doubleQWindowMs = 300;

    // ===================== Zugriff =====================

    public static BlitziConfig get() {
        return instance;
    }

    /** Lädt die Config-Datei. Fehlt sie oder ist sie kaputt, werden Standardwerte benutzt. */
    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                BlitziConfig loaded = GSON.fromJson(reader, BlitziConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("Config konnte nicht geladen werden, benutze Standardwerte", e);
                instance = new BlitziConfig();
            }
        }
        instance.validate();
        save(); // schreibt die Datei neu (z. B. mit neuen Feldern)
    }

    /** Speichert die aktuelle Config in die Datei. */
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

    /** Korrigiert ungültige Werte (z. B. von Hand falsch eingetragene Zahlen). */
    private void validate() {
        if (lockedSlots == null) {
            lockedSlots = new TreeSet<>();
        }
        lockedSlots.removeIf(i -> i == null || i < 0 || i > 35);
        doubleQWindowMs = Math.max(MIN_DOUBLE_Q_MS, Math.min(MAX_DOUBLE_Q_MS, doubleQWindowMs));
    }

    // ===================== Hilfsmethoden =====================

    public boolean isLocked(int inventoryIndex) {
        return lockedSlots.contains(inventoryIndex);
    }

    /** Sperrt bzw. entsperrt einen Slot und speichert sofort. */
    public void toggleLocked(int inventoryIndex) {
        if (!lockedSlots.remove(inventoryIndex)) {
            lockedSlots.add(inventoryIndex);
        }
        save();
    }
}
