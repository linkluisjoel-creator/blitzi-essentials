package de.blitzi.blitziessentials.effects;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Menü "Effekte": oben vier Reiter (Mace, Totem, Kill, Weihnachten).
 * Links: An/Aus, Lautstärke, Farbe, Vorschau. Rechts: die einzelnen Bestandteile des Effekts.
 */
public class EffectsScreen extends BlitziScreen {

    /** Welche Effekt-Art gerade angezeigt wird. */
    private enum Kind {
        MACE("mace", () -> new ItemStack(Items.MACE)),
        TOTEM("totem", () -> new ItemStack(Items.TOTEM_OF_UNDYING)),
        KILL("kill", () -> new ItemStack(Items.NETHERITE_SWORD)),
        HIT("hit", () -> new ItemStack(Items.IRON_SWORD)),
        XMAS("xmas", () -> new ItemStack(Items.SNOWBALL));

        final String id;
        final Supplier<ItemStack> icon;

        Kind(String id, Supplier<ItemStack> icon) {
            this.id = id;
            this.icon = icon;
        }

        BlitziConfig.EffectSettings settings() {
            BlitziConfig.Effects e = BlitziConfig.get().effects;
            return switch (this) {
                case MACE -> e.mace;
                case TOTEM -> e.totem;
                case KILL -> e.kill;
                case XMAS -> e.xmas;
                case HIT -> e.hit;
            };
        }
    }

    /** Bleibt gemerkt, solange das Spiel läuft. */
    private static Kind selected = Kind.MACE;

    private int panelX, panelY, panelW, panelH;

    public EffectsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.effects"), parent);
    }

    @Override
    protected void initContent() {
        BlitziConfig cfg = BlitziConfig.get();
        BlitziConfig.EffectSettings s = selected.settings();

        panelW = Math.min(680, width - 24);
        panelX = (width - panelW) / 2;
        int y = contentTop();

        // Reiter
        int tabs = Kind.values().length;
        int tabW = (panelW - 4 * (tabs - 1)) / tabs;
        for (Kind k : Kind.values()) {
            addRenderableWidget(new RoundedButton(panelX + k.ordinal() * (tabW + 4), y, tabW, 20,
                    Component.translatable("blitziessentials.effects." + k.id), b -> {
                selected = k;
                page = 0;
                refresh();
            }).icon(k.icon).accent(Theme.PURPLE).selected(k == selected));
        }

        panelY = y + 26;
        panelH = contentBottom() - panelY - 2;
        int colW = Math.min(190, (panelW - 24) / 3);
        int lx = panelX + 8;
        int step = 21, h = 20; // groß genug zum Antippen
        int ly = panelY + 18;

        // ---- Linke Spalte ----
        addRenderableWidget(new ToggleSwitch(lx, ly, colW, h, Component.translatable("blitziessentials.effects.enabled"),
                () -> s.enabled, v -> { s.enabled = v; BlitziConfig.save(); }));
        ly += step;
        addRenderableWidget(new RoundedSlider(lx, ly, colW, h, 0, 1, 0.05, s.volume,
                v -> Component.translatable("blitziessentials.effects.volume", Math.round(v * 100)),
                v -> { s.volume = (float) v; BlitziConfig.save(); }));
        ly += step;
        int palW = Math.min(colW, 128);
        addRenderableWidget(new ColorPalette(lx, ly, palW, () -> s.color, c -> { s.color = c; BlitziConfig.save(); }));
        ly += ColorPalette.rowsHeight(palW) + 3;
        addRenderableWidget(new RoundedButton(lx, ly, colW, 20, Component.translatable("blitziessentials.effects.preview"), b -> preview())
                .accent(Theme.ACCENT).icon(() -> new ItemStack(Items.ENDER_EYE)));
        ly += step;

        // Zusatz-Option je Effekt
        switch (selected) {
            case MACE -> addRenderableWidget(new RoundedSlider(lx, ly, colW, h, 0, 1, 0.05, cfg.effects.maceShake,
                    v -> Component.translatable("blitziessentials.effects.shake", Math.round(v * 100)),
                    v -> { cfg.effects.maceShake = (float) v; BlitziConfig.save(); }));
            case TOTEM -> addRenderableWidget(new ToggleSwitch(lx, ly, colW, h, Component.translatable("blitziessentials.effects.totem_others"),
                    () -> cfg.effects.totemOthers, v -> { cfg.effects.totemOthers = v; BlitziConfig.save(); }));
            case KILL -> addRenderableWidget(new ToggleSwitch(lx, ly, colW, h, Component.translatable("blitziessentials.effects.kill_random"),
                    () -> cfg.effects.killRandom, v -> { cfg.effects.killRandom = v; BlitziConfig.save(); }));
            case XMAS, HIT -> {
            }
        }
        ly += step;
        // gilt für alle Effekte: keine Effekte bei Bots/NPCs/Lobby-Hitboxen
        addRenderableWidget(new ToggleSwitch(lx, ly, colW, h, Component.translatable("blitziessentials.effects.real_only"),
                () -> cfg.effects.realPlayersOnly, v -> { cfg.effects.realPlayersOnly = v; BlitziConfig.save(); }));

        // ---- Rechts: Bestandteile als Bild-Karten (Vorschau-Bild vom Höhepunkt der Animation) ----
        gridX = lx + colW + 12;
        gridW = panelX + panelW - 10 - gridX;
        gridTop = panelY + 18;
        gridBottom = panelY + panelH - 6;
        cols = Math.max(2, (gridW + GAP) / (112 + GAP));
        cardW = (gridW - (cols - 1) * GAP) / cols;
        imgH = cardW * 9 / 16;
        cardH = imgH + 14;
        parts = new java.util.ArrayList<>(s.parts.keySet());
        clampScroll();
    }

    private static final int GAP = 4;
    private static final float[] SCROLL = new float[Kind.values().length];
    private int gridX, gridW, gridTop, gridBottom, cols, cardW, imgH, cardH;
    private java.util.List<String> parts = java.util.List.of();
    /** Welche Vorschaubilder es gibt (einmal nachgesehen). */
    private static final java.util.Map<String, Boolean> HAS_IMAGE = new java.util.HashMap<>();

    private static net.minecraft.resources.Identifier image(String kind, String part) {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath("blitziessentials", "textures/gui/fx/" + kind + "_" + part + ".png");
    }

    private static boolean hasImage(String kind, String part) {
        return HAS_IMAGE.computeIfAbsent(kind + "_" + part, k -> net.minecraft.client.Minecraft.getInstance()
                .getResourceManager().getResource(image(kind, part)).isPresent());
    }

    private int contentHeight() {
        return (parts.size() + cols - 1) / cols * (cardH + GAP) - GAP;
    }

    private void clampScroll() {
        SCROLL[selected.ordinal()] = net.minecraft.util.Mth.clamp(SCROLL[selected.ordinal()], 0, Math.max(0, contentHeight() - (gridBottom - gridTop)));
    }

    private int cardAt(double mx, double my) {
        if (mx < gridX || mx >= gridX + gridW || my < gridTop || my >= gridBottom) return -1;
        int col = (int) ((mx - gridX) / (cardW + GAP)), row = (int) ((my - gridTop + SCROLL[selected.ordinal()]) / (cardH + GAP));
        int i = row * cols + col;
        return col < cols && i < parts.size() ? i : -1;
    }

    private String partName(String part) {
        return Component.translatable("blitziessentials.effects.part." + selected.id + "." + part).getString();
    }

    /** Karten mit Bild, Name und Häkchen; Maus drüber = großes Vorschaubild. */
    private void renderCards(GuiGraphics g, int mx, int my) {
        float a = alpha();
        BlitziConfig.EffectSettings s = selected.settings();
        float scroll = SCROLL[selected.ordinal()];
        int hover = overlay() == null ? cardAt(mx, my) : -1;
        g.enableScissor(gridX - 2, gridTop, gridX + gridW + 2, gridBottom);
        for (int i = 0; i < parts.size(); i++) {
            String part = parts.get(i);
            int x = gridX + (i % cols) * (cardW + GAP);
            int y = gridTop + (i / cols) * (cardH + GAP) - Math.round(scroll);
            if (y + cardH < gridTop || y > gridBottom) continue;
            boolean on = s.parts.getOrDefault(part, true), hov = i == hover;
            RenderUtil.roundedBox(g, x, y, cardW, cardH, 4, col(hov ? Theme.TILE_HOVER : Theme.BUTTON),
                    col(on ? Theme.PURPLE : hov ? Theme.BUTTON_BORDER : 0xFF2A2D38));
            if (hasImage(selected.id, part)) {
                int tint = on || hov ? 0xFFFFFFFF : 0xFF7A7A85;
                g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, image(selected.id, part), x + 2, y + 2, 0, 0,
                        cardW - 4, imgH - 2, 240, 135, 240, 135, RenderUtil.withAlpha(tint, a));
            } else {
                g.fill(x + 2, y + 2, x + cardW - 2, y + imgH, col(0xFF15171E));
                RenderUtil.renderItemScaled(g, selected.icon.get(), x + cardW / 2f - 12, y + imgH / 2f - 12, 1.5f);
            }
            if (on) {
                RenderUtil.roundedRect(g, x + cardW - 13, y + 4, 10, 10, 3, col(Theme.PURPLE));
                g.drawString(font, "✔", x + cardW - 12, y + 5, col(0xFFFFFFFF), false);
            }
            String name = partName(part);
            int max = cardW - 6;
            while (name.length() > 1 && font.width(name) > max) name = name.substring(0, name.length() - 2) + "…";
            g.drawCenteredString(font, name, x + cardW / 2, y + imgH + 3, col(on ? Theme.TEXT : Theme.TEXT_DIM));
        }
        g.disableScissor();
        int h = gridBottom - gridTop, total = contentHeight();
        if (total > h) {
            int barH = Math.max(16, h * h / total), barY = gridTop + Math.round((h - barH) * (scroll / (total - h)));
            g.fill(gridX + gridW + 3, gridTop, gridX + gridW + 5, gridBottom, col(0x30FFFFFF));
            g.fill(gridX + gridW + 3, barY, gridX + gridW + 5, barY + barH, col(Theme.PURPLE));
        }
        // großes Vorschaubild beim Drüberfahren
        if (hover >= 0 && hasImage(selected.id, parts.get(hover))) {
            String part = parts.get(hover);
            g.nextStratum();
            int bw = Math.min(320, Math.max(160, Math.min(width / 2, width - 16))), bh = bw * 9 / 16;
            int bx = mx + 12 + bw > width - 4 ? mx - 12 - bw : mx + 12;
            bx = net.minecraft.util.Mth.clamp(bx, 6, width - bw - 6);
            int by = net.minecraft.util.Mth.clamp(my - bh / 2, 4, height - bh - 20);
            RenderUtil.roundedBox(g, bx - 3, by - 3, bw + 6, bh + 20, 5, col(0xF0101218), col(Theme.PURPLE));
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, image(selected.id, part), bx, by, 0, 0, bw, bh, 240, 135, 240, 135,
                    RenderUtil.withAlpha(0xFFFFFFFF, a));
            boolean on = s.parts.getOrDefault(part, true);
            g.drawString(font, partName(part), bx + 2, by + bh + 4, col(Theme.TEXT), false);
            Component hint = Component.translatable(on ? "blitziessentials.effects.card_off" : "blitziessentials.effects.card_on");
            g.drawString(font, hint, bx + bw - font.width(hint), by + bh + 4, col(on ? Theme.TEXT_DIM : Theme.GREEN), false);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (overlay() == null) {
            int i = cardAt(event.x(), event.y());
            if (i >= 0) {
                BlitziConfig.EffectSettings s = selected.settings();
                String part = parts.get(i);
                s.parts.put(part, !s.parts.getOrDefault(part, true));
                BlitziConfig.save();
                net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                        net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (overlay() == null && mx >= gridX && mx < gridX + gridW + 6 && my >= gridTop && my < gridBottom) {
            SCROLL[selected.ordinal()] -= (float) sy * (cardH + GAP) * 0.6f;
            clampScroll();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    /** Aktuelle Seite (nicht mehr genutzt, bleibt für die Reiter). */
    private static int page;

    /** Menü schließen und den Effekt vor mir abspielen. */
    private void preview() {
        if (minecraft == null || minecraft.player == null) return;
        Kind kind = selected;
        minecraft.setScreen(null);
        playPreview(kind.id);
    }

    /** Spielt die Vorschau eines Effekts ab ("mace", "totem", "kill"). Auch für Tests nutzbar. */
    public static void playPreview(String id) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) return;
        switch (id) {
            case "mace" -> MaceEffect.play(EffectUtil.previewPos(), true);
            case "totem" -> TotemEffect.play(mc.player, true);
            case "kill" -> KillEffect.play(EffectUtil.previewPos(), mc.player.getSkin().body().texturePath(), true);
            case "xmas" -> XmasFx.snowHit(EffectUtil.previewPos().add(0, 1.2, 0));
            case "hit" -> HitMarker.preview();
            default -> {
            }
        }
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float a = alpha();
        RenderUtil.roundedBox(g, panelX, panelY, panelW, panelH, 6,
                RenderUtil.withAlpha(Theme.TILE, a), RenderUtil.withAlpha(Theme.BUTTON_BORDER, a));
        g.drawString(font, Component.translatable("blitziessentials.effects.general"), panelX + 8, panelY + 6, col(Theme.ACCENT), false);
        long on = selected.settings().parts.values().stream().filter(v -> v).count();
        g.drawString(font, Component.translatable("blitziessentials.effects.parts").getString() + "  " + on + "/" + parts.size(),
                gridX, panelY + 6, col(Theme.ACCENT), false);
        Component tip = Component.translatable(selected.settings().enabled ? "blitziessentials.effects.card_hint" : "blitziessentials.effects.disabled_hint");
        g.drawString(font, tip, gridX + gridW - font.width(tip), panelY + 6, col(Theme.TEXT_DIM), false);
        renderCards(g, mouseX, mouseY);
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("effects");
    }
}
