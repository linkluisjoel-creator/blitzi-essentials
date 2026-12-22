package de.blitzi.blitziessentials.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

/**
 * Zeichnet das Rücken-Item auf MEIN Spielermodell
 * (nur mein eigener Spieler – andere sehen davon nichts).
 */
public class CosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public CosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    /** Ist dieser Render-Zustand mein eigener Spieler? */
    static boolean isMe(AvatarRenderState state) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && state.id == mc.player.getId();
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (!isMe(state) || state.isInvisible || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return;
        PlayerModel model = getParentModel();
        float t = state.ageInTicks;

        // ---- Flügel ----
        CosmeticWings wings = CosmeticSelection.wings();
        if (wings != null) {
            pose.pushPose();
            model.body.translateAndRotate(pose);
            renderWings(pose, collector, light, wings, state, t);
            pose.popPose();
        }

        // ---- Kopf ----
        CosmeticHat hat = CosmeticSelection.hat();
        if (hat != null) {
            pose.pushPose();
            model.head.translateAndRotate(pose);
            renderHat(pose, collector, light, hat, state, t);
            pose.popPose();
        }

        // ---- Rücken ----
        CosmeticItem back = CosmeticSelection.selected();
        if (back != null) {
            pose.pushPose();
            model.body.translateAndRotate(pose);
            renderBack(pose, collector, light, back, state, t);
            pose.popPose();
        }
    }

    /** Wie stark wird gerade geflogen/gelaufen? 0 = stehen, 1 = laufen, 2 = fliegen. */
    private static float activity(AvatarRenderState state) {
        Minecraft mc = Minecraft.getInstance();
        boolean flying = state.isFallFlying || (mc.player != null && mc.player.getAbilities().flying && !mc.player.onGround());
        if (flying) return 2f;
        return Math.min(1f, state.walkAnimationSpeed * 1.5f);
    }

    /**
     * Flügel-Animation:
     *  - Stehen: ruhiges "Atmen" (leicht auf und zu)
     *  - Laufen: etwas weiter offen, schneller
     *  - Fliegen/Gleiten: kräftiges Schlagen
     *  - Schleichen: eng angelegt
     */
    private static void renderWings(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticWings w, AvatarRenderState state, float t) {
        VoxelModel m = w.model();
        m.reset();
        float act = activity(state);
        float open, flap, speed;
        if (state.isCrouching) {
            open = 62f; flap = 2f; speed = 0.05f;
        } else if (act >= 2f) {
            open = 8f; flap = 32f; speed = 0.55f;
        } else {
            open = 24f - act * 6f; flap = 5f + act * 5f; speed = 0.07f + act * 0.12f;
        }
        float a = open + flap * (0.5f + 0.5f * Mth.sin(t * speed));
        float lift = act >= 2f ? 6f * Mth.sin(t * speed + 0.6f) : 0f;
        VoxelModel.Group l = m.group("wl"), r = m.group("wr");
        l.yRot = VoxelModel.rad(-a);
        r.yRot = VoxelModel.rad(a);
        l.zRot = VoxelModel.rad(-lift);
        r.zRot = VoxelModel.rad(lift);
        if (state.isCrouching) pose.translate(0, 1.5f / 16f, 0.6f / 16f);
        m.render(pose, collector, light, VoxelModel.Colors.of(CosmeticSelection.wingsColor()), 1f);
    }

    private static void renderHat(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticHat hat, AvatarRenderState state, float t) {
        VoxelModel m = hat.model();
        m.reset();
        // Mützenspitze wippt beim Laufen leicht mit
        float bob = Mth.sin(t * 0.25f) * (3f + state.walkAnimationSpeed * 10f);
        switch (hat.id()) {
            case "santa" -> m.group("tip").xRot = VoxelModel.rad(-32f + bob);
            case "elf" -> m.group("tip2").xRot = VoxelModel.rad(-35f + bob);
            default -> {
            }
        }
        pose.translate(0, -8f / 16f, 0);
        // etwas größer, damit Helme nicht durchstechen
        float sc = state.headEquipment.isEmpty() ? 1.02f : 1.18f;
        pose.scale(sc, sc, sc);
        m.render(pose, collector, light, VoxelModel.Colors.of(CosmeticSelection.hatColor()), 1f);
    }

    private static void renderBack(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticItem item, AvatarRenderState state, float t) {
        VoxelModel m = item.model();
        m.reset();
        VoxelModel.Colors colors = VoxelModel.Colors.of(CosmeticSelection.color());
        switch (item.id()) {
            case "katana_sheath" -> {
                m.group("sheath").visible = true;
                m.group("blade").visible = false;
                pose.translate(0, 6f / 16f, 2.9f / 16f);
                pose.mulPose(Axis.ZP.rotationDegrees(140f));
                pose.scale(1.15f, 1.15f, 1.15f);
            }
            case "cape" -> {
                // Umhang-Physik wie beim Vanilla-Umhang (Schwung beim Laufen/Fallen)
                VoxelModel.Group cape = m.group("cape");
                float x = 6f + state.capeLean / 2f + state.capeFlap;
                if (state.isCrouching) x += 25f;
                cape.xRot = VoxelModel.rad(Mth.clamp(x, 0f, 120f));
                cape.zRot = VoxelModel.rad(state.capeLean2 / 2f);
                cape.yRot = VoxelModel.rad(-state.capeLean2 / 2f);
            }
            case "jetpack" -> {
                float act = activity(state);
                VoxelModel.Group flame = m.group("flame");
                flame.visible = act > 0.05f;
                flame.scale = 0.6f + act * 0.35f + Mth.sin(t * 2.3f) * 0.12f;
            }
            default -> {
            }
        }
        m.render(pose, collector, light, colors, 1f);
    }
}
