package de.blitzi.blitziessentials.settings;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Toasts;
import de.blitzi.blitziessentials.gui.UI;
import de.blitzi.blitziessentials.lang.BlitziLang;
import de.blitzi.blitziessentials.lang.BlitziLang.Lang;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menü "Language / Sprache": große Karten mit selbst gezeichneter Flagge.
 * Ein Klick wechselt die Sprache der ganzen Mod sofort – ohne Neustart und ohne das Menü zu schließen.
 */
public class LanguageScreen extends BlitziScreen {

    /** Titel steht absichtlich immer zweisprachig da, damit man ihn in jeder Sprache findet. */
    public static final Component TITLE = Component.literal("Language / Sprache");

    private static final int CARD_W = 140;
    private static final int CARD_H = 96;
    private static final int GAP = 14;

    private final Anim.Clock clock = new Anim.Clock();
    private final Map<String, Float> hover = new HashMap<>();
    private final Map<String, Float> active = new HashMap<>();

    public LanguageScreen(@Nullable Screen parent) {
        super(TITLE, parent);
    }

    @Override
    protected @Nullable String footerId() {
        return "settings";
    }

    @Override
    protected void initContent() {
    }

    private List<Lang> langs() {
        return BlitziLang.LANGUAGES;
    }

    private int cardW() {
        int n = langs().size();
        return Math.min(CARD_W, (width - 24 - (n - 1) * GAP) / n);
    }

    private int cardX(int i) {
        int n = langs().size();
        int total = n * cardW() + (n - 1) * GAP;
        return (width - total) / 2 + i * (cardW() + GAP);
    }

    private int cardY() {
        int top = contentTop() + 18;
        return top + Math.max(0, (contentBottom() - top - CARD_H) / 2 - 6);
    }

    private int cardAt(double mx, double my) {
        for (int i = 0; i < langs().size(); i++) {
            if (mx >= cardX(i) && mx < cardX(i) + cardW() && my >= cardY() && my < cardY() + CARD_H) return i;
        }
        return -1;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        float dt = clock.tick();
        g.drawCenteredString(font, Component.translatable("blitziessentials.lang.hint"), width / 2, contentTop() + 4, col(Theme.TEXT_DIM));

        int hov = overlay() == null ? cardAt(mouseX, mouseY) : -1;
        for (int i = 0; i < langs().size(); i++) {
            Lang l = langs().get(i);
            boolean isActive = l.code().equals(BlitziLang.code());
            float h = approach(hover, l.code(), i == hov, dt);
            float act = approach(active, l.code(), isActive, dt);
            int x = cardX(i), y = cardY() - Math.round(h * 2), w = cardW();

            UI.card(g, x, y, w, CARD_H, h, a);
            if (act > 0.01f) { // Akzent-Rahmen der aktiven Sprache
                int c = RenderUtil.withAlpha(Theme.ACCENT, a * act);
                g.renderOutline(x - 1, y - 1, w + 2, CARD_H + 2, c);
                g.renderOutline(x, y, w, CARD_H, c);
            }

            // Flagge
            int fw = 48, fh = 30;
            int fx = x + (w - fw) / 2, fy = y + 12;
            RenderUtil.roundedRect(g, fx - 1, fy - 1, fw + 2, fh + 2, 3, col(0x60000000));
            drawFlag(g, fx, fy, fw, fh, l.flag(), a);

            // Name in der eigenen Sprache + Zusatz
            g.drawCenteredString(font, l.nativeName(), x + w / 2, y + 52, col(Theme.TEXT));
            Component sub = l.code().equals(BlitziLang.FALLBACK)
                    ? Component.translatable("blitziessentials.lang.default")
                    : Component.literal(l.englishName());
            g.drawCenteredString(font, sub, x + w / 2, y + 66, col(Theme.TEXT_DIM));

            // Haken bei der aktiven Sprache
            if (act > 0.01f) {
                int cx = x + w - 18, cy = y + 6;
                RenderUtil.roundedRect(g, cx, cy, 12, 12, 6, RenderUtil.withAlpha(Theme.ACCENT, a * act));
                int c = RenderUtil.withAlpha(Theme.TEXT_ON_ACCENT, a * act);
                g.fill(cx + 3, cy + 6, cx + 5, cy + 8, c);
                g.fill(cx + 5, cy + 7, cx + 6, cy + 9, c);
                g.fill(cx + 6, cy + 5, cx + 7, cy + 8, c);
                g.fill(cx + 7, cy + 4, cx + 8, cy + 6, c);
                g.fill(cx + 8, cy + 3, cx + 9, cy + 5, c);
                g.drawCenteredString(font, Component.translatable("blitziessentials.lang.active"), x + w / 2, y + CARD_H - 14, RenderUtil.withAlpha(Theme.ACCENT, a * act));
            }
        }
    }

    private static float approach(Map<String, Float> map, String key, boolean target, float dt) {
        float v = Anim.approach(map.getOrDefault(key, target ? 1f : 0f), target ? 1f : 0f, 12f, dt);
        map.put(key, v);
        return v;
    }

    /** Zeichnet eine einfache Flagge (Streifen oder vereinfachter Union Jack). */
    public static void drawFlag(GuiGraphics g, int x, int y, int w, int h, BlitziLang.Flag flag, float a) {
        int[] s = flag.stripes();
        if (flag.uk()) {
            g.enableScissor(x, y, x + w, y + h); // Diagonalen nicht über den Rand malen
            g.fill(x, y, x + w, y + h, RenderUtil.withAlpha(0xFF012169, a));
            int white = RenderUtil.withAlpha(0xFFFFFFFF, a), red = RenderUtil.withAlpha(0xFFC8102E, a);
            // Diagonalen (weiß breit, rot schmal)
            for (int i = 0; i < w; i++) {
                int dy = i * h / w;
                g.fill(x + i, y + dy - 2, x + i + 1, y + dy + 3, white);
                g.fill(x + i, y + h - dy - 3, x + i + 1, y + h - dy + 2, white);
                g.fill(x + i, y + dy, x + i + 1, y + dy + 1, red);
                g.fill(x + i, y + h - dy - 1, x + i + 1, y + h - dy, red);
            }
            // Kreuz (weiß breit, rot schmal)
            int cx = x + w / 2, cy = y + h / 2;
            g.fill(cx - 5, y, cx + 5, y + h, white);
            g.fill(x, cy - 5, x + w, cy + 5, white);
            g.fill(cx - 3, y, cx + 3, y + h, red);
            g.fill(x, cy - 3, x + w, cy + 3, red);
            g.disableScissor();
            return;
        }
        for (int i = 0; i < s.length; i++) {
            int c = RenderUtil.withAlpha(s[i], a);
            if (flag.vertical()) {
                g.fill(x + i * w / s.length, y, x + (i + 1) * w / s.length, y + h, c);
            } else {
                g.fill(x, y + i * h / s.length, x + w, y + (i + 1) * h / s.length, c);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        if (overlay() == null && event.button() == 0) {
            int i = cardAt(event.x(), event.y());
            if (i >= 0) {
                Lang l = langs().get(i);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                if (!l.code().equals(BlitziLang.code())) switchTo(l.code());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    /** Wechselt die Sprache sofort und zeigt eine Meldung in der neuen Sprache. */
    public static void switchTo(String code) {
        BlitziLang.set(code);
        Toasts.success(Component.literal(BlitziLang.tr("blitziessentials.lang.changed")));
        if (BlitziScreen.current() != null) BlitziScreen.current().rebuild();
    }
}
