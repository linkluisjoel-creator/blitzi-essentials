package de.blitzi.blitziessentials.hub;

import de.blitzi.blitziessentials.slotlock.SlotLockScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Liste aller Kategorien im Hauptmenü.
 *
 * ===> HIER NEUE FUNKTIONEN EINTRAGEN! <===
 *
 * So fügst du ein neues Untermenü hinzu:
 *   1. Neue Screen-Klasse anlegen, die von BlitziScreen erbt
 *      (Vorlage: slotlock/SlotLockScreen.java).
 *   2. In registerDefaults() eine Zeile register(new HubCategory(...)) ergänzen.
 *   3. Texte in de_de.json und en_us.json eintragen.
 * Fertig – der Button erscheint automatisch im Hauptmenü.
 */
public final class HubCategories {
    private HubCategories() {}

    private static final List<HubCategory> CATEGORIES = new ArrayList<>();

    /** Fügt eine Kategorie hinzu (Reihenfolge = Reihenfolge im Menü). */
    public static void register(HubCategory category) {
        CATEGORIES.add(category);
    }

    /** Alle registrierten Kategorien (nur lesend). */
    public static List<HubCategory> all() {
        return Collections.unmodifiableList(CATEGORIES);
    }

    /** Wird einmal beim Start der Mod aufgerufen. */
    public static void registerDefaults() {
        CATEGORIES.clear();

        // --- Slot Lock ---
        register(new HubCategory(
                "slot_lock",
                Component.translatable("blitziessentials.category.slot_lock"),
                Component.translatable("blitziessentials.category.slot_lock.desc"),
                () -> new ItemStack(Items.ELYTRA),
                SlotLockScreen::new));

        // --- Beispiel für eine weitere Funktion (einfach einkommentieren & anpassen) ---
        // register(new HubCategory(
        //         "my_feature",
        //         Component.translatable("blitziessentials.category.my_feature"),
        //         Component.translatable("blitziessentials.category.my_feature.desc"),
        //         () -> new ItemStack(Items.COMPASS),
        //         MyFeatureScreen::new));
    }
}
