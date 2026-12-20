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
 * Zeichnet Flügel, Kopfbedeckung und Rücken-Item auf MEIN Spielermodell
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
        CosmeticItem wings = CosmeticSelection.selected(CosmeticItem.Category.WINGS);
        if (wings != null && !CosmeticSelection.hideWings(state.chestEquipment)) {
            pose.pushPose();
            model.body.translateAndRotate(pose);
            renderWings(pose, collector, light, wings, state, t);
            pose.popPose();
        }

        // ---- Kopfbedeckung ----
        CosmeticItem hat = CosmeticSelection.selected(CosmeticItem.Category.HAT);
        if (hat != null && !CosmeticSelection.hideHat(state.headEquipment)) {
            pose.pushPose();
            model.head.translateAndRotate(pose);
            renderHat(pose, collector, light, hat, t);
            pose.popPose();
        }

        // ---- Rücken ----
        CosmeticItem back = CosmeticSelection.selected(CosmeticItem.Category.BACK);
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

    private static void renderWings(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticItem item, AvatarRenderState state, float t) {
        float act = activity(state);
        // Flügelschlag: schneller und kräftiger beim Laufen/Fliegen
        float speed = 0.12f + act * 0.2f;
        float amp = 6f + act * 14f;
        float flap = Mth.sin(t * speed) * amp;
        VoxelModel.Colors colors = VoxelModel.Colors.of(CosmeticSelection.color(CosmeticItem.Category.WINGS));
        float alpha = 1f;
        if (item.id().equals("electric")) alpha = 0.75f + Mth.sin(t * 1.7f) * 0.25f; // Flackern
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 1.2f / 16f, 2.5f / 16f, 2.2f / 16f);
            if (side < 0) pose.scale(-1, 1, 1); // rechter Flügel = gespiegelter linker
            pose.mulPose(Axis.YP.rotationDegrees(-(28f + flap)));
            pose.mulPose(Axis.ZP.rotationDegrees(-24f - act * 6f)); // Flügelspitzen nach oben
            item.model().render(pose, collector, light, colors, alpha);
            pose.popPose();
        }
    }

    private static void renderHat(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticItem item, float t) {
        VoxelModel m = item.model();
        m.reset();
        VoxelModel.Colors colors = VoxelModel.Colors.of(CosmeticSelection.color(CosmeticItem.Category.HAT));
        switch (item.id()) {
            case "samurai_helmet" -> {
                // Kabuto: Ursprung = Mitte der Kopf-Oberseite, etwas größer für den Spielerkopf
                pose.translate(0, -8f / 16f, 0);
                pose.scale(1.05f, 1.05f, 1.05f);
            }
            case "halo" -> m.group("halo").y = -11.5f + Mth.sin(t * 0.1f) * 0.5f;
            case "floating_crystal" -> {
                VoxelModel.Group c = m.group("crystal");
                c.y = -13 + Mth.sin(t * 0.12f) * 0.7f;
                c.yRot = t * 0.05f;
            }
            default -> {
            }
        }
        m.render(pose, collector, light, colors, 1f);
    }

    private static void renderBack(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticItem item, AvatarRenderState state, float t) {
        VoxelModel m = item.model();
        m.reset();
        VoxelModel.Colors colors = VoxelModel.Colors.of(CosmeticSelection.color(CosmeticItem.Category.BACK));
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
