package de.blitzi.blitziessentials.update;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.HubScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Hinweis im Hauptmenü: "Update verfügbar: vX.Y" mit Button "Jetzt aktualisieren". */
public class UpdateBanner implements HubScreen.HubBanner {

    private static final int H = 26;

    /** Zustand beim letzten Aufbau – ändert er sich, wird das Menü neu aufgebaut. */
    @Nullable private UpdateChecker.State builtFor;
    @Nullable private HubScreen screen;

    private static boolean visible(UpdateChecker.State s) {
        return s == UpdateChecker.State.AVAILABLE || s == UpdateChecker.State.DOWNLOADING
                || s == UpdateChecker.State.STAGED
                || (s == UpdateChecker.State.FAILED && !UpdateChecker.latestVersion().isEmpty());
    }

    @Override
    public int height() {
        return visible(UpdateChecker.state()) ? H : 0;
    }

    @Override
    public void init(HubScreen screen, int x, int y, int width) {
        this.screen = screen;
        UpdateChecker.State s = UpdateChecker.state();
        builtFor = s;
        if (s == UpdateChecker.State.AVAILABLE || s == UpdateChecker.State.FAILED) {
            int bw = 120;
            screen.addBannerWidget(new RoundedButton(x + width - bw - 4, y + 4, bw, 18,
                    Component.translatable(s == UpdateChecker.State.FAILED ? "blitziessentials.update.retry" : "blitziessentials.update.now"),
                    b -> UpdateChecker.downloadAsync()).accent(Theme.GREEN));
        }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, int width, float alpha) {
        UpdateChecker.State s = UpdateChecker.state();
        if (s != builtFor && screen != null) {
            // Zustand hat sich geändert (z. B. Download fertig) → Menü neu aufbauen
            builtFor = s;
            HubScreen hs = screen;
            Minecraft.getInstance().execute(hs::relayout);
        }
        if (!visible(s)) return;

        int border = switch (s) {
            case STAGED -> Theme.GREEN;
            case FAILED -> Theme.RED;
            default -> Theme.ACCENT;
        };
        RenderUtil.roundedBox(g, x, y, width, H, 6, RenderUtil.withAlpha(Theme.PANEL, alpha), RenderUtil.withAlpha(border, alpha));
        var font = Minecraft.getInstance().font;
        String v = "v" + UpdateChecker.latestVersion();
        Component text = switch (s) {
            case DOWNLOADING -> Component.translatable("blitziessentials.update.downloading", v, Math.round(UpdateChecker.progress() * 100));
            case STAGED -> Component.translatable("blitziessentials.update.staged", v);
            case FAILED -> Component.translatable("blitziessentials.update.failed", UpdateChecker.error());
            default -> Component.translatable("blitziessentials.update.available", v);
        };
        int textW = s == UpdateChecker.State.AVAILABLE || s == UpdateChecker.State.FAILED ? width - 140 : width - 16;
        g.drawString(font, RenderUtil.ellipsize(font, text, textW), x + 10, y + 9, RenderUtil.withAlpha(Theme.TEXT, alpha), false);

        if (s == UpdateChecker.State.DOWNLOADING) {
            // kleiner Fortschrittsbalken unten im Banner
            int bw = (int) ((width - 12) * UpdateChecker.progress());
            g.fill(x + 6, y + H - 4, x + 6 + bw, y + H - 2, RenderUtil.withAlpha(Theme.GREEN, alpha));
        }
    }
}
