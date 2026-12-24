package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Basis-Komponente aller HUD-Elemente (FPS, Rüstung, Zähler, …).
 *
 * Ein Element besteht aus Zeilen ({@link Line}): optionales Item-Symbol, Beschriftung (hellgrau) und Wert (weiß).
 * Alle Maße und Farben kommen aus {@link Theme}. Besondere Elemente (Keystrokes) überschreiben
 * {@link #measure} und {@link #draw}.
 *
 * Damit pro Bild nichts doppelt berechnet wird, holt der {@link HudRenderer} die Zeilen einmal ({@link #collect})
 * und gibt sie an measure/draw weiter.
 */
public abstract class HudElement {

    private final String id;
    private final boolean defaultOn;
    private final float defX, defY;

    /** Wiederverwendete Zeilenliste (kein neues Objekt pro Bild). */
    private final List<Line> buffer = new ArrayList<>(6);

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

    /** Zeichnet das Element selbst seinen Hintergrund (z. B. Keystrokes mit einzelnen Tasten)? */
    public boolean ownBackground() {
        return false;
    }

    /**
     * Eine Zeile: Symbol (optional), Beschriftung (hellgrau, darf leer sein), Wert (weiß) und Wertfarbe (-1 = Standard).
     */
    public record Line(@Nullable ItemStack icon, String label, String value, int color) {
        public Line(String value) {
            this(null, "", value, -1);
        }

        public Line(String label, String value) {
            this(null, label, value, -1);
        }

        public Line(@Nullable ItemStack icon, String value, int color) {
            this(icon, "", value, color);
        }
    }

    /** Inhalt füllen. preview = im Editor (Beispielwerte zeigen, wenn nichts da ist). Leer = Element wird ausgeblendet. */
    protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
    }

    /** Holt die Zeilen für dieses Bild (in eine wiederverwendete Liste). */
    public final List<Line> collect(HudConfig.ElementSettings s, boolean preview) {
        buffer.clear();
        lines(s, preview, buffer);
        return buffer;
    }

    /** Hat das Element gerade etwas anzuzeigen? */
    public boolean isEmpty(List<Line> lines) {
        return lines.isEmpty();
    }

    protected static final int PAD = Theme.PAD;
    protected static final int ICON = 16;

    private static int rowH(Line l) {
        return l.icon != null ? Theme.HUD_ICON_LINE : Theme.HUD_LINE;
    }

    /** Größe ohne Skalierung: {Breite, Höhe}. Leer = {0,0}. Schreibt in out (keine neuen Arrays). */
    public void measure(HudConfig.ElementSettings s, List<Line> lines, int[] out) {
        if (isEmpty(lines)) {
            out[0] = out[1] = 0;
            return;
        }
        Font font = Minecraft.getInstance().font;
        int labelW = 0, valueW = 0, iconW = 0, h = 0;
        for (Line l : lines) {
            if (l.icon != null) iconW = ICON + Theme.GAP;
            if (!l.label.isEmpty()) labelW = Math.max(labelW, font.width(l.label));
            valueW = Math.max(valueW, font.width(l.value));
            h += rowH(l);
        }
        int w = iconW + labelW + (labelW > 0 && valueW > 0 ? Theme.GAP : 0) + valueW;
        out[0] = w + PAD * 2;
        out[1] = h + PAD * 2 - (lines.get(lines.size() - 1).icon == null ? 2 : 0);
    }

    /**
     * Zeichnet ab (0,0) ohne Skalierung in der Breite w. Beschriftungen links, Werte rechtsbündig
     * (so springen Zahlen beim Ändern nicht hin und her). Ohne Beschriftung gilt die Ausrichtung des Elements.
     *
     * @param alpha Deckkraft 0 … 1 (Einblenden, Element-Deckkraft)
     */
    public void draw(GuiGraphics g, HudConfig.ElementSettings s, List<Line> lines, int w, float alpha) {
        Font font = Minecraft.getInstance().font;
        int y = PAD;
        int labelColor = RenderUtil.withAlpha(Theme.HUD_LABEL, alpha);
        int valueBase = (s.color & 0xFFFFFF) == 0xFFFFFF ? Theme.HUD_VALUE : 0xFF000000 | s.color;
        for (Line l : lines) {
            int rowH = rowH(l);
            int ty = y + (rowH - 8) / 2;
            int x = PAD;
            if (l.icon != null) {
                if (alpha > 0.5f) g.renderItem(l.icon, x, y);
                x += ICON + Theme.GAP;
            }
            int vc = RenderUtil.withAlpha(l.color >= 0 ? 0xFF000000 | l.color : valueBase, alpha);
            int vw = font.width(l.value);
            if (!l.label.isEmpty()) {
                g.drawString(font, l.label, x, ty, labelColor, s.shadow);
                g.drawString(font, l.value, w - PAD - vw, ty, vc, s.shadow);
            } else {
                int free = w - PAD - x;
                int vx = switch (s.align) {
                    case "LEFT" -> x;
                    case "CENTER" -> x + (free - vw) / 2;
                    default -> w - PAD - vw; // rechtsbündig: Zahlen stehen still
                };
                g.drawString(font, l.value, vx, ty, vc, s.shadow);
            }
            y += rowH;
        }
    }

    /** Ruhige Zustandsfarbe (Haltbarkeit): Standard → Gelb → Rot. -1 = normale Wertfarbe. */
    protected static int conditionColor(float fraction) {
        if (fraction > 0.3f) return -1;
        if (fraction > 0.15f) return 0xFFD166;
        return 0xFF6B6B;
    }
}
