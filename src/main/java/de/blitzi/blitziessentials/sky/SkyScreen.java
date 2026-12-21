package de.blitzi.blitziessentials.sky;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Einstellungen für Custom Sky. */
public class SkyScreen extends OptionsScreen {

    public SkyScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.sky"), parent);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.sky." + key, args);
    }

    /** Button, der die Auswahl mit Vorschaubildern öffnet. */
    private void picker(Builder b, String key, Supplier<String> get, Consumer<String> set) {
        b.tip("blitziessentials.sky.pick.tip").button(t(key, SkyManager.find(get.get()).name()),
                btn -> minecraft.setScreen(new SkyPickerScreen(this, t(key, ""), get, v -> {
                    set.accept(v);
                    changed();
                })));
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Sky c = BlitziConfig.get().sky;
        b.header("blitziessentials.sky.general");
        b.tip("blitziessentials.sky.enabled.tip").toggle("blitziessentials.sky.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.sky.mode.tip").cycle(new String[]{"FIXED", "TIME"}, () -> c.mode, v -> {
            c.mode = v;
            refresh();
        }, v -> t("mode." + v.toLowerCase(Locale.ROOT)));
        if ("TIME".equals(c.mode)) {
            picker(b, "day", () -> c.daySky, v -> c.daySky = v);
            picker(b, "sunset", () -> c.sunsetSky, v -> c.sunsetSky = v);
            picker(b, "night", () -> c.nightSky, v -> c.nightSky = v);
        } else {
            picker(b, "sky", () -> c.sky, v -> c.sky = v);
        }

        b.header("blitziessentials.sky.look");
        b.tip("blitziessentials.sky.rotation.tip").slider(0, 30, 0.5, () -> c.rotationSpeed, v -> c.rotationSpeed = (float) v,
                v -> t("rotation", String.format(Locale.ROOT, "%.1f", v)));
        b.tip("blitziessentials.sky.brightness.tip").slider(0.2, 1.5, 0.05, () -> c.brightness, v -> c.brightness = (float) v,
                v -> t("brightness", Math.round(v * 100)));
        b.tip("blitziessentials.sky.sun_moon.tip").toggle("blitziessentials.sky.sun_moon", () -> c.sunMoon, v -> c.sunMoon = v);
        b.tip("blitziessentials.sky.fog.tip").toggle("blitziessentials.sky.fog", () -> c.fogMatch, v -> c.fogMatch = v);

        b.header("blitziessentials.sky.clouds_header");
        b.tip("blitziessentials.sky.clouds.tip").toggle("blitziessentials.sky.clouds", () -> c.clouds, v -> c.clouds = v);
        b.tip("blitziessentials.sky.cloud_color.tip").toggle("blitziessentials.sky.cloud_color", () -> c.customCloudColor, v -> c.customCloudColor = v);
        b.tip("blitziessentials.sky.cloud_palette.tip").tall(new ColorPalette(0, 0, 160, () -> c.cloudColor, rgb -> {
            c.cloudColor = rgb & 0xFFFFFF;
            c.customCloudColor = true;
            changed();
            refresh();
        }), ColorPalette.rowsHeight(160));

        b.header("blitziessentials.sky.dims");
        b.tip("blitziessentials.sky.nether.tip").toggle("blitziessentials.sky.nether", () -> c.nether.enabled, v -> c.nether.enabled = v);
        picker(b, "nether_sky", () -> c.nether.sky, v -> c.nether.sky = v);
        b.tip("blitziessentials.sky.end.tip").toggle("blitziessentials.sky.end", () -> c.end.enabled, v -> c.end.enabled = v);
        picker(b, "end_sky", () -> c.end.sky, v -> c.end.sky = v);

        b.header("blitziessentials.sky.own");
        b.tip("blitziessentials.sky.folder.tip").button(t("folder"), btn -> Util.getPlatform().openPath(CustomSkies.DIR));
        b.tip("blitziessentials.sky.reload.tip").button(t("reload", CustomSkies.all().size()), btn -> {
            SkyManager.reload();
            refresh();
        });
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
        BlitziConfig.get().resetSection("sky");
    }
}
