package de.blitzi.blitziessentials.menu;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Eine Kachel im Hauptmenü.
 *
 * @param id          eindeutige ID, z. B. "slot_lock"
 * @param title       Name der Kachel
 * @param description kurze Beschreibung
 * @param icon        Item als großes Symbol
 * @param accent      Akzentfarbe (Rahmen beim Hover), 0xAARRGGBB
 * @param factory     erzeugt das Untermenü (bekommt das Hauptmenü als "parent")
 * @param visible     ob die Kachel gerade angezeigt wird (z. B. später für Key-System)
 */
public record MenuTile(
        String id,
        Component title,
        Component description,
        Supplier<ItemStack> icon,
        int accent,
        Function<Screen, Screen> factory,
        BooleanSupplier visible
) {
    public MenuTile(String id, Component title, Component description, Supplier<ItemStack> icon, int accent,
                    Function<Screen, Screen> factory) {
        this(id, title, description, icon, accent, factory, () -> true);
    }
}
