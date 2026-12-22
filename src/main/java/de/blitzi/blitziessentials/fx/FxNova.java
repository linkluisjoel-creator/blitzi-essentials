package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Supernova: ein heller Kern, aus dem sich drehende Lichtstrahlen schießen,
 * dazu eine Lichtkugel-Hülle, die sich ausdehnt und verblasst.
 */
public class FxNova implements Fx {
    private final Vec3 center;
    private final int rgb;
    private final int duration;
    private final float[] rays;
    private int age;

    public FxNova(Vec3 center, int rgb, int durationTicks) {
        this.center = center;
        this.rgb = rgb;
        this.duration = durationTicks;
        rays = new float[18];
        for (int i = 0; i < rays.length; i++) rays[i] = 0.6f + (float) Math.random() * 0.8f;
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float t = (age + ctx.partialTick()) / duration;
        float out = 1f - (1f - t) * (1f - t) * (1f - t);      // schnell raus, weich auslaufen
        float alpha = t < 0.15f ? t / 0.15f : 1f - (t - 0.15f) / 0.85f;
        int light = FxBlackHole.lighten(rgb, 0.6f);
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(center);
        ctx.faceCamera();
        pose.mulPose(Axis.ZP.rotationDegrees(t * 70f));
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            // Strahlen
            for (int i = 0; i < rays.length; i++) {
                float a = (float) (Math.PI * 2 * i / rays.length);
                float len = (0.6f + 3.2f * out) * rays[i];
                float w = 0.09f * (1f - t * 0.6f);
                float c = (float) Math.cos(a), s = (float) Math.sin(a);
                int c0 = FxDraw.argb(0xFFFFFF, alpha), c1 = FxDraw.argb(rgb, 0f);
                vc.addVertex(p, -s * w, c * w, 0).setColor(c0);
                vc.addVertex(p, s * w, -c * w, 0).setColor(c0);
                vc.addVertex(p, c * len, s * len, 0).setColor(c1);
                vc.addVertex(p, c * len, s * len, 0).setColor(c1);
            }
            // Kern und Hülle
            int seg = 40;
            float core = 0.35f * (1f - t) + 0.05f, shell = 0.4f + 2.6f * out;
            for (int i = 0; i < seg; i++) {
                float a0 = (float) (Math.PI * 2 * i / seg), a1 = (float) (Math.PI * 2 * (i + 1) / seg);
                float c = (float) Math.cos(a0), s = (float) Math.sin(a0), cc = (float) Math.cos(a1), ss = (float) Math.sin(a1);
                int w = FxDraw.argb(0xFFFFFF, alpha), g = FxDraw.argb(light, 0f);
                vc.addVertex(p, 0, 0, 0).setColor(w);
                vc.addVertex(p, c * core * 2.2f, s * core * 2.2f, 0).setColor(g);
                vc.addVertex(p, cc * core * 2.2f, ss * core * 2.2f, 0).setColor(g);
                vc.addVertex(p, 0, 0, 0).setColor(w);
                // Hülle: dünner Lichtring mit weichen Kanten
                int e = FxDraw.argb(light, alpha * 0.7f), z = FxDraw.argb(rgb, 0f);
                float r0 = shell * 0.86f, r1 = shell, r2 = shell * 1.06f;
                vc.addVertex(p, c * r0, s * r0, 0).setColor(z);
                vc.addVertex(p, c * r1, s * r1, 0).setColor(e);
                vc.addVertex(p, cc * r1, ss * r1, 0).setColor(e);
                vc.addVertex(p, cc * r0, ss * r0, 0).setColor(z);
                vc.addVertex(p, c * r1, s * r1, 0).setColor(e);
                vc.addVertex(p, c * r2, s * r2, 0).setColor(z);
                vc.addVertex(p, cc * r2, ss * r2, 0).setColor(z);
                vc.addVertex(p, cc * r1, ss * r1, 0).setColor(e);
            }
        });
        pose.popPose();
    }
}
