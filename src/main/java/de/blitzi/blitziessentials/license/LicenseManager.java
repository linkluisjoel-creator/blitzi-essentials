package de.blitzi.blitziessentials.license;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;

/**
 * Lizenz-Status der Mod.
 *
 * - Der öffentliche Schlüssel steckt in der Mod (assets/blitziessentials/license/public_key.txt).
 *   Er wird vom Workflow "Schlüsselpaar erzeugen" automatisch eingetragen.
 * - Der eingegebene Key wird in config/blitziessentials/license.json gespeichert.
 * - Geprüft wird komplett offline gegen den eingeloggten Minecraft-Namen.
 *
 * Solange noch kein öffentlicher Schlüssel eingebaut ist (frisches Repository), ist das Key-System inaktiv
 * und alles freigeschaltet – damit die Mod vor der Einrichtung benutzbar bleibt.
 */
public final class LicenseManager {
    private LicenseManager() {}

    public enum State { NOT_CONFIGURED, MISSING, INVALID, VALID }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("license.json");
    private static PublicKey publicKey;
    private static State state = State.MISSING;
    private static String key = "";
    private static boolean loaded;

    /** Darf alles benutzt werden? */
    public static boolean unlocked() {
        ensureLoaded();
        return state == State.VALID || state == State.NOT_CONFIGURED;
    }

    public static State state() {
        ensureLoaded();
        return state;
    }

    /** Öffentlicher Schlüssel (oder null, wenn keiner eingebaut ist) – auch für Update-Signaturen. */
    public static PublicKey publicKey() {
        ensureLoaded();
        return publicKey;
    }

    /** Mein Minecraft-Name. */
    public static String ign() {
        return Minecraft.getInstance().getUser().getName();
    }

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        publicKey = loadPublicKey();
        if (publicKey == null) {
            state = State.NOT_CONFIGURED;
            BlitziEssentialsClient.LOGGER.warn("Kein öffentlicher Schlüssel eingebaut – Key-System inaktiv");
            return;
        }
        try {
            if (Files.exists(FILE)) {
                JsonObject json = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
                key = json.has("key") ? json.get("key").getAsString() : "";
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("license.json konnte nicht gelesen werden", e);
        }
        state = key.isBlank() ? State.MISSING : (LicenseKeys.verifyKey(publicKey, ign(), key) ? State.VALID : State.INVALID);
    }

    private static PublicKey loadPublicKey() {
        try (InputStream in = LicenseManager.class.getResourceAsStream("/assets/blitziessentials/license/public_key.txt")) {
            if (in == null) return null;
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                return LicenseKeys.publicKey(line);
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("Öffentlicher Schlüssel ist beschädigt", e);
        }
        return null;
    }

    /**
     * Versucht einen Key zu aktivieren.
     *
     * @return true = gültig und gespeichert
     */
    public static boolean activate(String input) {
        ensureLoaded();
        if (publicKey == null) return true;
        if (!LicenseKeys.verifyKey(publicKey, ign(), input)) return false;
        key = input.trim();
        state = State.VALID;
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject json = new JsonObject();
            json.addProperty("key", key);
            json.addProperty("ign", ign());
            Files.writeString(FILE, json.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("license.json konnte nicht gespeichert werden", e);
        }
        return true;
    }
}
