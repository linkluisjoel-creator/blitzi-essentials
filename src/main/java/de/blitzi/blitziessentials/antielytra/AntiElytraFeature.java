package de.blitzi.blitziessentials.antielytra;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Anti Elytra": verhindert, dass man aus Versehen eine Elytra auf einen Rüstungsständer legt.
 * Der Rechtsklick wird schon im eigenen Spiel abgebrochen und gar nicht erst an den Server geschickt
 * (siehe AntiElytraMixin).
 */
public class AntiElytraFeature implements BlitziFeature {

    @Override
    public String id() {
        return "anti_elytra";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.anti_elytra"),
                Component.translatable("blitziessentials.tile.anti_elytra.desc"), () -> new ItemStack(Items.ELYTRA), Theme.ACCENT,
                AntiElytraScreen::new));
    }

    /** Soll dieser Rechtsklick verhindert werden? Zeigt dann auch die Meldung. */
    public static boolean blocks(Player player, Entity entity, InteractionHand hand) {
        if (!(entity instanceof ArmorStand)) return false;
        BlitziConfig.AntiElytra c = BlitziConfig.get().antiElytra;
        if (!c.enabled || !player.getItemInHand(hand).is(Items.ELYTRA)) return false;
        if (c.message) player.displayClientMessage(Component.translatable("blitziessentials.anti_elytra.blocked"), true);
        return true;
    }
}
