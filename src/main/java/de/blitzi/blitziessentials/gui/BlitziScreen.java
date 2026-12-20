package de.blitzi.blitziessentials.gui;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Basisklasse für ALLE Menüs von Blitzi Essentials.
 *
 * Sie kümmert sich um:
 *  - dunklen, halbdurchsichtigen Hintergrund und den Titel oben
 *  - sanftes Ein- und Ausblenden (inkl. leichtem Hochgleiten)
 *  - die feste Leiste unten: links "Cosmetics", Mitte "Zurück", rechts "Begleiter"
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

    /** Deckkraft für Widgets (0 – 1). */
    public static float alpha() {
        return renderAlpha;
    }

    // ===================== Aufbau =====================

    /** true während refresh(): dann wird nicht erneut eingeblendet. */
    private boolean keepFade;

    /** Baut alle Widgets neu auf (z. B. nach einer Auswahl), ohne neu einzublenden. */
    protected void refresh() {
        keepFade = true;
        rebuildWidgets();
        keepFade = false;
    }

    @Override
    protected final void init() {
        if (!keepFade) {
            openedAt = Anim.now();
            closingAt = -1;
        }
        initContent();
        initFooter();
    }

    /** Hier baut jedes Menü seine Buttons/Felder auf. */
    protected abstract void initContent();

    /** Oberkante des Inhaltsbereichs (unter dem Titel). */
    protected int contentTop() {
        return HEADER_HEIGHT + 4;
    }

    /** Unterkante des Inhaltsbereichs (über der festen Leiste). */
    protected int contentBottom() {
        return height - FOOTER_HEIGHT - 4;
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

    private void initFooter() {
        int y = height - FOOTER_HEIGHT + 5;
        int sideW = Math.min(90, (width - 120) / 2 - 12);

        // Unten links: Cosmetics (immer sichtbar)
        addRenderableWidget(new RoundedButton(8, y, sideW, 20,
                Component.translatable("blitziessentials.footer.cosmetics"),
                b -> openFooterScreen("cosmetics", MenuRegistry.cosmeticsFactory()))
                .accent(Theme.PINK).selected("cosmetics".equals(footerId())));

        // Mitte: Zurück / Schließen
        int backW = 96;
        addRenderableWidget(new RoundedButton((width - backW) / 2, y, backW, 20, backLabel(), b -> onClose()));

        // Unten rechts: Begleiter (immer sichtbar)
        addRenderableWidget(new RoundedButton(width - sideW - 8, y, sideW, 20,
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
        if (!Anim.enabled()) {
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
        if (closingAt >= 0 && Anim.now() - closingAt >= FADE_MS) {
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
        if (!Anim.enabled()) return 1f;
        float in = Anim.easeOutCubic((Anim.now() - openedAt) / (float) FADE_MS);
        if (closingAt >= 0) {
            float out = 1f - Math.min(1f, (Anim.now() - closingAt) / (float) FADE_MS);
            return Math.min(in, out);
        }
        return in;
    }

    // ===================== Zeichnen =====================

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderAlpha = computeAlpha();
        float opacity = BlitziConfig.get().general.backgroundOpacity;
        g.fill(0, 0, width, height, RenderUtil.withAlpha(Theme.BACKDROP, opacity * renderAlpha));
        // feine Linien unter dem Titel und über der festen Leiste
        g.fill(0, HEADER_HEIGHT, width, HEADER_HEIGHT + 1, RenderUtil.withAlpha(Theme.HEADER_LINE, renderAlpha));
        g.fill(0, height - FOOTER_HEIGHT, width, height - FOOTER_HEIGHT + 1, RenderUtil.withAlpha(Theme.HEADER_LINE, renderAlpha));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderAlpha = computeAlpha();
        // Beim Einblenden gleitet alles leicht von unten nach oben
        float slide = (1f - renderAlpha) * 8f;
        g.pose().pushMatrix();
        g.pose().translate(0, slide);

        renderTitle(g);
        renderContent(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick); // Widgets

        g.pose().popMatrix();
    }

    /** Eigene Inhalte zeichnen (vor den Widgets). Standard: nichts. */
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    /** Titel oben mittig mit gelber Akzentlinie. */
    protected void renderTitle(GuiGraphics g) {
        float scale = 1.5f;
        RenderUtil.drawScaledCentered(g, font, title, width / 2f, 9, scale, RenderUtil.withAlpha(Theme.TEXT, renderAlpha), true);
        int lineW = (int) (font.width(title) * scale * 0.5f);
        RenderUtil.roundedRect(g, width / 2 - lineW / 2, 26, lineW, 2, 1, RenderUtil.withAlpha(Theme.ACCENT, renderAlpha));
    }

    /** Text in der aktuellen Deckkraft. */
    protected int col(int color) {
        return RenderUtil.withAlpha(color, renderAlpha);
    }
}
