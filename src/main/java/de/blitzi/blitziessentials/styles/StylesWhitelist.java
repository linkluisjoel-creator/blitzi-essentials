package de.blitzi.blitziessentials.styles;

import java.util.List;
import java.util.Map;

/**
 * DIE EINZIGE STELLE für die Items im Styles-Menü.
 *
 * Nur Items aus dieser Liste erscheinen im Menü (Kategorien, Suche, Packs, Favoriten, Loadout)
 * und werden angewendet – genau in dieser Reihenfolge. Zum Ändern einfach Zeilen
 * hinzufügen, löschen oder verschieben. Jede Gruppe gehört zu einem vorhandenen Bereich links im Menü.
 *
 * Items, die es in Minecraft nicht gibt oder für die kein Pack eine Textur hat, werden beim
 * Laden übersprungen (Hinweis im Log), ohne Absturz.
 */
public final class StylesWhitelist {
    private StylesWhitelist() {}

    /** Ein Bereich links im Menü (vorhandener Bereich: pvp, weapons, armor, tools) mit seinen Items. */
    public record Group(String section, List<String> items) {}

    private static Group group(String section, String... items) {
        return new Group(section, List.of(items));
    }

    public static final List<Group> GROUPS = List.of(
            // WAFFEN → Bereich "Waffen"
            group("weapons",
                    "minecraft:netherite_sword",
                    "minecraft:mace",
                    "minecraft:netherite_spear",
                    "minecraft:diamond_spear",
                    "minecraft:iron_spear",
                    "minecraft:copper_spear",
                    "minecraft:golden_spear",
                    "minecraft:stone_spear",
                    "minecraft:wooden_spear",
                    "minecraft:trident"),
            // TOOLS → Bereich "Werkzeuge"
            group("tools",
                    "minecraft:netherite_axe",
                    "minecraft:netherite_pickaxe",
                    "minecraft:netherite_shovel",
                    "minecraft:netherite_hoe"),
            // RÜSTUNG UND SCHUTZ → Bereich "Rüstung"
            group("armor",
                    "minecraft:netherite_helmet",
                    "minecraft:netherite_chestplate",
                    "minecraft:netherite_leggings",
                    "minecraft:netherite_boots",
                    "minecraft:elytra",
                    "minecraft:shield"),
            // HEILUNG UND EFFEKTE, CRYSTAL- UND ANCHOR-PVP, MOBILITY UND UTILITY → Bereich "PvP"
            group("pvp",
                    "minecraft:totem_of_undying",
                    "minecraft:enchanted_golden_apple",
                    "minecraft:golden_apple",
                    "minecraft:potion",            // alle Effekte
                    "minecraft:splash_potion",     // alle Effekte
                    "minecraft:lingering_potion",  // alle Effekte
                    "minecraft:experience_bottle",
                    "minecraft:end_crystal",
                    "minecraft:obsidian",
                    "minecraft:respawn_anchor",
                    "minecraft:glowstone",
                    "minecraft:ender_pearl",
                    "minecraft:wind_charge",
                    "minecraft:firework_rocket",
                    "minecraft:cobweb",
                    "minecraft:water_bucket",
                    "minecraft:bucket")
    );

    /** Alle Items in Reihenfolge (aus GROUPS). */
    public static final List<String> ITEMS = GROUPS.stream().flatMap(g -> g.items().stream()).toList();

    /** Bereich eines Items. */
    static String sectionOf(String itemId) {
        for (Group g : GROUPS) if (g.items().contains(itemId)) return g.section();
        return null;
    }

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
