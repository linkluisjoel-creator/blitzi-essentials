package de.blitzi.blitziessentials.colors;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Farben": Sättigung, Kontrast, Helligkeit und Farbton der Welt (nur für mich sichtbar). */
public class ColorsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "colors";
    }

    @Override
    public void init() {
        WinterWorld.init();
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.colors"),
                Component.translatable("blitziessentials.tile.colors.desc"), () -> new ItemStack(Items.PRISMARINE_CRYSTALS), Theme.PINK, ColorsScreen::new));
    }
}
