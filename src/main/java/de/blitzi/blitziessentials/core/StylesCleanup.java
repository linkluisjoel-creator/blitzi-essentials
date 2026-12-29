package de.blitzi.blitziessentials.core;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.sky.CustomSkies;
import de.blitzi.blitziessentials.sky.SkyManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Die Styles-Funktion wurde entfernt. Beim Start einmal aufräumen, was sie beim Spieler angelegt hat:
 * das Ressourcenpaket "Blitzi Styles" (ausschalten und löschen) und die Styles-Himmel.
 */
public final class StylesCleanup {
    private StylesCleanup() {}

    private static final String PACK_DIR = "Blitzi Styles";
    private static final String PACK_ID = "file/" + PACK_DIR;
    private static final String SKY_PREFIX = "Styles - ";

    public static void init() {
        ClientLifecycleEvents.CLIENT_STARTED.register(StylesCleanup::run);
    }

    private static void run(Minecraft mc) {
        try {
            var repo = mc.getResourcePackRepository();
            List<String> ids = new ArrayList<>(repo.getSelectedIds());
            if (ids.remove(PACK_ID)) {
                repo.setSelected(ids);
                mc.options.updateResourcePacks(repo); // speichert die Liste und lädt neu
            }
            deleteTree(mc.getResourcePackDirectory().resolve(PACK_DIR));

            boolean skies = false;
            if (Files.isDirectory(CustomSkies.DIR)) {
                try (Stream<Path> s = Files.list(CustomSkies.DIR)) {
                    for (Path p : s.toList()) {
                        if (p.getFileName().toString().startsWith(SKY_PREFIX)) {
                            deleteTree(p);
                            skies = true;
                        }
                    }
                }
            }
            var sky = BlitziConfig.get().sky;
            if (sky.sky.startsWith(CustomSkies.PREFIX + SKY_PREFIX)) {
                sky.sky = "sunset";
                BlitziConfig.save();
            }
            if (skies) SkyManager.reload();
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("Styles-Aufräumen fehlgeschlagen", e);
        }
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (Stream<Path> s = Files.walk(p)) {
            for (Path x : s.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(x);
        }
    }
}
