package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.widget.KeybindField;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Menü "Emotes": Einstellungen, Taste fürs Rad und eine eigene Taste für jedes Emote. */
public class EmotesScreen extends OptionsScreen {

    public EmotesScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.emotes"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Emotes c = BlitziConfig.get().emotes;
        b.header("blitziessentials.emotes.general");
        b.tip("blitziessentials.emotes.enabled.tip").toggle("blitziessentials.emotes.enabled", () -> c.enabled, v -> c.enabled = v);
        if (EmotesFeature.wheelKey != null) {
            KeybindField f = new KeybindField(0, 0, 100, 18, EmotesFeature.wheelKey, () -> conflict(EmotesFeature.wheelKey));
            f.setMessage(Component.translatable("blitziessentials.emotes.wheel"));
            b.tip("blitziessentials.emotes.wheel.tip").add(f);
        }
        b.tip("blitziessentials.emotes.camera.tip").cycle(BlitziConfig.Emotes.Camera.values(), () -> c.camera, v -> c.camera = v,
                v -> Component.translatable("blitziessentials.emotes.camera." + v.name().toLowerCase(java.util.Locale.ROOT)));
        b.tip("blitziessentials.emotes.stop.tip").toggle("blitziessentials.emotes.stop", () -> c.stopOnMove, v -> c.stopOnMove = v);
        b.tip("blitziessentials.emotes.particles.tip").toggle("blitziessentials.emotes.particles", () -> c.particles, v -> c.particles = v);
        b.tip("blitziessentials.emotes.info.tip").button(Component.translatable("blitziessentials.emotes.open"),
                btn -> minecraft.setScreen(new EmoteWheelScreen()));

        b.header("blitziessentials.emotes.keys");
        for (var en : EmotesFeature.KEYS.entrySet()) {
            KeyMapping k = en.getValue();
            KeybindField f = new KeybindField(0, 0, 100, 18, k, () -> conflict(k));
            f.setMessage(Component.literal(en.getKey().name()));
            b.tip("blitziessentials.emotes.key.tip").add(f);
        }
    }

    private boolean conflict(KeyMapping k) {
        if (k.isUnbound()) return false;
        for (KeyMapping o : minecraft.options.keyMappings) if (o != k && !o.isUnbound() && !o.getName().startsWith("key.debug") && o.same(k)) return true;
        return false;
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
