package de.blitzi.blitziessentials.zoom;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Einstellungen für den Zoom. */
public class ZoomScreen extends OptionsScreen {

    public ZoomScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.zoom"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Zoom c = BlitziConfig.get().zoom;
        b.header("blitziessentials.zoom.general");
        b.tip("blitziessentials.zoom.enabled.tip").toggle("blitziessentials.zoom.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.zoom.mode.tip").cycle(new Boolean[]{true, false}, () -> c.hold, v -> c.hold = v,
                v -> Component.translatable(v ? "blitziessentials.zoom.mode.hold" : "blitziessentials.zoom.mode.toggle"));
        b.tip("blitziessentials.zoom.strength.tip").slider(2, 50, 0.5, () -> c.strength, v -> c.strength = (float) v,
                v -> Component.translatable("blitziessentials.zoom.strength", String.format(Locale.ROOT, "%.1f", v)));
        b.tip("blitziessentials.zoom.anim.tip").slider(0, 600, 10, () -> c.animationMs, v -> c.animationMs = (int) v,
                v -> Component.translatable("blitziessentials.zoom.anim", (int) v));
        b.tip("blitziessentials.zoom.scroll.tip").toggle("blitziessentials.zoom.scroll", () -> c.scrollAdjust, v -> c.scrollAdjust = v);
        b.tip("blitziessentials.zoom.remember.tip").toggle("blitziessentials.zoom.remember", () -> c.rememberStrength, v -> c.rememberStrength = v);

        b.header("blitziessentials.zoom.mouse");
        b.tip("blitziessentials.zoom.sens.tip").toggle("blitziessentials.zoom.sens", () -> c.lowerSensitivity, v -> c.lowerSensitivity = v);
        b.tip("blitziessentials.zoom.sens_strength.tip").slider(0, 1, 0.05, () -> c.sensitivityStrength, v -> c.sensitivityStrength = (float) v,
                v -> Component.translatable("blitziessentials.zoom.sens_strength", Math.round(v * 100)));

        b.header("blitziessentials.zoom.look");
        b.tip("blitziessentials.zoom.hide_hand.tip").toggle("blitziessentials.zoom.hide_hand", () -> c.hideHand, v -> c.hideHand = v);
        b.tip("blitziessentials.zoom.vignette.tip").toggle("blitziessentials.zoom.vignette", () -> c.vignette, v -> c.vignette = v);
        b.tip("blitziessentials.zoom.show_level.tip").toggle("blitziessentials.zoom.show_level", () -> c.showLevel, v -> c.showLevel = v);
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
        BlitziConfig.get().resetSection("zoom");
    }
}
