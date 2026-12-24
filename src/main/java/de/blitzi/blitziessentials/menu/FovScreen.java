package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import de.blitzi.blitziessentials.hud.HudConfig;
import de.blitzi.blitziessentials.hud.HudElement;
import de.blitzi.blitziessentials.hud.HudElements;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Menü "Fov": ein Schalter für jede Funktion der Mod an einer Stelle,
 * dazu "Alles an" und "Alles aus". Nichts wird gelöscht – nur an- und ausgeschaltet.
 */
public class FovScreen extends OptionsScreen {

    /** Schalter, die "Alles an/aus" umfasst (Funktionen + Effekte). */
    private final List<Consumer<Boolean>> all = new ArrayList<>();

    public FovScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.fov.title"), parent);
    }

    @Override
    protected void build(Builder b) {
        all.clear();
        BlitziConfig c = BlitziConfig.get();

        b.tip("blitziessentials.fov.all_on.tip").button(Component.translatable("blitziessentials.fov.all_on"), btn -> setAll(true));
        b.tip("blitziessentials.fov.all_off.tip").button(Component.translatable("blitziessentials.fov.all_off"), btn -> setAll(false));

        b.header("blitziessentials.fov.features");
        for (HubFeatures.Entry e : HubFeatures.all()) {
            if (!e.hasToggle()) continue;
            sw(b, e.title(), e.on(), e.set(), true);
        }

        b.header("blitziessentials.fov.effects");
        var fx = c.effects;
        sw(b, Component.translatable("blitziessentials.fov.fx.mace"), () -> fx.mace.enabled, v -> fx.mace.enabled = v, true);
        sw(b, Component.translatable("blitziessentials.fov.fx.kill"), () -> fx.kill.enabled, v -> fx.kill.enabled = v, true);
        sw(b, Component.translatable("blitziessentials.fov.fx.totem"), () -> fx.totem.enabled, v -> fx.totem.enabled = v, true);
        sw(b, Component.translatable("blitziessentials.fov.fx.hit"), () -> fx.hit.enabled, v -> fx.hit.enabled = v, true);
        sw(b, Component.translatable("blitziessentials.fov.fx.xmas"), () -> fx.xmas.enabled, v -> fx.xmas.enabled = v, true);

        // HUD-Elemente einzeln (nicht bei "Alles an", sonst wäre der Bildschirm voll)
        b.header("blitziessentials.fov.hud");
        for (HudElement e : HudElements.ALL) {
            sw(b, e.name(), () -> HudConfig.get(e).enabled, v -> HudConfig.get(e).enabled = v, false);
        }
    }

    private void sw(Builder b, Component label, BooleanSupplier get, Consumer<Boolean> set, boolean inAll) {
        b.add(new ToggleSwitch(0, 0, 100, widgetH(), label, get, v -> {
            set.accept(v);
            changed();
        }));
        if (inAll) all.add(set);
    }

    private void setAll(boolean on) {
        for (Consumer<Boolean> s : all) s.accept(on);
        changed();
        refresh();
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
        HudConfig.save();
    }
}
