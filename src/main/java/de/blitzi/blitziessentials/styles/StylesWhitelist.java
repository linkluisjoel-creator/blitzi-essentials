package de.blitzi.blitziessentials.styles;

import java.util.List;
import java.util.Map;

/**
 * DIE EINZIGE STELLE für die Items im Styles-Menü.
 *
 * Nur Items aus dieser Liste erscheinen im Menü (Kategorien, Suche, Packs, Favoriten, Loadout)
 * und werden angewendet – genau in dieser Reihenfolge. Zum Ändern einfach Zeilen
 * hinzufügen, löschen oder verschieben. Die Kommentare (WAFFEN, TOOLS …) sind nur zur Übersicht.
 *
 * Items, die es in Minecraft nicht gibt oder für die kein Pack eine Textur hat, werden beim
 * Laden übersprungen (Hinweis im Log), ohne Absturz.
 */
public final class StylesWhitelist {
    private StylesWhitelist() {}

    public static final List<String> ITEMS = List.of(
            // WAFFEN
            "minecraft:netherite_sword",
            "minecraft:mace",
            "minecraft:netherite_spear",
            "minecraft:diamond_spear",
            "minecraft:iron_spear",
            "minecraft:copper_spear",
            "minecraft:golden_spear",
            "minecraft:stone_spear",
            "minecraft:wooden_spear",
            "minecraft:trident",
            // TOOLS
            "minecraft:netherite_axe",
            "minecraft:netherite_pickaxe",
            "minecraft:netherite_shovel",
            "minecraft:netherite_hoe",
            // RÜSTUNG UND SCHUTZ
            "minecraft:netherite_helmet",
            "minecraft:netherite_chestplate",
            "minecraft:netherite_leggings",
            "minecraft:netherite_boots",
            "minecraft:elytra",
            "minecraft:shield",
            // HEILUNG UND EFFEKTE
            "minecraft:totem_of_undying",
            "minecraft:enchanted_golden_apple",
            "minecraft:golden_apple",
            "minecraft:potion",            // alle Effekte
            "minecraft:splash_potion",     // alle Effekte
            "minecraft:lingering_potion",  // alle Effekte
            "minecraft:experience_bottle",
            // CRYSTAL- UND ANCHOR-PVP
            "minecraft:end_crystal",
            "minecraft:obsidian",
            "minecraft:respawn_anchor",
            "minecraft:glowstone",
            // MOBILITY UND UTILITY
            "minecraft:ender_pearl",
            "minecraft:wind_charge",
            "minecraft:firework_rocket",
            "minecraft:cobweb",
            "minecraft:water_bucket",
            "minecraft:bucket"
    );

    /** Wo die Styles-Kategorie anders heißt als das Item (Blöcke). Sonst gilt: Kategorie = Item-Name. */
    static final Map<String, String> CATEGORY_OF = Map.of(
            "minecraft:obsidian", "obsidian_block",
            "minecraft:respawn_anchor", "anchor_block",
            "minecraft:glowstone", "glowstone_block"
    );

    /** Kategorie-ID im Styles-Index für eine Item-ID. */
    static String categoryId(String itemId) {
        String c = CATEGORY_OF.get(itemId);
        if (c != null) return c;
        int i = itemId.indexOf(':');
        return i >= 0 ? itemId.substring(i + 1) : itemId;
    }
}
