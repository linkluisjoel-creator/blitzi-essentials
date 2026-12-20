package de.blitzi.blitziessentials.kits;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ein gespeichertes Item in einem Kit-Slot: Item-ID, Anzahl und Verzauberungen.
 * Beispiel: id = "minecraft:diamond_sword", count = 1, enchantments = {"minecraft:sharpness": 5}
 */
public class KitItem {
    public String id;
    public int count = 1;
    /** Verzauberungs-ID → Stufe (Reihenfolge bleibt erhalten). */
    public Map<String, Integer> enchantments = new LinkedHashMap<>();

    public KitItem() {}

    public KitItem(String id, int count, Map<String, Integer> enchantments) {
        this.id = id;
        this.count = count;
        this.enchantments = enchantments;
    }

    public KitItem copy() {
        return new KitItem(id, count, new LinkedHashMap<>(enchantments));
    }
}
