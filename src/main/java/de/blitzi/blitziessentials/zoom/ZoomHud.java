package de.blitzi.blitziessentials.zoom;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;

/** Zoom-HUD: dunkler Rand (Vignette) und die Zoom-Stufe ("4.0x"). */
public final class ZoomHud {
    private ZoomHud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        if (!ZoomController.active()) return;
        BlitziConfig.Zoom cfg = BlitziConfig.get().zoom;
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        float p = Math.min(1f, (ZoomController.fovDivisor() - 1f) / Math.max(0.01f, ZoomController.strength() - 1f));
        if (cfg.vignette) {
            int a = (int) (p * 170);
            int dark = a << 24;
            int edge = Math.max(w, h) / 5;
            // vier weiche Ränder (dunkel außen → durchsichtig innen)
            g.fillGradient(0, 0, w, edge, dark, 0);
            g.fillGradient(0, h - edge, w, h, 0, dark);
            for (int i = 0; i < edge; i += 2) {
                int c = (int) (a * (1f - (float) i / edge)) << 24;
                g.fill(i, 0, i + 2, h, c);
                g.fill(w - i - 2, 0, w - i, h, c);
            }
        }
        if (cfg.showLevel) {
            String text = String.format(Locale.ROOT, "%.1fx", ZoomController.fovDivisor());
            int tw = mc.font.width(text);
            int alpha = (int) (Math.max(0.2f, p) * 255) << 24;
            g.drawString(mc.font, text, (w - tw) / 2, h / 2 + 14, alpha | 0xFFFFFF, true);
        }
    }
}
