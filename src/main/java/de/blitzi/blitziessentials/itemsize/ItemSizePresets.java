package de.blitzi.blitziessentials.itemsize;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Eingebaute Presets für die Item-Größe. */
public final class ItemSizePresets {
    private ItemSizePresets() {}

    public enum Builtin { PVP, VALUABLE, SMALL }

    public static ItemSizes.Data create(Builtin preset) {
        ItemSizes.Data d = new ItemSizes.Data();
        switch (preset) {
            case PVP -> {
                put(d, Items.TOTEM_OF_UNDYING, 2f);
                put(d, Items.ELYTRA, 2.5f);
                put(d, Items.END_CRYSTAL, 2f);
                put(d, Items.ENDER_PEARL, 1.8f);
                put(d, Items.GOLDEN_APPLE, 1.8f);
                put(d, Items.ENCHANTED_GOLDEN_APPLE, 1.8f);
                put(d, Items.RESPAWN_ANCHOR, 1.5f);
                put(d, Items.NETHERITE_HELMET, 1.5f);
                put(d, Items.NETHERITE_CHESTPLATE, 1.5f);
                put(d, Items.NETHERITE_LEGGINGS, 1.5f);
                put(d, Items.NETHERITE_BOOTS, 1.5f);
            }
            case VALUABLE -> {
                // Alles aus Netherit und Diamant größer, verzauberte Items zusätzlich größer
                for (Item item : BuiltInRegistries.ITEM) {
                    String path = BuiltInRegistries.ITEM.getKey(item).getPath();
                    if (path.contains("netherite")) put(d, item, 1.8f);
                    else if (path.contains("diamond")) put(d, item, 1.5f);
                }
                put(d, Items.ENCHANTED_BOOK, 1.5f);
                put(d, Items.ENCHANTED_GOLDEN_APPLE, 1.8f);
                d.enchanted = 1.3f;
            }
            case SMALL -> d.global = 0.6f;
        }
        return d;
    }

    private static void put(ItemSizes.Data d, Item item, float size) {
        d.items.put(BuiltInRegistries.ITEM.getKey(item).toString(), new ItemSizes.Entry(size));
    }
}
