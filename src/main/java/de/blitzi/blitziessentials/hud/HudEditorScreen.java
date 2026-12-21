package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * HUD-Editor: Das Spiel wird abgedunkelt, alle eingeschalteten Elemente können gezogen werden.
 *  - Linksklick + Ziehen = verschieben (rastet an Rändern, Mitte und anderen Elementen ein)
 *  - Mausrad = Größe
 *  - Rechtsklick = Element-Einstellungen (Farbe, Hintergrund, Transparenz, Schatten, Ausrichtung)
 */
public class HudEditorScreen extends Screen {

    private static final int SNAP = 4;        // Einrast-Abstand in Pixeln
    private static final int EDGE_MARGIN = 2; // Abstand zum Bildschirmrand beim Einrasten
    private static final List<String> BUILTIN = List.of("PvP", "Clean", "Aufnahme");

    @Nullable private final Screen parent;

    /** Element, das gerade gezogen wird, und der Griff-Abstand. */
    @Nullable private HudElement dragging;
    private double grabX, grabY;
    /** Element, dessen Einstellungen offen sind (Rechtsklick). */
    @Nullable private HudElement selected;
    /** Liste aller Elemente mit Schaltern offen? */
    private boolean showList;

    /** Hilfslinien beim Ziehen (GUI-Pixel). */
    private final List<Integer> guideX = new ArrayList<>();
    private final List<Integer> guideY = new ArrayList<>();

    // Bereich der eingeblendeten Panels (für Hintergrund und Klick-Prüfung)
    private int panelX, panelY, panelW, panelH;
    private int barX, barY, barW, barH;

    @Nullable private Component toast;
    private long toastUntil;

    public HudEditorScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.hud.title"));
        this.parent = parent;
    }

    /** Anzeigename eines Profils: eingebaute Profile werden übersetzt, eigene bleiben wie benannt. */
    private static Component profileName(String name) {
        return BUILTIN.contains(name) ? t("profile.name." + name.toLowerCase(java.util.Locale.ROOT)) : Component.literal(name);
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.hud." + key, args);
    }

    private void showToast(Component text) {
        toast = text;
        toastUntil = System.currentTimeMillis() + 2500;
    }

    // ===================== Aufbau =====================

    @Override
    protected void init() {
        panelW = panelH = barW = barH = 0;
        if (dragging != null) return; // beim Ziehen nichts im Weg
        if (selected != null) {
            initElementPanel(selected);
        } else if (showList) {
            initListPanel();
        } else {
            initToolbar();
        }
    }

    /** Werkzeugleiste in der Bildschirmmitte. */
    private void initToolbar() {
        var d = HudConfig.data();
        List<RoundedButton> buttons = new ArrayList<>();
        buttons.add(new RoundedButton(0, 0, 0, 18, t("elements"), b -> {
            showList = true;
            rebuildWidgets();
        }).accent(Theme.BLUE));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("profile", profileName(d.active)), b -> {
            List<String> names = new ArrayList<>(d.profiles.keySet());
            d.active = names.get((names.indexOf(d.active) + 1) % names.size());
            HudConfig.save();
            showToast(t("profile.switched", profileName(d.active)));
            rebuildWidgets();
        }).accent(Theme.PURPLE));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("profile.new"), b -> openNewProfile()));
        if (!BUILTIN.contains(d.active)) {
            buttons.add(new RoundedButton(0, 0, 0, 18, t("profile.delete"), b -> {
                d.profiles.remove(d.active);
                d.active = "PvP";
                HudConfig.save();
                rebuildWidgets();
            }).confirm(t("sure")));
        }
        buttons.add(new RoundedButton(0, 0, 0, 18, t("export"), b -> openExport()));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("import"), b -> openImport()));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("reset"), b -> {
            HudConfig.resetActive();
            showToast(t("reset.done"));
            rebuildWidgets();
        }).confirm(t("sure")));
        buttons.add(new RoundedButton(0, 0, 0, 18, t(d.enabled ? "hud_on" : "hud_off"), b -> {
            d.enabled = !d.enabled;
            HudConfig.save();
            rebuildWidgets();
        }).accent(d.enabled ? Theme.GREEN : Theme.RED).selected(d.enabled));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("done"), b -> onClose()).accent(Theme.GREEN));

        // Breiten aus dem Text, bei Bedarf auf mehrere Reihen umbrechen
        int maxRow = Math.min(width - 16, 520);
        List<List<RoundedButton>> rows = new ArrayList<>();
        List<Integer> rowWidths = new ArrayList<>();
        List<RoundedButton> row = new ArrayList<>();
        int rw = 0;
        for (RoundedButton b : buttons) {
            int bw = font.width(b.getMessage()) + 12;
            b.setWidth(bw);
            if (!row.isEmpty() && rw + 4 + bw > maxRow) {
                rows.add(row);
                rowWidths.add(rw);
                row = new ArrayList<>();
                rw = 0;
            }
            rw += (row.isEmpty() ? 0 : 4) + bw;
            row.add(b);
        }
        rows.add(row);
        rowWidths.add(rw);

        barW = rowWidths.stream().max(Integer::compare).orElse(0) + 12;
        barH = rows.size() * 22 + 18;
        barX = (width - barW) / 2;
        barY = height / 2 - barH / 2 - 10;
        int y = barY + 16;
        for (int r = 0; r < rows.size(); r++) {
            int x = (width - rowWidths.get(r)) / 2;
            for (RoundedButton b : rows.get(r)) {
                b.setPosition(x, y);
                addRenderableWidget(b);
                x += b.getWidth() + 4;
            }
            y += 22;
        }
    }

    /** Alle Elemente mit eigenem Schalter (2+ Spalten, je nach Platz). */
    private void initListPanel() {
        int n = HudElements.ALL.size();
        int rowH = 17;
        int availH = height - 70;
        int perCol = Math.max(1, Math.min(n, availH / rowH));
        int cols = (n + perCol - 1) / perCol;
        perCol = (n + cols - 1) / cols;
        int colW = Math.min(150, (width - 30) / cols - 6);
        panelW = cols * (colW + 6) + 14;
        panelH = perCol * rowH + 50;
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        for (int i = 0; i < n; i++) {
            HudElement e = HudElements.ALL.get(i);
            int c = i / perCol, r = i % perCol;
            addRenderableWidget(new ToggleSwitch(panelX + 10 + c * (colW + 6), panelY + 20 + r * rowH, colW, 15, e.name(),
                    () -> HudConfig.get(e).enabled, v -> {
                HudConfig.get(e).enabled = v;
                HudConfig.save();
            }));
        }
        addRenderableWidget(new RoundedButton(panelX + (panelW - 90) / 2, panelY + panelH - 24, 90, 18, t("done"), b -> {
            showList = false;
            rebuildWidgets();
        }).accent(Theme.GREEN));
    }

    private static final String[] ALIGNS = {"LEFT", "CENTER", "RIGHT"};

    /** Einstellungen eines Elements (Rechtsklick). */
    private void initElementPanel(HudElement e) {
        HudConfig.ElementSettings s = HudConfig.get(e);
        int colW = Math.min(124, (width - 34) / 2);
        panelW = colW * 2 + 26;
        int x1 = 0, x2 = 0; // werden unten gesetzt
        int rows = 5;
        panelH = 20 + rows * 21 + 26;
        // Panel neben das Element setzen, aber im Bildschirm halten
        float[] b = HudRenderer.bounds(width, height, e, s, true);
        int px = (int) (b[0] + b[2] + 6);
        if (px + panelW > width - 4) px = (int) b[0] - panelW - 6;
        panelX = Mth.clamp(px, 4, Math.max(4, width - panelW - 4));
        panelY = Mth.clamp((int) b[1], 4, Math.max(4, height - panelH - 4));
        x1 = panelX + 10;
        x2 = x1 + colW + 6;
        int y = panelY + 20;

        // linke Spalte: Größe, Transparenz, Farben, HEX
        addRenderableWidget(new RoundedSlider(x1, y, colW, 18, 0.5, 3, 0.05, s.scale,
                v -> t("scale", String.format(Locale.ROOT, "%.2f", v)), v -> {
            s.scale = (float) v;
            HudConfig.save();
        }));
        addRenderableWidget(RoundedSlider.ofInt(x1, y + 21, colW, 18, 0, 100, 5, Math.round(s.bgAlpha * 100),
                v -> t("bg_alpha", v), v -> {
            s.bgAlpha = v / 100f;
            HudConfig.save();
        }));
        addRenderableWidget(new ColorPalette(x1, y + 42, colW, () -> s.color, c -> {
            s.color = c & 0xFFFFFF;
            HudConfig.save();
            rebuildWidgets();
        }));
        int palH = ColorPalette.rowsHeight(colW);
        EditBox hex = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, x1, y + 45 + palH, colW, 16, t("hex"));
        hex.setMaxLength(7);
        hex.setValue(RenderUtil.toHex(s.color));
        hex.setResponder(v -> {
            int c = RenderUtil.parseHex(v);
            if (c >= 0) {
                s.color = c;
                HudConfig.save();
            }
        });
        addRenderableWidget(hex);
        panelH = Math.max(panelH, 20 + 45 + palH + 18 + 26);

        // rechte Spalte: Hintergrund, Schatten, Ausrichtung, Modus, Ausblenden
        addRenderableWidget(new ToggleSwitch(x2, y, colW, 18, t("background"), () -> s.background, v -> {
            s.background = v;
            HudConfig.save();
        }));
        addRenderableWidget(new ToggleSwitch(x2, y + 21, colW, 18, t("shadow"), () -> s.shadow, v -> {
            s.shadow = v;
            HudConfig.save();
        }));
        addRenderableWidget(new RoundedButton(x2, y + 42, colW, 18, t("align", t("align." + s.align.toLowerCase(Locale.ROOT))), btn -> {
            int i = java.util.Arrays.asList(ALIGNS).indexOf(s.align);
            s.align = ALIGNS[(i + 1) % ALIGNS.length];
            HudConfig.save();
            rebuildWidgets();
        }));
        String[] modes = e.modes();
        int ry = y + 63;
        if (modes.length > 0) {
            if (java.util.Arrays.asList(modes).indexOf(s.mode) < 0) s.mode = modes[0];
            addRenderableWidget(new RoundedButton(x2, ry, colW, 18, t("mode", t("mode." + s.mode.toLowerCase(Locale.ROOT))), btn -> {
                int i = java.util.Arrays.asList(modes).indexOf(s.mode);
                s.mode = modes[(i + 1) % modes.length];
                HudConfig.save();
                rebuildWidgets();
            }));
            ry += 21;
        }
        addRenderableWidget(new RoundedButton(x2, ry, colW, 18, t("hide"), btn -> {
            s.enabled = false;
            HudConfig.save();
            selected = null;
            rebuildWidgets();
        }).accent(Theme.RED));

        addRenderableWidget(new RoundedButton(panelX + (panelW - 90) / 2, panelY + panelH - 24, 90, 18, t("close"), btn -> {
            selected = null;
            rebuildWidgets();
        }).accent(Theme.GREEN));
    }

    // ===================== Profile & Codes =====================

    private void openNewProfile() {
        minecraft.setScreen(new TextInputScreen(this, t("profile.new"), t("profile.new.msg"), "", 24, t("create"), name -> {
            name = name.trim();
            if (name.isEmpty()) return t("error.empty");
            if (HudConfig.data().profiles.containsKey(name)) return t("error.exists");
            HudConfig.data().profiles.put(name, HudConfig.copy(HudConfig.layout()));
            HudConfig.data().active = name;
            HudConfig.save();
            return null;
        }));
    }

    private void openExport() {
        String code = HudConfig.exportActive();
        minecraft.setScreen(new TextInputScreen(this, t("export"), t("export.msg"), code, 32767, null, null)
                .extra(t("copy"), s -> {
                    minecraft.keyboardHandler.setClipboard(s.getValue());
                    s.setStatus(t("copied"), Theme.GREEN);
                }));
    }

    private void openImport() {
        minecraft.setScreen(new TextInputScreen(this, t("import"), t("import.msg"), "", 32767, t("import"), code -> {
            var layout = HudConfig.parse(code);
            if (layout == null) return t("error.code");
            var target = HudConfig.layout();
            layout.forEach((k, v) -> {
                if (v != null && HudElements.byId(k) != null) target.put(k, v);
            });
            HudConfig.load(); // prüft/klemmt alle Werte und speichert
            return null;
        }).extra(t("paste"), s -> s.setValue(minecraft.keyboardHandler.getClipboard())));
    }

    // ===================== Maus =====================

    @Nullable
    private HudElement elementAt(double mx, double my) {
        // von oben (zuletzt gezeichnet) nach unten suchen
        for (int i = HudElements.ALL.size() - 1; i >= 0; i--) {
            HudElement e = HudElements.ALL.get(i);
            HudConfig.ElementSettings s = HudConfig.get(e);
            if (!s.enabled) continue;
            float[] b = HudRenderer.bounds(width, height, e, s, true);
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) return e;
        }
        return null;
    }

    private boolean overPanel(double mx, double my) {
        return (panelW > 0 && mx >= panelX && mx < panelX + panelW && my >= panelY && my < panelY + panelH)
                || (barW > 0 && mx >= barX && mx < barX + barW && my >= barY && my < barY + barH);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        if (overPanel(mx, my)) return true;
        if (showList) return true; // Liste ist modal
        HudElement e = elementAt(mx, my);
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            selected = e;
            rebuildWidgets();
            return true;
        }
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (e == null) {
                if (selected != null) {
                    selected = null;
                    rebuildWidgets();
                }
                return false;
            }
            float[] b = HudRenderer.bounds(width, height, e, HudConfig.get(e), true);
            dragging = e;
            grabX = mx - b[0];
            grabY = my - b[1];
            selected = null;
            rebuildWidgets();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == null) return super.mouseDragged(event, dx, dy);
        HudConfig.ElementSettings s = HudConfig.get(dragging);
        float[] b = HudRenderer.bounds(width, height, dragging, s, true);
        float w = b[2], h = b[3];
        float x = (float) (event.x() - grabX), y = (float) (event.y() - grabY);
        guideX.clear();
        guideY.clear();
        boolean free = hasShiftDown(); // Shift = ohne Einrasten
        if (!free) {
            x = snap(x, w, width, true, guideX);
            y = snap(y, h, height, false, guideY);
        }
        x = Mth.clamp(x, 0, Math.max(0, width - w));
        y = Mth.clamp(y, 0, Math.max(0, height - h));
        s.x = width - w > 0 ? x / (width - w) : 0;
        s.y = height - h > 0 ? y / (height - h) : 0;
        return true;
    }

    private static boolean hasShiftDown() {
        var win = net.minecraft.client.Minecraft.getInstance().getWindow();
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(win, GLFW.GLFW_KEY_LEFT_SHIFT)
                || com.mojang.blaze3d.platform.InputConstants.isKeyDown(win, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    /**
     * Einrasten einer Achse: linke/obere Kante, Mitte und rechte/untere Kante werden mit
     * Bildschirmrand, Bildschirmmitte und den Kanten/Mitten der anderen Elemente verglichen.
     */
    private float snap(float pos, float size, int screen, boolean horizontal, List<Integer> guides) {
        List<Float> targets = new ArrayList<>();
        targets.add((float) EDGE_MARGIN);
        targets.add(screen - (float) EDGE_MARGIN);
        targets.add(screen / 2f);
        for (HudElement o : HudElements.ALL) {
            if (o == dragging) continue;
            HudConfig.ElementSettings os = HudConfig.get(o);
            if (!os.enabled) continue;
            float[] ob = HudRenderer.bounds(width, height, o, os, true);
            float start = horizontal ? ob[0] : ob[1];
            float len = horizontal ? ob[2] : ob[3];
            targets.add(start);
            targets.add(start + len);
            targets.add(start + len / 2f);
        }
        float best = SNAP + 1, result = pos, line = -1;
        float[] anchors = {0, size / 2f, size}; // Kante, Mitte, Kante des gezogenen Elements
        for (float a : anchors) {
            for (float t : targets) {
                float diff = Math.abs(pos + a - t);
                if (diff < best) {
                    best = diff;
                    result = t - a;
                    line = t;
                }
            }
        }
        if (line >= 0) guides.add(Math.round(line));
        return result;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            selected = null;
            dragging = null;
            guideX.clear();
            guideY.clear();
            HudConfig.save();
            rebuildWidgets();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (!overPanel(mx, my) && !showList) {
            HudElement e = elementAt(mx, my);
            if (e != null && sy != 0) {
                HudConfig.ElementSettings s = HudConfig.get(e);
                s.scale = Mth.clamp(Math.round((s.scale + (sy > 0 ? 0.1f : -0.1f)) * 20) / 20f, 0.5f, 3f);
                HudConfig.save();
                if (selected == e) rebuildWidgets();
                return true;
            }
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            // Escape geht eine Ebene zurück
            if (selected != null || showList) {
                selected = null;
                showList = false;
                rebuildWidgets();
                return true;
            }
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        HudConfig.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ===================== Zeichnen =====================

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000); // Spiel abgedunkelt
        // dezente Mittellinien als Orientierung
        g.fill(width / 2, 0, width / 2 + 1, height, 0x18FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x18FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        de.blitzi.blitziessentials.gui.BlitziScreen.resetAlpha();
        de.blitzi.blitziessentials.gui.Theme.tick();
        HudElement hovered = dragging != null ? dragging : (overPanel(mouseX, mouseY) || showList ? null : elementAt(mouseX, mouseY));
        for (HudElement e : HudElements.ALL) {
            HudConfig.ElementSettings s = HudConfig.get(e);
            if (!s.enabled) continue;
            float[] b = HudRenderer.drawElement(g, e, s, true);
            int color = e == selected ? Theme.ACCENT : e == hovered ? Theme.GREEN : 0x50FFFFFF;
            RenderUtil.outline(g, (int) b[0] - 1, (int) b[1] - 1, (int) Math.ceil(b[2]) + 2, (int) Math.ceil(b[3]) + 2, color);
        }

        // Hilfslinien
        for (int x : guideX) g.fill(x, 0, x + 1, height, 0xC03DDC84);
        for (int y : guideY) g.fill(0, y, width, y + 1, 0xC03DDC84);

        // Panels
        if (barW > 0) {
            RenderUtil.roundedBox(g, barX, barY, barW, barH, 6, Theme.PANEL, Theme.PANEL_BORDER);
            g.drawCenteredString(font, title, width / 2, barY + 5, Theme.TEXT);
        }
        if (panelW > 0) {
            RenderUtil.roundedBox(g, panelX, panelY, panelW, panelH, 6, Theme.PANEL, Theme.PANEL_BORDER);
            Component head = selected != null ? selected.name() : t("elements");
            g.drawCenteredString(font, head, panelX + panelW / 2, panelY + 6, Theme.TEXT);
        }

        super.render(g, mouseX, mouseY, partialTick);

        // Hinweis unten
        if (dragging == null && selected == null && !showList) {
            g.drawCenteredString(font, t("hint"), width / 2, height - 12, Theme.TEXT_DIM);
        }
        if (hovered != null && dragging == null) {
            String pct = String.format(Locale.ROOT, "%s  %d%% / %d%%  ×%.2f", hovered.name().getString(),
                    Math.round(HudConfig.get(hovered).x * 100), Math.round(HudConfig.get(hovered).y * 100), HudConfig.get(hovered).scale);
            g.drawString(font, pct, mouseX + 10, mouseY - 12, Theme.TEXT, true);
        }
        if (toast != null && System.currentTimeMillis() < toastUntil) {
            int tw = font.width(toast) + 16;
            RenderUtil.roundedBox(g, width - tw - 6, 6, tw, 18, 5, Theme.PANEL, Theme.GREEN);
            g.drawString(font, toast, width - tw + 2, 11, Theme.TEXT, false);
        }
    }
}
