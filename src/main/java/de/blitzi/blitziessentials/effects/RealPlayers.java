package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.regex.Pattern;

/**
 * Erkennt echte Spieler – im Gegensatz zu Bots, NPCs und Hitboxen (z. B. Duell-Warteschlangen in Lobbys).
 * Ein echter Spieler ist ein Spieler-Wesen, das sichtbar in der Tab-Liste steht, einen gültigen Namen hat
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
        // NPCs/Bots stehen meist gar nicht oder nur unsichtbar in der Tab-Liste:
        // echte Spieler müssen SICHTBAR in der Tab-Liste stehen
        if (info == null || info.getGameMode() == null) return false;
        if (!mc.getConnection().getListedOnlinePlayers().contains(info)) return false;
        // Bots/NPCs tragen oft denselben Namen wie ein anderer Eintrag (z. B. Kopie des eigenen Skins)
        if (p.getUUID().equals(mc.player.getUUID())) return false;
        return true;
    }
}
