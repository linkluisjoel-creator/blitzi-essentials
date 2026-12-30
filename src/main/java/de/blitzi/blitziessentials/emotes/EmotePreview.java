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

import java.util.Optional;

/**
 * Live-Vorschau eines Emotes in Menüs: eine Spieler-Puppe mit dem Skin von Blitzi0702
 * macht das Emote in Dauerschleife vor.
 */
public final class EmotePreview {
    private EmotePreview() {}

    @Nullable private static Mannequin puppet;
    @Nullable private static Emote emote;
    private static long start;
    private static long lastTick;

    @Nullable
    private static Mannequin puppet() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        if (puppet == null || puppet.level() != mc.level) {
            puppet = EntityType.MANNEQUIN.create(mc.level, EntitySpawnReason.LOAD);
            if (puppet == null) return null;
            puppet.getEntityData().set(MannequinAccessor.blitzi$profile(), ResolvableProfile.createUnresolved(Species.SKIN_NAME));
            puppet.getEntityData().set(MannequinAccessor.blitzi$description(), Optional.empty());
            puppet.setNoGravity(true);
        }
        return puppet;
    }

    /** Ist das die Vorschau-Puppe? Dann Zeit der Vorschau, sonst -1. */
    static float timeFor(int entityId) {
        if (puppet == null || emote == null || puppet.getId() != entityId) return -1;
        float t = (System.nanoTime() - start) / 1_000_000_000f;
        float loop = emote.seconds() > 0 ? emote.seconds() + 0.6f : 6f;
        return t % loop;
    }

    @Nullable
    static Emote emote() {
        return emote;
    }

    /** Zeichnet die Puppe mit dem Emote in das Rechteck (x0,y0)-(x1,y1). */
    public static void render(GuiGraphics g, int x0, int y0, int x1, int y1, @Nullable Emote e, int mouseX, int mouseY) {
        Mannequin p = puppet();
        if (p == null) return;
        if (e != emote) {
            emote = e;
            start = System.nanoTime();
        }
        // Puppe ab und zu ticken, damit der Skin geladen wird
        long now = System.currentTimeMillis();
        if (now - lastTick > 50) {
            lastTick = now;
            try {
                var pl = Minecraft.getInstance().player;
                if (pl != null) p.setPos(pl.position());
                p.tick();
            } catch (Throwable ignored) {
                // Vorschau darf nie das Spiel stören
            }
        }
        int size = (int) ((y1 - y0) * 0.36f);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x0, y0, x1, y1, size, 0.0625f, mouseX, mouseY, p);
    }
}
