package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.companions.Species;
import de.blitzi.blitziessentials.mixin.MannequinAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Live-Vorschau von Emotes in Menüs: Spieler-Puppen mit dem Skin von Blitzi0702 machen die Emotes
 * in Dauerschleife vor. Jeder Platz (z. B. jedes Feld im Emote-Rad) hat seine eigene Puppe,
 * damit mehrere Emotes gleichzeitig laufen können.
 */
public final class EmotePreview {
    private EmotePreview() {}

    private static final class Slot {
        Mannequin puppet;
        Emote emote;
        long start;
    }

    private static final Map<Integer, Slot> SLOTS = new HashMap<>();     // Platz -> Puppe
    private static final Map<Integer, Slot> BY_ENTITY = new HashMap<>(); // Entity-ID -> Puppe
    private static long lastTick;

    @Nullable
    private static Slot slot(int index) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        Slot s = SLOTS.get(index);
        if (s == null || s.puppet.level() != mc.level) {
            Mannequin p = EntityType.MANNEQUIN.create(mc.level, EntitySpawnReason.LOAD);
            if (p == null) return null;
            p.getEntityData().set(MannequinAccessor.blitzi$profile(), ResolvableProfile.createUnresolved(Species.SKIN_NAME));
            p.getEntityData().set(MannequinAccessor.blitzi$description(), Optional.empty());
            p.setNoGravity(true);
            if (s != null) BY_ENTITY.remove(s.puppet.getId());
            s = new Slot();
            s.puppet = p;
            SLOTS.put(index, s);
            BY_ENTITY.put(p.getId(), s);
        }
        return s;
    }

    /** Ist das eine Vorschau-Puppe? Dann ihr Emote, sonst null. */
    @Nullable
    static Emote emoteFor(int entityId) {
        Slot s = BY_ENTITY.get(entityId);
        return s != null ? s.emote : null;
    }

    /** Zeit der Vorschau-Puppe in Sekunden (läuft in Schleife), -1 = keine Puppe. */
    static float timeFor(int entityId) {
        Slot s = BY_ENTITY.get(entityId);
        if (s == null || s.emote == null) return -1;
        float t = (System.nanoTime() - s.start) / 1_000_000_000f;
        float loop = s.emote.seconds() > 0 ? s.emote.seconds() + 0.5f : 4f;
        return t % loop;
    }

    /** Große Vorschau (Platz 100). */
    public static void render(GuiGraphics g, int x0, int y0, int x1, int y1, @Nullable Emote e, int mouseX, int mouseY) {
        render(g, 100, x0, y0, x1, y1, e, mouseX, mouseY);
    }

    /**
     * Zeichnet die Puppe von Platz "index" mit dem Emote in das Rechteck (x0,y0)-(x1,y1).
     * mouseX/mouseY: die Figur schaut zur Maus (Mitte übergeben = gerade nach vorne).
     */
    public static void render(GuiGraphics g, int index, int x0, int y0, int x1, int y1, @Nullable Emote e, int mouseX, int mouseY) {
        Slot s = slot(index);
        if (s == null) return;
        if (e != s.emote) {
            s.emote = e;
            s.start = System.nanoTime();
        }
        // Puppen ab und zu ticken, damit der Skin geladen wird
        long now = System.currentTimeMillis();
        if (now - lastTick > 50) {
            lastTick = now;
            var pl = Minecraft.getInstance().player;
            for (Slot o : SLOTS.values()) {
                try {
                    if (pl != null) o.puppet.setPos(pl.position());
                    o.puppet.tick();
                } catch (Throwable ignored) {
                    // Vorschau darf nie das Spiel stören
                }
            }
        }
        int size = (int) ((y1 - y0) * 0.43f);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, size, 0.0625f, mouseX, mouseY, s.puppet);
    }
}
