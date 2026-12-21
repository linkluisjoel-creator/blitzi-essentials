package de.blitzi.blitziessentials.menu;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Zentrale Registry für das Hauptmenü.
 *
 * - Kacheln: {@link #registerTile(MenuTile)} – erscheinen in dieser Reihenfolge im Hauptmenü.
 * - Feste Buttons unten links ("Cosmetics") und unten rechts ("Begleiter"):
 *   vorerst Platzhalter "Kommt bald". Eine spätere Funktion ersetzt sie einfach mit
 *   {@link #setCosmeticsFactory(Function)} bzw. {@link #setCompanionsFactory(Function)}.
 */
public final class MenuRegistry {
    private MenuRegistry() {}

    private static final List<MenuTile> TILES = new ArrayList<>();

    private static Function<Screen, Screen> cosmeticsFactory = parent -> new ComingSoonScreen(parent,
            Component.translatable("blitziessentials.footer.cosmetics"), () -> new ItemStack(Items.LEATHER_CHESTPLATE), "cosmetics");

    private static Function<Screen, Screen> companionsFactory = parent -> new ComingSoonScreen(parent,
            Component.translatable("blitziessentials.footer.companions"), () -> new ItemStack(Items.BONE), "companions");

    public static void registerTile(MenuTile tile) {
        TILES.removeIf(t -> t.id().equals(tile.id())); // gleiche ID ersetzt die alte Kachel
        TILES.add(tile);
    }

    /** Alle aktuell sichtbaren Kacheln. */
    public static List<MenuTile> visibleTiles() {
        return TILES.stream().filter(t -> t.visible().getAsBoolean()).toList();
    }

    public static Function<Screen, Screen> cosmeticsFactory() {
        return cosmeticsFactory;
    }

    /** Einstellungen (fester Button unten links). */
    public static Function<Screen, Screen> settingsFactory() {
        for (MenuTile t : TILES) if (t.id().equals("settings")) return t.factory();
        return parent -> new ComingSoonScreen(parent, Component.translatable("blitziessentials.tile.settings"), () -> new ItemStack(Items.COMPARATOR), "settings");
    }

    public static Function<Screen, Screen> companionsFactory() {
        return companionsFactory;
    }

    public static void setCosmeticsFactory(Function<Screen, Screen> factory) {
        cosmeticsFactory = factory;
    }

    public static void setCompanionsFactory(Function<Screen, Screen> factory) {
        companionsFactory = factory;
    }
}
