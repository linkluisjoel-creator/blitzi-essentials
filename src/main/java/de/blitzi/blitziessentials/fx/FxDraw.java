package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichen-Bausteine für Welt-Effekte: Ringe, Blitze, Würfel.
 */
public final class FxDraw {
    private FxDraw() {}

    /** Würfel mit Kantenlänge 1 Block, Mittelpunkt im Ursprung. */
    private static final ModelPart UNIT_CUBE;

    static {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("c", CubeListBuilder.create().addBox(-8, -8, -8, 16, 16, 16), PartPose.ZERO);
        UNIT_CUBE = LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("c");
    }

    /**
     * Flacher, leuchtender Ring auf dem Boden.
     *
     * @param center Mittelpunkt (Weltkoordinaten)
     * @param radius Außenradius in Blöcken
     * @param width  Ringbreite in Blöcken
     * @param argb   Farbe mit Deckkraft
     */
    public static void ring(FxContext ctx, Vec3 center, float radius, float width, int argb) {
        if (radius <= 0) return;
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(center);
        float inner = Math.max(0, radius - width);
        int segments = 64;
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            for (int i = 0; i < segments; i++) {
                double a0 = Math.PI * 2 * i / segments, a1 = Math.PI * 2 * (i + 1) / segments;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                // Oberseite und Unterseite (damit man den Ring von beiden Seiten sieht)
                quad(vc, p, inner * c0, inner * s0, radius * c0, radius * s0, radius * c1, radius * s1, inner * c1, inner * s1, argb);
                quad(vc, p, inner * c1, inner * s1, radius * c1, radius * s1, radius * c0, radius * s0, inner * c0, inner * s0, argb);
            }
        });
        pose.popPose();
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose p, float x0, float z0, float x1, float z1, float x2, float z2, float x3, float z3, int argb) {
        vc.addVertex(p, x0, 0.02f, z0).setColor(argb);
        vc.addVertex(p, x1, 0.02f, z1).setColor(argb);
        vc.addVertex(p, x2, 0.02f, z2).setColor(argb);
        vc.addVertex(p, x3, 0.02f, z3).setColor(argb);
    }

    /** Erzeugt die Zickzack-Punkte eines Blitzes von oben (height) bis zum Boden. */
    public static Vec3[] boltPoints(RandomSource random, float height, int segments) {
        Vec3[] pts = new Vec3[segments + 1];
        double x = 0, z = 0;
        for (int i = 0; i <= segments; i++) {
            double y = height * (1 - (double) i / segments);
            pts[i] = new Vec3(x, y, z);
            x += (random.nextDouble() - 0.5) * 1.2;
            z += (random.nextDouble() - 0.5) * 1.2;
            if (i == segments - 1) { x *= 0.3; z *= 0.3; } // unten wieder zur Mitte
        }
        pts[segments] = new Vec3(0, 0, 0);
        return pts;
    }

    /** Zeichnet einen Blitz aus Punkten (zwei gekreuzte Streifen je Segment). */
    public static void bolt(FxContext ctx, Vec3 base, Vec3[] pts, float width, int argb) {
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(base);
        ctx.collector().submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            for (int i = 0; i < pts.length - 1; i++) {
                Vec3 a = pts[i], b = pts[i + 1];
                for (int axis = 0; axis < 2; axis++) {
                    float dx = axis == 0 ? width : 0, dz = axis == 0 ? 0 : width;
                    vc.addVertex(p, (float) a.x - dx, (float) a.y, (float) a.z - dz).setColor(argb);
                    vc.addVertex(p, (float) a.x + dx, (float) a.y, (float) a.z + dz).setColor(argb);
                    vc.addVertex(p, (float) b.x + dx, (float) b.y, (float) b.z + dz).setColor(argb);
                    vc.addVertex(p, (float) b.x - dx, (float) b.y, (float) b.z - dz).setColor(argb);
                    // Rückseite
                    vc.addVertex(p, (float) b.x - dx, (float) b.y, (float) b.z - dz).setColor(argb);
                    vc.addVertex(p, (float) b.x + dx, (float) b.y, (float) b.z + dz).setColor(argb);
                    vc.addVertex(p, (float) a.x + dx, (float) a.y, (float) a.z + dz).setColor(argb);
                    vc.addVertex(p, (float) a.x - dx, (float) a.y, (float) a.z - dz).setColor(argb);
                }
            }
        });
        pose.popPose();
    }

    /** Farbiger Würfel (Kantenlänge size Blöcke) an einer Weltposition, gedreht um rotY/rotX (Grad). */
    public static void cube(FxContext ctx, Vec3 pos, float size, float rotX, float rotY, int argb, boolean glow, int light) {
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(pos);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(rotY));
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(rotX));
        pose.scale(size, size, size);
        var type = glow ? RenderTypes.entityTranslucentEmissive(VoxelModel.WHITE) : RenderTypes.entityTranslucent(VoxelModel.WHITE);
        ctx.collector().submitModelPart(UNIT_CUBE, pose, type, glow ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY, null, argb, null);
        pose.popPose();
    }

    /** Licht an einer Weltposition (für normal beleuchtete Würfel). */
    public static int lightAt(FxContext ctx, Vec3 pos) {
        return net.minecraft.client.renderer.LevelRenderer.getLightColor(ctx.level(), net.minecraft.core.BlockPos.containing(pos));
    }

    /** ARGB mit Deckkraft. */
    public static int argb(int rgb, float alpha) {
        return ((int) (Math.max(0, Math.min(1, alpha)) * 255) << 24) | (rgb & 0xFFFFFF);
    }
}
