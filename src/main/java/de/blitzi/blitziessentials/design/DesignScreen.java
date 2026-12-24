package de.blitzi.blitziessentials.design;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Toasts;
import de.blitzi.blitziessentials.gui.UI;
import de.blitzi.blitziessentials.gui.widget.ColorPicker;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.ScrollList;
import de.blitzi.blitziessentials.gui.widget.Tabs;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Design-Menü mit den Reitern Themes, Farben, Layout, Effekte und Teilen.
 * Rechts eine Live-Vorschau. Jede Änderung gilt sofort und wird automatisch gespeichert.
 */
public class DesignScreen extends OptionsScreen {

    private static int tab = 0;
    /** Welche Farbe im Reiter "Farben" bearbeitet wird (Index in {@link #SLOTS}). */
    private static int slot = 2;
    private static final String[] SLOTS = {"background", "panel", "accent", "accent2", "text", "border"};
    private static final Integer[] MODES = {0, 1, 2};
    private static final String[] TRANSITIONS = {"SLIDE", "FADE", "NONE"};

    /** UI-Größe wird erst beim Loslassen des Reglers übernommen (sonst springt alles unter der Maus). */
    private float pendingScale = -1;
    private boolean rebuildLater;

    public DesignScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.design.title"), parent);
    }

    private static Design d() {
        return BlitziConfig.get().design;
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.design." + key, args);
    }

    @Override
    protected int topReserved() {
        return 24;
    }

    @Override
    protected int rightReserved() {
        return Math.min(150, width / 3);
    }

    /** Spaltenbreite wie im OptionsScreen-Builder. */
    private int colW() {
        int usable = Math.min(width - 24 - rightReserved(), 440);
        return usable >= 300 ? (usable - 8) / 2 : usable;
    }

    @Override
    protected void changed() {
        Themes.apply();
        BlitziConfig.save();
    }

    /** Vor dem Ändern einer Farbe: aus dem gewählten Theme ein eigenes machen. */
    private static Design.Colors editable() {
        Design d = d();
        if (!"custom".equals(d.theme)) {
            d.custom = Themes.active().copy();
            d.theme = "custom";
        }
        return d.custom;
    }

    /** Setzt die Akzentfarbe des aktiven Designs (bei "Clean" direkt, sonst als eigenes Theme). */
    private static void setAccent(int rgb) {
        Design d = d();
        if ("clean".equals(d.theme)) {
            d.accent = rgb & 0xFFFFFF;
        } else {
            Design.Colors c = editable();
            c.accent = c.accent2 = 0xFF000000 | rgb;
            c.accentMode = 0;
        }
    }

    // ===================== Aufbau der Reiter =====================

    @Override
    protected void build(Builder b) {
        Design d = d();
        switch (tab) {
            case 0 -> buildThemes(b);
            case 1 -> buildColors(b, d);
            case 2 -> buildLayout(b, d);
            case 3 -> buildEffects(b, d);
            default -> buildShare(b, d);
        }
    }

    private void buildThemes(Builder b) {
        b.header(t("themes"));
        for (String id : Themes.PRESETS.keySet()) {
            b.tip(t("theme.tip")).tall(new ThemeCard(id), 30);
        }
        b.tip(t("theme.custom.tip")).tall(new ThemeCard("custom"), 30);
    }

    private void buildColors(Builder b, Design d) {
        b.header(t("accent"));
        // Die eine Akzentfarbe: gilt für Menüs und HUD
        int pw = colW();
        b.tip(t("accent.tip")).tall(new de.blitzi.blitziessentials.gui.widget.ColorPalette(0, 0, pw, () -> Themes.active().accent & 0xFFFFFF, c -> {
            setAccent(c);
            changed();
        }), de.blitzi.blitziessentials.gui.widget.ColorPalette.rowsHeight(pw));
        b.header(t("colors"));
        b.tip(t("slot.tip")).cycle(new Integer[]{0, 1, 2, 4, 5}, () -> slot, v -> slot = v,
                v -> t("slot", t("slot." + SLOTS[v])));
        int w = colW();
        // Farbwähler nie höher als der sichtbare Bereich (sonst würde er nie ganz angezeigt)
        int areaH = contentBottom() - 2 - contentTop() - topReserved();
        int ph = Math.max(60, Math.min(ColorPicker.heightFor(w), areaH - 6));
        b.tip(t("picker.tip")).tall(new ColorPicker(0, 0, w, ph, false,
                () -> get(Themes.active(), slot), c -> {
            if (slot == 2 || slot == 3) setAccent(c); else set(editable(), slot, c);
            changed();
        }), ph);
        b.tip(t("save_theme.tip")).button(t("save_theme"), btn -> saveAsTheme()).primary();
    }

    private void buildLayout(Builder b, Design d) {
        b.header(t("layout"));
        b.tip(t("scale.tip")).slider(0.75, 1.25, 0.05, () -> pendingScale > 0 ? pendingScale : d.uiScale, v -> pendingScale = (float) v,
                v -> t("scale", Math.round(v * 100)));
        b.tip(t("compact.tip")).toggle("blitziessentials.design.compact", () -> d.compact, v -> {
            d.compact = v;
            rebuildLater = true;
        });
        b.tip(t("fixed_buttons.tip")).toggle("blitziessentials.design.fixed_buttons", () -> d.showFixedButtons, v -> {
            d.showFixedButtons = v;
            rebuildLater = true;
        });
    }

    private void buildEffects(Builder b, Design d) {
        var g = BlitziConfig.get().general;
        b.header(t("effects"));
        b.tip(t("blur.tip")).toggle("blitziessentials.design.blur", () -> d.blur, v -> d.blur = v);
        b.tip(t("blur_strength.tip")).slider(1, 10, 1, () -> d.blurStrength, v -> d.blurStrength = (int) v, v -> t("blur_strength", (int) v));
        b.tip(t("panel_opacity.tip")).slider(0.4, 1, 0.05, () -> d.panelOpacity, v -> d.panelOpacity = (float) v,
                v -> t("panel_opacity", Math.round(v * 100)));
        b.tip(t("background.tip")).slider(0.3, 1, 0.05, () -> g.backgroundOpacity, v -> g.backgroundOpacity = (float) v,
                v -> t("background", Math.round(v * 100)));
        b.tip(t("animations.tip")).toggle("blitziessentials.design.animations", () -> g.animations, v -> g.animations = v);
        b.tip(t("particles.tip")).toggle("blitziessentials.design.particles", () -> g.menuParticles, v -> g.menuParticles = v);
        b.tip(t("anim_speed.tip")).slider(0.5, 2, 0.1, () -> d.animSpeed, v -> d.animSpeed = (float) v,
                v -> t("anim_speed", Math.round(v * 100)));
        b.tip(t("hover.tip")).toggle("blitziessentials.design.hover", () -> d.hover, v -> d.hover = v);
        b.tip(t("transition.tip")).cycle(TRANSITIONS, () -> d.transition, v -> d.transition = v,
                v -> t("transition", t("transition." + v.toLowerCase(java.util.Locale.ROOT))));
    }

    private void buildShare(Builder b, Design d) {
        b.header(t("share"));
        b.tip(t("export.tip")).button(t("export"), btn -> openExport());
        b.tip(t("import.tip")).button(t("import"), btn -> openImport());
        b.header(t("saved"));
        ScrollList<Design.Saved> list = new ScrollList<>(0, 0, 100, 96, 22, () -> d().saved, this::renderSaved, this::clickSaved);
        b.tip(t("saved.tip")).wide(list);
        list.setHeight(Math.max(22, Math.min(96, d.saved.size() * 22)));
        b.space(Math.max(0, list.getHeight() - row()) + 4);
        b.header(t("reset_header"));
        b.tip(t("reset.tip")).button(t("reset"), btn -> {
            BlitziConfig.get().design = new Design();
            changed();
            Toasts.success(t("reset.done"));
            rebuildLater = true;
        }).danger().confirm(t("reset.confirm"));
    }

    @Override
    protected void initExtra() {
        // Reiter oben
        int w = Math.min(width - rightReserved() - 24, 440);
        int x0 = (width - rightReserved() - w) / 2;
        List<Component> labels = List.of(t("tab.themes"), t("tab.colors"), t("tab.layout"), t("tab.effects"), t("tab.share"));
        addRenderableWidget(new Tabs(x0, contentTop(), w, 18, labels, tab, i -> {
            tab = i;
            refresh();
        }));
    }

    @Override
    public void tick() {
        super.tick();
        if (rebuildLater) {
            rebuildLater = false;
            changed();
            refresh();
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean r = super.mouseReleased(event);
        if (pendingScale > 0 && Math.abs(pendingScale - d().uiScale) > 0.001f) {
            d().uiScale = pendingScale;
            pendingScale = -1;
            changed();
            refresh(); // Menü in der neuen Größe aufbauen
        }
        return r;
    }

    // ===================== Farben lesen/setzen =====================

    private static int get(Design.Colors c, int i) {
        return switch (i) {
            case 0 -> c.background;
            case 1 -> c.panel;
            case 2 -> c.accent;
            case 3 -> c.accent2;
            case 4 -> c.text;
            default -> c.border;
        } | 0xFF000000;
    }

    private static void set(Design.Colors c, int i, int v) {
        v |= 0xFF000000;
        switch (i) {
            case 0 -> c.background = v;
            case 1 -> c.panel = v;
            case 2 -> c.accent = v;
            case 3 -> c.accent2 = v;
            case 4 -> c.text = v;
            default -> c.border = v;
        }
    }

    // ===================== Eigene Themes speichern, teilen, laden =====================

    private void saveAsTheme() {
        minecraft.setScreen(new TextInputScreen(this, t("save_theme"), t("save_theme.msg"), "", 24, t("save"), name -> {
            name = name.trim();
            if (name.isEmpty()) return t("error.empty");
            final String n = name;
            d().saved.removeIf(s -> s.name.equalsIgnoreCase(n));
            d().saved.add(new Design.Saved(n, Themes.active().copy()));
            changed();
            Toasts.success(t("saved.done", n));
            return null;
        }));
    }

    private void openExport() {
        String code = Themes.export(Themes.active());
        minecraft.setScreen(new TextInputScreen(this, t("export"), t("export.msg"), code, 32767, null, null)
                .extra(t("copy"), s -> {
                    minecraft.keyboardHandler.setClipboard(s.getValue());
                    s.setStatus(t("copied"), Theme.GREEN);
                }));
    }

    private void openImport() {
        minecraft.setScreen(new TextInputScreen(this, t("import"), t("import.msg"), "", 32767, t("import"), code -> {
            Design.Colors c = Themes.parse(code);
            if (c == null) return t("error.code");
            d().custom = c;
            d().theme = "custom";
            changed();
            Toasts.success(t("import.done"));
            return null;
        }).extra(t("paste"), s -> s.setValue(minecraft.keyboardHandler.getClipboard())));
    }

    // Zeile einer gespeicherten Theme: Farbfelder, Name, rechts Umbenennen und Löschen
    private void renderSaved(GuiGraphics g, Design.Saved s, int x, int y, int w, int h, boolean hov, int mx, int my) {
        float a = alpha();
        if (hov) RenderUtil.roundedRect(g, x + 1, y + 1, w - 2, h - 2, 4, RenderUtil.withAlpha(Theme.TILE_HOVER, a));
        swatches(g, s.colors, x + 4, y + 5, 12, a);
        g.drawString(font, RenderUtil.ellipsize(font, Component.literal(s.name), w - 130), x + 70, y + 7, col(Theme.TEXT), false);
        drawMini(g, x + w - 58, y + 3, 28, t("rename_short"), hov && mx >= x + w - 58 && mx < x + w - 30, Theme.BUTTON);
        drawMini(g, x + w - 28, y + 3, 26, Component.literal("✕"), hov && mx >= x + w - 28, Theme.DANGER);
    }

    private void drawMini(GuiGraphics g, int x, int y, int w, Component text, boolean hov, int color) {
        RenderUtil.roundedBox(g, x, y, w, 16, 4, col(hov ? Anim.lerpColor(color, 0xFFFFFFFF, 0.15f) : Theme.BUTTON), col(color == Theme.DANGER ? Theme.DANGER : Theme.BUTTON_BORDER));
        g.drawCenteredString(font, text, x + w / 2, y + 4, col(Theme.TEXT));
    }

    private void clickSaved(Design.Saved s, int index, double mx, double my) {
        int w = 0;
        for (var c : children()) if (c instanceof ScrollList<?> l) w = l.getWidth();
        if (mx >= w - 28) { // löschen
            d().saved.remove(s);
            changed();
            Toasts.show(t("deleted", s.name));
            refresh();
        } else if (mx >= w - 58) { // umbenennen
            minecraft.setScreen(new TextInputScreen(this, t("rename"), t("rename.msg"), s.name, 24, t("save"), name -> {
                if (name.trim().isEmpty()) return t("error.empty");
                s.name = name.trim();
                changed();
                return null;
            }));
        } else { // laden
            d().custom = s.colors.copy();
            d().theme = "custom";
            changed();
            Toasts.success(t("loaded", s.name));
        }
    }

    /** Fünf kleine Farbfelder eines Themes. */
    private static void swatches(GuiGraphics g, Design.Colors c, int x, int y, int size, float a) {
        int[] cols = {c.background, c.panel, c.accent, c.text};
        for (int i = 0; i < cols.length; i++) {
            RenderUtil.roundedBox(g, x + i * (size - 1), y, size, size, 2,
                    RenderUtil.withAlpha(cols[i] | 0xFF000000, a), RenderUtil.withAlpha(0x60000000, a));
        }
    }

    // ===================== Live-Vorschau rechts =====================

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        int x1 = width - rightReserved() + 4, x2 = width - 10;
        int y1 = contentTop(), y2 = contentBottom() - 2;
        int w = x2 - x1;
        g.drawString(font, t("preview"), x1 + 2, y1, col(Theme.TEXT_DIM), false);
        y1 += 12;
        // Mini-Hintergrund
        RenderUtil.roundedRect(g, x1, y1, w, y2 - y1, Theme.radius(20) + 2, RenderUtil.withAlpha(Theme.BACKDROP, a));
        // Mini-Fenster
        int px = x1 + 6, py = y1 + 6, pw = w - 12, ph = y2 - y1 - 12;
        RenderUtil.roundedBox(g, px, py, pw, ph, Theme.radius(20) + 2, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        g.drawString(font, "BLZ", px + (pw - font.width("BLZ")) / 2, py + 6, col(Theme.TEXT), false);
        UI.accentLine(g, px + pw / 2 - 18, py + 16, 36, 2, a);
        // Karte
        int cy = py + 24;
        UI.card(g, px + 6, cy, pw - 12, 26, 0f, a);
        RenderUtil.roundedRect(g, px + 12, cy + 7, 12, 12, 6, col(Theme.ACCENT));
        g.drawString(font, t("preview.card"), px + 30, cy + 5, col(Theme.TEXT), false);
        g.drawString(font, t("preview.desc"), px + 30, cy + 15, col(Theme.TEXT_DIM), false);
        // Schalter
        int sy = cy + 32;
        RenderUtil.roundedBox(g, px + 6, sy, pw - 12, 16, Theme.radius(16), col(Theme.BUTTON), col(Theme.BUTTON_BORDER));
        g.drawString(font, t("preview.toggle"), px + 11, sy + 4, col(Theme.TEXT), false);
        RenderUtil.roundedRect(g, px + pw - 30, sy + 3, 20, 10, 5, col(Theme.ON));
        RenderUtil.roundedRect(g, px + pw - 20, sy + 4, 8, 8, 4, col(0xFFFFFFFF));
        // Regler
        int ry = sy + 22;
        RenderUtil.roundedRect(g, px + 6, ry, pw - 12, 14, Theme.radius(14), col(Theme.BUTTON));
        RenderUtil.roundedRect(g, px + 6, ry, (pw - 12) * 6 / 10, 14, Theme.radius(14), col((Theme.ACCENT & 0xFFFFFF) | 0x70000000));
        // Buttons: normal, Akzent, Gefahr
        int by = ry + 20;
        if (by + 16 < py + ph) {
            int bw = (pw - 12 - 8) / 3;
            RenderUtil.roundedBox(g, px + 6, by, bw, 16, Theme.radius(16), col(Theme.BUTTON), col(Theme.BUTTON_BORDER));
            RenderUtil.roundedRect(g, px + 10 + bw, by, bw, 16, Theme.radius(16), col(Theme.ACCENT));
            RenderUtil.roundedRect(g, px + 14 + 2 * bw, by, bw, 16, Theme.radius(16), col(Theme.DANGER));
            g.drawString(font, "Aa", px + 6 + bw / 2 - 6, by + 4, col(Theme.TEXT), false);
            g.drawString(font, "Aa", px + 10 + bw + bw / 2 - 6, by + 4, col(Theme.TEXT_ON_ACCENT), false);
            g.drawString(font, "Aa", px + 14 + 2 * bw + bw / 2 - 6, by + 4, col(0xFFFFFFFF), false);
        }
    }

    // ===================== Theme-Karte =====================

    /** Karte im Reiter "Themes": Name, Farbfelder, Akzent-Rahmen + Haken wenn aktiv. */
    private class ThemeCard extends AbstractWidget {
        private final String id;
        private float hover;
        private final Anim.Clock clock = new Anim.Clock();

        ThemeCard(String id) {
            super(0, 0, 100, 30, Component.translatable("blitziessentials.design.theme." + id));
            this.id = id;
        }

        private Design.Colors colors() {
            return "custom".equals(id) ? d().custom : Themes.preset(id);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            float a = alpha();
            hover = Anim.approach(hover, Anim.HOVER && isHovered() ? 1f : 0f, 14f, clock.tick());
            boolean active = id.equals(d().theme);
            Design.Colors c = colors();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            // Karte in den Farben des Themes selbst
            int bg = Anim.lerpColor(c.panel | 0xFF000000, c.text | 0xFF000000, 0.05f + 0.06f * hover);
            int border = active ? Theme.ACCENT : Anim.lerpColor(c.border | 0xFF000000, c.accent | 0xFF000000, hover);
            RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(bg, a), RenderUtil.withAlpha(border, a));
            if (active) g.renderOutline(x - 1, y - 1, w + 2, h + 2, RenderUtil.withAlpha(Theme.ACCENT, a));
            // Akzent-Streifen (Verlauf, wenn das Theme einen hat)
            int steps = 8;
            for (int i = 0; i < steps; i++) {
                int col = c.accent | 0xFF000000;
                g.fill(x + 6, y + 5 + i * (h - 10) / steps, x + 9, y + 5 + (i + 1) * (h - 10) / steps, RenderUtil.withAlpha(col, a));
            }
            g.drawString(font, getMessage(), x + 14, y + 6, RenderUtil.withAlpha(c.text | 0xFF000000, a), false);
            swatches(g, c, x + 14, y + 17, 8, a);
            if (active) { // Haken
                int cx = x + w - 16, cyy = y + (h - 12) / 2;
                RenderUtil.roundedRect(g, cx, cyy, 12, 12, 6, RenderUtil.withAlpha(Theme.ACCENT, a));
                int k = RenderUtil.withAlpha(Theme.TEXT_ON_ACCENT, a);
                g.fill(cx + 3, cyy + 6, cx + 5, cyy + 8, k);
                g.fill(cx + 5, cyy + 7, cx + 6, cyy + 9, k);
                g.fill(cx + 6, cyy + 5, cx + 7, cyy + 8, k);
                g.fill(cx + 7, cyy + 4, cx + 8, cyy + 6, k);
                g.fill(cx + 8, cyy + 3, cx + 9, cyy + 5, k);
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            d().theme = id;
            changed();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("design");
        Themes.apply();
    }
}
