package de.blitzi.blitziessentials.lang;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Eigenes Sprachsystem der Mod – unabhängig von der Minecraft-Sprache.
 *
 * Texte liegen in assets/blitziessentials/blitzi_lang/&lt;code&gt;.json (z. B. en.json, de.json).
 * Englisch ist die Hauptsprache und der Rückfall: fehlt ein Text in der gewählten Sprache,
 * wird der englische angezeigt.
 *
 * Alle Schlüssel, die mit "blitziessentials." beginnen, werden über {@link BlitziLanguage}
 * automatisch aus diesen Dateien gelesen – Component.translatable(...) funktioniert also wie gewohnt.
 *
 * Neue Sprache hinzufügen: Datei blitzi_lang/&lt;code&gt;.json anlegen und unten in {@link #LANGUAGES} eintragen.
 */
public final class BlitziLang {
    private BlitziLang() {}

    /** Eine verfügbare Sprache. flag = einfache Flagge aus waagerechten oder senkrechten Streifen. */
    public record Lang(String code, String nativeName, String englishName, Flag flag) {}

    /** Selbst gezeichnete Flagge: Streifen-Farben, waagerecht oder senkrecht; uk = Union-Jack-Kreuz. */
    public record Flag(int[] stripes, boolean vertical, boolean uk) {}

    /** Alle Sprachen der Mod. Die erste ist der Standard und der Rückfall. */
    public static final List<Lang> LANGUAGES = List.of(
            new Lang("en", "English", "English", new Flag(new int[]{0xFF012169}, false, true)),
            new Lang("de", "Deutsch", "German", new Flag(new int[]{0xFF000000, 0xFFDD0000, 0xFFFFCE00}, false, false))
    );

    public static final String FALLBACK = "en";
    private static final String PREFIX = "blitziessentials.";

    private static final Map<String, Map<String, String>> CACHE = new HashMap<>();
    private static Map<String, String> fallback = Map.of();
    private static Map<String, String> current = Map.of();
    private static String currentCode = FALLBACK;

    /** Lädt die Sprache aus der Config (beim Start). */
    public static void init() {
        fallback = load(FALLBACK);
        apply(BlitziConfig.get().general.language);
    }

    /** Aktueller Sprach-Code ("en", "de", …). */
    public static String code() {
        return currentCode;
    }

    @Nullable
    public static Lang byCode(String code) {
        for (Lang l : LANGUAGES) if (l.code().equals(code)) return l;
        return null;
    }

    /** Wechselt die Sprache sofort (speichert sie in der Config). */
    public static void set(String code) {
        BlitziConfig.get().general.language = code;
        BlitziConfig.save();
        apply(code);
    }

    private static void apply(String code) {
        if (byCode(code) == null) code = FALLBACK;
        currentCode = code;
        if (fallback.isEmpty()) fallback = load(FALLBACK);
        current = code.equals(FALLBACK) ? fallback : load(code);
        install();
    }

    /**
     * Legt unsere Sprach-Hülle um die aktuelle Minecraft-Sprache. Eine NEUE Hülle sorgt dafür,
     * dass Minecraft alle zwischengespeicherten Texte neu aufbaut (Sprachwechsel ohne Neustart).
     */
    public static void install() {
        Language base = Language.getInstance();
        if (base instanceof BlitziLanguage b) base = b.delegate();
        Language.inject(new BlitziLanguage(base));
    }

    /** Text zu einem Schlüssel in der Mod-Sprache (null = unbekannt). Rückfall: Englisch. */
    @Nullable
    public static String get(String key) {
        String s = current.get(key);
        if (s == null) s = fallback.get(key);
        return s;
    }

    /** Gehört der Schlüssel zur Mod? */
    public static boolean handles(String key) {
        return key.startsWith(PREFIX);
    }

    /** Übersetzter Text mit Platzhaltern (%s), z. B. tr("blitziessentials.hub.hello", name). */
    public static String tr(String key, Object... args) {
        return Component.translatable(key, args).getString();
    }

    /** Lesbarer Ersatz, falls ein Schlüssel nirgends existiert (nie den rohen Schlüssel zeigen). */
    public static String readable(String key) {
        String last = key.substring(key.lastIndexOf('.') + 1).replace('_', ' ');
        return last.isEmpty() ? key : Character.toUpperCase(last.charAt(0)) + last.substring(1);
    }

    private static Map<String, String> load(String code) {
        Map<String, String> cached = CACHE.get(code);
        if (cached != null) return cached;
        Map<String, String> map = new HashMap<>();
        String path = "/assets/" + BlitziEssentialsClient.MOD_ID + "/blitzi_lang/" + code + ".json";
        try (InputStream in = BlitziLang.class.getResourceAsStream(path)) {
            if (in != null) {
                JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (var e : obj.entrySet()) map.put(e.getKey(), e.getValue().getAsString());
            } else {
                BlitziEssentialsClient.LOGGER.warn("Sprachdatei fehlt: {}", path);
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("Sprachdatei {} konnte nicht geladen werden", path, e);
        }
        CACHE.put(code, map);
        return map;
    }
}
