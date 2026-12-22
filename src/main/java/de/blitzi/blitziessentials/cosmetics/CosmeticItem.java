package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Ein Rücken-Cosmetic (Katana, Rucksack, …). Neue Gegenstände einfach unten eintragen
 * (Modell in {@link CosmeticModels}, Name in de_de.json/en_us.json: blitziessentials.cosmetic.&lt;id&gt;).
 *
 * @param id           interne ID
 * @param model        3D-Modell
 * @param defaultColor Startfarbe beim Auswählen (0xRRGGBB)
 * @param icon         Minecraft-Item als Symbol im Menü
 */
public record CosmeticItem(String id, VoxelModel model, int defaultColor, Item icon) {

    public static final List<CosmeticItem> ALL = List.of(
            new CosmeticItem("katana_sheath", CosmeticModels.katana(), 0xC0392B, Items.IRON_SWORD),
            new CosmeticItem("backpack", CosmeticModels.BACK_BACKPACK, 0x8B5A2B, Items.BUNDLE),
            new CosmeticItem("crossed_swords", CosmeticModels.BACK_CROSSED, 0x6B4423, Items.DIAMOND_SWORD),
            new CosmeticItem("bow", CosmeticModels.BACK_BOW, 0x8B5A2B, Items.BOW),
            new CosmeticItem("quiver", CosmeticModels.BACK_QUIVER, 0x7A4A22, Items.ARROW),
            new CosmeticItem("trident", CosmeticModels.BACK_TRIDENT, 0x4A5A66, Items.TRIDENT),
            new CosmeticItem("battle_axe", CosmeticModels.BACK_AXE, 0xB01E1E, Items.NETHERITE_AXE),
            new CosmeticItem("shield", CosmeticModels.BACK_SHIELD, 0x1F4E8C, Items.SHIELD),
            new CosmeticItem("cape", CosmeticModels.BACK_CAPE, 0xB01E1E, Items.RED_BANNER),
            new CosmeticItem("guitar", CosmeticModels.BACK_GUITAR, 0xC0392B, Items.NOTE_BLOCK),
            new CosmeticItem("jetpack", CosmeticModels.BACK_JETPACK, 0xB0B7C0, Items.FIREWORK_ROCKET),
            new CosmeticItem("gift", CosmeticModels.BACK_GIFT, 0xD42A2A, Items.CHEST),
            new CosmeticItem("candy_cane", CosmeticModels.BACK_CANDY, 0xE0262F, Items.STICK),
            new CosmeticItem("sack", CosmeticModels.BACK_SACK, 0x8B5A2B, Items.BUNDLE));

    public static CosmeticItem byId(String id) {
        if (id == null) return null;
        for (CosmeticItem i : ALL) if (i.id.equals(id)) return i;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.cosmetic." + id);
    }
}
