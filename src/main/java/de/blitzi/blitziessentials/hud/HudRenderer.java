package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.license.LicenseManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Zeichnet alle eingeschalteten HUD-Elemente im Spiel. */
public final class HudRenderer {
    private HudRenderer() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.data().enabled || !LicenseManager.unlocked() || mc.options.hideGui) return;
        if (mc.screen instanceof HudEditorScreen) return; // der Editor zeichnet selbst
        if (mc.player == null) return;
        for (HudElement e : HudElements.ALL) {
            HudConfig.ElementSettings s = HudConfig.get(e);
            if (s.enabled) drawElement(g, e, s, false);
        }
    }

    /** Position (oben links) und Größe eines Elements in GUI-Pixeln: {x, y, w, h} (w/h schon skaliert). */
    public static float[] bounds(GuiGraphics g, HudElement e, HudConfig.ElementSettings s, boolean preview) {
        return bounds(g.guiWidth(), g.guiHeight(), e, s, preview);
    }

    public static float[] bounds(int screenW, int screenH, HudElement e, HudConfig.ElementSettings s, boolean preview) {
        int[] m = e.measure(s, preview);
        float w = m[0] * s.scale, h = m[1] * s.scale;
        float x = s.x * Math.max(0, screenW - w);
        float y = s.y * Math.max(0, screenH - h);
        return new float[]{x, y, w, h, m[0], m[1]};
    }

    /** Zeichnet ein Element an seiner gespeicherten Position. Gibt die Grenzen zurück. */
    public static float[] drawElement(GuiGraphics g, HudElement e, HudConfig.ElementSettings s, boolean preview) {
        float[] b = bounds(g, e, s, preview);
        if (b[4] <= 0 || b[5] <= 0) return b;
        g.pose().pushMatrix();
        g.pose().translate(b[0], b[1]);
        g.pose().scale(s.scale, s.scale);
        if (s.background && s.bgAlpha > 0) {
            g.fill(0, 0, (int) b[4], (int) b[5], ((int) (s.bgAlpha * 255) << 24));
        }
        e.draw(g, s, (int) b[4], preview);
        g.pose().popMatrix();
        return b;
    }
}
