package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.regex.Pattern;

/**
 * Erkennt echte Spieler – im Gegensatz zu Bots, NPCs und Hitboxen (z. B. Duell-Warteschlangen in Lobbys).
 * Ein echter Spieler ist ein Spieler-Wesen, das in der Tab-Liste steht, einen gültigen Namen hat
 * und keine NPC-UUID (Version 2, wie bei Citizens) benutzt.
 */
public final class RealPlayers {
    private RealPlayers() {}

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    /** Sollen Effekte für dieses Ziel kommen? (Einstellung "Nur bei echten Spielern") */
    public static boolean allowsEffects(Entity target) {
        if (!BlitziConfig.get().effects.realPlayersOnly) return true;
        return isReal(target);
    }

    public static boolean isReal(Entity e) {
        if (!(e instanceof Player p)) return false;
        Minecraft mc = Minecraft.getInstance();
        if (p == mc.player) return true;
        if (p.getUUID().version() == 2) return false;
        String name = p.getGameProfile().name();
        if (name == null || !NAME.matcher(name).matches()) return false;
        if (mc.getConnection() == null) return false;
        PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
        // NPCs stehen meist gar nicht oder nur ohne Spielmodus in der Tab-Liste
        return info != null && info.getGameMode() != null;
    }
}
