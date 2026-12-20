package de.blitzi.blitziessentials.itemdisplay;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Item-Darstellung": Größe und Glow-Umriss von Items am Boden.
 * Die Darstellung selbst passiert im {@code ItemEntityRendererMixin}.
 */
public class ItemDisplayFeature implements BlitziFeature {

    @Override
    public String id() {
        return "item_display";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.item_display"),
                Component.translatable("blitziessentials.tile.item_display.desc"),
                () -> new ItemStack(Items.GLOW_INK_SAC), Theme.PURPLE, ItemDisplayScreen::new));
    }
}
