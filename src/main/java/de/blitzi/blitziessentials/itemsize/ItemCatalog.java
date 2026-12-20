package de.blitzi.blitziessentials.itemsize;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Liste ALLER Items (aus der Item-Registry) mit Kategorie und Suchtexten
 * (deutscher + englischer Name + ID), damit die Suche in beiden Sprachen klappt.
 */
public final class ItemCatalog {
    private ItemCatalog() {}

    /** Reiter wie im Kreativ-Inventar. */
    public enum Category {
        ALL(Items.COMPASS), COMBAT(Items.NETHERITE_SWORD), TOOLS(Items.DIAMOND_PICKAXE), ARMOR(Items.DIAMOND_CHESTPLATE),
        BLOCKS(Items.GRASS_BLOCK), FOOD(Items.GOLDEN_APPLE), POTIONS(Items.POTION), REDSTONE(Items.REDSTONE),
        OTHER(Items.ENDER_EYE), CHANGED(Items.NAME_TAG);

        public final Item icon;

        Category(Item icon) {
            this.icon = icon;
        }

        public Component label() {
            return Component.translatable("blitziessentials.itemsize.cat." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** Ein Eintrag der Liste. */
    public record CatalogItem(Item item, ItemStack stack, String id, Category category, String search) {}

    private static List<CatalogItem> all;

    public static List<CatalogItem> all() {
        if (all == null) build();
        return all;
    }

    private static void build() {
        Map<String, String> de = loadLang("de_de"), en = loadLang("en_us");
        List<CatalogItem> list = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            ItemStack stack = new ItemStack(item);
            String key = item.getDescriptionId();
            String search = (stack.getHoverName().getString() + "|" + de.getOrDefault(key, "") + "|" + en.getOrDefault(key, "")
                    + "|" + id).toLowerCase(Locale.ROOT);
            list.add(new CatalogItem(item, stack, id, categorize(item, id), search));
        }
        all = list;
    }

    /** Liest eine Vanilla-Sprachdatei (falls vorhanden). */
    private static Map<String, String> loadLang(String code) {
        Map<String, String> map = new HashMap<>();
        try {
            for (Resource r : Minecraft.getInstance().getResourceManager()
                    .getResourceStack(Identifier.withDefaultNamespace("lang/" + code + ".json"))) {
                try (Reader reader = r.openAsReader()) {
                    JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
                    for (var e : o.entrySet()) {
                        if (e.getKey().startsWith("item.") || e.getKey().startsWith("block.")) map.put(e.getKey(), e.getValue().getAsString());
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private static final Set<Item> COMBAT_EXTRA = Set.of(Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.MACE, Items.SHIELD,
            Items.ARROW, Items.SPECTRAL_ARROW, Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.ENDER_PEARL, Items.WIND_CHARGE,
            Items.RESPAWN_ANCHOR, Items.FIRE_CHARGE, Items.SNOWBALL, Items.EGG);

    private static final String[] REDSTONE_WORDS = {"redstone", "repeater", "comparator", "piston", "observer", "hopper",
            "dropper", "dispenser", "lever", "_button", "pressure_plate", "tripwire", "daylight_detector", "target",
            "sculk_sensor", "rail", "note_block", "tnt", "crafter", "lightning_rod", "trapped_chest", "copper_bulb", "minecart"};

    private static Category categorize(Item item, String id) {
        var c = item.components();
        if (c.has(DataComponents.POTION_CONTENTS) && item != Items.TIPPED_ARROW) return Category.POTIONS;
        if (c.has(DataComponents.FOOD)) return Category.FOOD;
        String path = id.substring(id.indexOf(':') + 1);
        // Schwerter/Speere zuerst: Spitzhacken & Co. haben in 1.21.11 AUCH eine Waffen-Eigenschaft
        if (path.endsWith("_sword") || path.endsWith("_spear") || COMBAT_EXTRA.contains(item) || item == Items.TIPPED_ARROW) return Category.COMBAT;
        var eq = c.get(DataComponents.EQUIPPABLE);
        if (eq != null && eq.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR) return Category.ARMOR;
        if (item == Items.ELYTRA || item == Items.TURTLE_HELMET) return Category.ARMOR;
        if (c.has(DataComponents.TOOL)) return Category.TOOLS;
        if (c.has(DataComponents.WEAPON)) return Category.COMBAT;
        if (item == Items.FLINT_AND_STEEL || item == Items.SHEARS || item == Items.FISHING_ROD || item == Items.BRUSH
                || item == Items.SPYGLASS || item == Items.COMPASS || item == Items.CLOCK || item == Items.LEAD
                || path.endsWith("_bucket") || item == Items.BUCKET) return Category.TOOLS;
        for (String w : REDSTONE_WORDS) if (path.contains(w)) return Category.REDSTONE;
        if (item instanceof BlockItem) return Category.BLOCKS;
        return Category.OTHER;
    }

    /** Gefilterte Liste für Reiter + Suchtext. */
    public static List<CatalogItem> filter(Category cat, String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<CatalogItem> out = new ArrayList<>();
        for (CatalogItem ci : all()) {
            if (cat == Category.CHANGED) {
                if (!ItemSizes.isChanged(ci.item())) continue;
            } else if (cat != Category.ALL && ci.category() != cat) continue;
            if (!q.isEmpty() && !ci.search().contains(q)) continue;
            out.add(ci);
        }
        return out;
    }
}
