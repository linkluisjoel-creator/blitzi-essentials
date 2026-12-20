package de.blitzi.blitziessentials.hitsounds;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Treffer-Sounds". */
public class HitSoundsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "hit_sounds";
    }

    @Override
    public void init() {
        HitSoundPlayer.reload();
        HitSoundEvents.init();
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.hit_sounds"),
                Component.translatable("blitziessentials.tile.hit_sounds.desc"), () -> new ItemStack(Items.NOTE_BLOCK), Theme.ORANGE, HitSoundsScreen::new));
    }
}
