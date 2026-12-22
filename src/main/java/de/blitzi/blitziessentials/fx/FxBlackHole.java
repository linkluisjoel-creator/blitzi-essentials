package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/**
 * Schwarzes Loch als echtes 3D-Objekt: eine pechschwarze Kugel (zur Kamera gedreht),
 * ein heller Lichtring an ihrem Rand, ein weicher Schein und eine schräg liegende,
 * sich drehende Akkretionsscheibe. Am Anfang wächst es, am Ende fällt es in sich zusammen.
 */
public class FxBlackHole implements Fx {
    private final Vec3 center;
    private final int rgb;
    private final int duration;
    private final float size;
    private final float tilt;
    private int age;

    /** Ticks zum Aufbauen und zum Zusammenfallen. */
    private static final int GROW = 12, COLLAPSE = 8;

    public FxBlackHole(Vec3 center, int rgb, int durationTicks, float size) {
        this.center = center;
        this.rgb = rgb;
        this.duration = durationTicks;
        this.size = size;
        this.tilt = 70f + (float) (Math.random() * 12);
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    /** Größe 0 … 1: schnell aufbauen (mit kleinem Überschwingen), am Ende zusammenfallen. */
    private float scale(float t) {
        if (t < GROW) {
            float x = t / GROW;
            return 1f + 2.2f * (float) Math.pow(x - 1, 3) + 1.2f * (float) Math.pow(x - 1, 2); // easeOutBack
        }
        if (t > duration - COLLAPSE) {
            float x = (duration - t) / COLLAPSE;
            return Math.max(0f, x * x);
        }
        // leichtes "Atmen"
        return 1f + 0.03f * (float) Math.sin(t * 0.35);
    }

    @Override
    public void render(FxContext ctx) {
        float t = age + ctx.partialTick();
        float s = scale(t) * size;
        if (s <= 0.01f) return;
        float r = 0.55f * s;                         // Radius der schwarzen Kugel
        float spin = t * 9f;                         // Drehung der Scheibe (Grad)
        int light = lighten(rgb, 0.55f);

        PoseStack pose = ctx.pose();

        // 1) Akkretionsscheibe komplett (der hintere Teil wird gleich von der Kugel verdeckt)
        disk(ctx, r, spin, light, null);
        // 2) zur Kamera gedreht: Schein, Lichtring, schwarze Kugel
        pose.pushPose();
        ctx.translateTo(center);
        ctx.faceCamera();
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            int seg = 48;
            for (int i = 0; i < seg; i++) {
                float a0 = (float) (Math.PI * 2 * i / seg), a1 = (float) (Math.PI * 2 * (i + 1) / seg);
                flat(vc, p, a0, a1, r * 0.98f, r * 1.12f, FxDraw.argb(0xFFFFFF, 0.95f), FxDraw.argb(light, 0.8f));  // Lichtring
                flat(vc, p, a0, a1, r * 1.12f, r * 2.6f, FxDraw.argb(rgb, 0.45f), FxDraw.argb(rgb, 0f));            // Schein
            }
        });
        // schwarze Kugel: normal (nicht leuchtend) gezeichnet, verdeckt die Scheibe dahinter
        ctx.collector().submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(VoxelModel.WHITE), (p, vc) -> {
            int seg = 40;
            int black = 0xFF000000;
            for (int i = 0; i < seg; i++) {
                float a0 = (float) (Math.PI * 2 * i / seg), a1 = (float) (Math.PI * 2 * (i + 1) / seg);
                float x0 = (float) Math.cos(a0) * r, y0 = (float) Math.sin(a0) * r;
                float x1 = (float) Math.cos(a1) * r, y1 = (float) Math.sin(a1) * r;
                full(vc, p, 0, 0, black);
                full(vc, p, x0, y0, black);
                full(vc, p, x1, y1, black);
                full(vc, p, 0, 0, black);
            }
        });
        pose.popPose();

        // 3) vordere Hälfte der Scheibe nochmal über die Kugel
        org.joml.Quaternionf rot = new org.joml.Quaternionf().rotateX((float) Math.toRadians(tilt)).rotateZ((float) Math.toRadians(spin));
        Vec3 cam = ctx.camera().pos.subtract(center);
        disk(ctx, r, spin, light, a -> {
            org.joml.Vector3f v = new org.joml.Vector3f((float) Math.cos(a), (float) Math.sin(a), 0);
            rot.transform(v);
            return v.x * cam.x + v.y * cam.y + v.z * cam.z > 0;   // zeigt zur Kamera
        });
    }

    /** Zeichnet die Scheibe; mit filter nur die Stücke, für die filter(winkel) true ist. */
    private void disk(FxContext ctx, float r, float spin, int light, java.util.function.Predicate<Float> filter) {
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(center);
        pose.mulPose(Axis.XP.rotationDegrees(tilt));
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            int seg = 72;
            float in = r * 1.3f, mid = r * 2.1f, out = r * 3.6f;
            for (int i = 0; i < seg; i++) {
                float a0 = (float) (Math.PI * 2 * i / seg), a1 = (float) (Math.PI * 2 * (i + 1) / seg);
                if (filter != null && !filter.test((a0 + a1) / 2)) continue;
                // hellere Streifen, die mit der Scheibe umlaufen
                float streak = 0.55f + 0.45f * (float) Math.pow(Math.max(0, Math.sin(a0 * 3)), 3);
                int cIn = FxDraw.argb(0xFFFFFF, 0.9f * streak);
                int cMid = FxDraw.argb(light, 0.75f * streak);
                int cOut = FxDraw.argb(rgb, 0f);
                band(vc, p, a0, a1, in, mid, cIn, cMid);
                band(vc, p, a0, a1, mid, out, cMid, cOut);
            }
        });
        pose.popPose();
    }

    /** Ringstück in der Scheibenebene (x/y), beidseitig. */
    private static void band(VertexConsumer vc, PoseStack.Pose p, float a0, float a1, float r0, float r1, int c0, int c1) {
        flat(vc, p, a0, a1, r0, r1, c0, c1);
        float c = (float) Math.cos(a0), s = (float) Math.sin(a0), cc = (float) Math.cos(a1), ss = (float) Math.sin(a1);
        vc.addVertex(p, cc * r0, ss * r0, 0).setColor(c0);
        vc.addVertex(p, cc * r1, ss * r1, 0).setColor(c1);
        vc.addVertex(p, c * r1, s * r1, 0).setColor(c1);
        vc.addVertex(p, c * r0, s * r0, 0).setColor(c0);
    }

    /** Ringstück mit Farbverlauf von innen (c0) nach außen (c1). */
    private static void flat(VertexConsumer vc, PoseStack.Pose p, float a0, float a1, float r0, float r1, int c0, int c1) {
        float c = (float) Math.cos(a0), s = (float) Math.sin(a0), cc = (float) Math.cos(a1), ss = (float) Math.sin(a1);
        vc.addVertex(p, c * r0, s * r0, 0).setColor(c0);
        vc.addVertex(p, c * r1, s * r1, 0).setColor(c1);
        vc.addVertex(p, cc * r1, ss * r1, 0).setColor(c1);
        vc.addVertex(p, cc * r0, ss * r0, 0).setColor(c0);
    }

    private static void full(VertexConsumer vc, PoseStack.Pose p, float x, float y, int argb) {
        vc.addVertex(p, x, y, 0).setColor(argb).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 0, 1);
    }

    static int lighten(int rgb, float t) {
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        r += (int) ((255 - r) * t);
        g += (int) ((255 - g) * t);
        b += (int) ((255 - b) * t);
        return (r << 16) | (g << 8) | b;
    }
}
