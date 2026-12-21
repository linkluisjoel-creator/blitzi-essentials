package de.blitzi.blitziessentials.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Zeichnet den eigenen Himmel als Würfel (statt des Vanilla-Himmels). */
public final class CustomSkyRenderer {
    private CustomSkyRenderer() {}

    @Nullable private static GpuBuffer cube;

    /** Würfel aus 6 Seiten, jede doppelt (beide Drehrichtungen), damit nichts weggeschnitten wird. */
    private static GpuBuffer cube() {
        if (cube != null) return cube;
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(48 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            float[][] corners = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
            for (float[][] f : SkyTexture.FACES) {
                for (int pass = 0; pass < 2; pass++) {
                    for (int k = 0; k < 4; k++) {
                        float[] c = corners[pass == 0 ? k : 3 - k];
                        float u = c[0] * 2 - 1, v = c[1] * 2 - 1;
                        float x = (f[0][0] + u * f[1][0] + v * f[2][0]) * 100;
                        float y = (f[0][1] + u * f[1][1] + v * f[2][1]) * 100;
                        float z = (f[0][2] + u * f[1][2] + v * f[2][2]) * 100;
                        b.addVertex(x, y, z).setUv(c[0], c[1]).setColor(-1);
                    }
                }
            }
            try (MeshData mesh = b.buildOrThrow()) {
                cube = RenderSystem.getDevice().createBuffer(() -> "Blitzi sky cube", 40, mesh.vertexBuffer());
            }
        }
        return cube;
    }

    /** Wird der eigene Himmel gerade gezeichnet? (Gleiche Bedingungen wie Vanilla: nicht in Lava, nicht blind.) */
    public static boolean shouldRender(@Nullable ClientLevel level, Camera camera) {
        if (!SkyManager.active(level)) return false;
        FogType fog = camera.getFluidInCamera();
        if (fog == FogType.POWDER_SNOW || fog == FogType.LAVA) return false;
        return !(camera.entity() instanceof LivingEntity le && (le.hasEffect(MobEffects.BLINDNESS) || le.hasEffect(MobEffects.DARKNESS)));
    }

    /** Im Sky-Pass (Render-Thread). */
    public static void render(ClientLevel level, SkyRenderer vanilla, SkyRenderState state) {
        BlitziConfig.Sky cfg = BlitziConfig.get().sky;
        List<SkyManager.Layer> layers = SkyManager.layers(level);
        boolean overworld = SkyManager.isOverworldLike(level);
        float rain = overworld ? 0.45f + 0.55f * state.rainBrightness : 1f;
        float bright = cfg.brightness * rain;

        if (!layers.isEmpty()) {
            Matrix4fStack mv = RenderSystem.getModelViewStack();
            mv.pushMatrix();
            mv.rotateY((float) Math.toRadians(SkyManager.rotationDegrees()));
            GpuTextureView color = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
            GpuTextureView depth = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            GpuBuffer indexBuffer = indices.getBuffer(72);
            var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            for (SkyManager.Layer layer : layers) {
                GpuBufferSlice transform = RenderSystem.getDynamicUniforms()
                        .writeTransform(mv, new Vector4f(bright, bright, bright, layer.alpha()), new Vector3f(), new Matrix4f());
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                        .createRenderPass(() -> "Blitzi sky", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(RenderPipelines.END_SKY);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", transform);
                    pass.setVertexBuffer(0, cube());
                    pass.setIndexBuffer(indexBuffer, indices.type());
                    for (int f = 0; f < 6; f++) {
                        DynamicTexture tex = layer.texture().face(f);
                        if (tex == null) continue;
                        pass.bindTexture("Sampler0", tex.getTextureView(), sampler);
                        pass.drawIndexed(0, f * 12, 12, 1);
                    }
                }
            }
            mv.popMatrix();
        }

        // Sonne und Mond (ohne Vanilla-Sterne) nur in der Oberwelt
        if (cfg.sunMoon && overworld && state.moonPhase != null) {
            vanilla.renderSunMoonAndStars(new PoseStack(), state.sunAngle, state.moonAngle, state.starAngle,
                    state.moonPhase, state.rainBrightness, 0f);
        }
    }
}
