package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ein Cosmetic-Gegenstand. Neue Gegenstände einfach unten eintragen (Modell in {@link CosmeticModels}).
 *
 * @param id           interne ID (Übersetzung: blitziessentials.cosmetic.&lt;id&gt;)
 * @param category     Flügel, Kopf oder Rücken
 * @param model        3D-Modell
 * @param defaultColor Startfarbe beim Auswählen (0xRRGGBB)
 * @param icon         Minecraft-Item als Symbol im Menü
 */
public record CosmeticItem(String id, Category category, VoxelModel model, int defaultColor, net.minecraft.world.item.Item icon) {

    public enum Category {
        WINGS, HAT, BACK;

        /** Symbol des Reiters. */
        public net.minecraft.world.item.ItemStack icon() {
            return new net.minecraft.world.item.ItemStack(switch (this) {
                case WINGS -> net.minecraft.world.item.Items.ELYTRA;
                case HAT -> net.minecraft.world.item.Items.GOLDEN_HELMET;
                case BACK -> net.minecraft.world.item.Items.SHIELD;
            });
        }

        public Component label() {
            return Component.translatable("blitziessentials.cosmetics.tab." + name().toLowerCase());
        }
    }

    public static final List<CosmeticItem> ALL;

    static {
        List<CosmeticItem> l = new ArrayList<>();
        // Flügel
        l.add(new CosmeticItem("angel", Category.WINGS, CosmeticModels.WING_ANGEL, 0xF5F5F5, net.minecraft.world.item.Items.FEATHER));
        l.add(new CosmeticItem("demon", Category.WINGS, CosmeticModels.WING_DEMON, 0x5A1010, net.minecraft.world.item.Items.PHANTOM_MEMBRANE));
        l.add(new CosmeticItem("dragon", Category.WINGS, CosmeticModels.WING_DRAGON, 0x2E8B57, net.minecraft.world.item.Items.DRAGON_HEAD));
        l.add(new CosmeticItem("butterfly", Category.WINGS, CosmeticModels.WING_BUTTERFLY, 0xFF8C1A, net.minecraft.world.item.Items.PINK_PETALS));
        l.add(new CosmeticItem("fire", Category.WINGS, CosmeticModels.WING_FIRE, 0xFF5A00, net.minecraft.world.item.Items.BLAZE_POWDER));
        l.add(new CosmeticItem("crystal", Category.WINGS, CosmeticModels.WING_CRYSTAL, 0x7FE3FF, net.minecraft.world.item.Items.AMETHYST_SHARD));
        l.add(new CosmeticItem("electric", Category.WINGS, CosmeticModels.WING_ELECTRIC, 0x66CCFF, net.minecraft.world.item.Items.LIGHTNING_ROD));
        // Kopfbedeckungen
        l.add(new CosmeticItem("samurai_helmet", Category.HAT, CosmeticModels.kabuto(), 0xC0392B, net.minecraft.world.item.Items.NETHERITE_HELMET));
        l.add(new CosmeticItem("crown", Category.HAT, CosmeticModels.HAT_CROWN, 0xF2C23A, net.minecraft.world.item.Items.GOLDEN_HELMET));
        l.add(new CosmeticItem("halo", Category.HAT, CosmeticModels.HAT_HALO, 0xFFF3A0, net.minecraft.world.item.Items.GLOWSTONE_DUST));
        l.add(new CosmeticItem("devil_horns", Category.HAT, CosmeticModels.HAT_HORNS, 0xB01E1E, net.minecraft.world.item.Items.GOAT_HORN));
        l.add(new CosmeticItem("cat_ears", Category.HAT, CosmeticModels.HAT_CAT_EARS, 0x333333, net.minecraft.world.item.Items.STRING));
        l.add(new CosmeticItem("witch_hat", Category.HAT, CosmeticModels.HAT_WITCH, 0x4B2A6B, net.minecraft.world.item.Items.CAULDRON));
        l.add(new CosmeticItem("top_hat", Category.HAT, CosmeticModels.HAT_TOP, 0x222222, net.minecraft.world.item.Items.BLACK_WOOL));
        l.add(new CosmeticItem("viking_helmet", Category.HAT, CosmeticModels.HAT_VIKING, 0x9AA3AD, net.minecraft.world.item.Items.IRON_HELMET));
        l.add(new CosmeticItem("cap", Category.HAT, CosmeticModels.HAT_CAP, 0x2D5DA8, net.minecraft.world.item.Items.LEATHER_HELMET));
        l.add(new CosmeticItem("floating_crystal", Category.HAT, CosmeticModels.HAT_CRYSTAL, 0x9B6BFF, net.minecraft.world.item.Items.END_CRYSTAL));
        // Rücken
        l.add(new CosmeticItem("katana_sheath", Category.BACK, CosmeticModels.katana(), 0xC0392B, net.minecraft.world.item.Items.IRON_SWORD));
        l.add(new CosmeticItem("crossed_swords", Category.BACK, CosmeticModels.BACK_CROSSED, 0x6B4423, net.minecraft.world.item.Items.DIAMOND_SWORD));
        l.add(new CosmeticItem("cape", Category.BACK, CosmeticModels.BACK_CAPE, 0xB01E1E, net.minecraft.world.item.Items.RED_BANNER));
        l.add(new CosmeticItem("backpack", Category.BACK, CosmeticModels.BACK_BACKPACK, 0x8B5A2B, net.minecraft.world.item.Items.BUNDLE));
        l.add(new CosmeticItem("quiver", Category.BACK, CosmeticModels.BACK_QUIVER, 0x7A4A22, net.minecraft.world.item.Items.ARROW));
        l.add(new CosmeticItem("guitar", Category.BACK, CosmeticModels.BACK_GUITAR, 0xC0392B, net.minecraft.world.item.Items.NOTE_BLOCK));
        l.add(new CosmeticItem("jetpack", Category.BACK, CosmeticModels.BACK_JETPACK, 0xB0B7C0, net.minecraft.world.item.Items.FIREWORK_ROCKET));
        l.add(new CosmeticItem("shield", Category.BACK, CosmeticModels.BACK_SHIELD, 0x1F4E8C, net.minecraft.world.item.Items.SHIELD));
        ALL = Collections.unmodifiableList(l);
    }

    public static List<CosmeticItem> of(Category c) {
        return ALL.stream().filter(i -> i.category == c).toList();
    }

    public static CosmeticItem byId(Category c, String id) {
        if (id == null) return null;
        for (CosmeticItem i : ALL) if (i.category == c && i.id.equals(id)) return i;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.cosmetic." + id);
    }
}
