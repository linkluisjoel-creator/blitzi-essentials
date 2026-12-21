package de.blitzi.blitziessentials.fullbright;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Einstellungen für Fullbright. */
public class FullbrightScreen extends OptionsScreen {

    public FullbrightScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.fullbright"), parent);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.fullbright." + key, args);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Fullbright c = BlitziConfig.get().fullbright;
        b.header("blitziessentials.fullbright.general");
        b.tip("blitziessentials.fullbright.enabled.tip").toggle("blitziessentials.fullbright.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.fullbright.on.tip").toggle("blitziessentials.fullbright.on", () -> c.on, v -> c.on = v);
        b.tip("blitziessentials.fullbright.fade.tip").slider(0, 2000, 50, () -> c.fadeMs, v -> c.fadeMs = (int) v, v -> t("fade", (int) v));
        b.tip("blitziessentials.fullbright.message.tip").toggle("blitziessentials.fullbright.message", () -> c.message, v -> c.message = v);

        b.header("blitziessentials.fullbright.dims");
        b.tip("blitziessentials.fullbright.level.tip").slider(0, 100, 5, () -> c.overworld, v -> c.overworld = (int) v, v -> t("overworld", (int) v));
        b.tip("blitziessentials.fullbright.level.tip").slider(0, 100, 5, () -> c.nether, v -> c.nether = (int) v, v -> t("nether", (int) v));
        b.tip("blitziessentials.fullbright.level.tip").slider(0, 100, 5, () -> c.end, v -> c.end = (int) v, v -> t("end", (int) v));
        b.tip("blitziessentials.fullbright.underwater.tip").toggle("blitziessentials.fullbright.underwater", () -> c.underwater, v -> c.underwater = v);
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("fullbright");
    }
}
