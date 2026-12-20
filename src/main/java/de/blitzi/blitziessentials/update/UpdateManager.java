package de.blitzi.blitziessentials.update;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.menu.HubScreen;
import de.blitzi.blitziessentials.settings.SettingsScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.network.chat.Component;

/** Verbindet das Auto-Update mit dem Rest der Mod (Banner, Einstellung, Prüfung beim Start). */
public final class UpdateManager {

    private UpdateManager() {}

    public static void init() {
        UpdateInstaller.init();
        HubScreen.addBanner(new UpdateBanner());
        SettingsScreen.addEntry(new SettingsScreen.SettingsEntry(
                Component.translatable("blitziessentials.settings.auto_update"),
                () -> BlitziConfig.get().general.autoUpdate,
                v -> {
                    BlitziConfig.get().general.autoUpdate = v;
                    BlitziConfig.save();
                    // Eingeschaltet und Update schon gefunden → direkt laden
                    if (v && UpdateChecker.state() == UpdateChecker.State.AVAILABLE) UpdateChecker.downloadAsync();
                }));
        // Beim Start einmal prüfen
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> UpdateChecker.checkAsync());
    }
}
