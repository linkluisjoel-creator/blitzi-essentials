package de.blitzi.blitziessentials.hitcolor;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Hit Color": eigene Farbe statt des roten Treffer-Aufblitzens. */
public class HitColorFeature implements BlitziFeature {

    @Override
    public String id() {
        return "hit_color";
    }

    @Override
    public void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.level != null) HitColorController.updateTexture();
        });
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.hit_color"),
                Component.translatable("blitziessentials.tile.hit_color.desc"), () -> new ItemStack(Items.RED_DYE), Theme.RED, HitColorScreen::new));
    }
}
