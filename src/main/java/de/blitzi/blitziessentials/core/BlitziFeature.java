package de.blitzi.blitziessentials.core;

/**
 * Eine Funktion ("Feature") von Blitzi Essentials, z. B. Slot Lock, Item-Darstellung, Kits.
 *
 * So kommt eine neue Funktion dazu (z. B. Effekte, Begleiter, Cosmetics, Key-System, Auto-Update):
 *   1. Klasse anlegen, die dieses Interface implementiert.
 *   2. In {@link FeatureManager#registerAll()} eintragen.
 *   3. In init() Kacheln (MenuRegistry), Events und Daten einrichten.
 */
public interface BlitziFeature {

    /** Eindeutige ID, z. B. "slot_lock". */
    String id();

    /** Wird einmal beim Start (nach dem Laden der Config) aufgerufen. */
    void init();
}
