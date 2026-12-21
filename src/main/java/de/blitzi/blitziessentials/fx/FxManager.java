package de.blitzi.blitziessentials.fx;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Verwaltet alle laufenden Welt-Effekte und zusätzliche "Welt-Zeichner" (z. B. Begleiter).
 */
public final class FxManager {
    private FxManager() {}

    private static final List<Fx> ACTIVE = new ArrayList<>();
    /** Effekte, die während eines Ticks dazukommen (z. B. ein Effekt startet einen weiteren) – erst danach übernehmen. */
    private static final List<Fx> PENDING = new ArrayList<>();
    private static boolean ticking;
    /** Weitere Zeichner, die jedes Bild in der Welt zeichnen wollen (z. B. Begleiter). */
    private static final List<Consumer<FxContext>> WORLD_RENDERERS = new ArrayList<>();
    private static ClientLevel lastLevel;
    private static boolean initialized;

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick(mc));
        WorldRenderEvents.AFTER_ENTITIES.register(FxManager::render);
    }

    public static void add(Fx fx) {
        if (ticking) PENDING.add(fx);
        else ACTIVE.add(fx);
    }

    /** Anzahl laufender Effekte (für Tests/Debug). */
    public static int activeCount() {
        return ACTIVE.size();
    }

    public static void addWorldRenderer(Consumer<FxContext> renderer) {
        WORLD_RENDERERS.add(renderer);
    }

    private static void tick(Minecraft mc) {
        if (mc.level != lastLevel) {
            // Welt gewechselt → alte Effekte entfernen
            ACTIVE.clear();
            PENDING.clear();
            lastLevel = mc.level;
        }
        if (mc.level == null || mc.isPaused()) return;
        ticking = true;
        try {
            Iterator<Fx> it = ACTIVE.iterator();
            while (it.hasNext()) {
                if (!it.next().tick()) it.remove();
            }
        } finally {
            ticking = false;
        }
        ACTIVE.addAll(PENDING);
        PENDING.clear();
    }

    private static void render(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        FxContext fx = new FxContext(ctx.matrices(), ctx.commandQueue(), ctx.worldState().cameraRenderState,
                mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), mc.level);
        for (Consumer<FxContext> r : WORLD_RENDERERS) r.accept(fx);
        for (Fx f : ACTIVE) f.render(fx);
    }
}
