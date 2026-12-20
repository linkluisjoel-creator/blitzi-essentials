package de.blitzi.blitziessentials.companions;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/** Zeichnet drehbare 3D-Vorschauen von Begleitern in Menüs. */
public final class CompanionPreview {
    private CompanionPreview() {}

    private static final Map<Species, LivingEntity> ENTITIES = new HashMap<>();
    private static ClientLevel cachedLevel;

    private static LivingEntity entity(Species s) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;
        if (level != cachedLevel) {
            ENTITIES.clear();
            cachedLevel = level;
        }
        return ENTITIES.computeIfAbsent(s, sp -> CompanionController.create(sp, level));
    }

    /**
     * Zeichnet eine Art im Rechteck (x1,y1)-(x2,y2).
     *
     * @param yaw   Drehung in Grad
     * @param time  Animationszeit (Ticks)
     */
    public static void render(GuiGraphics g, Species s, int x1, int y1, int x2, int y2, float yaw, int armorColor, float time) {
        LivingEntity e = entity(s);
        if (e == null) return;
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).createRenderState(e, 1f);
        if (!(state instanceof LivingEntityRenderState ls)) return;
        state.lightCoords = LightTexture.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        state.ageInTicks = time;
        ls.bodyRot = 180f + yaw;
        ls.yRot = 0;
        ls.xRot = 0;
        ls.scale = s.scale();
        if (s.customModel()) ls.isInvisibleToPlayer = true;
        ((FabricRenderState) state).setData(CompanionRenderInfo.KEY, new CompanionRenderInfo(s, armorColor, 0f, time, false));

        float h = e.getBbHeight() * s.scale();
        float w = e.getBbWidth() * s.scale();
        if (s.customModel()) {
            // Eigene Modelle: Größe passend zum Modell statt zum Trägertier
            boolean dragon = "dragon".equals(s.model());
            h = (dragon ? 0.8f : 1.15f) * s.scale();
            w = (dragon ? 1.1f : 0.6f) * s.scale();
        }
        h += 0.25f; // Platz für den Helm
        float size = Math.min((y2 - y1) * 0.8f / h, (x2 - x1) * 0.6f / Math.max(w, 0.3f));
        Quaternionf pitch = new Quaternionf().rotateX(15f * (float) Math.PI / 180f);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(pitch);
        Vector3f translation = new Vector3f(0, h / 2f + 0.03f, 0);
        g.submitEntityRenderState(state, size, translation, rotation, pitch.conjugate(new Quaternionf()), x1, y1, x2, y2);
    }
}
