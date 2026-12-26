package de.blitzi.blitziessentials.invsee;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.widget.KeybindField;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Menü "Invsee": Taste, Befehl, Erkennung und Reichweite. */
public class InvseeScreen extends OptionsScreen {

    /** Übliche Befehle verschiedener Server-Plugins. */
    private static final String[] COMMANDS = {"invsee {name}", "openinv {name}", "inv {name}", "inventorysee {name}", "ec {name}", "openender {name}"};

    public InvseeScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.invsee"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Invsee c = BlitziConfig.get().invsee;
        b.header("blitziessentials.invsee.general");
        b.tip("blitziessentials.invsee.enabled.tip").toggle("blitziessentials.invsee.enabled", () -> c.enabled, v -> c.enabled = v);
        KeyMapping k = InvseeFeature.key;
        if (k != null) {
            KeybindField f = new KeybindField(0, 0, 100, 18, k, () -> conflict(k));
            f.setMessage(Component.translatable("blitziessentials.keyname.invsee"));
            b.tip("blitziessentials.invsee.key.tip").add(f);
        }
        b.tip("blitziessentials.invsee.command.tip").cycle(COMMANDS, () -> current(c), v -> c.command = v,
                v -> Component.translatable("blitziessentials.invsee.command", "/" + v.replace("{name}", "<Name>")));
        b.tip("blitziessentials.invsee.mode.tip").cycle(BlitziConfig.Invsee.Mode.values(), () -> c.mode, v -> c.mode = v,
                v -> Component.translatable("blitziessentials.invsee.mode." + v.name().toLowerCase(java.util.Locale.ROOT)));
        b.tip("blitziessentials.invsee.range.tip").slider(3, 64, 1, () -> c.range, v -> c.range = (int) v,
                v -> Component.translatable("blitziessentials.invsee.range", (int) v));
        b.tip("blitziessentials.invsee.real.tip").toggle("blitziessentials.invsee.real", () -> c.onlyReal, v -> c.onlyReal = v);
        b.tip("blitziessentials.invsee.message.tip").toggle("blitziessentials.invsee.message", () -> c.message, v -> c.message = v);
    }

    private static String current(BlitziConfig.Invsee c) {
        for (String s : COMMANDS) if (s.equals(c.command)) return s;
        return COMMANDS[0];
    }

    private boolean conflict(KeyMapping k) {
        for (KeyMapping o : minecraft.options.keyMappings) if (o != k && !o.isUnbound() && !o.getName().startsWith("key.debug") && o.same(k)) return true; // F3-Kombis stören nicht
        return false;
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
