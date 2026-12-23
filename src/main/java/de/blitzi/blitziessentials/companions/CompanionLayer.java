package de.blitzi.blitziessentials.companions;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.blitzi.blitziessentials.render.ModelPartUtil;
import de.blitzi.blitziessentials.render.VoxelModel;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Zeichnet auf Begleiter-Tiere: Samurai-Helm auf dem Kopf, Katana auf dem Rücken
 * (oder gezogen) und beim Drachenbaby das komplette eigene Modell.
 * Wird für alle Tierarten registriert, zeichnet aber nur, wenn der Render-Zustand als Begleiter markiert ist.
 */
public class CompanionLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {

    /** Gefundene Kopf/Körper-Teile pro Modell (Suche nur einmal). */
    private record Anchors(ModelPartUtil.Anchor head, ModelPartUtil.Anchor body) {}

    private static final Map<ModelPart, Anchors> CACHE = new IdentityHashMap<>();
    private static final int DRAGON_COLOR = 0x6A3FD0;

    public CompanionLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        CompanionRenderInfo info = ((FabricRenderState) state).getData(CompanionRenderInfo.KEY);
        if (info == null) return;
        VoxelModel.Colors armor = VoxelModel.Colors.of(info.armorColor());

        if (info.species().customModel()) {
            if ("dragon".equals(info.species().model())) {
                renderDragon(pose, collector, light, info, armor);
            } else if ("snowman".equals(info.species().model())) {
                renderSnowman(pose, collector, light, state, info, armor);
            } else {
                renderSamurai(pose, collector, light, state, info, armor, yRot, xRot);
            }
            return;
        }

        ModelPart root = getParentModel().root();
        Anchors a = CACHE.computeIfAbsent(root, r -> {
            ModelPartUtil.Anchor head = ModelPartUtil.find(r, "head");
            ModelPartUtil.Anchor body = ModelPartUtil.find(r, "body");
            return new Anchors(head != null ? head : body, body != null ? body : head);
        });

        // ---- Helm ----
        if (a.head() != null) {
            ModelPartUtil.Anchor h = a.head();
            pose.pushPose();
            h.apply(pose);
            pose.translate(h.centerX() / 16f, h.minY() / 16f, h.centerZ() / 16f);
            float k = h.width() / 8f;
            pose.scale(k, k, k);
            headwear(pose, collector, light, armor);
            pose.popPose();
        }

        // ---- Katana ----
        if (a.body() != null) {
            float[] b = a.body().boundsInRoot();
            float len = b[5] - b[2], height = b[4] - b[1];
            float k = Mth.clamp(Math.max(len, height) * 1.15f, 0.5f, 1.6f);
            renderKatana(pose, collector, light, armor, info, b, height > len, k);
        }
    }

    /**
     * @param b       Körpergrenzen {minX, minY, minZ, maxX, maxY, maxZ} in Blöcken (Y nach unten)
     * @param upright aufrechtes Tier (Katana schräg auf den Rücken) oder liegend (Katana längs oben drauf)
     */
    private static void renderKatana(PoseStack pose, SubmitNodeCollector collector, int light, VoxelModel.Colors armor,
                                     CompanionRenderInfo info, float[] b, boolean upright, float k) {
        VoxelModel katana = CompanionModels.KATANA;
        katana.reset();
        float cx = (b[0] + b[3]) / 2f, cy = (b[1] + b[4]) / 2f, cz = (b[2] + b[5]) / 2f;
        boolean drawn = info.katanaDraw() > 0.01f;
        katana.group("sheath").visible = !drawn;
        katana.group("blade").visible = drawn;

        pose.pushPose();
        if (drawn) {
            // Gezogen: rechts neben dem Kopf nach oben gereckt, leicht schwingend
            float d = info.katanaDraw();
            pose.translate(b[3] + 0.08f, b[1] - 0.05f * d, b[2] + 0.1f);
            pose.mulPose(Axis.XP.rotationDegrees(180f - 25f * d + Mth.sin(info.time() * 0.6f) * 12f * d));
            pose.mulPose(Axis.ZP.rotationDegrees(-15f));
        } else if (upright) {
            // Schräg über den Rücken
            pose.translate(cx, cy, b[5] + 0.03f);
            pose.mulPose(Axis.ZP.rotationDegrees(145f));
        } else {
            // Längs auf dem Rücken, Griff zum Kopf
            pose.translate(cx, b[1] - 0.04f, cz);
            pose.mulPose(Axis.YP.rotationDegrees(18f));
            pose.mulPose(Axis.XP.rotationDegrees(90f));
            pose.translate(0, -0.3f * k, 0);
        }
        pose.scale(k, k, k);
        katana.render(pose, collector, light, armor, 1f);
        pose.popPose();
    }

    /** Samurai-Männchen: Körper mit Lauf-Animation, je nach Art Helm, Strohhut, Ninja-Kapuze oder Umhang. */
    private static void renderSamurai(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state,
                                      CompanionRenderInfo info, VoxelModel.Colors armor, float headYaw, float headPitch) {
        String kind = info.species().model();
        VoxelModel m = SamuraiModels.BODY;
        m.reset();
        float t = info.time();
        float walkPos = state.walkAnimationPos, walkSpeed = Math.min(1f, state.walkAnimationSpeed);
        float swing = Mth.cos(walkPos * 0.6662f) * 1.2f * walkSpeed;
        m.group("leg_l").xRot = swing;
        m.group("leg_r").xRot = -swing;
        m.group("arm_l").xRot = -swing * 0.8f;
        m.group("arm_r").xRot = swing * 0.8f;
        // leichtes Atmen im Stand
        m.group("arm_l").zRot = -0.08f - Mth.sin(t * 0.08f) * 0.04f;
        m.group("arm_r").zRot = 0.08f + Mth.sin(t * 0.08f) * 0.04f;
        // Kopf folgt meinem Blick, aber gedämpft (großer Chibi-Kopf soll nicht abknicken)
        m.group("head").yRot = Mth.clamp(headYaw, -50f, 50f) * 0.8f * Mth.DEG_TO_RAD;
        m.group("head").xRot = Mth.clamp(headPitch * 0.4f, -15f, 15f) * Mth.DEG_TO_RAD;
        m.group("body").y = -5 + Mth.sin(t * 0.1f) * 0.15f;
        // Katana gezogen: rechter Arm hoch
        float d = info.katanaDraw();
        if (d > 0.01f) {
            m.group("arm_r").xRot = Mth.lerp(d, m.group("arm_r").xRot, -2.6f + Mth.sin(t * 0.6f) * 0.25f);
            m.group("arm_r").zRot = Mth.lerp(d, 0.08f, -0.15f);
        }

        // Shōgun: goldene Rüstung, sonst Rüstungsfarbe
        VoxelModel.Colors body = "ninja".equals(kind)
                ? new VoxelModel.Colors(0xFF23232B, 0xFF15151A)
                : armor;

        pose.pushPose();
        pose.translate(0, 1.501f, 0); // Boden
        m.render(pose, collector, light, body, 1f);

        // ---- Kopfbedeckung ----
        pose.pushPose();
        m.applyGroupTransform("head", pose);
        pose.translate(0, -7f / 16f, 0);
        float k = 7.4f / 8f;
        pose.scale(k, k, k);
        if (xmas()) {
            XmasModels.SANTA_HAT.render(pose, collector, light, armor, 1f);
        } else if (samuraiHelm()) {
            CompanionModels.KABUTO.render(pose, collector, light, armor, 1f);
        } else switch (kind) {
            case "ronin" -> SamuraiModels.KASA.render(pose, collector, light, armor, 1f);
            case "ninja" -> SamuraiModels.NINJA.render(pose, collector, light, armor, 1f);
            case "shogun" -> {
                pose.scale(1.1f, 1.1f, 1.1f);
                CompanionModels.KABUTO.render(pose, collector, light, new VoxelModel.Colors(0xFF000000 | CompanionModels.GOLD, armor.primary()), 1f);
            }
            default -> CompanionModels.KABUTO.render(pose, collector, light, armor, 1f);
        }
        pose.popPose();

        // ---- Schal (Weihnachts-Outfit) ----
        if (xmas()) {
            pose.pushPose();
            m.applyGroupTransform("body", pose);
            VoxelModel scarf = XmasModels.SCARF;
            scarf.reset();
            scarf.group("end").xRot = -0.14f - walkSpeed * 0.6f + Mth.sin(t * 0.15f) * 0.05f;
            scarf.render(pose, collector, light, armor, 1f);
            pose.popPose();
        }

        // ---- Umhang (Shōgun) ----
        if ("shogun".equals(kind)) {
            pose.pushPose();
            m.applyGroupTransform("body", pose);
            VoxelModel cape = SamuraiModels.CAPE;
            cape.reset();
            cape.group("cape").xRot = 0.12f + walkSpeed * 0.5f + Mth.sin(t * 0.12f) * 0.04f;
            cape.render(pose, collector, light, armor, 1f);
            pose.popPose();
        }

        // ---- Katana: in der Hand oder schräg auf dem Rücken ----
        VoxelModel katana = CompanionModels.KATANA;
        katana.reset();
        katana.group("sheath").visible = d <= 0.01f;
        katana.group("blade").visible = d > 0.01f;
        pose.pushPose();
        if (d > 0.01f) {
            m.applyGroupTransform("hand_r", pose);
            pose.mulPose(Axis.XP.rotationDegrees(90f)); // Klinge zeigt aus der Faust nach vorne
            pose.scale(0.75f, 0.75f, 0.75f);
        } else {
            m.applyGroupTransform("body", pose);
            pose.translate(0, -2.6f / 16f, 2.3f / 16f);
            pose.mulPose(Axis.ZP.rotationDegrees(140f));
            pose.scale(0.8f, 0.8f, 0.8f);
        }
        katana.render(pose, collector, light, armor, 1f);
        pose.popPose();
        pose.popPose();
    }

    /** Weihnachts-Outfit eingestellt? */
    private static boolean xmas() {
        return "XMAS".equals(de.blitzi.blitziessentials.config.BlitziConfig.get().companions.outfit);
    }

    /** Samurai-Helm-Outfit: jeder Begleiter trägt den Samurai-Helm. */
    private static boolean samuraiHelm() {
        return "SAMURAI".equals(de.blitzi.blitziessentials.config.BlitziConfig.get().companions.outfit);
    }

    /** Kopfbedeckung für Tiere: Samurai-Helm oder Weihnachtsmütze. */
    private static void headwear(PoseStack pose, SubmitNodeCollector collector, int light, VoxelModel.Colors armor) {
        if (xmas()) XmasModels.SANTA_HAT.render(pose, collector, light, armor, 1f);
        else CompanionModels.KABUTO.render(pose, collector, light, armor, 1f);
    }

    /** Schneemann: watschelt beim Laufen, winkt mit den Stockarmen; Zylinder oder Weihnachtsmütze. */
    private static void renderSnowman(PoseStack pose, SubmitNodeCollector collector, int light, LivingEntityRenderState state,
                                      CompanionRenderInfo info, VoxelModel.Colors armor) {
        VoxelModel m = XmasModels.SNOWMAN;
        m.reset();
        float t = info.time();
        float walkPos = state.walkAnimationPos, walkSpeed = Math.min(1f, state.walkAnimationSpeed);
        // Watscheln: seitlich kippen beim Laufen, im Stand leicht wippen
        m.group("body").zRot = Mth.sin(walkPos * 0.6662f) * 0.18f * walkSpeed + Mth.sin(t * 0.07f) * 0.02f;
        m.group("head").yRot = Mth.sin(t * 0.05f) * 0.25f;
        // linker Arm winkt ab und zu
        float wave = Math.max(0, Mth.sin(t * 0.04f));
        m.group("arm_l").zRot = (40f + wave * 60f + Mth.sin(t * 0.5f) * 15f * wave) * Mth.DEG_TO_RAD;
        m.group("arm_r").zRot = (-40f - Mth.sin(walkPos * 0.6662f) * 15f * walkSpeed) * Mth.DEG_TO_RAD;
        m.group("scarf_end").xRot = -0.1f - walkSpeed * 0.6f;
        boolean xmas = xmas(), helm = samuraiHelm();
        m.group("hat").visible = !xmas && !helm;
        VoxelModel.Colors colors = new VoxelModel.Colors(armor.primary(), armor.primary());

        pose.pushPose();
        pose.translate(0, 1.501f, 0); // Boden
        m.render(pose, collector, light, colors, 1f);
        if (xmas) {
            pose.pushPose();
            m.applyGroupTransform("head", pose);
            pose.translate(0, -5f / 16f, 0);
            pose.scale(0.7f, 0.7f, 0.7f);
            XmasModels.SANTA_HAT.render(pose, collector, light, armor, 1f);
            pose.popPose();
        } else if (helm) {
            pose.pushPose();
            m.applyGroupTransform("head", pose);
            pose.translate(0, -5f / 16f, 0);
            pose.scale(0.7f, 0.7f, 0.7f);
            CompanionModels.KABUTO.render(pose, collector, light, armor, 1f);
            pose.popPose();
        }
        pose.popPose();
    }

    /** Drachenbaby: eigenes Modell mit Flügelschlag, Schwanz und Beinen; Helm und Katana obendrauf. */
    private static void renderDragon(PoseStack pose, SubmitNodeCollector collector, int light, CompanionRenderInfo info, VoxelModel.Colors armor) {
        VoxelModel m = CompanionModels.DRAGON;
        m.reset();
        float t = info.time();
        float flapSpeed = info.moving() ? 0.7f : 0.25f;
        float flap = Mth.sin(t * flapSpeed) * (info.moving() ? 0.7f : 0.35f);
        // Flügel schräg nach hinten-oben, schlagen um diese Haltung
        m.group("wing_l").zRot = -0.6f + flap;
        m.group("wing_r").zRot = 0.6f - flap;
        m.group("wing_l").yRot = -0.55f;
        m.group("wing_r").yRot = 0.55f;
        m.group("tail").yRot = Mth.sin(t * 0.15f) * 0.3f;
        m.group("tail").xRot = -0.25f;
        m.group("tail2").yRot = Mth.sin(t * 0.15f - 0.8f) * 0.45f;
        m.group("tail2").xRot = 0.2f;
        m.group("head").xRot = Mth.sin(t * 0.1f) * 0.08f;
        m.group("neck").xRot = 0.15f;
        m.group("jaw").xRot = Math.max(0, Mth.sin(t * 0.05f)) * 0.35f;
        float walk = info.moving() ? Mth.sin(t * 0.8f) * 0.6f : 0;
        m.group("leg_fl").xRot = walk;
        m.group("leg_br").xRot = walk;
        m.group("leg_fr").xRot = -walk;
        m.group("leg_bl").xRot = -walk;

        pose.pushPose();
        pose.translate(0, 1.501f, 0); // Boden
        VoxelModel.Colors dragon = new VoxelModel.Colors(0xFF000000 | DRAGON_COLOR, 0xFF000000 | VoxelModel.lighten(DRAGON_COLOR, 0.45f));
        m.render(pose, collector, light, dragon, 1f);

        // Helm auf dem Drachenkopf (Kopf ist 5 Pixel breit, Oberseite bei -3.5)
        pose.pushPose();
        m.applyGroupTransform("head", pose);
        pose.translate(0, -3.5f / 16f, -1.5f / 16f);
        pose.scale(5f / 8f, 5f / 8f, 5f / 8f);
        headwear(pose, collector, light, armor);
        pose.popPose();

        // Katana auf dem Rücken (Körper: 6 breit, Oberseite bei -2.5)
        pose.pushPose();
        m.applyGroupTransform("body", pose);
        float[] b = {-3 / 16f, -2.5f / 16f, -4.5f / 16f, 3 / 16f, 2.5f / 16f, 4.5f / 16f};
        renderKatana(pose, collector, light, armor, info, b, false, 0.6f);
        pose.popPose();
        pose.popPose();
    }
}
