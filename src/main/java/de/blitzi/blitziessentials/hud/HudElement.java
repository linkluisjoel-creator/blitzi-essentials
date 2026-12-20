package de.blitzi.blitziessentials.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein HUD-Element (z. B. FPS, Rüstung, Keystrokes).
 *
 * Die meisten Elemente bestehen aus Zeilen ({@link Line}: optionales Item-Symbol + Text).
 * Besondere Elemente (Keystrokes, Balken) überschreiben {@link #measure} und {@link #draw}.
 */
public abstract class HudElement {

    private final String id;
    private final boolean defaultOn;
    private final float defX, defY;

    protected HudElement(String id, boolean defaultOn, float defX, float defY) {
        this.id = id;
        this.defaultOn = defaultOn;
        this.defX = defX;
        this.defY = defY;
    }

    public String id() {
        return id;
    }

    public Component name() {
        return Component.translatable("blitziessentials.hud.el." + id);
    }

    public HudConfig.ElementSettings defaults() {
        return new HudConfig.ElementSettings(defaultOn, defX, defY);
    }

    /** Mögliche Werte für "mode" (leer = keine). */
    public String[] modes() {
        return new String[0];
    }

    /** Eine Zeile: Symbol (optional), Text und Farbe (-1 = Elementfarbe). */
    public record Line(@Nullable ItemStack icon, String text, int color) {
        public Line(String text) {
            this(null, text, -1);
        }
    }

    /** Inhalt als Zeilen. preview = im Editor (z. B. Beispielwerte zeigen, wenn nichts da ist). */
    protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
        return new ArrayList<>();
    }

    protected static final int PAD = 3;

    /** Größe ohne Skalierung: {Breite, Höhe}. Leer = {0,0} (wird dann nicht gezeichnet). */
    public int[] measure(HudConfig.ElementSettings s, boolean preview) {
        Font font = Minecraft.getInstance().font;
        List<Line> lines = lines(s, preview);
        if (lines.isEmpty()) return new int[]{0, 0};
        int w = 0, h = 0;
        for (Line l : lines) {
            w = Math.max(w, (l.icon != null ? 18 : 0) + font.width(l.text));
            h += l.icon != null ? 17 : 10;
        }
        return new int[]{w + PAD * 2, h + PAD * 2 - 1};
    }

    /** Zeichnet ab (0,0) ohne Skalierung. Breite w ist die gemessene Breite (für die Ausrichtung). */
    public void draw(GuiGraphics g, HudConfig.ElementSettings s, int w, boolean preview) {
        Font font = Minecraft.getInstance().font;
        int y = PAD;
        for (Line l : lines(s, preview)) {
            int lineW = (l.icon != null ? 18 : 0) + font.width(l.text);
            int x = switch (s.align) {
                case "RIGHT" -> w - PAD - lineW;
                case "CENTER" -> (w - lineW) / 2;
                default -> PAD;
            };
            int rowH = l.icon != null ? 17 : 10;
            if (l.icon != null) {
                g.renderItem(l.icon, x, y);
                x += 18;
            }
            int color = 0xFF000000 | (l.color >= 0 ? l.color : s.color);
            g.drawString(font, l.text, x, y + (rowH - 8) / 2 - (l.icon != null ? 0 : 1) + (l.icon != null ? 0 : 1), color, s.shadow);
            y += rowH;
        }
    }

    /** Farbe nach Zustand (Haltbarkeit): grün → gelb → rot. */
    protected static int conditionColor(float fraction) {
        if (fraction > 0.6f) return 0x3DDC84;
        if (fraction > 0.3f) return 0xFFE14D;
        if (fraction > 0.15f) return 0xFF9F1C;
        return 0xFF3B30;
    }
}
