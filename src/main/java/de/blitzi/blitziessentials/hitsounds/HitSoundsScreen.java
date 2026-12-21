package de.blitzi.blitziessentials.hitsounds;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Menü "Treffer-Sounds": pro Ereignis Sound, Lautstärke, Tonhöhe und ein Anhören-Button. */
public class HitSoundsScreen extends OptionsScreen {

    @Nullable private Component status;

    public HitSoundsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.hit_sounds"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.HitSounds c = BlitziConfig.get().hitSounds;
        b.header("blitziessentials.hitsounds.general");
        b.tip("blitziessentials.hitsounds.enabled.tip").toggle("blitziessentials.hitsounds.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.hitsounds.mute.tip").toggle("blitziessentials.hitsounds.mute", () -> c.muteVanillaHit, v -> c.muteVanillaHit = v);
        b.tip("blitziessentials.hitsounds.gap.tip").slider(0, 500, 10, () -> c.minGapMs, v -> c.minGapMs = (int) v,
                v -> Component.translatable("blitziessentials.hitsounds.gap", (int) v));
        b.tip("blitziessentials.hitsounds.reload.tip").button(Component.translatable("blitziessentials.hitsounds.reload"), btn -> {
            int n = HitSoundPlayer.reload();
            status = Component.translatable("blitziessentials.hitsounds.reloaded", n);
            refresh();
        });
        b.tip("blitziessentials.hitsounds.open.tip").button(Component.translatable("blitziessentials.hitsounds.open"), btn -> {
            HitSoundPlayer.reload();
            Util.getPlatform().openPath(HitSoundPlayer.DIR);
        });

        List<String> options = HitSoundPlayer.options();
        String[] values = options.toArray(new String[0]);
        for (String event : BlitziConfig.HitSounds.EVENTS) {
            BlitziConfig.SoundSetting s = c.get(event);
            if (!options.contains(s.sound)) s.sound = "off"; // Datei wurde gelöscht
            b.header("blitziessentials.hitsounds.event." + event);
            b.tip("blitziessentials.hitsounds.sound.tip").cycle(values, () -> s.sound, v -> {
                s.sound = v;
                HitSoundPlayer.play(event, v, s.volume, s.pitch);
            }, HitSoundsScreen::label);
            b.tip("blitziessentials.hitsounds.preview.tip").button(Component.translatable("blitziessentials.hitsounds.preview"),
                    btn -> HitSoundPlayer.play(event, s.sound, s.volume, s.pitch)).accent(Theme.GREEN);
            b.slider(0, 1, 0.05, () -> s.volume, v -> s.volume = (float) v,
                    v -> Component.translatable("blitziessentials.hitsounds.volume", Math.round(v * 100)));
            b.slider(0.5, 2, 0.05, () -> s.pitch, v -> s.pitch = (float) v,
                    v -> Component.translatable("blitziessentials.hitsounds.pitch", String.format(Locale.ROOT, "%.2f", v)));
        }
    }

    private static Component label(String sound) {
        if (sound.startsWith("file:")) return Component.translatable("blitziessentials.hitsounds.file", sound.substring(5));
        return Component.translatable("blitziessentials.hitsounds.sound", Component.translatable("blitziessentials.hitsounds.s." + sound));
    }

    @Override
    protected void renderExtra(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (status != null) g.drawCenteredString(font, status, width / 2, contentBottom() + 3, col(Theme.GREEN));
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
        BlitziConfig.get().resetSection("hitSounds");
        status = null;
    }
}
