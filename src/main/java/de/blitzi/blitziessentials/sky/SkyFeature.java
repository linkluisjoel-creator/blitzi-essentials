package de.blitzi.blitziessentials.sky;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Custom Sky": eigene Himmel. */
public class SkyFeature implements BlitziFeature {

    @Override
    public String id() {
        return "sky";
    }

    @Override
    public void init() {
        CustomSkies.reload();
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.sky"),
                Component.translatable("blitziessentials.tile.sky.desc"), () -> new ItemStack(Items.LIGHT_BLUE_STAINED_GLASS), Theme.BLUE, SkyScreen::new));
    }
}
