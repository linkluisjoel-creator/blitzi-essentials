package de.blitzi.blitziessentials.settings;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Allgemeine Einstellungen. Weitere Einstellungen anderer Funktionen können sich über
 * {@link #addEntry(SettingsEntry)} hier eintragen (z. B. später "Automatisch aktualisieren").
 */
public class SettingsScreen extends BlitziScreen {

    /** Ein zusätzlicher Schalter, den andere Funktionen hier anmelden können. */
    public record SettingsEntry(Component label, BooleanSupplier getter, Consumer<Boolean> setter) {}

    private static final List<SettingsEntry> EXTRA = new ArrayList<>();

    public static void addEntry(SettingsEntry entry) {
        EXTRA.add(entry);
    }

    public SettingsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.settings"), parent);
    }

    @Override
    protected @Nullable String footerId() {
        return "settings";
    }

    @Override
    protected void initContent() {
        BlitziConfig cfg = BlitziConfig.get();
        int colW = Math.min(180, (width - 50) / 2);
        int leftX = width / 2 - colW - 5;
        int rightX = width / 2 + 5;
        int step = 24;

        // Ganz oben: Sprache (Titel immer zweisprachig, damit man ihn in jeder Sprache findet)
        var lang = de.blitzi.blitziessentials.lang.BlitziLang.byCode(de.blitzi.blitziessentials.lang.BlitziLang.code());
        addRenderableWidget(new RoundedButton(leftX, contentTop() + 2, colW, 20,
                Component.literal("Language / Sprache: " + (lang != null ? lang.nativeName() : "English")),
                b -> navigate(new LanguageScreen(this)))
                .primary().tooltip(Component.translatable("blitziessentials.lang.tip")));
        // Daneben: Design öffnen
        addRenderableWidget(new RoundedButton(rightX, contentTop() + 2, colW, 20,
                Component.translatable("blitziessentials.design.open"),
                b -> navigate(new de.blitzi.blitziessentials.design.DesignScreen(this)))
                .primary().tooltip(Component.translatable("blitziessentials.design.open.tip")));
        int y = contentTop() + 16 + LANG_OFFSET;

        // Linke Spalte: Menü
        addRenderableWidget(new ToggleSwitch(leftX, y, colW, 18, Component.translatable("blitziessentials.settings.animations"),
                () -> cfg.general.animations, v -> { cfg.general.animations = v; BlitziConfig.save(); }));
        addRenderableWidget(new RoundedSlider(leftX, y + step, colW, 18, 0.3, 1.0, 0.05, cfg.general.backgroundOpacity,
                v -> Component.translatable("blitziessentials.settings.opacity", Math.round(v * 100)),
                v -> { cfg.general.backgroundOpacity = (float) v; BlitziConfig.save(); }));
        addRenderableWidget(new RoundedButton(leftX, y + step * 2, colW, 18, Component.translatable("blitziessentials.settings.reload"), b -> {
            BlitziConfig.load();
            de.blitzi.blitziessentials.lang.BlitziLang.init(); // Sprache aus der Config übernehmen
            minecraft.setScreen(new SettingsScreen(parent));
        }));

        // Rechte Spalte: Inventar-Kits
        addRenderableWidget(new ToggleSwitch(rightX, y, colW, 18, Component.translatable("blitziessentials.settings.kit_ghosts"),
                () -> cfg.kits.ghostItems, v -> { cfg.kits.ghostItems = v; BlitziConfig.save(); }));
        addRenderableWidget(new ToggleSwitch(rightX, y + step, colW, 18, Component.translatable("blitziessentials.settings.kit_header"),
                () -> cfg.kits.header, v -> { cfg.kits.header = v; BlitziConfig.save(); }));
        addRenderableWidget(new ToggleSwitch(rightX, y + step * 2, colW, 18, Component.translatable("blitziessentials.settings.kit_tooltips"),
                () -> cfg.kits.tooltips, v -> { cfg.kits.tooltips = v; BlitziConfig.save(); }));

        // Zusätzliche Einträge anderer Funktionen (abwechselnd links/rechts)
        int ey = y + step * 3 + 14;
        for (int i = 0; i < EXTRA.size(); i++) {
            SettingsEntry e = EXTRA.get(i);
            int x = i % 2 == 0 ? leftX : rightX;
            addRenderableWidget(new ToggleSwitch(x, ey + (i / 2) * step, colW, 18, e.label(), e.getter(), e.setter()));
        }
    }

    /** Platz für den Sprach-Button ganz oben. */
    private static final int LANG_OFFSET = 28;

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int colW = Math.min(180, (width - 50) / 2);
        int top = contentTop() + LANG_OFFSET;
        g.drawString(font, Component.translatable("blitziessentials.settings.menu"), width / 2 - colW - 5, top + 4, col(Theme.ACCENT), false);
        g.drawString(font, Component.translatable("blitziessentials.settings.kits"), width / 2 + 5, top + 4, col(Theme.ACCENT), false);
        if (!EXTRA.isEmpty()) {
            g.drawString(font, Component.translatable("blitziessentials.settings.more"), width / 2 - colW - 5, top + 16 + 24 * 3 + 3, col(Theme.ACCENT), false);
        }
    }
}
