package de.blitzi.blitziessentials.nametag;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Funktion "Nametag": eigenes Namensschild mit Farben, Verlauf, Animation, Verzierung und Blitz.
 * Nur im eigenen Spiel sichtbar (z. B. in F5) – andere Spieler sehen ihren normalen Namen.
 */
public class NametagFeature implements BlitziFeature {

    @Override
    public String id() {
        return "nametag";
    }

    @Override
    public void init() {
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.nametag"),
                Component.translatable("blitziessentials.tile.nametag.desc"), () -> new ItemStack(Items.NAME_TAG), Theme.ACCENT,
                NametagScreen::new));
    }
}
