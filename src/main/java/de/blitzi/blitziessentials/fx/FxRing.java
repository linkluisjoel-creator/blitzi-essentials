package de.blitzi.blitziessentials.fx;

import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** Schockwellen-Ring, der sich auf dem Boden ausbreitet und verblasst. */
public class FxRing implements Fx {
    private final Supplier<Vec3> center;
    private final int duration;
    private final float maxRadius;
    private final float width;
    private final int rgb;
    private int age;

    public FxRing(Supplier<Vec3> center, int durationTicks, float maxRadius, float width, int rgb) {
        this.center = center;
        this.duration = durationTicks;
        this.maxRadius = maxRadius;
        this.width = width;
        this.rgb = rgb;
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float t = Math.min(1f, (age + ctx.partialTick()) / duration);
        float eased = 1f - (1f - t) * (1f - t); // schnell starten, langsam auslaufen
        float radius = maxRadius * eased;
        float alpha = 1f - t;
        FxDraw.ring(ctx, center.get(), radius, width * (1f - t * 0.5f), FxDraw.argb(rgb, alpha));
        // zweiter, hellerer Innenring
        FxDraw.ring(ctx, center.get(), radius * 0.7f, width * 0.4f, FxDraw.argb(0xFFFFFF, alpha * 0.6f));
    }
}
