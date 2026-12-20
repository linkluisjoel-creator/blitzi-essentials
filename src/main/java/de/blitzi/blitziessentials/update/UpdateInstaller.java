package de.blitzi.blitziessentials.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * Setzt ein bereitgelegtes Update ein – beim Beenden des Spiels.
 *
 * Wichtig: Es dürfen NIE zwei Blitzi-Jars gleichzeitig im mods-Ordner liegen (Fabric würde sonst nicht starten).
 * Daher wird die neue Datei erst unter einem Namen ohne ".jar" abgelegt, dann die alte gelöscht und
 * erst danach die neue umbenannt.
 *
 *  - Linux, macOS, PojavLauncher (Android): Eine laufende .jar darf gelöscht werden → direkt beim Beenden.
 *  - Windows: Die laufende .jar ist gesperrt → ein kleines Hilfsskript (.bat) wartet, bis Minecraft
 *    beendet ist, löscht dann die alte Datei und setzt die neue ein.
 *  - Klappt beides nicht, bleibt das Update liegen und wird beim nächsten Beenden erneut versucht.
 */
public final class UpdateInstaller {

    private static final Path STAGED_INFO = UpdateChecker.DIR.resolve("staged.json");
    private static boolean done;

    private UpdateInstaller() {}

    public static void init() {
        cleanupIfApplied();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> installNow());
        // Falls das Spiel ohne normales Beenden zugeht (z. B. Fenster geschlossen)
        Runtime.getRuntime().addShutdownHook(new Thread(UpdateInstaller::installNow, "Blitzi-Update"));
    }

    /** Merkt sich eine geprüfte, heruntergeladene Version. */
    static synchronized void stage(String version, Path jar, String sha) throws Exception {
        JsonObject o = new JsonObject();
        o.addProperty("version", version);
        o.addProperty("file", jar.getFileName().toString());
        o.addProperty("sha256", sha);
        Files.writeString(STAGED_INFO, o.toString(), StandardCharsets.UTF_8);
    }

    @Nullable
    private static JsonObject stagedInfo() {
        try {
            if (!Files.exists(STAGED_INFO)) return null;
            return JsonParser.parseString(Files.readString(STAGED_INFO)).getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }

    /** Version, die gerade bereitliegt ("" = keine). */
    public static String stagedVersion() {
        JsonObject o = stagedInfo();
        return o == null ? "" : o.get("version").getAsString();
    }

    /** Läuft schon die bereitgelegte (oder eine neuere) Version? Dann aufräumen. */
    static void cleanupIfApplied() {
        String v = stagedVersion();
        if (!v.isEmpty() && UpdateChecker.compare(v, UpdateChecker.currentVersion()) <= 0) clearStaged();
    }

    private static void clearStaged() {
        try {
            JsonObject o = stagedInfo();
            if (o != null) Files.deleteIfExists(UpdateChecker.DIR.resolve(o.get("file").getAsString()));
            Files.deleteIfExists(STAGED_INFO);
        } catch (Exception ignored) {
        }
    }

    /** Die .jar, aus der die Mod gerade läuft (null in der Entwicklungsumgebung). */
    @Nullable
    static Path ownJar() {
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) return null;
        List<Path> paths = FabricLoader.getInstance().getModContainer(BlitziEssentialsClient.MOD_ID)
                .map(c -> c.getOrigin().getPaths()).orElse(List.of());
        for (Path p : paths) {
            if (Files.isRegularFile(p) && p.getFileName().toString().endsWith(".jar")) return p;
        }
        return null;
    }

    /** Setzt das bereitgelegte Update ein (wird beim Beenden aufgerufen). */
    public static synchronized void installNow() {
        if (done) return;
        done = true;
        JsonObject info = stagedInfo();
        if (info == null) return;
        try {
            Path staged = UpdateChecker.DIR.resolve(info.get("file").getAsString());
            if (!Files.isRegularFile(staged) || !sha256(staged).equals(info.get("sha256").getAsString())) {
                BlitziEssentialsClient.LOGGER.warn("Bereitgelegtes Update ist beschädigt – verworfen.");
                clearStaged();
                return;
            }
            Path own = ownJar();
            if (own == null) {
                BlitziEssentialsClient.LOGGER.info("Update {} liegt bereit (Entwicklungsumgebung: wird nicht eingesetzt).", info.get("version").getAsString());
                return;
            }
            Path target = own.resolveSibling(staged.getFileName().toString());
            if (install(own, staged, target)) {
                clearStaged();
                BlitziEssentialsClient.LOGGER.info("Update {} installiert.", info.get("version").getAsString());
            }
        } catch (Throwable t) {
            BlitziEssentialsClient.LOGGER.warn("Update konnte nicht eingesetzt werden: {}", t.toString());
        }
    }

    /**
     * Tauscht {@code own} gegen {@code staged} aus (Ziel: {@code target}).
     * @return true, wenn fertig; false, wenn ein Hilfsskript das noch erledigt oder es später erneut versucht wird.
     */
    static boolean install(Path own, Path staged, Path target) throws Exception {
        // 1) Neue Datei neben die alte legen – OHNE .jar-Endung, damit Fabric sie nie mitlädt
        Path pending = target.resolveSibling(target.getFileName() + ".neu");
        Files.copy(staged, pending, StandardCopyOption.REPLACE_EXISTING);

        // 2) Alte Datei löschen (klappt überall außer Windows)
        boolean deleted;
        try {
            Files.delete(own);
            deleted = true;
        } catch (Exception e) {
            deleted = false;
        }

        if (deleted) {
            // 3) Neue Datei scharf schalten
            Files.move(pending, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        }

        if (isWindows()) {
            startWindowsHelper(own, pending, target);
            // Die bereitgelegte Kopie wird nicht mehr gebraucht – das Skript nutzt "pending"
            return true;
        }

        // Kein Weg gefunden → aufräumen, beim nächsten Mal erneut versuchen
        Files.deleteIfExists(pending);
        return false;
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    /** Windows: .bat wartet bis zu 2 Minuten, bis die alte .jar frei ist, und tauscht dann aus. */
    private static void startWindowsHelper(Path own, Path pending, Path target) throws Exception {
        Path bat = UpdateChecker.DIR.resolve("blitzi-update.bat");
        String script = String.join("\r\n",
                "@echo off",
                "set /a tries=0",
                ":wait",
                "ping -n 2 127.0.0.1 >nul",
                "del /f /q \"" + own + "\" >nul 2>&1",
                "if not exist \"" + own + "\" goto swap",
                "set /a tries+=1",
                "if %tries% lss 120 goto wait",
                // Aufgeben: neue Datei entfernen, damit nie zwei Jars im mods-Ordner liegen
                "del /f /q \"" + pending + "\" >nul 2>&1",
                "goto end",
                ":swap",
                "move /y \"" + pending + "\" \"" + target + "\" >nul",
                ":end",
                "(goto) 2>nul & del \"%~f0\"",
                "");
        Files.writeString(bat, script, StandardCharsets.ISO_8859_1);
        new ProcessBuilder("cmd.exe", "/c", "start", "\"BlitziUpdate\"", "/min", "cmd.exe", "/c", bat.toString())
                .directory(bat.getParent().toFile())
                .start();
    }

    static String sha256(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        return HexFormat.of().formatHex(md.digest());
    }
}
