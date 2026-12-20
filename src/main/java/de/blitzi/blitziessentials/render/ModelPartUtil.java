package de.blitzi.blitziessentials.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.blitzi.blitziessentials.mixin.ModelPartAccessor;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Sucht in beliebigen Tiermodellen nach Teilen wie "head" und berechnet deren Größe.
 * So sitzt z. B. der Samurai-Helm bei jedem Tier automatisch richtig auf dem Kopf.
 */
public final class ModelPartUtil {
    private ModelPartUtil() {}

    /** Pfad vom Wurzelteil bis zum gesuchten Teil + Größe seiner Würfel. */
    public record Anchor(List<ModelPart> path, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        public float width() {
            return maxX - minX;
        }

        public float centerX() {
            return (minX + maxX) / 2f;
        }

        public float centerZ() {
            return (minZ + maxZ) / 2f;
        }

        /**
         * Begrenzungsquader dieses Teils im Koordinatensystem des Modells (nach allen Drehungen),
         * in Blöcken: {minX, minY, minZ, maxX, maxY, maxZ}. Y zeigt nach unten.
         */
        public float[] boundsInRoot() {
            PoseStack ps = new PoseStack();
            apply(ps);
            org.joml.Matrix4f m = ps.last().pose();
            float[] r = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (int i = 0; i < 8; i++) {
                org.joml.Vector3f v = new org.joml.Vector3f(
                        ((i & 1) == 0 ? minX : maxX) / 16f, ((i & 2) == 0 ? minY : maxY) / 16f, ((i & 4) == 0 ? minZ : maxZ) / 16f);
                m.transformPosition(v);
                r[0] = Math.min(r[0], v.x); r[1] = Math.min(r[1], v.y); r[2] = Math.min(r[2], v.z);
                r[3] = Math.max(r[3], v.x); r[4] = Math.max(r[4], v.y); r[5] = Math.max(r[5], v.z);
            }
            return r;
        }

        /** Wendet alle Verschiebungen/Drehungen entlang des Pfads auf den PoseStack an. */
        public void apply(PoseStack pose) {
            for (ModelPart p : path) p.translateAndRotate(pose);
        }
    }

    /**
     * Sucht ein Teil mit dem Namen name (z. B. "head"). Hat es selbst keine Würfel
     * (z. B. Wolf: head → real_head), wird das erste Kind mit Würfeln genommen.
     */
    @Nullable
    public static Anchor find(ModelPart root, String name) {
        List<ModelPart> path = new ArrayList<>();
        path.add(root);
        if (!search(root, name, path)) return null;
        ModelPart target = path.get(path.size() - 1);
        // Teil ohne eigene Würfel → in Kinder absteigen
        int guard = 0;
        while (cubes(target).isEmpty() && guard++ < 4) {
            Map<String, ModelPart> children = ((ModelPartAccessor) (Object) target).blitzi$getChildren();
            ModelPart next = null;
            for (ModelPart c : children.values()) {
                if (!cubes(c).isEmpty()) {
                    next = c;
                    break;
                }
            }
            if (next == null) break;
            path.add(next);
            target = next;
        }
        List<ModelPart.Cube> cubes = cubes(target);
        if (cubes.isEmpty()) return null;
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (ModelPart.Cube c : cubes) {
            minX = Math.min(minX, c.minX); minY = Math.min(minY, c.minY); minZ = Math.min(minZ, c.minZ);
            maxX = Math.max(maxX, c.maxX); maxY = Math.max(maxY, c.maxY); maxZ = Math.max(maxZ, c.maxZ);
        }
        return new Anchor(path, minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static boolean search(ModelPart part, String name, List<ModelPart> path) {
        Map<String, ModelPart> children = ((ModelPartAccessor) (Object) part).blitzi$getChildren();
        ModelPart direct = children.get(name);
        if (direct != null) {
            path.add(direct);
            return true;
        }
        for (ModelPart child : children.values()) {
            path.add(child);
            if (search(child, name, path)) return true;
            path.remove(path.size() - 1);
        }
        return false;
    }

    private static List<ModelPart.Cube> cubes(ModelPart part) {
        return ((ModelPartAccessor) (Object) part).blitzi$getCubes();
    }
}
