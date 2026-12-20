package de.blitzi.blitziessentials.itemsize;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Item-Größe": Größe, Höhe und Schweben von Items am Boden – für jedes Item einzeln.
 * Gezeichnet wird im {@code ItemEntityRendererMixin}, gespeichert in item_sizes.json.
 */
public class ItemSizeFeature implements BlitziFeature {

    @Override
    public String id() {
        return "item_size";
    }

    @Override
    public void init() {
        ItemSizes.load();
        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.item_size"),
                Component.translatable("blitziessentials.tile.item_size.desc"),
                () -> new ItemStack(Items.TOTEM_OF_UNDYING), Theme.GREEN, ItemSizeScreen::new));
    }
}
