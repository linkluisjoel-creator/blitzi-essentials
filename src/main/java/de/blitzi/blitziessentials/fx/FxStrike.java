package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Blitzi-Einschlag: erst zieht sich ein leuchtender Zielkreis auf dem Boden zusammen,
 * dann schlägt ein dicker, verästelter Blitz aus dem Himmel ein (zweimal nachzuckend),
 * und am Boden bleibt ein glühender Stern aus Brandspuren zurück, der langsam verblasst.
 */
public class FxStrike implements Fx {
    /** Ab diesem Tick schlägt der Blitz ein. */
    public static final int CHARGE = 12;
    private static final int[] STRIKES = {CHARGE, CHARGE + 4, CHARGE + 9};
    private static final int BOLT_TICKS = 4;

    private final Vec3 pos;
    private final int rgb;
    private final int duration;
    private final RandomSource random = RandomSource.create();
    private List<Vec3[]> bolt = new ArrayList<>();
    /** Brandspuren am Boden: je {winkel, länge, breite}. */
    private final float[][] scorch;
    private int age;

    public FxStrike(Vec3 pos, int rgb, int durationTicks) {
        this.pos = pos;
        this.rgb = rgb;
        this.duration = durationTicks;
        scorch = new float[14][];
        for (int i = 0; i < scorch.length; i++) {
            scorch[i] = new float[]{(float) (Math.PI * 2 * i / scorch.length + random.nextGaussian() * 0.15),
                    1.2f + random.nextFloat() * 1.6f, 0.08f + random.nextFloat() * 0.08f};
        }
    }

    @Override
    public boolean tick() {
        for (int s : STRIKES) if (age == s || (age > s && age < s + BOLT_TICKS && age % 2 == 0)) bolt = makeBolt();
        return ++age < duration;
    }

    /** Hauptblitz von 38 Blöcken Höhe plus einige Seitenäste. */
    private List<Vec3[]> makeBolt() {
        List<Vec3[]> parts = new ArrayList<>();
        Vec3[] main = straightBolt(38, 26);
        parts.add(main);
        for (int b = 0; b < 5; b++) {
            int from = 4 + random.nextInt(main.length - 10);
            Vec3 start = main[from];
            int n = 4 + random.nextInt(4);
            Vec3[] br = new Vec3[n];
            double dx = random.nextGaussian(), dz = random.nextGaussian();
            br[0] = start;
            for (int i = 1; i < n; i++) {
                br[i] = br[i - 1].add(dx * 0.45 + (random.nextDouble() - 0.5) * 0.6, -0.9 - random.nextDouble() * 0.6, dz * 0.45 + (random.nextDouble() - 0.5) * 0.6);
            }
            parts.add(br);
        }
        return parts;
    }

    /** Fast senkrechter Zickzack-Blitz: springt seitlich, wird aber immer zur Mitte zurückgezogen. */
    private Vec3[] straightBolt(float height, int segments) {
        Vec3[] pts = new Vec3[segments + 1];
        double x = 0, z = 0;
        for (int i = 0; i <= segments; i++) {
            double y = height * (1 - (double) i / segments);
            pts[i] = new Vec3(x, y, z);
            double pull = i > segments - 5 ? 0.45 : 0.75;      // unten stärker zur Einschlagstelle
            x = x * pull + (random.nextDouble() - 0.5) * 0.9;
            z = z * pull + (random.nextDouble() - 0.5) * 0.9;
        }
        pts[segments] = Vec3.ZERO;
        return pts;
    }

    private boolean boltVisible() {
        for (int s : STRIKES) if (age >= s && age < s + BOLT_TICKS) return true;
        return false;
    }

    @Override
    public void render(FxContext ctx) {
        float t = age + ctx.partialTick();
        int light = FxBlackHole.lighten(rgb, 0.6f);

        if (t < CHARGE) {
            // Zielkreis zieht sich zusammen und wird heller
            float x = t / CHARGE;
            float r = 2.6f * (1f - x) + 0.35f;
            FxDraw.ring(ctx, pos, r, 0.12f, FxDraw.argb(rgb, 0.3f + 0.6f * x));
            FxDraw.ring(ctx, pos, r * 0.55f, 0.06f, FxDraw.argb(0xFFFFFF, 0.2f + 0.5f * x));
            FxDraw.ring(ctx, pos, 2.6f, 0.05f, FxDraw.argb(rgb, 0.35f * x));
            return;
        }

        // Blitz (flackert)
        if (boltVisible() && !bolt.isEmpty()) {
            boolean first = true;
            for (Vec3[] part : bolt) {
                float w = first ? 1f : 0.55f;
                FxDraw.bolt(ctx, pos, part, 0.4f * w, FxDraw.argb(rgb, 0.35f));
                FxDraw.bolt(ctx, pos, part, 0.17f * w, FxDraw.argb(light, 0.8f));
                FxDraw.bolt(ctx, pos, part, 0.06f * w, FxDraw.argb(0xFFFFFF, 1f));
                first = false;
            }
        }

        // Brandstern am Boden: dunkle Spuren mit glühender Kante, verblasst langsam
        float since = t - CHARGE;
        float fade = 1f - Math.min(1f, Math.max(0f, (since - 20) / (duration - CHARGE - 20f)));
        float grow = Math.min(1f, since / 3f);
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(pos);
        ctx.collector().submitCustomGeometry(pose, net.minecraft.client.renderer.rendertype.RenderTypes.lightning(), (p, vc) -> {
            float glow = fade * (0.55f + 0.25f * (float) Math.sin(t * 0.8));
            for (float[] s : scorch) {
                float len = s[1] * grow, w = s[2];
                float c = (float) Math.cos(s[0]), sn = (float) Math.sin(s[0]);
                float nx = -sn * w, nz = c * w;
                int inner = FxDraw.argb(light, glow), outer = FxDraw.argb(rgb, 0f);
                float y = 0.03f;
                vc.addVertex(p, -nx * 2, y, -nz * 2).setColor(inner);
                vc.addVertex(p, nx * 2, y, nz * 2).setColor(inner);
                vc.addVertex(p, c * len + nx * 0.2f, y, sn * len + nz * 0.2f).setColor(outer);
                vc.addVertex(p, c * len - nx * 0.2f, y, sn * len - nz * 0.2f).setColor(outer);
                vc.addVertex(p, c * len - nx * 0.2f, y, sn * len - nz * 0.2f).setColor(outer);
                vc.addVertex(p, c * len + nx * 0.2f, y, sn * len + nz * 0.2f).setColor(outer);
                vc.addVertex(p, nx * 2, y, nz * 2).setColor(inner);
                vc.addVertex(p, -nx * 2, y, -nz * 2).setColor(inner);
            }
        });
        pose.popPose();

        // Lichtsäule direkt nach dem Einschlag
        if (since < 10) {
            float a = 1f - since / 10f;
            Vec3[] column = {new Vec3(0, 6, 0), new Vec3(0, 0, 0)};
            FxDraw.bolt(ctx, pos, column, 0.45f * a + 0.1f, FxDraw.argb(rgb, 0.3f * a));
        }
    }
}
