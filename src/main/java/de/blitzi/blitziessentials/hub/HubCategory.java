package de.blitzi.blitziessentials.hub;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Eine Kategorie (= ein Button) im Hauptmenü.
 *
 * @param id          eindeutige ID, z. B. "slot_lock"
 * @param title       angezeigter Name
 * @param description kurze Beschreibung unter dem Namen
 * @param icon        Item, das als Symbol angezeigt wird
 * @param factory     erzeugt das Untermenü; bekommt das Hauptmenü als "parent" für den Zurück-Button
 */
public record HubCategory(
        String id,
        Component title,
        Component description,
        Supplier<ItemStack> icon,
        Function<Screen, Screen> factory
) {
}
