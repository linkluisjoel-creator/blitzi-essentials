package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Liest/schreibt die Cosmetic-Auswahl in der Config (eine Auswahl pro Kategorie). */
public final class CosmeticSelection {
    private CosmeticSelection() {}

    private static BlitziConfig.Cosmetics cfg() {
        return BlitziConfig.get().cosmetics;
    }

    public static CosmeticItem selected(CosmeticItem.Category c) {
        return CosmeticItem.byId(c, switch (c) {
            case WINGS -> cfg().wings;
            case HAT -> cfg().hat;
            case BACK -> cfg().back;
        });
    }

    public static int color(CosmeticItem.Category c) {
        return switch (c) {
            case WINGS -> cfg().wingsColor;
            case HAT -> cfg().hatColor;
            case BACK -> cfg().backColor;
        };
    }

    public static void setColor(CosmeticItem.Category c, int rgb) {
        switch (c) {
            case WINGS -> cfg().wingsColor = rgb;
            case HAT -> cfg().hatColor = rgb;
            case BACK -> cfg().backColor = rgb;
        }
        BlitziConfig.save();
    }

    /** Auswählen (null = nichts). Setzt die Farbe auf die Startfarbe des Gegenstands. */
    public static void select(CosmeticItem.Category c, CosmeticItem item) {
        String id = item == null ? "" : item.id();
        switch (c) {
            case WINGS -> cfg().wings = id;
            case HAT -> cfg().hat = id;
            case BACK -> cfg().back = id;
        }
        if (item != null) setColor(c, item.defaultColor());
        BlitziConfig.save();
    }

    /** Flügel ausblenden? (Elytra angezogen und Option an) */
    public static boolean hideWings(ItemStack chest) {
        return cfg().hideWingsWithElytra && chest != null && chest.has(DataComponents.GLIDER);
    }

    /** Kopfbedeckung ausblenden? (Helm auf und Option an) */
    public static boolean hideHat(ItemStack head) {
        return cfg().hideHatWithHelmet && head != null && !head.isEmpty();
    }
}
