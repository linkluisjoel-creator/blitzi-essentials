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
        b.tip("blitziessentials.colors.enabled.tip").toggle("blitziessentials.colors.enabled", () -> c.enabled, v -> {
            c.enabled = v;
            WinterWorld.refresh();
        });
        b.tip("blitziessentials.colors.snow.tip").toggle("blitziessentials.colors.snow", () -> c.snowWorld, v -> {
            c.snowWorld = v;
            if (v) c.enabled = true;
            WinterWorld.refresh();
        });

        // Design-Auswahl als Karten (ein Klick = fertiger Look)
        b.header("blitziessentials.colors.design");
        for (ColorGrade.Preset p : ColorGrade.Preset.values()) {
            String id = p.name().toLowerCase(java.util.Locale.ROOT);
            b.tip("blitziessentials.colors.preset." + id + ".tip").button(t("preset." + id), btn -> {
                p.applyTo(c);
                c.enabled = true;
                BlitziConfig.save();
                WinterWorld.refresh();
                refresh(); // Regler auf die neuen Werte setzen
            }).icon(() -> new net.minecraft.world.item.ItemStack(icon(p))).accent(p == ColorGrade.Preset.WINTER ? de.blitzi.blitziessentials.gui.Theme.ACCENT : de.blitzi.blitziessentials.gui.Theme.PINK)
                    .selected(c.enabled && p.name().equals(c.preset));
        }

        b.header("blitziessentials.colors.custom");
        b.tip("blitziessentials.colors.saturation.tip").slider(0, 300, 5, () -> c.saturation, v -> { c.saturation = (int) v; c.preset = "CUSTOM"; }, v -> t("saturation", (int) v));
        b.tip("blitziessentials.colors.contrast.tip").slider(50, 150, 2, () -> c.contrast, v -> { c.contrast = (int) v; c.preset = "CUSTOM"; }, v -> t("contrast", (int) v));
        b.tip("blitziessentials.colors.brightness.tip").slider(60, 140, 2, () -> c.brightness, v -> { c.brightness = (int) v; c.preset = "CUSTOM"; }, v -> t("brightness", (int) v));
        b.tip("blitziessentials.colors.warmth.tip").slider(-100, 100, 5, () -> c.warmth, v -> { c.warmth = (int) v; c.preset = "CUSTOM"; }, v -> t("warmth", (int) v));
    }

    private static net.minecraft.world.item.Item icon(ColorGrade.Preset p) {
        return switch (p) {
            case NORMAL -> net.minecraft.world.item.Items.GRASS_BLOCK;
            case VIVID -> net.minecraft.world.item.Items.POPPY;
            case INTENSE -> net.minecraft.world.item.Items.MAGENTA_DYE;
            case WINTER -> net.minecraft.world.item.Items.SNOW_BLOCK;
            case CINEMA -> net.minecraft.world.item.Items.PAINTING;
            case WARM -> net.minecraft.world.item.Items.SUNFLOWER;
            case BW -> net.minecraft.world.item.Items.GRAY_DYE;
        };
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
