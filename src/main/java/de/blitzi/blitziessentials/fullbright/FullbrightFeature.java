package de.blitzi.blitziessentials.fullbright;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Fullbright" (Taste G). */
public class FullbrightFeature implements BlitziFeature {

    @Override
    public String id() {
        return "fullbright";
    }

    @Override
    public void init() {
        FullbrightController.init();
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.fullbright"),
                Component.translatable("blitziessentials.tile.fullbright.desc"), () -> new ItemStack(Items.GLOWSTONE), Theme.ACCENT, FullbrightScreen::new));
    }
}
