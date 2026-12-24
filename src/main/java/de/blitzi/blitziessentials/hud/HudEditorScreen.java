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
    private static final List<String> BUILTIN = HudConfig.BUILTIN;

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
        return BUILTIN.contains(name) ? t("template." + name.toLowerCase(java.util.Locale.ROOT)) : Component.literal(name);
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

    /** Werkzeugleiste in der Bildschirmmitte: oben die drei Vorlagen, darunter die Werkzeuge. */
    private void initToolbar() {
        var d = HudConfig.data();
        List<RoundedButton> buttons = new ArrayList<>();
        // Vorlagen: Minimal, PvP, Voll
        for (String tpl : BUILTIN) {
            buttons.add(new RoundedButton(0, 0, 0, 18, t("template." + tpl.toLowerCase(Locale.ROOT)), b -> {
                d.active = tpl;
                HudConfig.save();
                showToast(t("profile.switched", profileName(tpl)));
                rebuildWidgets();
            }).selected(tpl.equals(d.active)).tooltip(t("template." + tpl.toLowerCase(Locale.ROOT) + ".tip")));
        }
        // eigenes Profil (wenn aktiv) weiterschalten
        buttons.add(new RoundedButton(0, 0, 0, 18, BUILTIN.contains(d.active) ? t("profile.own") : t("profile", profileName(d.active)), b -> {
            List<String> names = new ArrayList<>();
            for (String n : d.profiles.keySet()) if (!BUILTIN.contains(n)) names.add(n);
            if (names.isEmpty()) {
                openNewProfile();
                return;
            }
            int i = names.indexOf(d.active);
            d.active = names.get((i + 1) % names.size());
            HudConfig.save();
            showToast(t("profile.switched", profileName(d.active)));
            rebuildWidgets();
        }).selected(!BUILTIN.contains(d.active)).tooltip(t("profile.own.tip")));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("elements"), b -> {
            showList = true;
            rebuildWidgets();
        }));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("profile.new"), b -> openNewProfile()));
        if (!BUILTIN.contains(d.active)) {
            buttons.add(new RoundedButton(0, 0, 0, 18, t("profile.delete"), b -> {
                d.profiles.remove(d.active);
                d.active = "Minimal";
                HudConfig.save();
                rebuildWidgets();
            }).danger().confirm(t("sure")));
        }
        buttons.add(new RoundedButton(0, 0, 0, 18, t("export"), b -> openExport()));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("import"), b -> openImport()));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("reset_all"), b -> {
            HudConfig.resetActive();
            showToast(t("reset.done"));
            rebuildWidgets();
        }).danger().confirm(t("sure")));
        buttons.add(new RoundedButton(0, 0, 0, 18, t(d.animations ? "anim_on" : "anim_off"), b -> {
            d.animations = !d.animations;
            HudConfig.save();
            rebuildWidgets();
        }).selected(d.animations).tooltip(t("anim.tip")));
        buttons.add(new RoundedButton(0, 0, 0, 18, t(d.enabled ? "hud_on" : "hud_off"), b -> {
            d.enabled = !d.enabled;
            HudConfig.save();
            rebuildWidgets();
        }).selected(d.enabled));
        buttons.add(new RoundedButton(0, 0, 0, 18, t("done"), b -> onClose()).primary());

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

        barW = rowWidths.stream().max(Integer::compare).orElse(0) + 2 * Theme.PAD + 8;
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
        }).primary());
    }

    private static final String[] ALIGNS = {"LEFT", "CENTER", "RIGHT"};

    /** Einstellungen eines Elements (Rechtsklick): an/aus, Größe, Deckkraft, Hintergrund, Farbe, Zurücksetzen. */
    private void initElementPanel(HudElement e) {
        HudConfig.ElementSettings s = HudConfig.get(e);
        int colW = Math.min(124, (width - 34) / 2);
        int row = 21;
        panelW = colW * 2 + 2 * Theme.PAD + 14;
        int palH = ColorPalette.rowsHeight(colW);
        String[] modes = e.modes();
        int rightRows = 5 + (modes.length > 0 ? 1 : 0);
        int leftH = 3 * row + palH + 3;
        panelH = 20 + Math.max(leftH, rightRows * row) + 26;
        // Panel neben das Element setzen, aber im Bildschirm halten
        float[] b = HudRenderer.bounds(width, height, e, s, true);
        int px = (int) (b[0] + b[2] + 6);
        if (px + panelW > width - 4) px = (int) b[0] - panelW - 6;
        panelX = Mth.clamp(px, 4, Math.max(4, width - panelW - 4));
        panelY = Mth.clamp((int) b[1], 4, Math.max(4, height - panelH - 4));
        int x1 = panelX + Theme.PAD + 5;
        int x2 = x1 + colW + 4;
        int y = panelY + 20;

        // links: Größe, Deckkraft, Hintergrund-Deckkraft, Wertfarbe
        addRenderableWidget(new RoundedSlider(x1, y, colW, 18, 0.5, 3, 0.05, s.scale,
                v -> t("scale", Math.round(v * 100)), v -> {
            s.scale = (float) v;
            HudConfig.save();
        }));
        addRenderableWidget(RoundedSlider.ofInt(x1, y + row, colW, 18, 10, 100, 5, Math.round(s.opacity * 100),
                v -> t("opacity", v), v -> {
            s.opacity = v / 100f;
            HudConfig.save();
        }));
        addRenderableWidget(RoundedSlider.ofInt(x1, y + 2 * row, colW, 18, 0, 100, 5, Math.round(s.bgAlpha * 100),
                v -> t("bg_alpha", v), v -> {
            s.bgAlpha = v / 100f;
            HudConfig.save();
        }));
        addRenderableWidget(new ColorPalette(x1, y + 3 * row, colW, () -> s.color, c -> {
            s.color = c & 0xFFFFFF;
            HudConfig.save();
        }));

        // rechts: An/Aus, Hintergrund, Schatten, Ausrichtung, Modus, Zurücksetzen
        int ry = y;
        addRenderableWidget(new ToggleSwitch(x2, ry, colW, 18, t("visible"), () -> s.enabled, v -> {
            s.enabled = v;
            HudConfig.save();
        }));
        ry += row;
        addRenderableWidget(new ToggleSwitch(x2, ry, colW, 18, t("background"), () -> s.background, v -> {
            s.background = v;
            HudConfig.save();
        }));
        ry += row;
        addRenderableWidget(new ToggleSwitch(x2, ry, colW, 18, t("shadow"), () -> s.shadow, v -> {
            s.shadow = v;
            HudConfig.save();
        }));
        ry += row;
        addRenderableWidget(new RoundedButton(x2, ry, colW, 18, t("align", t("align." + s.align.toLowerCase(Locale.ROOT))), btn -> {
            int i = java.util.Arrays.asList(ALIGNS).indexOf(s.align);
            s.align = ALIGNS[(i + 1) % ALIGNS.length];
            HudConfig.save();
            rebuildWidgets();
        }));
        ry += row;
        if (modes.length > 0) {
            if (java.util.Arrays.asList(modes).indexOf(s.mode) < 0) s.mode = modes[0];
            addRenderableWidget(new RoundedButton(x2, ry, colW, 18, t("mode", t("mode." + s.mode.toLowerCase(Locale.ROOT))), btn -> {
                int i = java.util.Arrays.asList(modes).indexOf(s.mode);
                s.mode = modes[(i + 1) % modes.length];
                HudConfig.save();
                rebuildWidgets();
            }));
            ry += row;
        }
        addRenderableWidget(new RoundedButton(x2, ry, colW, 18, t("reset_element"), btn -> {
            HudConfig.resetElement(e);
            showToast(t("reset_element.done", e.name()));
            rebuildWidgets();
        }).danger());

        addRenderableWidget(new RoundedButton(panelX + (panelW - 90) / 2, panelY + panelH - 24, 90, 18, t("close"), btn -> {
            selected = null;
            rebuildWidgets();
        }).primary());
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
            float[] b = shown(e, s);
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) return e;
        }
        return null;
    }

    /** Grenzen {x, y, w, h} so, wie das Element zuletzt gezeichnet wurde (nach dem Ausweichen). */
    private float[] shown(HudElement e, HudConfig.ElementSettings s) {
        float[] b = HudRenderer.bounds(width, height, e, s, true);
        float[] d = HudRenderer.drawn(e);
        if (d != null) {
            b[0] = d[0] + Theme.GAP / 2f;
            b[1] = d[1] + Theme.GAP / 2f;
        }
        return b;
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
            HudConfig.ElementSettings es = HudConfig.get(e);
            float[] b = shown(e, es);
            // gespeicherte Position = dort, wo das Element gerade wirklich steht (es springt beim Greifen nicht)
            float[] raw = HudRenderer.bounds(width, height, e, es, true);
            es.x = width - raw[2] > 0 ? Mth.clamp(b[0] / (width - raw[2]), 0, 1) : 0;
            es.y = height - raw[3] > 0 ? Mth.clamp(b[1] / (height - raw[3]), 0, 1) : 0;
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
            float[] ob = shown(o, os);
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
        g.fill(0, 0, width, height, 0x88000000); // Spiel abgedunkelt
        // dezente Mittellinien als Orientierung
        g.fill(width / 2, 0, width / 2 + 1, height, 0x14FFFFFF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x14FFFFFF);
        // freie Zonen (Fadenkreuz, Hotbar, Chat, Bossleiste, Scoreboard, Trank-Symbole): Elemente weichen dort im Spiel aus
        SafeZones.update(width, height);
        for (int i = 0; i < SafeZones.count(); i++) {
            float[] z = SafeZones.zone(i);
            RenderUtil.roundedRect(g, (int) z[0], (int) z[1], (int) (z[2] - z[0]), (int) (z[3] - z[1]), Theme.RADIUS, 0x14FF6B6B);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        de.blitzi.blitziessentials.gui.BlitziScreen.resetAlpha();
        de.blitzi.blitziessentials.gui.Theme.tick();
        HudElement hovered = dragging != null ? dragging : (overPanel(mouseX, mouseY) || showList ? null : elementAt(mouseX, mouseY));
        HudRenderer.beginFrame();
        if (dragging != null && HudConfig.get(dragging).enabled) {
            // das gezogene Element zuerst und frei zeichnen – die anderen weichen ihm aus
            HudConfig.ElementSettings ds = HudConfig.get(dragging);
            float[] b = HudRenderer.drawPreview(g, dragging, ds, true);
            RenderUtil.roundedOutline(g, (int) b[0] - 1, (int) b[1] - 1, (int) Math.ceil(b[2]) + 2, (int) Math.ceil(b[3]) + 2, Theme.RADIUS, Theme.ACCENT);
        }
        for (HudElement e : HudElements.ALL) {
            HudConfig.ElementSettings s = HudConfig.get(e);
            if (!s.enabled || e == dragging) continue;
            float[] b = HudRenderer.drawPreview(g, e, s, false);
            int color = e == selected || e == hovered ? Theme.ACCENT : 0x30FFFFFF;
            RenderUtil.roundedOutline(g, (int) b[0] - 1, (int) b[1] - 1, (int) Math.ceil(b[2]) + 2, (int) Math.ceil(b[3]) + 2, Theme.RADIUS, color);
        }

        // Hilfslinien beim Einrasten
        int guide = RenderUtil.withAlpha(Theme.ACCENT, 0.8f);
        for (int x : guideX) g.fill(x, 0, x + 1, height, guide);
        for (int y : guideY) g.fill(0, y, width, y + 1, guide);

        // Panels
        if (barW > 0) {
            RenderUtil.roundedBox(g, barX, barY, barW, barH, Theme.RADIUS, Theme.PANEL, Theme.PANEL_BORDER);
            g.drawString(font, title, barX + Theme.PAD + 4, barY + 5, Theme.TEXT_DIM, false);
        }
        if (panelW > 0) {
            RenderUtil.roundedBox(g, panelX, panelY, panelW, panelH, Theme.RADIUS, Theme.PANEL, Theme.PANEL_BORDER);
            Component head = selected != null ? selected.name() : t("elements");
            g.drawString(font, head, panelX + Theme.PAD + 5, panelY + 6, Theme.TEXT, false);
        }

        super.render(g, mouseX, mouseY, partialTick);

        // Hinweis unten
        if (dragging == null && selected == null && !showList) {
            var lines = font.split(t("hint"), width - 16);
            for (int i = 0; i < lines.size(); i++) {
                var l = lines.get(i);
                g.drawString(font, l, (width - font.width(l)) / 2, height - 12 - (lines.size() - 1 - i) * 10, Theme.TEXT_DIM, false);
            }
        }
        if (hovered != null && dragging == null && selected == null) {
            String name = hovered.name().getString();
            int tw = font.width(name) + 2 * Theme.PAD;
            RenderUtil.roundedRect(g, mouseX + 8, mouseY - 14, tw, 12, Theme.RADIUS, Theme.PANEL);
            g.drawString(font, name, mouseX + 8 + Theme.PAD, mouseY - 12, Theme.TEXT, false);
        }
        if (toast != null && System.currentTimeMillis() < toastUntil) {
            int tw = font.width(toast) + 2 * Theme.PAD + 8;
            RenderUtil.roundedBox(g, width - tw - 6, 6, tw, 18, Theme.RADIUS, Theme.PANEL, Theme.ACCENT);
            g.drawString(font, toast, width - tw - 6 + Theme.PAD + 4, 11, Theme.TEXT, false);
        }
    }
}
