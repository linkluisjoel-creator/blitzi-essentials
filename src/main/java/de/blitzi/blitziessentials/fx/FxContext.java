package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/**
 * Alles, was ein Effekt zum Zeichnen braucht.
 *
 * @param pose        PoseStack im Kamera-Koordinatensystem (Ursprung = Kamera)
 * @param collector   Minecrafts Zeichen-Sammler (1.21.11 "submit"-System)
 * @param camera      Kamera (Position, Ausrichtung)
 * @param partialTick Anteil zwischen zwei Ticks (für flüssige Bewegungen)
 */
public record FxContext(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, float partialTick, ClientLevel level) {

    /** Verschiebt den PoseStack an eine Weltposition (vorher pushPose, danach popPose!). */
    public void translateTo(Vec3 world) {
        Vec3 cam = camera.pos;
        pose.translate(world.x - cam.x, world.y - cam.y, world.z - cam.z);
    }

    /** Dreht den PoseStack so, dass er zur Kamera zeigt (für Texte/Billboards). */
    public void faceCamera() {
        pose.mulPose(camera.orientation);
    }
}
