package de.blitzi.blitziessentials.colors;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.mixin.PostChainAccessor;
import de.blitzi.blitziessentials.mixin.PostPassAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.Map;

/**
 * Farbfilter über die ganze Welt (nicht über HUD/Menüs): Sättigung, Kontrast, Helligkeit, warm/kalt.
 * Nutzt den Bildfilter assets/blitziessentials/post_effect/color_grade.json und schreibt die Werte
 * jedes Bild neu in dessen Uniform-Puffer, damit die Regler sofort wirken.
 */
public final class ColorGrade {
    private ColorGrade() {}

    public static final Identifier ID = Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "color_grade");
    private static final String BLOCK = "ColorGrade";
    private static final int SIZE = 32; // vec4 + 4 floats (std140)

    /** Fertige Voreinstellungen: Sättigung, Kontrast, Helligkeit (Prozent), Wärme (-100 … 100). */
    public enum Preset {
        NORMAL(100, 100, 100, 0),
        VIVID(195, 108, 108, 0),
        INTENSE(240, 112, 108, 3),
        WINTER(120, 104, 98, -30),
        CINEMA(130, 122, 96, 18),
        WARM(160, 110, 104, 35),
        BW(0, 120, 102, 0);

        public final int saturation, contrast, brightness, warmth;

        Preset(int saturation, int contrast, int brightness, int warmth) {
            this.saturation = saturation;
            this.contrast = contrast;
            this.brightness = brightness;
            this.warmth = warmth;
        }

        public void applyTo(BlitziConfig.Colors c) {
            c.saturation = saturation;
            c.contrast = contrast;
            c.brightness = brightness;
            c.warmth = warmth;
            c.preset = name();
            c.snowWorld = this == WINTER; // Winter = Schnee auf dem Boden
        }
    }

    /** Wird aus dem GameRendererColorMixin direkt nach dem Zeichnen der Welt aufgerufen. */
    public static void apply(GraphicsResourceAllocator pool) {
        BlitziConfig.Colors c = BlitziConfig.get().colors;
        if (!c.enabled || !LicenseManager.unlocked()) return;
        if (c.saturation == 100 && c.contrast == 100 && c.brightness == 100 && c.warmth == 0) return; // nichts zu tun (Winterwelt läuft trotzdem)
        Minecraft mc = Minecraft.getInstance();
        PostChain chain = mc.getShaderManager().getPostChain(ID, LevelTargetBundle.MAIN_TARGETS);
        if (chain == null) return;
        try {
            upload(chain, c);
            chain.process(mc.getMainRenderTarget(), pool);
        } catch (Throwable t) {
            // z. B. wenn ein Shader-Mod (Iris) die Bildausgabe übernimmt: Filter abschalten statt abstürzen
            c.enabled = false;
            BlitziEssentialsClient.LOGGER.warn("Farbfilter abgeschaltet (nicht kompatibel)", t);
        }
    }

    private static void upload(PostChain chain, BlitziConfig.Colors c) {
        float w = c.warmth / 100f;
        float r = 1f + 0.12f * w, g = 1f + 0.02f * w, b = 1f - 0.14f * w;
        for (PostPass pass : ((PostChainAccessor) chain).blitzi$passes()) {
            Map<String, GpuBuffer> uniforms = ((PostPassAccessor) pass).blitzi$uniforms();
            GpuBuffer buf = uniforms.get(BLOCK);
            if (buf == null) continue;
            if ((buf.usage() & GpuBuffer.USAGE_COPY_DST) == 0) {
                // Minecraft legt den Puffer schreibgeschützt an → einmal durch einen beschreibbaren ersetzen
                GpuBuffer fresh = RenderSystem.getDevice().createBuffer(() -> "Blitzi ColorGrade",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, SIZE);
                uniforms.put(BLOCK, fresh);
                buf.close();
                buf = fresh;
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer data = Std140Builder.onStack(stack, SIZE)
                        .putVec4(r, g, b, 1f)
                        .putFloat(c.saturation / 100f)
                        .putFloat(c.contrast / 100f)
                        .putFloat(c.brightness / 100f)
                        .putFloat(0f)
                        .get();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buf.slice(), data);
            }
        }
    }
}
