package de.blitzi.blitziessentials.styles;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.sky.CustomSkies;
import de.blitzi.blitziessentials.sky.SkyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * Wendet die Auswahl an:
 *  1. baut im Ordner resourcepacks/ ein Pack "Blitzi Styles" aus allen gewählten Kategorien,
 *  2. schaltet es ganz oben ein (höchste Priorität) und lädt die Ressourcen neu,
 *  3. der Himmel wird nicht als Pack, sondern als eigener Himmel der Mod gesetzt
 *     (Minecraft selbst kann keine OptiFine-Himmel anzeigen).
 */
public final class StylesApplier {
    private StylesApplier() {}

    public static final String PACK_DIR = "Blitzi Styles";
    public static final String PACK_ID = "file/" + PACK_DIR;
    private static final String SKY_PREFIX = "Styles - ";
    private static volatile boolean busy;

    public static boolean busy() {
        return busy;
    }

    /** Baut das Pack im Hintergrund und lädt danach neu. onDone läuft auf dem Render-Thread. */
    public static void apply(Runnable onDone) {
        if (busy) return;
        busy = true;
        Map<String, String> sel = new LinkedHashMap<>(StylesSelection.data().selected);
        // gespeicherte Styles mit nicht erlaubten Items einfach ignorieren
        sel.keySet().removeIf(k -> !StylesData.allowed(k));
        Minecraft mc = Minecraft.getInstance();
        Path dir = mc.getResourcePackDirectory().resolve(PACK_DIR);
        CompletableFuture.supplyAsync(() -> {
            try {
                return build(dir, sel);
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("Blitzi Styles konnte nicht gebaut werden", e);
                return false;
            }
        }, Util.backgroundExecutor()).thenAcceptAsync(hasFiles -> {
            try {
                applySky(sel.get("sky"));
                enablePack(mc, hasFiles);
                StylesSelection.data().applied = new LinkedHashMap<>(sel);
                StylesSelection.save();
            } finally {
                busy = false;
                onDone.run();
            }
        }, mc);
    }

    /** Schreibt alle Dateien. @return true, wenn das Pack mindestens eine Datei enthält. */
    private static boolean build(Path dir, Map<String, String> sel) throws IOException {
        deleteTree(dir);
        int count = 0;
        for (var e : sel.entrySet()) {
            if (e.getKey().equals("sky")) continue;
            StylesData.Category c = StylesData.category(e.getKey());
            if (c == null) continue;
            List<StylesData.FileRef> files = c.packs().get(e.getValue());
            if (files == null) continue;
            for (StylesData.FileRef f : files) {
                Path dest = dir.resolve("assets").resolve(f.dest()).normalize();
                if (!dest.startsWith(dir)) continue; // Sicherheit: nichts außerhalb des Pack-Ordners schreiben
                copyBlob(f.blob(), dest);
                count++;
            }
        }
        if (count == 0) return false;
        Files.writeString(dir.resolve("pack.mcmeta"), """
                {"pack":{"pack_format":75,"min_format":75,"max_format":75,"description":"§dBlitzi Styles §7– deine Auswahl"}}
                """, StandardCharsets.UTF_8);
        try (InputStream in = StylesApplier.class.getResourceAsStream("/assets/blitziessentials/icon.png")) {
            if (in != null) Files.copy(in, dir.resolve("pack.png"), StandardCopyOption.REPLACE_EXISTING);
        }
        BlitziEssentialsClient.LOGGER.info("Blitzi Styles: {} Dateien geschrieben", count);
        return true;
    }

    private static void copyBlob(String blob, Path dest) throws IOException {
        try (InputStream in = StylesData.blob(blob)) {
            if (in == null) return;
            Files.createDirectories(dest.getParent());
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Pack ganz oben einschalten (oder ausschalten, wenn nichts gewählt ist) und neu laden. */
    private static void enablePack(Minecraft mc, boolean on) {
        var repo = mc.getResourcePackRepository();
        repo.reload();
        List<String> ids = new ArrayList<>(repo.getSelectedIds());
        ids.remove(PACK_ID);
        if (on && repo.isAvailable(PACK_ID)) ids.add(PACK_ID); // zuletzt = höchste Priorität
        boolean changed = !ids.equals(new ArrayList<>(repo.getSelectedIds()));
        repo.setSelected(ids);
        if (changed) {
            mc.options.updateResourcePacks(repo); // speichert die Liste und lädt neu
        } else {
            mc.reloadResourcePacks(); // gleiche Liste, aber neue Dateien im Pack
        }
    }

    /** Himmel als eigenen Himmel der Mod speichern und auswählen. */
    private static void applySky(String packId) {
        var cfg = BlitziConfig.get().sky;
        try {
            if (Files.isDirectory(CustomSkies.DIR)) {
                try (Stream<Path> s = Files.list(CustomSkies.DIR)) {
                    for (Path p : s.toList()) if (p.getFileName().toString().startsWith(SKY_PREFIX)) deleteTree(p);
                }
            }
            StylesData.Category c = StylesData.category("sky");
            List<StylesData.FileRef> files = c == null || packId == null ? null : c.packs().get(packId);
            if (files != null) {
                StylesData.PackInfo info = StylesData.pack(packId);
                String name = SKY_PREFIX + (info != null ? info.name() : packId).replaceAll("[\\\\/:*?\"<>|]", "");
                Path dir = CustomSkies.DIR.resolve(name);
                for (StylesData.FileRef f : files) copyBlob(f.blob(), dir.resolve(f.dest().substring(f.dest().lastIndexOf('/') + 1)));
                SkyManager.reload();
                cfg.enabled = true;
                cfg.mode = "FIXED";
                cfg.sky = CustomSkies.PREFIX + name;
                SkyManager.warmUp(cfg.sky);
            } else {
                SkyManager.reload();
                if (cfg.sky.startsWith(CustomSkies.PREFIX + SKY_PREFIX)) cfg.sky = "sunset";
            }
            BlitziConfig.save();
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.error("Styles-Himmel konnte nicht gesetzt werden", e);
        }
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            for (Path x : s.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(x);
        }
    }
}
