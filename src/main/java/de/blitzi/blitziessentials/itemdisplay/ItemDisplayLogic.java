package de.blitzi.blitziessentials.itemdisplay;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Berechnet für ein Item am Boden die Größe und den Glow-Umriss
 * (globale Einstellung oder eigene Regel pro Item).
 */
public final class ItemDisplayLogic {
    private ItemDisplayLogic() {}

    /** Regeln nach Item sortiert, damit pro Bild nicht die ganze Liste durchsucht werden muss. */
    private static Map<Item, BlitziConfig.ItemRule> cache;

    /** Nach jeder Änderung an den Regeln aufrufen. */
    public static void invalidate() {
        cache = null;
    }

    private static Map<Item, BlitziConfig.ItemRule> rules() {
        if (cache == null) {
            Map<Item, BlitziConfig.ItemRule> map = new HashMap<>();
            for (BlitziConfig.ItemRule rule : BlitziConfig.get().itemDisplay.rules) {
                Item item = parseItem(rule.item);
                if (item != null) map.put(item, rule);
            }
            cache = map;
        }
        return cache;
    }

    @Nullable
    private static BlitziConfig.ItemRule ruleFor(ItemStack stack) {
        return rules().get(stack.getItem());
    }

    /** Größe für dieses Item (1.0 = normal). */
    public static float scale(ItemStack stack) {
        BlitziConfig.ItemDisplay cfg = BlitziConfig.get().itemDisplay;
        if (!cfg.enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return 1f;
        BlitziConfig.ItemRule rule = ruleFor(stack);
        return rule != null ? rule.scale : cfg.globalScale;
    }

    /** Glow-Farbe als 0xRRGGBB oder -1 für "kein Glow". */
    public static int glowColor(ItemStack stack) {
        BlitziConfig.ItemDisplay cfg = BlitziConfig.get().itemDisplay;
        if (!cfg.enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return -1;
        BlitziConfig.ItemRule rule = ruleFor(stack);
        boolean glow = rule != null && rule.glow != null ? rule.glow : cfg.glowEnabled;
        if (!glow) return -1;
        return rule != null && rule.glowColor != null ? rule.glowColor : cfg.glowColor;
    }

    /** "elytra" oder "minecraft:elytra" → Item (oder null, wenn es das Item nicht gibt). */
    @Nullable
    public static Item parseItem(String text) {
        String id = text.trim().toLowerCase(java.util.Locale.ROOT).replace(' ', '_');
        if (id.isEmpty()) return null;
        if (!id.contains(":")) id = "minecraft:" + id;
        Identifier identifier = Identifier.tryParse(id);
        if (identifier == null || !BuiltInRegistries.ITEM.containsKey(identifier)) return null;
        Item item = BuiltInRegistries.ITEM.getValue(identifier);
        return item == Items.AIR ? null : item;
    }

    public static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
