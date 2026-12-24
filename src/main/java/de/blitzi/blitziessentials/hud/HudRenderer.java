package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/**
 * Zeichnet alle eingeschalteten HUD-Elemente im Spiel – alle mit derselben Basis (Hintergrund, Abstände, Farben aus {@link Theme}).
 *
 *  - Breite "klebt": wird ein Wert kürzer, bleibt das Element noch kurz so breit (Zahlen springen nicht).
 *  - Neue Elemente blenden in ca. 150 ms ein, Breitenänderungen gleiten (abschaltbar).
 *  - Elemente weichen den freien Zonen aus ({@link SafeZones}): Fadenkreuz, Hotbar, Chat, Bossleiste, Scoreboard, Trank-Symbole.
 *
 * Pro Bild werden keine neuen Objekte für die Positionen angelegt (feste Arrays).
 */
public final class HudRenderer {
    private HudRenderer() {}

    private static final int N = HudElements.ALL.size();
    private static final float[] ALPHA = new float[N];
    private static final float[] SHOWN_W = new float[N];
    private static final int[] STICKY_W = new int[N];
    private static final long[] SHRINK_SINCE = new long[N];
    /** Nach dieser Zeit (ms) darf ein Element wieder schmaler werden. */
    private static final long STICKY_MS = 1500;

    private static final int[] SIZE = new int[2];
    /** Wo jedes Element in diesem Bild wirklich gezeichnet wurde: {x0, y0, x1, y1}. */
    private static final float[][] DRAWN = new float[N][4];
    private static final boolean[] HAS = new boolean[N];
    /** Schon gezeichnete Elemente dieses Bildes (andere weichen ihnen aus). */
    private static final float[][] OCC = new float[N][];
    private static int occN;
    /** Zonen + gezeichnete Elemente zusammen (nur Verweise, keine Kopien). */
    private static final float[][] COMB = new float[N + 8][];
    private static final float[] POS = new float[2];
    private static long lastFrame = -1;

    /** Animationen im HUD an? (eigene Einstellung im HUD-Editor, Leistungsmodus schaltet sie ab) */
    public static boolean animate() {
        return HudConfig.data().animations && !de.blitzi.blitziessentials.config.BlitziConfig.get().general.performanceMode;
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.data().enabled || !LicenseManager.unlocked() || mc.options.hideGui) return;
        if (mc.screen instanceof HudEditorScreen) return; // der Editor zeichnet selbst
        if (mc.player == null) return;
        long now = Anim.now();
        float dt = lastFrame < 0 ? 0f : Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        float step = animate() ? dt * 1000f / Theme.ANIM_MS : 1f;

        int sw = g.guiWidth(), sh = g.guiHeight();
        SafeZones.update(sw, sh);
        beginFrame();
        for (int i = 0; i < N; i++) {
            HudElement e = HudElements.ALL.get(i);
            HudConfig.ElementSettings s = HudConfig.get(e);
            if (!s.enabled) {
                ALPHA[i] = 0;
                continue;
            }
            List<HudElement.Line> lines = e.collect(s, false);
            e.measure(s, lines, SIZE);
            if (SIZE[0] <= 0 || SIZE[1] <= 0) { // leer → ausblenden
                ALPHA[i] = 0;
                STICKY_W[i] = 0;
                continue;
            }
            // feste Breite: wachsen sofort, schrumpfen erst nach einer Weile
            int w = SIZE[0];
            if (w >= STICKY_W[i]) {
                STICKY_W[i] = w;
                SHRINK_SINCE[i] = 0;
            } else if (SHRINK_SINCE[i] == 0) {
                SHRINK_SINCE[i] = now;
            } else if (now - SHRINK_SINCE[i] > STICKY_MS) {
                STICKY_W[i] = w;
                SHRINK_SINCE[i] = 0;
            }
            int target = STICKY_W[i];
            boolean fresh = ALPHA[i] <= 0;
            ALPHA[i] = Math.min(1f, ALPHA[i] + step);
            if (fresh || !animate()) SHOWN_W[i] = target;
            else SHOWN_W[i] += (target - SHOWN_W[i]) * Math.min(1f, step * 2.5f);
            if (Math.abs(SHOWN_W[i] - target) < 0.5f) SHOWN_W[i] = target;
            float fade = animate() ? Anim.easeOutCubic(ALPHA[i]) : 1f;
            draw(g, i, e, s, lines, Math.round(SHOWN_W[i]), SIZE[1], sw, sh, fade, true);
        }
    }

    /**
     * Position (oben links) und Größe eines Elements in GUI-Pixeln: {x, y, w, h, rohe Breite, rohe Höhe}.
     * Für den Editor (Vorschau-Inhalt, ohne Ausweichen).
     */
    public static float[] bounds(int screenW, int screenH, HudElement e, HudConfig.ElementSettings s, boolean preview) {
        int[] m = new int[2];
        e.measure(s, e.collect(s, preview), m);
        float w = m[0] * s.scale, h = m[1] * s.scale;
        float x = s.x * Math.max(0, screenW - w);
        float y = s.y * Math.max(0, screenH - h);
        return new float[]{x, y, w, h, m[0], m[1]};
    }

    /** Vor dem Zeichnen aller Elemente eines Bildes. */
    public static void beginFrame() {
        occN = 0;
        java.util.Arrays.fill(HAS, false);
    }

    /** Wo ein Element zuletzt gezeichnet wurde ({x0, y0, x1, y1}) oder null. */
    public static float[] drawn(HudElement e) {
        int i = HudElements.indexOf(e);
        return i >= 0 && HAS[i] ? DRAWN[i] : null;
    }

    /**
     * Zeichnet ein Element im Editor – genau wie im Spiel (weicht Zonen und anderen Elementen aus),
     * außer free = true (das Element, das gerade gezogen wird). Gibt {x, y, w, h} zurück.
     */
    public static float[] drawPreview(GuiGraphics g, HudElement e, HudConfig.ElementSettings s, boolean free) {
        float[] b = bounds(g.guiWidth(), g.guiHeight(), e, s, true);
        if (b[4] <= 0 || b[5] <= 0) return b;
        draw(g, HudElements.indexOf(e), e, s, e.collect(s, true), (int) b[4], (int) b[5], g.guiWidth(), g.guiHeight(), 1f, !free);
        float[] d = drawn(e);
        if (d != null) {
            b[0] = d[0];
            b[1] = d[1];
        }
        return b;
    }

    /** Gemeinsame Zeichenfunktion für Spiel und Editor. */
    private static void draw(GuiGraphics g, int index, HudElement e, HudConfig.ElementSettings s, List<HudElement.Line> lines,
                             int w, int h, int sw, int sh, float fade, boolean avoid) {
        float scale = s.scale;
        float sw2 = w * scale, sh2 = h * scale;
        float x = s.x * Math.max(0, sw - sw2);
        float y = s.y * Math.max(0, sh - sh2);
        if (avoid) {
            // freien Zonen und schon gezeichneten Elementen gemeinsam ausweichen
            int n = 0;
            for (int i = 0; i < SafeZones.count(); i++) COMB[n++] = SafeZones.zone(i);
            for (int i = 0; i < occN; i++) COMB[n++] = OCC[i];
            SafeZones.resolve(Math.min(Math.max(0, x), sw - sw2), Math.min(Math.max(0, y), sh - sh2), sw2, sh2, sw, sh, COMB, n, POS);
            x = POS[0];
            y = POS[1];
        }
        x = Math.round(x);
        y = Math.round(y);
        if (index >= 0) {
            float[] d = DRAWN[index];
            d[0] = x - Theme.GAP / 2f;
            d[1] = y - Theme.GAP / 2f;
            d[2] = x + sw2 + Theme.GAP / 2f;
            d[3] = y + sh2 + Theme.GAP / 2f;
            HAS[index] = true;
            OCC[occN++] = d;
        }
        float alpha = fade * s.opacity;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        if (s.background && s.bgAlpha > 0 && !e.ownBackground()) {
            int bg = RenderUtil.withAlpha((Theme.HUD_BG & 0xFFFFFF) | 0xFF000000, s.bgAlpha * alpha);
            RenderUtil.roundedRect(g, 0, 0, w, h, Theme.RADIUS, bg);
        }
        e.draw(g, s, lines, w, alpha);
        g.pose().popMatrix();
    }
}
