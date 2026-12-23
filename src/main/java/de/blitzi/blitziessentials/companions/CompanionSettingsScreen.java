package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

/** Einstellungen des Begleiters: Name (nur im Menü sichtbar), Rüstungsfarbe, Größe, Position, Partikelspur. */
public class CompanionSettingsScreen extends BlitziScreen {

    private static final String[] POSITIONS = {"LEFT", "RIGHT", "BEHIND"};
    private int colW, leftX, rightX;

    public CompanionSettingsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.companions.settings"), parent);
    }

    @Override
    protected String footerId() {
        return "companions";
    }

    @Override
    protected void initContent() {
        BlitziConfig.Companions cfg = BlitziConfig.get().companions;
        colW = Math.min(180, (width - 40) / 2);
        leftX = width / 2 - colW - 5;
        rightX = width / 2 + 5;
        int y = contentTop() + 14;
        int step = 25; // groß genug zum Antippen

        EditBox name = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, leftX, y, colW, 21, Component.translatable("blitziessentials.companions.name"));
        name.setMaxLength(24);
        name.setValue(cfg.name);
        name.setHint(Component.translatable("blitziessentials.companions.name_hint"));
        name.setResponder(v -> { cfg.name = v; BlitziConfig.save(); });
        addRenderableWidget(name);
        y += step;
        addRenderableWidget(new RoundedSlider(leftX, y, colW, 21, BlitziConfig.Companions.MIN_SIZE, BlitziConfig.Companions.MAX_SIZE, 0.05, cfg.size,
                v -> Component.translatable("blitziessentials.companions.size", Math.round(v * 100)),
                v -> { cfg.size = (float) v; BlitziConfig.save(); }));
        y += step;
        addRenderableWidget(new RoundedButton(leftX, y, colW, 21,
                Component.translatable("blitziessentials.companions.position", Component.translatable("blitziessentials.companions.pos." + cfg.position.toLowerCase())),
                b -> {
                    int i = java.util.Arrays.asList(POSITIONS).indexOf(cfg.position);
                    cfg.position = POSITIONS[(i + 1) % POSITIONS.length];
                    BlitziConfig.save();
                    refresh();
                }));
        y += step;
        addRenderableWidget(new ToggleSwitch(leftX, y, colW, 21, Component.translatable("blitziessentials.companions.trail"),
                () -> cfg.trail, v -> { cfg.trail = v; BlitziConfig.save(); }));
        y += step;
        // Outfit: Normal (Helm, Strohhut …) → Samurai-Helm → Weihnachten (Mütze + Schal)
        boolean xmas = "XMAS".equals(cfg.outfit);
        String outfitKey = switch (cfg.outfit) {
            case "XMAS" -> "xmas";
            case "SAMURAI" -> "samurai";
            default -> "normal";
        };
        addRenderableWidget(new RoundedButton(leftX, y, colW, 21,
                Component.translatable("blitziessentials.companions.outfit", Component.translatable("blitziessentials.companions.outfit." + outfitKey)),
                b -> {
                    cfg.outfit = switch (cfg.outfit) {
                        case "XMAS" -> "NORMAL";
                        case "SAMURAI" -> "XMAS";
                        default -> "SAMURAI";
                    };
                    BlitziConfig.save();
                    refresh();
                }).accent(xmas ? Theme.RED : Theme.ACCENT).selected(xmas)
                .tooltip(Component.translatable("blitziessentials.companions.outfit.tip")));

        int palW = Math.min(colW, 136);
        addRenderableWidget(new ColorPalette(rightX, contentTop() + 14, palW, () -> cfg.armorColor, c -> { cfg.armorColor = c; BlitziConfig.save(); }));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        BlitziConfig.Companions cfg = BlitziConfig.get().companions;
        g.drawString(font, Component.translatable("blitziessentials.companions.general"), leftX, contentTop() + 2, col(Theme.ACCENT), false);
        g.drawString(font, Component.translatable("blitziessentials.companions.armor_color"), rightX, contentTop() + 2, col(Theme.ACCENT), false);
        Species s = Species.byId(cfg.species);
        if (s == null) return;
        int palH = ColorPalette.rowsHeight(Math.min(colW, 136));
        int top = contentTop() + 14 + palH + 6;
        int bottom = contentBottom() - 4;
        if (bottom - top > 30 && alpha() > 0.3f) {
            RenderUtil.roundedBox(g, rightX, top, colW, bottom - top, 6, col(Theme.PANEL), RenderUtil.withAlpha(s.rarity().color, alpha()));
            float time = (Util.getMillis() % 1_000_000L) / 50f;
            CompanionPreview.render(g, s, rightX + 4, top + 4, rightX + colW - 4, bottom - 4, 30f + time * 2f, cfg.armorColor, time);
        }
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("companions");
    }
}
