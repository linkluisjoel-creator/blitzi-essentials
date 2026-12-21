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
import java.util.EnumMap;
import java.util.Map;

/**
 * Lizenz-Status der Mod.
 *
 * - Der öffentliche Schlüssel steckt in der Mod (assets/blitziessentials/license/public_key.txt).
 * - Es gibt zwei Produkte mit je eigenem Key:
 *     ESSENTIALS – die Mod selbst (signiert: Name)
 *     STYLES     – Blitzi Styles, die Texture-Pack-Auswahl (signiert: "styles:" + Name)
 * - Eingegebene Keys werden in config/blitziessentials/license*.json gespeichert.
 * - Geprüft wird komplett offline gegen den eingeloggten Minecraft-Namen.
 *
 * Solange noch kein öffentlicher Schlüssel eingebaut ist, ist das Key-System inaktiv
 * und alles freigeschaltet – damit die Mod vor der Einrichtung benutzbar bleibt.
 */
public final class LicenseManager {
    private LicenseManager() {}

    public enum State { NOT_CONFIGURED, MISSING, INVALID, VALID }

    /** Produkte mit eigenem Key. */
    public enum Product {
        ESSENTIALS("", "license.json"),
        STYLES("styles:", "license_styles.json");

        /** Wird vor den Namen gesetzt, bevor signiert wird. */
        public final String prefix;
        final String file;

        Product(String prefix, String file) {
            this.prefix = prefix;
            this.file = file;
        }

        Path path() {
            return FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve(file);
        }
    }

    private static PublicKey publicKey;
    private static final Map<Product, State> STATE = new EnumMap<>(Product.class);
    private static boolean loaded;

    /** Darf die Mod benutzt werden? (Blitzi Essentials) */
    public static boolean unlocked() {
        return unlocked(Product.ESSENTIALS);
    }

    public static boolean unlocked(Product p) {
        State s = state(p);
        return s == State.VALID || s == State.NOT_CONFIGURED;
    }

    public static State state() {
        return state(Product.ESSENTIALS);
    }

    public static State state(Product p) {
        ensureLoaded();
        return STATE.getOrDefault(p, State.MISSING);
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
        for (Product p : Product.values()) {
            if (publicKey == null) {
                STATE.put(p, State.NOT_CONFIGURED);
                continue;
            }
            String key = "";
            try {
                if (Files.exists(p.path())) {
                    JsonObject json = JsonParser.parseString(Files.readString(p.path(), StandardCharsets.UTF_8)).getAsJsonObject();
                    key = json.has("key") ? json.get("key").getAsString() : "";
                }
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.warn("{} konnte nicht gelesen werden", p.file, e);
            }
            STATE.put(p, key.isBlank() ? State.MISSING
                    : (LicenseKeys.verifyKey(publicKey, p.prefix, ign(), key) ? State.VALID : State.INVALID));
        }
        if (publicKey == null) BlitziEssentialsClient.LOGGER.warn("Kein öffentlicher Schlüssel eingebaut – Key-System inaktiv");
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

    public static boolean activate(String input) {
        return activate(Product.ESSENTIALS, input);
    }

    /**
     * Versucht einen Key zu aktivieren.
     *
     * @return true = gültig und gespeichert
     */
    public static boolean activate(Product p, String input) {
        ensureLoaded();
        if (publicKey == null) return true;
        if (!LicenseKeys.verifyKey(publicKey, p.prefix, ign(), input)) return false;
        STATE.put(p, State.VALID);
        try {
            Files.createDirectories(p.path().getParent());
            JsonObject json = new JsonObject();
            json.addProperty("key", input.trim());
            json.addProperty("ign", ign());
            Files.writeString(p.path(), json.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("{} konnte nicht gespeichert werden", p.file, e);
        }
        return true;
    }
}
