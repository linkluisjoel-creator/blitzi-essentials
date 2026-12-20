package de.blitzi.blitziessentials.fx;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Optischer Blitzschlag (nur Grafik, kein echter Blitz). Flackert und wechselt seine Form. */
public class FxLightning implements Fx {
    private final Vec3 base;
    private final int rgb;
    private final int duration;
    private final RandomSource random = RandomSource.create();
    private Vec3[] points;
    private int age;

    public FxLightning(Vec3 base, int rgb, int durationTicks) {
        this.base = base;
        this.rgb = rgb;
        this.duration = durationTicks;
        this.points = FxDraw.boltPoints(random, 30, 12);
    }

    @Override
    public boolean tick() {
        if (age % 3 == 0) points = FxDraw.boltPoints(random, 30, 12); // Form wechseln → Flackern
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float alpha = 1f - (float) age / duration;
        FxDraw.bolt(ctx, base, points, 0.35f, FxDraw.argb(rgb, alpha * 0.6f)); // farbiger Schein
        FxDraw.bolt(ctx, base, points, 0.1f, FxDraw.argb(0xFFFFFF, alpha));    // heller Kern
    }
}
