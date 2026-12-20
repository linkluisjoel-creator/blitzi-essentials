package de.blitzi.blitziessentials.fx;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Pixel-Zerfall: viele kleine Würfel fliegen auseinander, fallen und schrumpfen. */
public class FxCubes implements Fx {
    private static final class Cube {
        Vec3 pos, prev, vel;
        float rotX, rotY, spinX, spinY, size;
        int color;
    }

    private final List<Cube> cubes = new ArrayList<>();
    private final int duration;
    private int age;

    /**
     * @param origin Fußposition des "Körpers"
     * @param colors Farben, aus denen zufällig gewählt wird (0xRRGGBB)
     */
    public FxCubes(Vec3 origin, int count, int[] colors, int durationTicks) {
        this.duration = durationTicks;
        RandomSource r = RandomSource.create();
        for (int i = 0; i < count; i++) {
            Cube c = new Cube();
            // Startpunkt innerhalb eines spielergroßen Quaders (0.6 × 1.8 × 0.6)
            c.pos = origin.add((r.nextDouble() - 0.5) * 0.6, r.nextDouble() * 1.8, (r.nextDouble() - 0.5) * 0.6);
            c.prev = c.pos;
            Vec3 out = c.pos.subtract(origin.add(0, 0.9, 0)).normalize();
            c.vel = out.scale(0.08 + r.nextDouble() * 0.12).add(0, 0.12 + r.nextDouble() * 0.15, 0);
            c.size = 0.08f + r.nextFloat() * 0.1f;
            c.spinX = (r.nextFloat() - 0.5f) * 40;
            c.spinY = (r.nextFloat() - 0.5f) * 40;
            c.color = colors[r.nextInt(colors.length)];
            cubes.add(c);
        }
    }

    @Override
    public boolean tick() {
        for (Cube c : cubes) {
            c.prev = c.pos;
            c.pos = c.pos.add(c.vel);
            c.vel = c.vel.scale(0.92).add(0, -0.035, 0); // Luftwiderstand + Schwerkraft
            c.rotX += c.spinX;
            c.rotY += c.spinY;
        }
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float t = (age + ctx.partialTick()) / duration;
        float shrink = 1f - t * t;
        float alpha = t < 0.8f ? 1f : (1f - t) / 0.2f;
        for (Cube c : cubes) {
            Vec3 p = c.prev.lerp(c.pos, ctx.partialTick());
            FxDraw.cube(ctx, p, c.size * shrink, c.rotX, c.rotY, FxDraw.argb(c.color, alpha), false, FxDraw.lightAt(ctx, p));
        }
    }
}
