package de.blitzi.blitziessentials.gui;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Basisklasse für ALLE Menüs von Blitzi Essentials.
 *
 * Sie kümmert sich um:
 *  - dunklen, halbdurchsichtigen Hintergrund und den Titel oben
 *  - sanftes Ein- und Ausblenden (inkl. leichtem Hochgleiten)
 *  - die feste Leiste unten: links "Einstellungen", Mitte "Zurück", rechts "Begleiter"
 *
 * Neue Menüs erben von dieser Klasse und bauen ihre Inhalte in {@link #initContent()}
 * zwischen {@link #contentTop()} und {@link #contentBottom()} auf.
 */
public abstract class BlitziScreen extends Screen {

    /** Dauer des Ein-/Ausblendens in Millisekunden. */
    private static final int FADE_MS = 140;
    protected static final int HEADER_HEIGHT = 36;
    protected static final int FOOTER_HEIGHT = 30;

    /** Aktuelle Deckkraft beim Zeichnen – wird von allen Widgets benutzt. */
    private static float renderAlpha = 1f;

    @Nullable protected final Screen parent;

    private long openedAt;
    private long closingAt = -1;
    @Nullable private Screen closeTarget;

    protected BlitziScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    /** Für Menüs, die nicht von BlitziScreen erben (z. B. HUD-Editor): Widgets voll deckend zeichnen. */
    public static void resetAlpha() {
        renderAlpha = 1f;
    }

    /** Deckkraft für Widgets (0 – 1). */
    public static float alpha() {
        return renderAlpha;
    }

    // ===================== Aufbau =====================

    /** true während refresh(): dann wird nicht erneut eingeblendet. */
    private boolean keepFade;

    /** Von außen: Widgets neu aufbauen (z. B. nach einem Sprachwechsel). */
    public void rebuild() {
        refresh();
    }

    protected void refresh() {
        keepFade = true;
        rebuildWidgets();
        keepFade = false;
    }

    /** Größe aller Blitzi-Menüs (Design-Menü → Layout). Mausposition wird im MouseHandlerScaleMixin umgerechnet. */
    public static float uiScale() {
        float s = BlitziConfig.get().design.uiScale;
        // Kleine Bildschirme (Handy/PojavLauncher): so weit verkleinern, dass jedes Menü
        // mindestens MIN_W x MIN_H Platz hat – sonst ragen Knöpfe unter die feste Leiste.
        var win = net.minecraft.client.Minecraft.getInstance().getWindow();
        float fit = Math.min(win.getGuiScaledWidth() / (float) MIN_W, win.getGuiScaledHeight() / (float) MIN_H);
        return Math.max(0.5f, Math.min(s, fit));
    }

    /** Mindestgröße (in GUI-Pixeln), für die alle Menüs gebaut sind. */
    public static final int MIN_W = 330, MIN_H = 236;

    @Override
    protected final void init() {
        float s = uiScale();
        if (s != 1f) { // bei anderer UI-Größe ist der Bildschirm für das Menü kleiner/größer
            width = Math.round(minecraft.getWindow().getGuiScaledWidth() / s);
            height = Math.round(minecraft.getWindow().getGuiScaledHeight() / s);
        }
        if (!keepFade) {
            openedAt = Anim.now();
            closingAt = -1;
        }
        initContent();
        contentWidgets = children().size();
        if (pendingHighlight != null) { // globale Suche: passendes Widget hervorheben
            for (var w : contentWidgetList()) {
                if (searchLabel(w).equalsIgnoreCase(pendingHighlight)) {
                    highlight(w);
                    break;
                }
            }
            pendingHighlight = null;
        }
        initFooter();
        initResetButton();
    }

    // ===================== "Diese Seite zurücksetzen" =====================

    /** Menüs, die ihre Werte auf Standard zurücksetzen können, geben true zurück. */
    protected boolean canResetPage() {
        return false;
    }

    /** Setzt die Werte dieser Seite zurück (Speichern und Neuaufbau macht BlitziScreen). */
    protected void resetPage() {
    }

    /** Oben rechts: Zurücksetzen-Button mit Sicherheitsabfrage (zweiter Klick führt aus). */
    private void initResetButton() {
        if (!canResetPage()) return;
        Component label = Component.translatable("blitziessentials.reset.page");
        boolean narrow = width < 400; // kleine Bildschirme/Handy: nur Symbol
        int w = narrow ? 24 : Math.min(140, font.width(label) + 22);
        addRenderableWidget(new RoundedButton(width - w - 6, 6, w, 22,
                narrow ? Component.literal("\u21BA") : label, b -> {
            resetPage();
            BlitziConfig.save();
            Toasts.success(Component.translatable("blitziessentials.reset.done"));
            refresh();
        }).danger().confirm(Component.translatable(narrow ? "blitziessentials.reset.sure_short" : "blitziessentials.common.sure"))
                .tooltip(Component.translatable("blitziessentials.reset.page.tip")));
    }

    /**
     * Automatischer Tooltip: Hat die Beschriftung den Schlüssel "x.y", wird "x.y.tip" gezeigt (falls vorhanden).
     * So bekommt jede Einstellung ihren Tooltip, ohne dass jedes Menü ihn einzeln setzen muss.
     */
    @Nullable
    public static Component autoTip(net.minecraft.client.gui.components.AbstractWidget w) {
        if (w.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc) {
            String k = tc.getKey() + ".tip";
            if (de.blitzi.blitziessentials.lang.BlitziLang.handles(k) && de.blitzi.blitziessentials.lang.BlitziLang.get(k) != null) {
                return Component.translatable(k);
            }
        }
        return null;
    }

    // ===================== Globale Suche: Einstellungen finden und hervorheben =====================

    /** Wird von der Suche im Hub gesetzt: diese Einstellung nach dem Öffnen anspringen und hervorheben. */
    @Nullable public static String pendingHighlight;
    @Nullable private net.minecraft.client.gui.components.AbstractWidget highlighted;
    private long highlightStart;
    private int contentWidgets;

    /** Name einer Einstellung ohne den Wert ("Stärke: 4.0x" → "Stärke"). */
    public static String searchLabel(net.minecraft.client.gui.components.AbstractWidget w) {
        String t = w.getMessage().getString();
        int i = t.lastIndexOf(": ");
        return (i > 0 ? t.substring(0, i) : t).trim();
    }

    /** Alle Widgets des Inhalts (ohne die feste Leiste unten). */
    protected java.util.List<net.minecraft.client.gui.components.AbstractWidget> contentWidgetList() {
        java.util.List<net.minecraft.client.gui.components.AbstractWidget> out = new java.util.ArrayList<>();
        var c = children();
        for (int i = 0; i < Math.min(contentWidgets, c.size()); i++) {
            if (c.get(i) instanceof net.minecraft.client.gui.components.AbstractWidget w) out.add(w);
        }
        return out;
    }

    /** Namen aller Einstellungen dieses Menüs (für die globale Suche). */
    public java.util.List<String> searchLabels() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (var w : contentWidgetList()) {
            String l = searchLabel(w);
            if (l.length() > 1 && !out.contains(l)) out.add(l);
        }
        return out;
    }

    /** Hebt ein Widget für 2,6 Sekunden pulsierend hervor. */
    protected void highlight(net.minecraft.client.gui.components.AbstractWidget w) {
        highlighted = w;
        highlightStart = Anim.now();
    }

    private void renderHighlight(GuiGraphics g) {
        var w = highlighted;
        if (w == null || !w.visible) return;
        long age = Anim.now() - highlightStart;
        if (age > 2600) {
            highlighted = null;
            return;
        }
        float pulse = 0.5f + 0.5f * (float) Math.sin(age / 130.0);
        float fade = Math.min(1f, (2600 - age) / 400f);
        int c = RenderUtil.withAlpha(Theme.ACCENT, (0.4f + 0.6f * pulse) * fade * renderAlpha);
        g.renderOutline(w.getX() - 2, w.getY() - 2, w.getWidth() + 4, w.getHeight() + 4, c);
        g.renderOutline(w.getX() - 3, w.getY() - 3, w.getWidth() + 6, w.getHeight() + 6, RenderUtil.withAlpha(c, 0.4f));
    }

    /** Hier baut jedes Menü seine Buttons/Felder auf. */
    protected abstract void initContent();

    /** Höhe der Kopfzeile (Titel). */
    protected int headerHeight() {
        return HEADER_HEIGHT;
    }

    /** Oberkante des Inhaltsbereichs (unter dem Titel). */
    protected int contentTop() {
        return headerHeight() + 4;
    }

    /** Unterkante des Inhaltsbereichs (über der festen Leiste). */
    protected int contentBottom() {
        return showFooter() ? height - FOOTER_HEIGHT - 4 : height - 4;
    }

    /** Eindeutige Kennung für die festen Buttons ("cosmetics" / "companions"), sonst null. */
    @Nullable
    protected String footerId() {
        return null;
    }

    /** Text des mittleren Buttons. */
    protected Component backLabel() {
        return Component.translatable(parent == null ? "blitziessentials.common.close" : "blitziessentials.common.back");
    }

    /** Ob die feste Leiste unten angezeigt wird (das Hauptmenü hat seine eigene). */
    protected boolean showFooter() {
        return true;
    }

    private void initFooter() {
        if (!showFooter()) return;
        int y = height - FOOTER_HEIGHT + 5;
        boolean fixed = BlitziConfig.get().design.showFixedButtons;
        int sideW = Math.min(90, (width - 120) / 2 - 12);

        // Unten links: Einstellungen (im Design-Menü ausblendbar)
        if (fixed) addRenderableWidget(new RoundedButton(8, y, sideW, 20,
                Component.translatable("blitziessentials.tile.settings"),
                b -> openFooterScreen("settings", MenuRegistry.settingsFactory()))
                .accent(0xFF8B93B0).selected("settings".equals(footerId())));

        // Mitte: Zurück / Schließen
        int backW = 96;
        addRenderableWidget(new RoundedButton((width - backW) / 2, y, backW, 20, backLabel(), b -> onClose()));

        // Unten rechts: Begleiter (im Design-Menü ausblendbar)
        if (fixed) addRenderableWidget(new RoundedButton(width - sideW - 8, y, sideW, 20,
                Component.translatable("blitziessentials.footer.companions"),
                b -> openFooterScreen("companions", MenuRegistry.companionsFactory()))
                .accent(Theme.BLUE).selected("companions".equals(footerId())));
    }

    private void openFooterScreen(String id, java.util.function.Function<Screen, Screen> factory) {
        if (id.equals(footerId())) return; // schon offen
        navigate(factory.apply(this));
    }

    // ===================== Navigation mit Ausblenden =====================

    /** Wechselt (mit Ausblend-Animation) zu einem anderen Menü bzw. zurück ins Spiel (null). */
    public void navigate(@Nullable Screen next) {
        if (!Anim.enabled() || "NONE".equals(BlitziConfig.get().design.transition)) {
            minecraft.setScreen(next);
            return;
        }
        if (closingAt < 0) {
            closingAt = Anim.now();
            closeTarget = next;
        }
    }

    @Override
    public void onClose() {
        navigate(parent);
    }

    @Override
    public void tick() {
        super.tick();
        if (closingAt >= 0 && (Anim.now() - closingAt) * Anim.SPEED >= FADE_MS) {
            closingAt = -1;
            minecraft.setScreen(closeTarget);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Berechnet die aktuelle Deckkraft aus Ein- und Ausblenden. */
    private float computeAlpha() {
        if (!Anim.enabled() || "NONE".equals(BlitziConfig.get().design.transition)) return 1f;
        float in = Anim.easeOutCubic((Anim.now() - openedAt) * Anim.SPEED / (float) FADE_MS);
        if (closingAt >= 0) {
            float out = 1f - Math.min(1f, (Anim.now() - closingAt) * Anim.SPEED / (float) FADE_MS);
            return Math.min(in, out);
        }
        return in;
    }

    // ===================== Zeichnen =====================

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderAlpha = computeAlpha();
        var design = BlitziConfig.get().design;
        // Unschärfe der Welt dahinter (Stärke über OptionsBlurMixin)
        if (design.blur && !BlitziConfig.get().general.performanceMode && minecraft.level != null) g.blurBeforeThisStratum();
        g.pose().pushMatrix();
        float s = uiScale();
        if (s != 1f) g.pose().scale(s, s);
        float opacity = backdropOpacity();
        g.fill(0, 0, width, height, RenderUtil.withAlpha(Theme.BACKDROP, opacity * renderAlpha));
        // feine Linien unter dem Titel und über der festen Leiste (das Hauptmenü hat ein eigenes Panel)
        if (showFooter()) {
            g.fill(0, headerHeight(), width, headerHeight() + 1, RenderUtil.withAlpha(Theme.HEADER_LINE, renderAlpha));
            g.fill(0, height - FOOTER_HEIGHT, width, height - FOOTER_HEIGHT + 1, RenderUtil.withAlpha(Theme.HEADER_LINE, renderAlpha));
        }
        // Weihnachten: leiser Schneefall über den ganzen Bildschirm (hinter allen Knöpfen)
        if (Xmas.on() && BlitziConfig.get().general.menuParticles) Xmas.snow(g, 0, 0, width, height, Math.min(90, width / 6), renderAlpha * 0.8f);
        g.pose().popMatrix();
    }

    /** Wie stark die Welt hinter dem Menü abgedunkelt wird (das Hauptmenü dunkelt nur leicht ab). */
    protected float backdropOpacity() {
        return BlitziConfig.get().general.backgroundOpacity;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Theme.tick();
        renderAlpha = computeAlpha();
        // Beim Einblenden gleitet alles leicht von unten nach oben
        float slide = "SLIDE".equals(BlitziConfig.get().design.transition) ? (1f - renderAlpha) * 8f : 0f;
        g.pose().pushMatrix();
        float s = uiScale();
        if (s != 1f) g.pose().scale(s, s);
        g.pose().pushMatrix();
        g.pose().translate(0, slide);

        renderTitle(g);
        renderContent(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick); // Widgets
        renderHighlight(g);

        g.pose().popMatrix();

        // Ganz oben: Overlay (Dropdown, Popup), Tooltip, Toasts
        if (overlay != null) {
            g.nextStratum();
            overlay.render(g, mouseX, mouseY, partialTick);
        } else if (!Tooltips.has()) {
            for (var child : children()) {
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget w && w.visible && w.isMouseOver(mouseX, mouseY)) {
                    Component tip = child instanceof Tooltipped t ? t.tooltip() : null;
                    if (tip == null) tip = autoTip(w);
                    if (tip != null) {
                        Tooltips.set(tip);
                        break;
                    }
                }
            }
        }
        Tooltips.render(g, mouseX, mouseY, width, height);
        g.nextStratum();
        Toasts.render(g, width);
        g.pose().popMatrix(); // UI-Größe
    }

    // ===================== Overlay & Eingaben =====================

    @Nullable private Overlay overlay;

    /** Widgets mit Tooltip im Blitzi-Design. */
    public interface Tooltipped {
        @Nullable Component tooltip();
    }

    /** Widgets, die gerade eine Taste "fangen" (z. B. Tastenbelegung): bekommen auch Escape. */
    public interface KeyCapture {
        boolean capturing();

        boolean captureKey(KeyEvent event);
    }

    /** Öffnet ein Overlay (ersetzt ein offenes). */
    public void openOverlay(Overlay o) {
        if (overlay != null) overlay.onClose();
        overlay = o;
    }

    public void closeOverlay() {
        if (overlay != null) overlay.onClose();
        overlay = null;
    }

    @Nullable
    public Overlay overlay() {
        return overlay;
    }

    /** Das gerade offene Blitzi-Menü (für Widgets, die ein Overlay öffnen wollen). */
    @Nullable
    public static BlitziScreen current() {
        return net.minecraft.client.Minecraft.getInstance().screen instanceof BlitziScreen b ? b : null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay != null) {
            if (!overlay.mouseClicked(event, doubleClick)) closeOverlay();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay != null) return overlay.mouseDragged(event, dx, dy);
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (overlay != null) {
            overlay.mouseReleased(event);
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay != null) return overlay.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (overlay != null) {
            if (overlay.keyPressed(event)) return true;
            if (event.isEscape()) { // Escape schließt zuerst das Overlay
                closeOverlay();
                return true;
            }
        }
        if (getFocused() instanceof KeyCapture k && k.capturing()) return k.captureKey(event);
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (overlay != null && overlay.charTyped(event)) return true;
        return super.charTyped(event);
    }

    /** Eigene Inhalte zeichnen (vor den Widgets). Standard: nichts. */
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    /** Titel oben mittig mit gelber Akzentlinie. */
    protected void renderTitle(GuiGraphics g) {
        float scale = 1.5f;
        RenderUtil.drawScaledCentered(g, font, title, width / 2f, 9, scale, RenderUtil.withAlpha(Theme.TEXT, renderAlpha), Theme.shadow());
        int lineW = (int) (font.width(title) * scale * 0.5f);
        RenderUtil.roundedRect(g, width / 2 - lineW / 2, 26, lineW, 2, 1, RenderUtil.withAlpha(Theme.ACCENT, renderAlpha));
        if (Xmas.on() && showFooter()) {
            // Lichterkette entlang der Kopfzeile, Stechpalmen links und rechts vom Titel
            Xmas.lights(g, 4, width - 4, headerHeight() - 1, renderAlpha);
            int tw = (int) (font.width(title) * scale);
            Xmas.holly(g, width / 2 - tw / 2 - 17, 8, false, renderAlpha);
            Xmas.holly(g, width / 2 + tw / 2 + 4, 8, true, renderAlpha);
        }
    }

    /** Text in der aktuellen Deckkraft. */
    protected int col(int color) {
        return RenderUtil.withAlpha(color, renderAlpha);
    }
}
