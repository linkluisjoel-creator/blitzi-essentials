package de.blitzi.blitziessentials.colors;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Einstellungen für den Farbfilter. */
public class ColorsScreen extends OptionsScreen {

    public ColorsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.colors"), parent);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.colors." + key, args);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Colors c = BlitziConfig.get().colors;
        b.header("blitziessentials.colors.general");
        b.tip("blitziessentials.colors.enabled.tip").toggle("blitziessentials.colors.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.colors.preset.tip").cycle(ColorGrade.Preset.values(), () -> currentPreset(c), p -> {
            p.applyTo(c);
            c.enabled = true;
            BlitziConfig.save();
            refresh(); // Regler auf die neuen Werte setzen
        }, p -> t("preset", t("preset." + p.name().toLowerCase(java.util.Locale.ROOT))));

        b.header("blitziessentials.colors.custom");
        b.tip("blitziessentials.colors.saturation.tip").slider(0, 250, 5, () -> c.saturation, v -> { c.saturation = (int) v; c.preset = "CUSTOM"; }, v -> t("saturation", (int) v));
        b.tip("blitziessentials.colors.contrast.tip").slider(50, 150, 2, () -> c.contrast, v -> { c.contrast = (int) v; c.preset = "CUSTOM"; }, v -> t("contrast", (int) v));
        b.tip("blitziessentials.colors.brightness.tip").slider(60, 140, 2, () -> c.brightness, v -> { c.brightness = (int) v; c.preset = "CUSTOM"; }, v -> t("brightness", (int) v));
        b.tip("blitziessentials.colors.warmth.tip").slider(-100, 100, 5, () -> c.warmth, v -> { c.warmth = (int) v; c.preset = "CUSTOM"; }, v -> t("warmth", (int) v));
    }

    /** Aktuelle Voreinstellung (bei eigenen Werten die nächste in der Liste anzeigen = "Normal"). */
    private static ColorGrade.Preset currentPreset(BlitziConfig.Colors c) {
        for (ColorGrade.Preset p : ColorGrade.Preset.values()) if (p.name().equals(c.preset)) return p;
        return ColorGrade.Preset.NORMAL;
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
        BlitziConfig.get().resetSection("colors");
    }
}
