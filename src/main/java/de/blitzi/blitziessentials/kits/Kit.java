package de.blitzi.blitziessentials.kits;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Ein Inventar-Kit.
 *
 * Slot-Nummern (wie im Spieler-Inventar):
 *   0–8   Hotbar 1–9
 *   9–35  normales Inventar
 *   36    Schuhe, 37 Hose, 38 Brustplatte, 39 Helm
 *   40    Zweithand (Offhand)
 */
public class Kit {
    public static final int SLOT_COUNT = 41;

    public String id = UUID.randomUUID().toString();
    public String name = "Kit";
    public long created = System.currentTimeMillis();
    /** Nur belegte Slots werden gespeichert. */
    public Map<Integer, KitItem> slots = new TreeMap<>();

    public Kit copyWithNewId() {
        Kit k = new Kit();
        k.name = name;
        slots.forEach((slot, item) -> k.slots.put(slot, item.copy()));
        return k;
    }
}
