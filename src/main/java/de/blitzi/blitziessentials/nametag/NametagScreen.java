package de.blitzi.blitziessentials.nametag;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Menü "Nametag": Einstellungen oben, darunter alle 50 Stile als Knöpfe mit Vorschau. */
public class NametagScreen extends OptionsScreen {

    public NametagScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.nametag"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.Nametag c = BlitziConfig.get().nametag;
        b.header("blitziessentials.nametag.general");
        b.tip("blitziessentials.nametag.enabled.tip").toggle("blitziessentials.nametag.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.nametag.bolt.tip").cycle(BlitziConfig.Nametag.Bolt.values(), () -> c.bolt, v -> c.bolt = v,
                v -> Component.translatable("blitziessentials.nametag.bolt", Component.translatable("blitziessentials.nametag.bolt." + v.name().toLowerCase(java.util.Locale.ROOT))));
        b.tip("blitziessentials.nametag.bold.tip").toggle("blitziessentials.nametag.bold", () -> c.bold, v -> {
            c.bold = v;
            refresh();
        });
        b.tip("blitziessentials.nametag.own.tip").toggle("blitziessentials.nametag.own", () -> c.showOwn, v -> c.showOwn = v);
        b.tip("blitziessentials.nametag.design.tip").button(Component.translatable("blitziessentials.nametag.design"),
                btn -> navigate(new NametagDesignScreen(this)));

        b.header("blitziessentials.nametag.styles");
        String name = name();
        for (NametagStyles.NStyle st : NametagStyles.ALL) {
            Component preview = Component.empty()
                    .append(Component.literal(st.id().equals(c.style) ? "✔ " : "   "))
                    .append(NametagStyles.build(name, st))
                    .append(Component.literal("  " + st.title()).withStyle(s -> s.withColor(0x8A8F99).withBold(false)));
            b.button(preview, btn -> {
                // Stil wählen und gleich das Design-Menü dazu öffnen
                c.style = st.id();
                c.enabled = true;
                changed();
                navigate(new NametagDesignScreen(this));
            });
        }
    }

    private static String name() {
        var p = Minecraft.getInstance().player;
        return p != null ? p.getName().getString() : Minecraft.getInstance().getUser().getName();
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
