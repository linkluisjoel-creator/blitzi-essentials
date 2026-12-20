package de.blitzi.blitziessentials;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.hub.HubCategories;
import de.blitzi.blitziessentials.hub.HubScreen;
import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import de.blitzi.blitziessentials.slotlock.SlotLockHintRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Einstiegspunkt der Mod (nur Client).
 * Wird von Fabric beim Start des Spiels aufgerufen (siehe "entrypoints" in fabric.mod.json).
 */
public class BlitziEssentialsClient implements ClientModInitializer {

    /** Die Mod-ID – muss mit fabric.mod.json übereinstimmen. */
    public static final String MOD_ID = "blitziessentials";

    /** Logger für Meldungen in der Konsole / latest.log. */
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Eigene Kategorie in den Steuerungseinstellungen ("Blitzi Essentials"). */
    public static final KeyMapping.Category KEY_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    /** Taste zum Öffnen des Hauptmenüs – Standard: M (in den Steuerungseinstellungen änderbar). */
    public static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        // 1) Einstellungen aus config/blitziessentials.json laden
        BlitziConfig.load();

        // 2) Alle Kategorien (Untermenüs) für das Hauptmenü registrieren
        HubCategories.registerDefaults();

        // 3) Tastenbelegung registrieren
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blitziessentials.open_menu", // Übersetzungsschlüssel (siehe Sprachdateien)
                InputConstants.Type.KEYSYM,         // Tastatur-Taste
                GLFW.GLFW_KEY_M,                    // Standard: M
                KEY_CATEGORY));

        // 4) Jeden Client-Tick prüfen, ob die Taste gedrückt wurde
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                // Nur öffnen, wenn gerade kein anderes Menü offen ist (z. B. nicht im Chat)
                if (client.screen == null) {
                    client.setScreen(new HubScreen(null));
                }
            }
        });

        // 5) In jedem Inventar-Fenster den "Nochmal Q drücken"-Hinweis zeichnen
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenEvents.afterRender(screen).register(
                        (s, graphics, mouseX, mouseY, tickDelta) -> SlotLockHintRenderer.render(s, graphics));
                // Beim Schließen des Fensters den Slot-Lock-Zustand zurücksetzen
                ScreenEvents.remove(screen).register(s -> SlotLockHandler.reset());
            }
        });

        LOGGER.info("Blitzi Essentials geladen!");
    }
}
