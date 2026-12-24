package de.blitzi.blitziessentials.license;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.BlitziTextField;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.HubScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Key-Fenster: erscheint beim Drücken von M, solange die Mod noch nicht freigeschaltet ist.
 * Erst nach einem gültigen Key öffnet sich das Hauptmenü – vorher ist jede Funktion gesperrt.
 * Gleicher Stil wie das Hauptmenü (Panel, feiner Rand, Titel im Farbverlauf).
 */
public class LicenseScreen extends BlitziScreen {

    private static final int PAD = 12, GAP = 8;

    @Nullable private BlitziTextField input;
    @Nullable private Component status;
    private int statusColor = Theme.TEXT_DIM;
    private int px, py, pw, ph;
    private int openHubLater = -1;
    private final LicenseManager.Product product;
    /** Was sich nach dem Freischalten öffnet. */
    private final java.util.function.Supplier<Screen> next;

    public LicenseScreen(@Nullable Screen parent) {
        this(parent, LicenseManager.Product.ESSENTIALS, () -> new HubScreen(null));
    }

    /** Key-Fenster für ein bestimmtes Produkt (z. B. Blitzi Styles mit eigenem Key). */
    public LicenseScreen(@Nullable Screen parent, LicenseManager.Product product, java.util.function.Supplier<Screen> next) {
        super(Component.translatable("blitziessentials.license.title"), parent);
        this.product = product;
        this.next = next;
        if (LicenseManager.state(product) == LicenseManager.State.INVALID) {
            status = Component.translatable("blitziessentials.license.saved_invalid");
            statusColor = Theme.RED;
        }
    }

    @Override
    protected boolean showFooter() {
        return false;
    }

    /** Nur leicht abdunkeln, wie beim Hauptmenü. */
    @Override
    protected float backdropOpacity() {
        return super.backdropOpacity() * 0.5f;
    }

    @Override
    protected void initContent() {
        pw = Math.min(320, width - 16);
        ph = 172;
        px = (width - pw) / 2;
        py = Math.max(6, (height - ph) / 2);
        int x = px + PAD, w = pw - 2 * PAD;

        // X oben rechts
        addRenderableWidget(new RoundedButton(px + pw - PAD - 16, py + PAD - 4, 16, 16, Component.literal("×"), b -> onClose())
                .tooltip(Component.translatable("blitziessentials.common.close")));

        String old = input != null ? input.getValue() : "";
        input = new BlitziTextField(font, x, py + 84, w, 20, Component.translatable("blitziessentials.license.input"));
        input.setMaxLength(200);
        input.setValue(old);
        input.setHint(Component.literal("BLITZI-XXXXX-XXXXX-…").withStyle(s -> s.withColor(Theme.TEXT_DISABLED & 0xFFFFFF)));
        addRenderableWidget(input);
        setInitialFocus(input);

        // Einfügen | Freischalten
        int by = py + 84 + 20 + GAP;
        int bw = (w - GAP) / 3;
        addRenderableWidget(new RoundedButton(x, by, bw, 20, Component.translatable("blitziessentials.license.paste"), b -> {
            if (input != null) input.setValue(minecraft.keyboardHandler.getClipboard().trim());
        }).tooltip(Component.translatable("blitziessentials.license.paste.tip")));
        addRenderableWidget(new RoundedButton(x + bw + GAP, by, w - bw - GAP, 20, Component.translatable("blitziessentials.license.activate"),
                b -> activate()).primary());
    }

    private void activate() {
        if (input == null || openHubLater > 0) return;
        if (input.getValue().isBlank()) {
            status = Component.translatable("blitziessentials.license.empty");
            statusColor = Theme.ORANGE;
            return;
        }
        if (LicenseManager.activate(product, input.getValue())) {
            status = Component.translatable("blitziessentials.license.ok", LicenseManager.ign());
            statusColor = Theme.GREEN;
            openHubLater = 24; // kurz die Erfolgsmeldung zeigen, dann ins Hauptmenü
        } else {
            status = Component.translatable("blitziessentials.license.bad", LicenseManager.ign());
            statusColor = Theme.RED;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (openHubLater > 0 && --openHubLater == 0) minecraft.setScreen(next.get());
    }

    /** Enter im Feld = Freischalten. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) {
            activate();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void renderTitle(GuiGraphics g) {
        // eigener Titel im Fenster
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        int r = Theme.RADIUS;
        for (int i = 6; i >= 1; i--) {
            RenderUtil.roundedRect(g, px - i, py - i + 3, pw + 2 * i, ph + 2 * i, r + i, RenderUtil.withAlpha(0xFF000000, a * 0.06f * (7 - i) / 6f));
        }
        RenderUtil.roundedRect(g, px, py, pw, ph, r, col(Theme.PANEL));
        RenderUtil.roundedOutline(g, px, py, pw, ph, r, RenderUtil.withAlpha(Theme.PANEL_BORDER, a * 0.6f));
        if (de.blitzi.blitziessentials.gui.Xmas.on()) de.blitzi.blitziessentials.gui.Xmas.window(g, px, py, pw, r, a);

        // Titel: "BLZ" in Akzentfarbe, "Essentials" weiß (Styles: "Blitzi Styles")
        String word = product == LicenseManager.Product.STYLES ? "Blitzi" : "BLZ";
        Component t1 = Component.literal(word + " ").withStyle(ChatFormatting.BOLD);
        Component t2 = Component.literal(product == LicenseManager.Product.STYLES ? "Styles" : "Essentials").withStyle(ChatFormatting.BOLD);
        float s = 1.5f;
        float tw = (font.width(t1) + font.width(t2)) * s;
        g.pose().pushMatrix();
        g.pose().translate(px + (pw - tw) / 2f, py + PAD);
        g.pose().scale(s, s);
        int cx = 0, n = word.length() - 1;
        for (int i = 0; i < word.length(); i++) {
            Component ch = Component.literal(String.valueOf(word.charAt(i))).withStyle(ChatFormatting.BOLD);
            int c = Theme.ACCENT;
            g.drawString(font, ch, cx, 0, col(c), true);
            cx += font.width(ch);
        }
        cx += font.width(" ");
        g.drawString(font, t2, cx, 0, col(Theme.TEXT), true);
        g.pose().popMatrix();

        // Schloss + "Key benötigt"
        int y = py + PAD + 14 + GAP;
        Component need = Component.translatable(product == LicenseManager.Product.STYLES ? "blitziessentials.license.need_styles" : "blitziessentials.license.need");
        int nw = font.width(need) + 11;
        int nx = px + (pw - nw) / 2;
        RenderUtil.lockIcon(g, nx, y, col(Theme.ACCENT));
        g.drawString(font, need, nx + 11, y, col(Theme.ACCENT), false);

        // Erklärung + Name
        g.drawCenteredString(font, Component.translatable(product == LicenseManager.Product.STYLES ? "blitziessentials.license.desc_styles" : "blitziessentials.license.desc"), px + pw / 2, y + 14, col(Theme.TEXT_DIM));
        g.drawCenteredString(font, Component.translatable("blitziessentials.license.ign", LicenseManager.ign()), px + pw / 2, y + 28, col(Theme.TEXT));

        // Status (Fehler / Erfolg)
        if (status != null) {
            float pulse = statusColor == Theme.GREEN ? 0.75f + 0.25f * (float) Math.sin(Anim.now() / 90.0) : 1f;
            g.drawCenteredString(font, status, px + pw / 2, py + ph - PAD - 6, RenderUtil.withAlpha(statusColor, a * pulse));
        } else {
            g.drawCenteredString(font, Component.translatable("blitziessentials.license.where"), px + pw / 2, py + ph - PAD - 6, col(Theme.TEXT_DISABLED));
        }
    }
}
