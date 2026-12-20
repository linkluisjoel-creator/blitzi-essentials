package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** Schwebender, rotierender Spielerkopf (mit dem echten Skin) über einer Position. */
public class FxHead implements Fx {
    /** Kopf + Hut-Schicht mit den UV-Koordinaten eines 64×64-Skins. */
    private static final ModelPart HEAD;

    static {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 8)
                .texOffs(32, 0).addBox(-4, -4, -4, 8, 8, 8, new CubeDeformation(0.5f)), PartPose.ZERO);
        HEAD = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("head");
    }

    private final Vec3 pos;
    private final Identifier skin;
    private final int duration;
    private int age;

    public FxHead(Vec3 pos, Identifier skin, int durationTicks) {
        this.pos = pos;
        this.skin = skin;
        this.duration = durationTicks;
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float a = age + ctx.partialTick();
        float t = a / duration;
        float alpha = t < 0.75f ? 1f : 1f - (t - 0.75f) / 0.25f;
        float grow = Math.min(1f, a / 8f);
        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(pos.add(0, 0.6 * t + Math.sin(a * 0.15) * 0.1, 0));
        pose.mulPose(Axis.YP.rotationDegrees(a * 8f));
        float s = 1.4f * grow;
        pose.scale(-s, -s, s); // Minecraft-Modelle stehen "auf dem Kopf"
        ctx.collector().submitModelPart(HEAD, pose, RenderTypes.entityTranslucent(skin), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, null, FxDraw.argb(0xFFFFFF, alpha), null);
        pose.popPose();
    }
}
