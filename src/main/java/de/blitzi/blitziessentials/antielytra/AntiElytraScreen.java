package de.blitzi.blitziessentials.antielytra;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Menü "Anti Elytra": an/aus und Meldung über der Hotbar. */
public class AntiElytraScreen extends OptionsScreen {

    public AntiElytraScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.anti_elytra"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.AntiElytra c = BlitziConfig.get().antiElytra;
        b.header("blitziessentials.anti_elytra.general");
        b.tip("blitziessentials.anti_elytra.enabled.tip").toggle("blitziessentials.anti_elytra.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.anti_elytra.message.tip").toggle("blitziessentials.anti_elytra.message", () -> c.message, v -> c.message = v);
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
