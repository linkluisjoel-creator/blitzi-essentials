package de.blitzi.blitziessentials.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Einfaches "Voxel"-Modellsystem für eigene 3D-Modelle (Helme, Flügel, Drache, …).
 *
 * Ein Modell besteht aus Gruppen (mit Drehpunkt und Drehung, animierbar) und Würfeln.
 * Alle Würfel benutzen eine weiße Textur und werden beim Zeichnen eingefärbt:
 *  - PRIMARY   = Hauptfarbe (vom Spieler wählbar)
 *  - SECONDARY = Zweitfarbe (dunklere Hauptfarbe oder eigene)
 *  - FIXED     = feste Farbe (z. B. Gold, Stahl)
 *
 * Maßeinheit wie bei Minecraft-Modellen: 1 = 1 Pixel = 1/16 Block, Y zeigt nach UNTEN.
 */
public final class VoxelModel {

    public static final Identifier WHITE = Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "textures/misc/white.png");

    public enum Paint { PRIMARY, SECONDARY, LIGHT, FIXED, SHADE, SHADE2 }

    /** Ein einzelner Würfel mit Farbe. */
    private record Piece(ModelPart part, Paint paint, int color, boolean glow, float alpha, float shade) {
        Piece(ModelPart part, Paint paint, int color, boolean glow, float alpha) {
            this(part, paint, color, glow, alpha, 1f);
        }
    }

    /** Gruppe = Drehpunkt mit Würfeln und Unter-Gruppen. Felder x/y/z und Rotationen sind animierbar. */
    public static final class Group {
        public final String name;
        public float x, y, z, xRot, yRot, zRot, scale = 1f;
        public boolean visible = true;
        private final float bx, by, bz, bxr, byr, bzr;
        private final List<Piece> pieces = new ArrayList<>();
        private final List<Group> children = new ArrayList<>();

        Group(String name, float x, float y, float z, float xr, float yr, float zr) {
            this.name = name;
            this.x = bx = x;
            this.y = by = y;
            this.z = bz = z;
            this.xRot = bxr = xr;
            this.yRot = byr = yr;
            this.zRot = bzr = zr;
        }

        /** Setzt Position/Drehung auf die Startwerte zurück (vor jeder Animation). */
        public void reset() {
            x = bx; y = by; z = bz; xRot = bxr; yRot = byr; zRot = bzr; scale = 1f; visible = true;
            for (Group c : children) c.reset();
        }
    }

    /** Farben für ein Modell beim Zeichnen. */
    public record Colors(int primary, int secondary) {
        public static Colors of(int rgb) {
            return new Colors(0xFF000000 | rgb, 0xFF000000 | darken(rgb, 0.72f));
        }
    }

    private final Group root;
    private final Map<String, Group> byName = new HashMap<>();

    private VoxelModel(Group root) {
        this.root = root;
        index(root);
    }

    private void index(Group g) {
        byName.put(g.name, g);
        for (Group c : g.children) index(c);
    }

    /** Gruppe zum Animieren holen (oder null). */
    public Group group(String name) {
        return byName.get(name);
    }

    public void reset() {
        root.reset();
    }

    /**
     * Wendet die Verschiebungen/Drehungen aller Gruppen bis einschließlich "name" auf den PoseStack an.
     * So kann man z. B. etwas genau auf den Kopf eines Modells setzen.
     */
    public boolean applyGroupTransform(String name, PoseStack pose) {
        List<Group> path = new ArrayList<>();
        if (!findPath(root, name, path)) return false;
        for (Group g : path) transform(g, pose);
        return true;
    }

    private static boolean findPath(Group g, String name, List<Group> path) {
        path.add(g);
        if (g.name.equals(name)) return true;
        for (Group c : g.children) {
            if (findPath(c, name, path)) return true;
        }
        path.remove(path.size() - 1);
        return false;
    }

    private static void transform(Group g, PoseStack pose) {
        pose.translate(g.x / 16f, g.y / 16f, g.z / 16f);
        if (g.xRot != 0 || g.yRot != 0 || g.zRot != 0) {
            pose.mulPose(new Quaternionf().rotationZYX(g.zRot, g.yRot, g.xRot));
        }
        if (g.scale != 1f) pose.scale(g.scale, g.scale, g.scale);
    }

    // ===================== Zeichnen =====================

    /**
     * Zeichnet das Modell an der aktuellen Position des PoseStacks.
     *
     * @param light Licht (z. B. aus dem RenderState); leuchtende Würfel ignorieren es
     * @param alpha Gesamt-Deckkraft (0 – 1)
     */
    public void render(PoseStack pose, SubmitNodeCollector collector, int light, Colors colors, float alpha) {
        renderGroup(root, pose, collector, light, colors, alpha);
    }

    /** Zeichnet nur eine Gruppe (mit ihren Untergruppen), z. B. den Ärmel an der aktuellen Arm-Position. */
    public void renderPart(String name, PoseStack pose, SubmitNodeCollector collector, int light, Colors colors, float alpha) {
        Group g = byName.get(name);
        if (g != null) renderGroup(g, pose, collector, light, colors, alpha);
    }

    private void renderGroup(Group g, PoseStack pose, SubmitNodeCollector collector, int light, Colors colors, float alpha) {
        if (!g.visible) return;
        pose.pushPose();
        // Gleiche Reihenfolge wie ModelPart.translateAndRotate
        transform(g, pose);

        for (Piece p : g.pieces) {
            int rgb = switch (p.paint) {
                case PRIMARY -> colors.primary;
                case SECONDARY -> colors.secondary;
                case LIGHT -> 0xFF000000 | lighten(colors.primary & 0xFFFFFF, 0.35f);
                case FIXED -> p.color;
                // Hauptfarbe abgestuft: < 1 dunkler, > 1 heller (Richtung Weiß)
                case SHADE -> 0xFF000000 | shade(colors.primary & 0xFFFFFF, p.shade);
                case SHADE2 -> 0xFF000000 | shade(colors.secondary & 0xFFFFFF, p.shade);
            };
            float a = alpha * p.alpha;
            int color = ((int) (a * 255) << 24) | (rgb & 0xFFFFFF);
            RenderType type = p.glow ? RenderTypes.entityTranslucentEmissive(WHITE)
                    : (a < 0.999f ? RenderTypes.entityTranslucent(WHITE) : RenderTypes.entityCutoutNoCull(WHITE));
            collector.submitModelPart(p.part, pose, type, p.glow ? LightTexture.FULL_BRIGHT : light,
                    OverlayTexture.NO_OVERLAY, null, color, null);
        }
        for (Group c : g.children) renderGroup(c, pose, collector, light, colors, alpha);
        pose.popPose();
    }

    // ===================== Bauen =====================

    public static Builder builder() {
        return new Builder(new Group("root", 0, 0, 0, 0, 0, 0));
    }

    /** Baukasten: Würfel und Gruppen hinzufügen. Alle Methoden geben den Builder zurück. */
    public static final class Builder {
        private final Group group;
        private final Builder rootBuilder;

        private Builder(Group group) {
            this.group = group;
            this.rootBuilder = this;
        }

        private Builder(Group group, Builder root) {
            this.group = group;
            this.rootBuilder = root;
        }

        private Builder add(Paint paint, int color, boolean glow, float alpha, float x, float y, float z, float w, float h, float d) {
            group.pieces.add(new Piece(cube(x, y, z, w, h, d), paint, color, glow, alpha));
            return this;
        }

        /** Würfel in abgestufter Hauptfarbe (shade 0.7 = dunkler, 1.3 = heller). */
        public Builder sh(float shade, float x, float y, float z, float w, float h, float d) {
            group.pieces.add(new Piece(cube(x, y, z, w, h, d), Paint.SHADE, 0, false, 1f, shade));
            return this;
        }

        /** Würfel in abgestufter Zweitfarbe. */
        public Builder sh2(float shade, float x, float y, float z, float w, float h, float d) {
            group.pieces.add(new Piece(cube(x, y, z, w, h, d), Paint.SHADE2, 0, false, 1f, shade));
            return this;
        }

        /** Leuchtender Würfel in abgestufter Zweitfarbe. */
        public Builder glowSh2(float shade, float alpha, float x, float y, float z, float w, float h, float d) {
            group.pieces.add(new Piece(cube(x, y, z, w, h, d), Paint.SHADE2, 0, true, alpha, shade));
            return this;
        }

        /** Würfel mit fester Farbe, wahlweise leuchtend und durchsichtig. */
        public Builder any(int rgb, boolean glow, float alpha, float x, float y, float z, float w, float h, float d) {
            return add(Paint.FIXED, rgb, glow, alpha, x, y, z, w, h, d);
        }

        /** Leuchtender, halbdurchsichtiger Würfel in abgestufter Hauptfarbe. */
        public Builder glowSh(float shade, float alpha, float x, float y, float z, float w, float h, float d) {
            group.pieces.add(new Piece(cube(x, y, z, w, h, d), Paint.SHADE, 0, true, alpha, shade));
            return this;
        }

        /** Würfel in Hauptfarbe. */
        public Builder p(float x, float y, float z, float w, float h, float d) {
            return add(Paint.PRIMARY, 0, false, 1f, x, y, z, w, h, d);
        }

        /** Würfel in Zweitfarbe. */
        public Builder s(float x, float y, float z, float w, float h, float d) {
            return add(Paint.SECONDARY, 0, false, 1f, x, y, z, w, h, d);
        }

        /** Würfel in hellerer Hauptfarbe (für Glanz/Spitzen). */
        public Builder l(float x, float y, float z, float w, float h, float d) {
            return add(Paint.LIGHT, 0, false, 1f, x, y, z, w, h, d);
        }

        /** Würfel in fester Farbe (0xRRGGBB). */
        public Builder c(int rgb, float x, float y, float z, float w, float h, float d) {
            return add(Paint.FIXED, rgb, false, 1f, x, y, z, w, h, d);
        }

        /** Leuchtender, halbdurchsichtiger Würfel in Hauptfarbe (z. B. Feuer, Kristall). */
        public Builder glowP(float alpha, float x, float y, float z, float w, float h, float d) {
            return add(Paint.PRIMARY, 0, true, alpha, x, y, z, w, h, d);
        }

        /** Leuchtender Würfel in fester Farbe. */
        public Builder glowC(int rgb, float alpha, float x, float y, float z, float w, float h, float d) {
            return add(Paint.FIXED, rgb, true, alpha, x, y, z, w, h, d);
        }

        /** Halbdurchsichtiger Würfel in Hauptfarbe. */
        public Builder glassP(float alpha, float x, float y, float z, float w, float h, float d) {
            return add(Paint.PRIMARY, 0, false, alpha, x, y, z, w, h, d);
        }

        /** Neue Unter-Gruppe (Drehpunkt x/y/z, Drehung in Grad). Mit end() geht es zurück. */
        public Builder group(String name, float x, float y, float z, float xDeg, float yDeg, float zDeg) {
            Group g = new Group(name, x, y, z, rad(xDeg), rad(yDeg), rad(zDeg));
            group.children.add(g);
            return new Builder(g, rootBuilder);
        }

        public Builder group(String name, float x, float y, float z) {
            return group(name, x, y, z, 0, 0, 0);
        }

        /** Zurück zur übergeordneten Gruppe. */
        public Builder end() {
            // Elterngruppe suchen (einfach: über den Root-Builder rekursiv)
            Builder parent = findParent(rootBuilder, group);
            return parent != null ? parent : rootBuilder;
        }

        private static Builder findParent(Builder root, Group child) {
            return findParentIn(root.group, child, root);
        }

        private static Builder findParentIn(Group current, Group child, Builder root) {
            for (Group c : current.children) {
                if (c == child) return new Builder(current, root);
                Builder b = findParentIn(c, child, root);
                if (b != null) return b;
            }
            return null;
        }

        public VoxelModel build() {
            return new VoxelModel(rootBuilder.group);
        }
    }

    /** Baut einen einzelnen Würfel als ModelPart. */
    private static ModelPart cube(float x, float y, float z, float w, float h, float d) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("c", CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("c");
    }

    public static float rad(float deg) {
        return deg * (float) Math.PI / 180f;
    }

    /** Abstufen: < 1 dunkler, > 1 heller (Richtung Weiß). */
    public static int shade(int rgb, float f) {
        return f < 1f ? darken(rgb, f) : lighten(rgb, Math.min(1f, f - 1f));
    }

    /** Dunklere Variante einer Farbe (factor 0.65 = 35 % dunkler). */
    public static int darken(int rgb, float factor) {
        int r = (int) (((rgb >> 16) & 0xFF) * factor);
        int g = (int) (((rgb >> 8) & 0xFF) * factor);
        int b = (int) ((rgb & 0xFF) * factor);
        return (r << 16) | (g << 8) | b;
    }

    /** Hellere Variante einer Farbe (Richtung Weiß). */
    public static int lighten(int rgb, float amount) {
        int r = (int) (((rgb >> 16) & 0xFF) + (255 - ((rgb >> 16) & 0xFF)) * amount);
        int g = (int) (((rgb >> 8) & 0xFF) + (255 - ((rgb >> 8) & 0xFF)) * amount);
        int b = (int) ((rgb & 0xFF) + (255 - (rgb & 0xFF)) * amount);
        return (r << 16) | (g << 8) | b;
    }
}
