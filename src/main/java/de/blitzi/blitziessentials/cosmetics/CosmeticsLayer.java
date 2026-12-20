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
