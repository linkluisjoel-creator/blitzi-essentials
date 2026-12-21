package de.blitzi.blitziessentials;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.core.FeatureManager;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.license.LicenseScreen;
import de.blitzi.blitziessentials.menu.HubScreen;
import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import de.blitzi.blitziessentials.slotlock.SlotLockHintRenderer;
import de.blitzi.blitziessentials.update.UpdateManager;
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
 * Lädt die Config, startet alle Funktionen (siehe {@link FeatureManager}) und registriert die Taste M.
 */
public class BlitziEssentialsClient implements ClientModInitializer {

    public static final String MOD_ID = "blitziessentials";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Eigene Kategorie in den Steuerungseinstellungen. */
    public static final KeyMapping.Category KEY_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    /** Taste zum Öffnen des Hauptmenüs – Standard: M. */
    public static KeyMapping openMenuKey;

    /** Wurde in dieser Sitzung schon nach dem Key gefragt? */
    private static boolean askedForKey;

    @Override
    public void onInitializeClient() {
        BlitziConfig.load();
        de.blitzi.blitziessentials.settings.ConfigProfiles.backupOnStart(); // automatisches Backup (die letzten 5)
        de.blitzi.blitziessentials.lang.BlitziLang.init(); // eigene Mod-Sprache (Standard: Englisch)

        FeatureManager.registerAll();
        // Toasts (oben rechts) auch im Spiel anzeigen, wenn kein Menü offen ist
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, "toasts"), (g, delta) -> {
                    if (net.minecraft.client.Minecraft.getInstance().screen == null) {
                        de.blitzi.blitziessentials.gui.BlitziScreen.resetAlpha();
                        de.blitzi.blitziessentials.gui.Toasts.render(g, g.guiWidth());
                    }
                });
        FeatureManager.initAll();

        // Auto-Update (GitHub Releases)
        UpdateManager.init();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blitziessentials.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, KEY_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    // Ohne gültigen Key erscheint statt des Menüs das Key-Fenster
                    client.setScreen(LicenseManager.unlocked() ? new HubScreen(null) : new LicenseScreen(null));
                }
            }
            // Einmal pro Spielstart nach dem Betreten einer Welt nach dem Key fragen
            if (!askedForKey && client.player != null && client.screen == null && client.player.tickCount > 40) {
                askedForKey = true;
                if (!LicenseManager.unlocked()) client.setScreen(new LicenseScreen(null));
            }
        });

        // In jedem Inventar-Fenster: Slot-Lock-Hinweis zeichnen und beim Schließen zurücksetzen
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, td) -> SlotLockHintRenderer.render(s, g));
                ScreenEvents.remove(screen).register(s -> SlotLockHandler.reset());
            }
        });

        LOGGER.info("Blitzi Essentials geladen!");
    }
}
