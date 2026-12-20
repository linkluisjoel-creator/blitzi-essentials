package de.blitzi.blitziessentials.zoom;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Zoom" (Taste C). */
public class ZoomFeature implements BlitziFeature {

    @Override
    public String id() {
        return "zoom";
    }

    @Override
    public void init() {
        ZoomController.init();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "zoom"), ZoomHud::render);
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.zoom"),
                Component.translatable("blitziessentials.tile.zoom.desc"), () -> new ItemStack(Items.SPYGLASS), Theme.BLUE, ZoomScreen::new));
    }
}
