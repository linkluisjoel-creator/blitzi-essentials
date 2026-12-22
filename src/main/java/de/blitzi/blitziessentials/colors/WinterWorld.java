package de.blitzi.blitziessentials.colors;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Winterwelt (Design "Winter"): Gras wird zu Schnee, Blätter bereift, und um mich herum rieselt Schnee.
 * Nur bei mir sichtbar – die echte Welt ändert sich nicht.
 */
public final class WinterWorld {
    private WinterWorld() {}

    /** Farbe für Gras (graue Gras-Textur × fast Weiß = Schnee). */
    public static final int SNOW = 0xEEF4F8;
    /** Farbe für Blätter: helles, bläuliches Weiß (Raureif). */
    public static final int FROST = 0xE4EEF4;

    private static final RandomSource RANDOM = RandomSource.create();
    private static boolean lastActive;

    public static boolean active() {
        BlitziConfig.Colors c = BlitziConfig.get().colors;
        return c.enabled && c.snowWorld && LicenseManager.unlocked();
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(WinterWorld::tick);
    }

    private static void tick(Minecraft mc) {
        boolean now = mc.level != null && active();
        if (now != lastActive) {
            lastActive = now;
            // Gras-/Blattfarben werden beim Bauen der Chunks berechnet → alles neu zeichnen
            if (mc.level != null) mc.levelRenderer.allChanged();
        }
        if (!now || mc.isPaused()) return;
        LocalPlayer p = mc.player;
        if (p == null) return;
        // Schneefall um mich herum (nur unter freiem Himmel)
        for (int i = 0; i < 6; i++) {
            double x = p.getX() + (RANDOM.nextDouble() - 0.5) * 24;
            double z = p.getZ() + (RANDOM.nextDouble() - 0.5) * 24;
            int ground = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
            double y = Math.max(ground, p.getY()) + 4 + RANDOM.nextDouble() * 8;
            if (ground > p.getY() + 12) continue; // unter einem Dach / in Höhlen kein Schnee
            mc.level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, (RANDOM.nextDouble() - 0.5) * 0.02, -0.06 - RANDOM.nextDouble() * 0.04, (RANDOM.nextDouble() - 0.5) * 0.02);
        }
    }

    /** Grasblock, Podsol und Myzel als verschneite Variante (echte Schnee-Textur oben und an den Seiten). */
    public static net.minecraft.world.level.block.state.BlockState snowy(net.minecraft.world.level.block.state.BlockState state) {
        if (state.hasProperty(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY) && !state.getValue(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY)) {
            return state.setValue(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY, true);
        }
        return state;
    }

    /** Wird beim Ändern im Menü aufgerufen, damit die Welt sofort neu gezeichnet wird. */
    public static void refresh() {
        Minecraft mc = Minecraft.getInstance();
        lastActive = active();
        if (mc.level != null) mc.levelRenderer.allChanged();
    }
}
