package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Bodenriss: dunkle, gezackte Linien, die vom Einschlag nach außen laufen und verblassen. */
public class FxCrack implements Fx {
    private final Vec3 center;
    private final int rgb;
    private final List<float[]> segments = new ArrayList<>(); // x0,z0,x1,z1,breite
    private final int duration = 60;
    private int age;

    public FxCrack(Vec3 center, int rgb, float radius) {
        this.center = center;
        this.rgb = rgb;
        RandomSource r = RandomSource.create();
        int rays = 7 + r.nextInt(4);
        for (int i = 0; i < rays; i++) {
            double angle = Math.PI * 2 * i / rays + r.nextDouble() * 0.4;
            float x = 0, z = 0;
            float w = 0.12f;
            int steps = 4 + r.nextInt(3);
            for (int s = 0; s < steps; s++) {
                angle += (r.nextDouble() - 0.5) * 0.8;
                float len = radius / steps * (0.7f + r.nextFloat() * 0.6f);
                float nx = x + (float) Math.cos(angle) * len, nz = z + (float) Math.sin(angle) * len;
                segments.add(new float[]{x, z, nx, nz, w});
                x = nx;
                z = nz;
                w *= 0.75f;
            }
        }
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float grow = Math.min(1f, (age + ctx.partialTick()) / 5f);  // Riss wächst schnell auf
        float alpha = age < duration - 20 ? 1f : (duration - age) / 20f;
        int dark = FxDraw.argb(0x1A1A1A, alpha * 0.85f);
        int glow = FxDraw.argb(rgb, alpha * 0.8f);
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(center);
        int light = FxDraw.lightAt(ctx, center.add(0, 0.5, 0));
        ctx.collector().submitCustomGeometry(pose, RenderTypes.entityTranslucent(de.blitzi.blitziessentials.render.VoxelModel.WHITE), (p, vc) -> {
            for (float[] s : segments) segTextured(vc, p, s, grow, dark, light);
        });
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            for (float[] s : segments) seg(vc, p, s, grow, 0.35f, glow, 0.035f);
        });
        pose.popPose();
    }

    /** Dunkler Riss mit vollem Vertex-Format (Textur, Licht, Normale). */
    private static void segTextured(com.mojang.blaze3d.vertex.VertexConsumer vc, PoseStack.Pose p, float[] s, float grow, int color, int light) {
        float x0 = s[0] * grow, z0 = s[1] * grow, x1 = s[2] * grow, z1 = s[3] * grow;
        float dx = x1 - x0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        if (len < 1e-4) return;
        float nx = -dz / len * s[4], nz = dx / len * s[4];
        float y = 0.03f;
        float[][] v = {{x0 - nx, z0 - nz}, {x0 + nx, z0 + nz}, {x1 + nx, z1 + nz}, {x1 - nx, z1 - nz}};
        // Oberseite (gegen den Uhrzeigersinn von oben gesehen) und Unterseite
        int[][] orders = {{0, 1, 2, 3}, {3, 2, 1, 0}};
        for (int[] order : orders) {
            for (int i : order) {
                vc.addVertex(p, v[i][0], y, v[i][1]).setColor(color).setUv(0.5f, 0.5f)
                        .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
            }
        }
    }

    private static void seg(com.mojang.blaze3d.vertex.VertexConsumer vc, PoseStack.Pose p, float[] s, float grow, float widthFactor, int color, float y) {
        float x0 = s[0] * grow, z0 = s[1] * grow, x1 = s[2] * grow, z1 = s[3] * grow;
        float dx = x1 - x0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dz * dz);
        if (len < 1e-4) return;
        float w = s[4] * widthFactor;
        float nx = -dz / len * w, nz = dx / len * w;
        vc.addVertex(p, x0 - nx, y, z0 - nz).setColor(color);
        vc.addVertex(p, x0 + nx, y, z0 + nz).setColor(color);
        vc.addVertex(p, x1 + nx, y, z1 + nz).setColor(color);
        vc.addVertex(p, x1 - nx, y, z1 - nz).setColor(color);
        vc.addVertex(p, x1 - nx, y, z1 - nz).setColor(color);
        vc.addVertex(p, x1 + nx, y, z1 + nz).setColor(color);
        vc.addVertex(p, x0 + nx, y, z0 + nz).setColor(color);
        vc.addVertex(p, x0 - nx, y, z0 - nz).setColor(color);
    }
}
