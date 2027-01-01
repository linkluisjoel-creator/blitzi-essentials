package de.blitzi.blitziessentials.invis;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Menü "Invis Items": an/aus, wie durchsichtig, und welche Items. */
public class InvisItemsScreen extends OptionsScreen {

    /** Ist die Trank-Auswahl aufgeklappt? */
    private static boolean potionsOpen;

    public InvisItemsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.invis_items"), parent);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.InvisItems c = BlitziConfig.get().invisItems;
        b.header("blitziessentials.invis.general");
        b.tip("blitziessentials.invis.enabled.tip").toggle("blitziessentials.invis.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.invis.transparency.tip").slider(0, 95, 5, () -> c.transparency, v -> c.transparency = (int) Math.round(v),
                v -> Component.translatable("blitziessentials.invis.transparency", Math.round(v)));
        b.button(Component.translatable("blitziessentials.invis.all_on"), x -> { c.off.clear(); changed(); refresh(); });
        b.button(Component.translatable("blitziessentials.invis.all_off"), x -> {
            c.off.clear();
            for (Item it : InvisItems.items()) c.off.add(InvisItems.idOf(it));
            changed();
            refresh();
        });
        b.header("blitziessentials.invis.items");
        boolean potionsShown = false;
        for (Item it : InvisItems.items()) {
            if (InvisItems.POTIONS.contains(it)) {
                if (potionsShown) continue;
                potionsShown = true;
                potionButtons(b, c);
                continue;
            }
            String id = InvisItems.idOf(it);
            boolean on = !c.off.contains(id);
            b.button(it.getName(), x -> {
                if (!c.off.remove(id)) c.off.add(id);
                changed();
                refresh();
            }).icon(() -> new ItemStack(it)).accent(Theme.BLUE).selected(on);
        }
    }

    /** Ein Knopf "Tränke" (Wasserflasche); Klick klappt die drei Arten darunter auf. */
    private void potionButtons(Builder b, BlitziConfig.InvisItems c) {
        long on = InvisItems.POTIONS.stream().filter(p -> !c.off.contains(InvisItems.idOf(p))).count();
        Component label = Component.translatable("blitziessentials.invis.potions", on, InvisItems.POTIONS.size())
                .append(Component.literal(potionsOpen ? "  ▲" : "  ▼"));
        b.button(label, x -> { potionsOpen = !potionsOpen; refresh(); })
                .icon(() -> InvisItems.water(net.minecraft.world.item.Items.POTION)).accent(Theme.BLUE).selected(on > 0);
        if (!potionsOpen) return;
        for (Item p : InvisItems.POTIONS) {
            String id = InvisItems.idOf(p);
            boolean pOn = !c.off.contains(id);
            b.button(Component.literal("  ").append(p.getName()), x -> {
                if (!c.off.remove(id)) c.off.add(id);
                changed();
                refresh();
            }).icon(() -> InvisItems.water(p)).accent(Theme.BLUE).selected(pOn);
        }
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }
}
