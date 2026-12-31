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

        // ---- Oberteil (Körper + Arme, schmale Arme beim Alex-Skin) ----
        Wearable top = CosmeticSelection.wearable(Wearable.Slot.TOP);
        if (top != null) {
            VoxelModel m = top.model().get();
            m.reset();
            VoxelModel.Colors c = top.colors();
            boolean slim = isSlim(state);
            part(pose, collector, light, m, c, model.body, "body");
            part(pose, collector, light, m, c, model.rightArm, slim ? "rarm_s" : "rarm");
            part(pose, collector, light, m, c, model.leftArm, slim ? "larm_s" : "larm");
        }

        // ---- Schuhe ----
        Wearable shoes = CosmeticSelection.wearable(Wearable.Slot.SHOES);
        if (shoes != null) {
            VoxelModel m = shoes.model().get();
            m.reset();
            VoxelModel.Group flame = m.group("flame");
            if (flame != null) flame.scale = 0.7f + activity(state) * 0.3f + Mth.sin(t * 2.1f) * 0.15f;
            part(pose, collector, light, m, shoes.colors(), model.rightLeg, "rl");
            part(pose, collector, light, m, shoes.colors(), model.leftLeg, "ll");
        }

        // ---- Cape ----
        Wearable cape = CosmeticSelection.wearable(Wearable.Slot.CAPE);
        if (cape != null && state.chestEquipment.isEmpty()) {
            VoxelModel m = cape.model().get();
            m.reset();
            capePhysics(m.group("cape"), state);
            pose.pushPose();
            model.body.translateAndRotate(pose);
            m.render(pose, collector, light, cape.colors(), 1f);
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

    /** Zeichnet eine Gruppe des Modells an einem Körperteil. */
    private static void part(PoseStack pose, SubmitNodeCollector collector, int light, VoxelModel m, VoxelModel.Colors c,
                             net.minecraft.client.model.geom.ModelPart bodyPart, String group) {
        if (!bodyPart.visible) return;
        pose.pushPose();
        bodyPart.translateAndRotate(pose);
        m.renderPart(group, pose, collector, light, c, 1f);
        pose.popPose();
    }

    /** Hat der Spieler einen Skin mit schmalen Armen (Alex)? */
    private static boolean isSlim(AvatarRenderState state) {
        return state.skin != null && state.skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
    }

    /** Umhang-Physik wie beim Vanilla-Umhang (Schwung beim Laufen/Fallen). */
    private static void capePhysics(VoxelModel.Group cape, AvatarRenderState state) {
        if (cape == null) return;
        float x = 6f + state.capeLean / 2f + state.capeFlap;
        if (state.isCrouching) x += 25f;
        cape.xRot = VoxelModel.rad(Mth.clamp(x, 0f, 120f));
        cape.zRot = VoxelModel.rad(state.capeLean2 / 2f);
        cape.yRot = VoxelModel.rad(-state.capeLean2 / 2f);
    }

    /** Wie stark wird gerade geflogen/gelaufen? 0 = stehen, 1 = laufen, 2 = fliegen. */
    private static float activity(AvatarRenderState state) {
        Minecraft mc = Minecraft.getInstance();
        boolean flying = state.isFallFlying || (mc.player != null && mc.player.getAbilities().flying && !mc.player.onGround());
        if (flying) return 2f;
        return Math.min(1f, state.walkAnimationSpeed * 1.5f);
    }

    /**
     * Flügel-Animation (mit Nachschwingen der Spitze und Auffächern der Federn):
     *  - Stehen: ruhiges "Atmen"
     *  - Laufen: etwas weiter offen, lebhafter
     *  - Fliegen: kräftiges Schlagen, Spitze schwingt nach, Federn fächern beim Abschlag auf
     *  - Elytra-Gleiten: weit ausgebreitet, nur leichtes Zittern
     *  - Schleichen: eng angelegt, Federn zusammengefaltet
     */
    private static void renderWings(PoseStack pose, SubmitNodeCollector collector, int light, CosmeticWings w, AvatarRenderState state, float t) {
        VoxelModel m = w.model();
        m.reset();
        CosmeticWings.Kind kind = w.rig().kind();
        float act = activity(state);
        boolean glide = state.isFallFlying;
        float open, amp, speed, spread;
        if (state.isCrouching) {
            open = 66f; amp = 2f; speed = 0.05f; spread = 0.45f;
        } else if (glide) {
            open = 4f; amp = 3f; speed = 0.12f; spread = 1.05f;
        } else if (act >= 2f) {
            open = 12f; amp = 26f; speed = 0.5f; spread = 1f;
        } else {
            open = 26f - act * 6f; amp = 4f + act * 4f; speed = 0.08f + act * 0.1f; spread = 0.86f + act * 0.08f;
        }
        if (kind == CosmeticWings.Kind.BUTTERFLY) { amp *= 2.2f; speed *= 1.6f; }
        float ph = t * speed;
        float s1 = Mth.sin(ph), s2 = Mth.sin(ph - 0.75f);
        float yOpen = open + (kind == CosmeticWings.Kind.BUTTERFLY ? amp * (0.5f + 0.5f * s1) : amp * 0.35f * (0.5f + 0.5f * s1));
        // beim Abschlag (s1 < 0 → Flügel unten) Federn voll auf, beim Aufschlag etwas zusammen
        float fan = spread - (act >= 2f ? 0.18f * Math.max(0f, s1) : 0f);

        VoxelModel.Group l = m.group("wl"), r = m.group("wr");
        l.yRot = VoxelModel.rad(-yOpen);
        r.yRot = VoxelModel.rad(yOpen);
        for (int side : new int[]{1, -1}) {
            String p = side > 0 ? "l_" : "r_";
            VoxelModel.Group arm = m.group(p + "arm"), hand = m.group(p + "hand");
            if (kind != CosmeticWings.Kind.BUTTERFLY) {
                float lift = (act >= 2f ? amp : amp * 0.5f) * s1;
                if (arm != null) arm.zRot += side * VoxelModel.rad(lift);
                if (hand != null) hand.zRot += side * VoxelModel.rad(amp * 0.7f * s2 * (act >= 2f ? 1f : 0.5f));
            }
        }
        for (CosmeticWings.Feather f : w.rig().feathers()) {
            VoxelModel.Group g = m.group(f.group());
            if (g == null) continue;
            float deg = f.fold() + (f.base() - f.fold()) * fan;
            g.zRot = f.side() * VoxelModel.rad(deg);
        }
        if (state.isCrouching) pose.translate(0, 1.5f / 16f, 0.6f / 16f);
        pose.scale(w.size(), w.size(), w.size());
        m.render(pose, collector, light, new VoxelModel.Colors(0xFF000000 | CosmeticSelection.wingsColor(), 0xFF000000 | w.accent()), 1f);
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
                VoxelModel.Group halo = m.group("halo");
                if (halo != null) {
                    halo.y += Mth.sin(t * 0.08f) * 0.5f;
                    halo.yRot = t * 0.02f;
                }
                VoxelModel.Group tip = m.group("tip");
                if (tip != null) tip.xRot += VoxelModel.rad(bob * 0.5f);
            }
        }
        pose.translate(0, -8f / 16f, 0);
        // etwas größer, damit Helme nicht durchstechen
        float sc = state.headEquipment.isEmpty() ? 1.02f : 1.18f;
        pose.scale(sc, sc, sc);
        m.render(pose, collector, light, new VoxelModel.Colors(0xFF000000 | CosmeticSelection.hatColor(), 0xFF000000 | hat.accent()), 1f);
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
