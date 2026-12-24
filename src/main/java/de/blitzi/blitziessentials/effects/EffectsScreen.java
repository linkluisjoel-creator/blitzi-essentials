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

        panelW = Math.min(420, width - 24);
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
        int colW = (panelW - 24) / 2;
        int lx = panelX + 8, rx = panelX + 16 + colW;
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

        // ---- Rechte Spalte: Bestandteile (seitenweise, wenn es zu viele sind) ----
        int ry = panelY + 18;
        int partStep = 21;
        java.util.List<String> keys = new java.util.ArrayList<>(s.parts.keySet());
        int perPage = Math.max(1, (panelY + panelH - ry - 4) / partStep);
        if (keys.size() > perPage) perPage = Math.max(1, perPage - 1); // Platz für die Blätter-Knöpfe
        int pages = (keys.size() + perPage - 1) / perPage;
        if (page >= pages) page = Math.max(0, pages - 1);
        int from = page * perPage, to = Math.min(keys.size(), from + perPage);
        for (String part : keys.subList(from, to)) {
            addRenderableWidget(new ToggleSwitch(rx, ry, colW, h,
                    Component.translatable("blitziessentials.effects.part." + selected.id + "." + part),
                    () -> s.parts.getOrDefault(part, true), v -> { s.parts.put(part, v); BlitziConfig.save(); }));
            ry += partStep;
        }
        if (pages > 1) {
            int by = panelY + panelH - 24, bw = (colW - 40) / 2;
            addRenderableWidget(new RoundedButton(rx, by, bw, 20, Component.literal("◀"), b -> { page = Math.max(0, page - 1); refresh(); })
                    .accent(Theme.PURPLE));
            addRenderableWidget(new RoundedButton(rx + colW - bw, by, bw, 20, Component.literal("▶"), b -> { page = Math.min(pages - 1, page + 1); refresh(); })
                    .accent(Theme.PURPLE));
            pageLabel = (page + 1) + " / " + pages;
        } else {
            pageLabel = null;
        }
    }

    /** Aktuelle Seite der Bestandteile. */
    private static int page;
    private String pageLabel;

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
        int colW = (panelW - 24) / 2;
        g.drawString(font, Component.translatable("blitziessentials.effects.general"), panelX + 8, panelY + 6, col(Theme.ACCENT), false);
        g.drawString(font, Component.translatable("blitziessentials.effects.parts"), panelX + 16 + colW, panelY + 6, col(Theme.ACCENT), false);
        if (pageLabel != null) {
            g.drawCenteredString(font, pageLabel, panelX + 16 + colW + colW / 2, panelY + panelH - 18, col(Theme.TEXT_DIM));
        }
        if (!selected.settings().enabled) {
            g.drawString(font, Component.translatable("blitziessentials.effects.disabled_hint"), panelX + 16 + colW,
                    panelY + panelH - (pageLabel != null ? 38 : 12), col(Theme.TEXT_DIM), false);
        }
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
