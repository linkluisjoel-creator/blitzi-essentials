package de.blitzi.blitziessentials.update;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseKeys;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

/**
 * Sucht auf GitHub Releases nach einer neuen Version und lädt sie herunter.
 *
 * Ablauf:
 *  1. Beim Start: GET https://api.github.com/repos/<repo>/releases/latest
 *  2. Ist die Version neuer → Banner im Hauptmenü (oder direkt laden, wenn "Automatisch aktualisieren" an ist).
 *  3. Download der .jar + .sha256 (+ .sig, freiwillig) nach config/blitziessentials/update/.
 *  4. Prüfung: SHA-256 muss stimmen. Ist ein öffentlicher Schlüssel eingebaut, MUSS auch die
 *     Ed25519-Signatur über "blitzi-update:<sha256>" stimmen (nur der Besitzer des privaten Schlüssels kann sie erzeugen).
 *  5. Die geprüfte Datei wird "bereitgelegt" und beim Beenden von {@link UpdateInstaller} eingesetzt.
 *
 * Alles läuft im Hintergrund; das Spiel wird nie blockiert.
 */
public final class UpdateChecker {

    public enum State { IDLE, CHECKING, UP_TO_DATE, AVAILABLE, DOWNLOADING, STAGED, FAILED, DISABLED }

    /** Nur zum Testen: andere API-Adresse statt api.github.com. */
    @Nullable public static String apiOverride;

    static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("update");

    private static volatile State state = State.IDLE;
    private static volatile String latestVersion = "";
    private static volatile String error = "";
    private static volatile float progress;
    @Nullable private static volatile Release release;

    private record Release(String version, String jarName, String jarUrl, @Nullable String shaUrl, @Nullable String sigUrl) {}

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private UpdateChecker() {}

    public static State state() { return state; }
    public static String latestVersion() { return latestVersion; }
    public static String error() { return error; }
    public static float progress() { return progress; }

    /** Eigene Version aus fabric.mod.json. */
    public static String currentVersion() {
        return FabricLoader.getInstance().getModContainer(BlitziEssentialsClient.MOD_ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("0.0.0");
    }

    /** Repository aus update.properties (beim Bauen eingetragen). Leer = Auto-Update aus. */
    public static String repo() {
        try (InputStream in = UpdateChecker.class.getResourceAsStream("/assets/blitziessentials/update.properties")) {
            if (in == null) return "";
            Properties p = new Properties();
            p.load(in);
            String r = p.getProperty("repo", "").trim();
            // Nicht ausgefüllter Platzhalter oder ungültiges Format → aus
            return r.matches("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+") ? r : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Startet die Prüfung im Hintergrund (nur einmal gleichzeitig). */
    public static synchronized void checkAsync() {
        if (state == State.CHECKING || state == State.DOWNLOADING || state == State.STAGED) return;
        String repo = repo();
        if (repo.isEmpty() && apiOverride == null) {
            state = State.DISABLED;
            return;
        }
        state = State.CHECKING;
        CompletableFuture.runAsync(() -> {
            try {
                check(repo);
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.info("Update-Prüfung fehlgeschlagen: {}", e.toString());
                error = e.getMessage() == null ? e.toString() : e.getMessage();
                state = State.FAILED;
            }
        });
    }

    private static void check(String repo) throws Exception {
        String url = apiOverride != null ? apiOverride : "https://api.github.com/repos/" + repo + "/releases/latest";
        HttpResponse<String> res = HTTP.send(request(url).header("Accept", "application/vnd.github+json").build(),
                HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 404) {
            // Noch kein Release vorhanden (oder Repository privat)
            state = State.UP_TO_DATE;
            return;
        }
        if (res.statusCode() != 200) throw new IllegalStateException("HTTP " + res.statusCode());

        JsonObject json = JsonParser.parseString(res.body()).getAsJsonObject();
        String version = stripV(json.get("tag_name").getAsString());
        latestVersion = version;
        if (compare(version, currentVersion()) <= 0) {
            state = State.UP_TO_DATE;
            UpdateInstaller.cleanupIfApplied();
            return;
        }

        // Passende Dateien im Release suchen
        String jarName = null, jarUrl = null, shaUrl = null, sigUrl = null;
        JsonArray assets = json.getAsJsonArray("assets");
        for (JsonElement el : assets) {
            JsonObject a = el.getAsJsonObject();
            String name = a.get("name").getAsString();
            if (name.endsWith(".jar") && !name.endsWith("-sources.jar") && name.startsWith(BlitziEssentialsClient.MOD_ID)) {
                jarName = name;
                jarUrl = a.get("browser_download_url").getAsString();
            }
        }
        if (jarUrl == null) throw new IllegalStateException("Keine .jar im Release");
        for (JsonElement el : assets) {
            JsonObject a = el.getAsJsonObject();
            String name = a.get("name").getAsString();
            if (name.equals(jarName + ".sha256")) shaUrl = a.get("browser_download_url").getAsString();
            if (name.equals(jarName + ".sig")) sigUrl = a.get("browser_download_url").getAsString();
        }
        release = new Release(version, jarName, jarUrl, shaUrl, sigUrl);

        // Schon heruntergeladen und bereitgelegt?
        if (UpdateInstaller.stagedVersion().equals(version)) {
            state = State.STAGED;
            return;
        }
        state = State.AVAILABLE;
        if (BlitziConfig.get().general.autoUpdate) downloadAsync();
    }

    /** "Jetzt aktualisieren": lädt das gefundene Update im Hintergrund herunter. */
    public static synchronized void downloadAsync() {
        Release r = release;
        if (r == null || state == State.DOWNLOADING || state == State.STAGED) return;
        state = State.DOWNLOADING;
        progress = 0;
        CompletableFuture.runAsync(() -> {
            try {
                download(r);
                state = State.STAGED;
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.warn("Update-Download fehlgeschlagen: {}", e.toString());
                error = e.getMessage() == null ? e.toString() : e.getMessage();
                state = State.FAILED;
            }
        });
    }

    private static void download(Release r) throws Exception {
        if (r.shaUrl() == null) throw new IllegalStateException("Release hat keine .sha256-Datei");
        Files.createDirectories(DIR);

        // 1) Prüfsumme holen
        String shaText = HTTP.send(request(r.shaUrl()).build(), HttpResponse.BodyHandlers.ofString()).body().trim();
        String expected = shaText.split("\\s+")[0].toLowerCase();
        if (!expected.matches("[0-9a-f]{64}")) throw new IllegalStateException("Ungültige Prüfsumme");

        // 2) Signatur prüfen – nur wenn das Release eine .sig hat (Unterschrift ist freiwillig).
        //    Ohne .sig schützen HTTPS (nur dein GitHub-Repository) und die SHA-256-Prüfsumme.
        var pk = LicenseManager.publicKey();
        if (pk != null && r.sigUrl() != null) {
            String sig = HTTP.send(request(r.sigUrl()).build(), HttpResponse.BodyHandlers.ofString()).body().trim();
            byte[] sigBytes = Base64.getDecoder().decode(sig);
            if (!LicenseKeys.verify(pk, ("blitzi-update:" + expected).getBytes(StandardCharsets.UTF_8), sigBytes)) {
                throw new IllegalStateException("Signatur ungültig – Update verworfen");
            }
        }

        // 3) .jar laden und dabei SHA-256 berechnen
        Path part = DIR.resolve(r.jarName() + ".part");
        HttpResponse<InputStream> res = HTTP.send(request(r.jarUrl()).build(), HttpResponse.BodyHandlers.ofInputStream());
        if (res.statusCode() != 200) throw new IllegalStateException("HTTP " + res.statusCode());
        long total = res.headers().firstValueAsLong("Content-Length").orElse(-1);
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = res.body(); var out = Files.newOutputStream(part)) {
            byte[] buf = new byte[16384];
            long done = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                md.update(buf, 0, n);
                done += n;
                if (total > 0) progress = (float) done / total;
            }
        }
        String actual = HexFormat.of().formatHex(md.digest());
        if (!actual.equals(expected)) {
            Files.deleteIfExists(part);
            throw new IllegalStateException("Prüfsumme stimmt nicht – Update verworfen");
        }

        // 4) Bereitlegen
        Path jar = DIR.resolve(r.jarName());
        Files.move(part, jar, StandardCopyOption.REPLACE_EXISTING);
        UpdateInstaller.stage(r.version(), jar, actual);
        progress = 1;
        BlitziEssentialsClient.LOGGER.info("Update {} geprüft und bereitgelegt – wird beim Beenden installiert.", r.version());
    }

    private static HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("User-Agent", "BlitziEssentials-Updater");
    }

    static String stripV(String v) {
        v = v.trim();
        return v.startsWith("v") || v.startsWith("V") ? v.substring(1) : v;
    }

    /** Vergleicht Versionen wie 1.2.0 und 1.10.1 (Zahl für Zahl). Text nach "-" (z. B. -beta) zählt als älter. */
    public static int compare(String a, String b) {
        String[] pa = stripV(a).split("-", 2), pb = stripV(b).split("-", 2);
        String[] na = pa[0].split("\\."), nb = pb[0].split("\\.");
        for (int i = 0; i < Math.max(na.length, nb.length); i++) {
            int x = i < na.length ? parse(na[i]) : 0, y = i < nb.length ? parse(nb[i]) : 0;
            if (x != y) return Integer.compare(x, y);
        }
        boolean preA = pa.length > 1, preB = pb.length > 1;
        if (preA != preB) return preA ? -1 : 1;
        return preA ? pa[1].compareTo(pb[1]) : 0;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
