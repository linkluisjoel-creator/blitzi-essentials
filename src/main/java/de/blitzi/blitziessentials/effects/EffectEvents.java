package de.blitzi.blitziessentials.effects;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Einfache Ereignisse, auf die andere Teile der Mod reagieren können
 * (z. B. der Begleiter jubelt bei einem Kill oder zieht beim Totem-Pop das Katana).
 */
public final class EffectEvents {
    private EffectEvents() {}

    private static final List<Consumer<Player>> KILL = new ArrayList<>();
    private static final List<Consumer<Entity>> TOTEM = new ArrayList<>();

    /** Wird aufgerufen, wenn ein Spieler stirbt, den ich zuletzt getroffen habe. */
    public static void onKill(Consumer<Player> listener) {
        KILL.add(listener);
    }

    /** Wird bei jedem Totem-Pop aufgerufen (ich oder andere). */
    public static void onTotem(Consumer<Entity> listener) {
        TOTEM.add(listener);
    }

    static void fireKill(Player victim) {
        for (Consumer<Player> l : KILL) l.accept(victim);
    }

    static void fireTotem(Entity entity) {
        for (Consumer<Entity> l : TOTEM) l.accept(entity);
    }
}
