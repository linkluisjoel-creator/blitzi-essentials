package de.blitzi.blitziessentials.kits;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Inventar-Kits": Kits laden, Kachel registrieren, Anzeige im Inventar einrichten.
 */
public class KitsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "kits";
    }

    @Override
    public void init() {
        KitManager.load();

        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.kits"),
                Component.translatable("blitziessentials.tile.kits.desc"),
                () -> new ItemStack(Items.CHEST), Theme.GREEN, KitsScreen::new));

        // Kit-Anzeige oben über jedem Inventar-Fenster
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenEvents.afterRender(screen).register((s, g, mx, my, td) -> KitOverlay.renderHeader(s, g));
            }
        });
    }
}
