package de.blitzi.blitziessentials.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * Schwebender Text in der Welt.
 * - Billboard-Modus: dreht sich immer zur Kamera (z. B. "Pop #3" über dem Kopf)
 * - 3D-Modus: dicke Schrift aus mehreren Schichten, dreht sich um sich selbst (z. B. die große "67")
 */
public class FxText implements Fx {
    private final Supplier<Vec3> anchor;
    private final Component text;
    private final int rgb;
    private final int duration;
    private final float scale;
    private final float rise;
    private final boolean spin3d;
    private int age;

    /**
     * @param anchor   Position (kann einem Spieler folgen)
     * @param scale    Größe (0.025 = normaler Namensschild-Text)
     * @param rise     wie viele Blöcke der Text während der Laufzeit aufsteigt
     * @param spin3d   true = 3D-Schrift, die sich dreht; false = zur Kamera gedreht
     */
    public FxText(Supplier<Vec3> anchor, Component text, int rgb, int durationTicks, float scale, float rise, boolean spin3d) {
        this.anchor = anchor;
        this.text = text;
        this.rgb = rgb;
        this.duration = durationTicks;
        this.scale = scale;
        this.rise = rise;
        this.spin3d = spin3d;
    }

    @Override
    public boolean tick() {
        return ++age < duration;
    }

    @Override
    public void render(FxContext ctx) {
        float t = (age + ctx.partialTick()) / duration;
        float alpha = t < 0.7f ? 1f : 1f - (t - 0.7f) / 0.3f;
        float pop = Math.min(1f, (age + ctx.partialTick()) / 4f); // kurz "aufploppen"
        Font font = Minecraft.getInstance().font;
        FormattedCharSequence seq = text.getVisualOrderText();
        float w = font.width(seq);

        PoseStack pose = ctx.pose();
        pose.pushPose();
        ctx.translateTo(anchor.get().add(0, rise * t, 0));
        if (spin3d) {
            pose.mulPose(Axis.YP.rotationDegrees(t * 360f * 1.5f));
        } else {
            ctx.faceCamera();
        }
        float s = scale * (0.6f + 0.4f * pop);
        pose.scale(s, -s, s);

        if (spin3d) {
            // Mehrere Schichten hintereinander → wirkt wie dicke 3D-Schrift
            int layers = 8;
            for (int i = layers; i >= 0; i--) {
                pose.pushPose();
                pose.translate(0, 0, i * 0.6f);
                float shade = i == 0 ? 1f : 0.45f + 0.25f * (1f - (float) i / layers);
                int col = FxDraw.argb(shadeColor(rgb, shade), alpha);
                ctx.collector().submitText(pose, -w / 2f, -4f, seq, false, Font.DisplayMode.POLYGON_OFFSET, LightTexture.FULL_BRIGHT, col, 0, 0);
                pose.popPose();
            }
            // Rückseite lesbar machen
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.translate(0, 0, -layers * 0.6f - 0.1f);
            ctx.collector().submitText(pose, -w / 2f, -4f, seq, false, Font.DisplayMode.POLYGON_OFFSET, LightTexture.FULL_BRIGHT,
                    FxDraw.argb(rgb, alpha), 0, 0);
        } else {
            int bg = FxDraw.argb(0x000000, alpha * 0.4f);
            ctx.collector().submitText(pose, -w / 2f, 0, seq, false, Font.DisplayMode.SEE_THROUGH, LightTexture.FULL_BRIGHT,
                    FxDraw.argb(rgb, alpha), bg, 0);
        }
        pose.popPose();
    }

    private static int shadeColor(int rgb, float f) {
        int r = (int) (((rgb >> 16) & 0xFF) * f), g = (int) (((rgb >> 8) & 0xFF) * f), b = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (g << 8) | b;
    }
}
