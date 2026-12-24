package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.fx.FxManager;
import de.blitzi.blitziessentials.fx.ScreenFx;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Funktion "Effekte": Mace-, Totem- und Kill-Effekte (nur clientseitig). */
public class EffectsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "effects";
    }

    @Override
    public void init() {
        FxManager.init();
        ScreenFx.init();
        KillTracker.init();
        XmasFx.init();
        HitMarker.init();
        de.blitzi.blitziessentials.effects.pro.ProKill.register();
        de.blitzi.blitziessentials.effects.pro.ProMace.register();
        MenuRegistry.registerTile(new MenuTile(id(),
                Component.translatable("blitziessentials.tile.effects"),
                Component.translatable("blitziessentials.tile.effects.desc"),
                () -> new ItemStack(Items.MACE), Theme.RED, EffectsScreen::new));
    }
}
