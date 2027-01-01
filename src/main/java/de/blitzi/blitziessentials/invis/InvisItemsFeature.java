package de.blitzi.blitziessentials.invis;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Invis Items": Items in der Hand durchsichtig machen (Stärke einstellbar). */
public class InvisItemsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "invis_items";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.invis_items"),
                Component.translatable("blitziessentials.tile.invis_items.desc"), () -> new ItemStack(Items.GLASS_PANE), Theme.BLUE,
                InvisItemsScreen::new));
    }
}
