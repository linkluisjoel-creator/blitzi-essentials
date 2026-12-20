package de.blitzi.blitziessentials.settings;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Kachel "Einstellungen". */
public class SettingsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "settings";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.settings"),
                Component.translatable("blitziessentials.tile.settings.desc"),
                () -> new ItemStack(Items.COMPARATOR), 0xFF8B93B0, SettingsScreen::new));
    }
}
