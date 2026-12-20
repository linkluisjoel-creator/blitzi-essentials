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
 */
public record CosmeticItem(String id, Category category, VoxelModel model, int defaultColor) {

    public enum Category {
        WINGS, HAT, BACK;

        public Component label() {
            return Component.translatable("blitziessentials.cosmetics.tab." + name().toLowerCase());
        }
    }

    public static final List<CosmeticItem> ALL;

    static {
        List<CosmeticItem> l = new ArrayList<>();
        // Flügel
        l.add(new CosmeticItem("angel", Category.WINGS, CosmeticModels.WING_ANGEL, 0xF5F5F5));
        l.add(new CosmeticItem("demon", Category.WINGS, CosmeticModels.WING_DEMON, 0x5A1010));
        l.add(new CosmeticItem("dragon", Category.WINGS, CosmeticModels.WING_DRAGON, 0x2E8B57));
        l.add(new CosmeticItem("butterfly", Category.WINGS, CosmeticModels.WING_BUTTERFLY, 0xFF8C1A));
        l.add(new CosmeticItem("fire", Category.WINGS, CosmeticModels.WING_FIRE, 0xFF5A00));
        l.add(new CosmeticItem("crystal", Category.WINGS, CosmeticModels.WING_CRYSTAL, 0x7FE3FF));
        l.add(new CosmeticItem("electric", Category.WINGS, CosmeticModels.WING_ELECTRIC, 0x66CCFF));
        // Kopfbedeckungen
        l.add(new CosmeticItem("samurai_helmet", Category.HAT, CosmeticModels.kabuto(), 0xC0392B));
        l.add(new CosmeticItem("crown", Category.HAT, CosmeticModels.HAT_CROWN, 0xF2C23A));
        l.add(new CosmeticItem("halo", Category.HAT, CosmeticModels.HAT_HALO, 0xFFF3A0));
        l.add(new CosmeticItem("devil_horns", Category.HAT, CosmeticModels.HAT_HORNS, 0xB01E1E));
        l.add(new CosmeticItem("cat_ears", Category.HAT, CosmeticModels.HAT_CAT_EARS, 0x333333));
        l.add(new CosmeticItem("witch_hat", Category.HAT, CosmeticModels.HAT_WITCH, 0x4B2A6B));
        l.add(new CosmeticItem("top_hat", Category.HAT, CosmeticModels.HAT_TOP, 0x222222));
        l.add(new CosmeticItem("viking_helmet", Category.HAT, CosmeticModels.HAT_VIKING, 0x9AA3AD));
        l.add(new CosmeticItem("cap", Category.HAT, CosmeticModels.HAT_CAP, 0x2D5DA8));
        l.add(new CosmeticItem("floating_crystal", Category.HAT, CosmeticModels.HAT_CRYSTAL, 0x9B6BFF));
        // Rücken
        l.add(new CosmeticItem("katana_sheath", Category.BACK, CosmeticModels.katana(), 0xC0392B));
        l.add(new CosmeticItem("crossed_swords", Category.BACK, CosmeticModels.BACK_CROSSED, 0x6B4423));
        l.add(new CosmeticItem("cape", Category.BACK, CosmeticModels.BACK_CAPE, 0xB01E1E));
        l.add(new CosmeticItem("backpack", Category.BACK, CosmeticModels.BACK_BACKPACK, 0x8B5A2B));
        l.add(new CosmeticItem("quiver", Category.BACK, CosmeticModels.BACK_QUIVER, 0x7A4A22));
        l.add(new CosmeticItem("guitar", Category.BACK, CosmeticModels.BACK_GUITAR, 0xC0392B));
        l.add(new CosmeticItem("jetpack", Category.BACK, CosmeticModels.BACK_JETPACK, 0xB0B7C0));
        l.add(new CosmeticItem("shield", Category.BACK, CosmeticModels.BACK_SHIELD, 0x1F4E8C));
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
