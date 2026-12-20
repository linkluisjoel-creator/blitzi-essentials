package de.blitzi.blitziessentials.effects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Merkt sich, welche Spieler ich zuletzt getroffen habe, und erkennt, wenn einer davon stirbt.
 * Erkennung: Todes-Ereignis vom Server (Entity-Event 3) oder Lebenspunkte auf 0.
 */
public final class KillTracker {
    private KillTracker() {}

    /** Ein Treffer zählt 10 Sekunden lang als "letzter Treffer". */
    private static final long HIT_WINDOW_MS = 10_000;

    private static final Map<UUID, Long> LAST_HIT = new HashMap<>();
    /** Spieler, deren Tod schon gezählt wurde (bis sie wieder leben). */
    private static final Set<UUID> DEAD = new HashSet<>();

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(KillTracker::tick);
    }

    /** Ich habe ein Wesen angegriffen. */
    public static void onAttack(Entity target) {
        if (target instanceof Player p && p != Minecraft.getInstance().player) {
            LAST_HIT.put(p.getUUID(), System.currentTimeMillis());
        }
    }

    /** Ein Wesen ist gestorben (Entity-Event 3). */
    public static void onDeath(Entity entity) {
        if (entity instanceof Player p) check(p);
    }

    private static void check(Player p) {
        UUID id = p.getUUID();
        Long hit = LAST_HIT.get(id);
        if (hit == null || System.currentTimeMillis() - hit > HIT_WINDOW_MS) return;
        if (!DEAD.add(id)) return; // schon gezählt
        LAST_HIT.remove(id);
        KillEffect.onKill(p);
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null) {
            LAST_HIT.clear();
            DEAD.clear();
            return;
        }
        long now = System.currentTimeMillis();
        LAST_HIT.values().removeIf(t -> now - t > HIT_WINDOW_MS);
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            if (p.isDeadOrDying()) check(p);
        }
        // Wiederbelebte (oder verschwundene) Spieler wieder freigeben
        Iterator<UUID> it = DEAD.iterator();
        while (it.hasNext()) {
            Player p = mc.level.getPlayerByUUID(it.next());
            if (p == null || !p.isDeadOrDying()) it.remove();
        }
    }
}
