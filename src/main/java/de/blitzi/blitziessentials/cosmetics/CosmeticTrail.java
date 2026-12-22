package de.blitzi.blitziessentials.cosmetics;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Fuß-Spuren: Partikel, die beim Laufen hinter mir am Boden erscheinen (nur für mich sichtbar).
 *
 * @param colorable true = die gewählte Farbe wird benutzt (sonst feste Partikel)
 */
public record CosmeticTrail(String id, Item icon, int defaultColor, boolean colorable) {

    public static final List<CosmeticTrail> ALL = List.of(
            new CosmeticTrail("sakura", Items.CHERRY_LEAVES, 0xFF8FC8, false),
            new CosmeticTrail("flame", Items.BLAZE_POWDER, 0xFF8A1A, false),
            new CosmeticTrail("soul", Items.SOUL_LANTERN, 0x5FE3F0, false),
            new CosmeticTrail("spark", Items.LIGHTNING_ROD, 0xBFE6FF, false),
            new CosmeticTrail("end_rod", Items.END_ROD, 0xFFFFFF, false),
            new CosmeticTrail("notes", Items.NOTE_BLOCK, 0x7CFF6B, false),
            new CosmeticTrail("rainbow", Items.PRISMARINE_CRYSTALS, 0xFF4D5E, false),
            new CosmeticTrail("snow", Items.SNOWBALL, 0xFFFFFF, false),
            new CosmeticTrail("enchant", Items.ENCHANTED_BOOK, 0xB46CFF, false),
            new CosmeticTrail("xmas", Items.SPRUCE_SAPLING, 0x2BB673, false),
            new CosmeticTrail("color", Items.RED_DYE, 0xFF6FB5, true));

    public static CosmeticTrail byId(String id) {
        if (id == null) return null;
        for (CosmeticTrail t : ALL) if (t.id.equals(id)) return t;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.trail." + id);
    }
}
