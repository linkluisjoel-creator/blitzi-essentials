package de.blitzi.blitziessentials.core;

import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.itemdisplay.ItemDisplayFeature;
import de.blitzi.blitziessentials.kits.KitsFeature;
import de.blitzi.blitziessentials.settings.SettingsFeature;
import de.blitzi.blitziessentials.slotlock.SlotLockFeature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Verwaltet alle Funktionen der Mod. Die Reihenfolge hier = Reihenfolge der Kacheln im Hauptmenü.
 */
public final class FeatureManager {
    private FeatureManager() {}

    private static final List<BlitziFeature> FEATURES = new ArrayList<>();

    /** ===> HIER NEUE FUNKTIONEN EINTRAGEN <=== */
    public static void registerAll() {
        register(new SlotLockFeature());
        register(new de.blitzi.blitziessentials.emotes.EmotesFeature());
        register(new ItemDisplayFeature());
        register(new de.blitzi.blitziessentials.zoom.ZoomFeature());
        register(new de.blitzi.blitziessentials.hitcolor.HitColorFeature());
        register(new de.blitzi.blitziessentials.hitsounds.HitSoundsFeature());
        register(new de.blitzi.blitziessentials.antielytra.AntiElytraFeature());
        register(new de.blitzi.blitziessentials.invis.InvisItemsFeature());
        register(new de.blitzi.blitziessentials.nametag.NametagFeature());
        register(new de.blitzi.blitziessentials.invsee.InvseeFeature());
        register(new de.blitzi.blitziessentials.hud.HudFeature());
        register(new de.blitzi.blitziessentials.sky.SkyFeature());
        register(new de.blitzi.blitziessentials.fullbright.FullbrightFeature());
        register(new de.blitzi.blitziessentials.colors.ColorsFeature());
        register(new KitsFeature());
        register(new de.blitzi.blitziessentials.effects.EffectsFeature());
        register(new de.blitzi.blitziessentials.companions.CompanionsFeature());
        register(new de.blitzi.blitziessentials.cosmetics.CosmeticsFeature());
        register(new SettingsFeature()); // Einstellungen immer als letzte Kachel
    }

    public static void register(BlitziFeature feature) {
        FEATURES.add(feature);
    }

    /** Startet alle registrierten Funktionen. Fehler in einer Funktion stoppen die anderen nicht. */
    public static void initAll() {
        for (BlitziFeature feature : FEATURES) {
            try {
                feature.init();
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("Funktion '{}' konnte nicht gestartet werden", feature.id(), e);
            }
        }
    }

    public static List<BlitziFeature> all() {
        return Collections.unmodifiableList(FEATURES);
    }
}
