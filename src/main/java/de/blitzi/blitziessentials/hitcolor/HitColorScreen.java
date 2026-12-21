package de.blitzi.blitziessentials.hitcolor;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorWheel;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Menü "Hit Color": Reiter für andere Spieler / mich / Mobs, rechts eine Spieler-Vorschau mit "Test"-Button.
 */
public class HitColorScreen extends OptionsScreen {

    private static HitColorController.Group tab = HitColorController.Group.OTHERS;
    private static final String[] MODES = {"SOLID", "RAINBOW", "PULSE", "HEALTH"};
    @Nullable private EditBox hex;

    public HitColorScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.hit_color"), parent);
    }

    @Override
    protected int topReserved() {
        return 24;
    }

    @Override
    protected int rightReserved() {
        return Math.min(130, width / 4);
    }

    @Override
    protected void build(Builder b) {
        BlitziConfig.HitColor c = BlitziConfig.get().hitColor;
        BlitziConfig.HitTarget t = HitColorController.target(tab);
        b.tip("blitziessentials.hitcolor.enabled.tip").toggle("blitziessentials.hitcolor.enabled", () -> c.enabled, v -> c.enabled = v);
        b.tip("blitziessentials.hitcolor.group_enabled.tip").toggle("blitziessentials.hitcolor.group_enabled", () -> t.enabled, v -> t.enabled = v);
        b.tip("blitziessentials.hitcolor.mode.tip").cycle(MODES, () -> t.mode, v -> t.mode = v,
                v -> Component.translatable("blitziessentials.hitcolor.mode." + v.toLowerCase()));
        b.tip("blitziessentials.hitcolor.outline.tip").toggle("blitziessentials.hitcolor.outline", () -> t.outline, v -> t.outline = v);
        b.tip("blitziessentials.hitcolor.alpha.tip").slider(0.05, 1, 0.05, () -> t.alpha, v -> t.alpha = (float) v,
                v -> Component.translatable("blitziessentials.hitcolor.alpha", Math.round(v * 100)));
        b.tip("blitziessentials.hitcolor.duration.tip").slider(50, 3000, 50, () -> t.durationMs, v -> t.durationMs = (int) v,
                v -> Component.translatable("blitziessentials.hitcolor.duration", (int) v));

        b.header("blitziessentials.hitcolor.color");
        b.tip("blitziessentials.hitcolor.wheel.tip").tall(new ColorWheel(0, 0, 100, 64, () -> t.color, rgb -> {
            t.color = rgb;
            if (hex != null) hex.setValue(RenderUtil.toHex(rgb));
            changed();
        }), 64);
        hex = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, 0, 0, 80, 18, Component.literal("Hex"));
        hex.setMaxLength(7);
        hex.setValue(RenderUtil.toHex(t.color));
        hex.setResponder(text -> {
            int rgb = RenderUtil.parseHex(text);
            if (rgb >= 0 && rgb != t.color) {
                t.color = rgb;
                changed();
            }
        });
        b.tip("blitziessentials.hitcolor.hex.tip").add(hex);
    }

    @Override
    protected void initExtra() {
        // Reiter oben
        HitColorController.Group[] groups = HitColorController.Group.values();
        int w = Math.min(width - rightReserved() - 24, 440);
        int x0 = (width - rightReserved() - w) / 2;
        int tw = (w - 8) / 3;
        for (int i = 0; i < groups.length; i++) {
            HitColorController.Group g = groups[i];
            addRenderableWidget(new RoundedButton(x0 + i * (tw + 4), contentTop(), tw, 18,
                    Component.translatable("blitziessentials.hitcolor.group." + g.name().toLowerCase()), b -> {
                tab = g;
                refresh();
            }).accent(Theme.RED).selected(g == tab));
        }
        // Test-Button unter der Vorschau
        int px = width - rightReserved() + 4;
        addRenderableWidget(new RoundedButton(px, contentBottom() - 22, rightReserved() - 14, 18,
                Component.translatable("blitziessentials.hitcolor.test"), b ->
                HitColorController.previewUntil = System.currentTimeMillis() + Math.max(600, HitColorController.target(tab).durationMs))
                .accent(Theme.RED));
    }

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        HitColorController.updateTexture();
        int x1 = width - rightReserved() + 4, x2 = width - 10;
        int y1 = contentTop(), y2 = contentBottom() - 26;
        RenderUtil.roundedBox(g, x1, y1, x2 - x1, y2 - y1, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        if (hex != null) {
            int c = RenderUtil.parseHex(hex.getValue());
            if (c >= 0 && hex.visible) RenderUtil.roundedBox(g, hex.getX() + hex.getWidth() + 4, hex.getY() + 1, 16, 16, 4, col(0xFF000000 | c), col(Theme.TEXT));
        }
        if (alpha() < 0.3f || minecraft.player == null) return;
        // Vorschau: mein Spieler, eingefärbt wie die gewählte Gruppe
        HitColorController.previewGroup = tab;
        try {
            EntityRenderState state = minecraft.getEntityRenderDispatcher().getRenderer(minecraft.player).createRenderState(minecraft.player, 1f);
            if (!(state instanceof LivingEntityRenderState ls)) return;
            state.lightCoords = LightTexture.FULL_BRIGHT;
            state.shadowPieces.clear();
            state.nameTag = null;
            if (!ls.hasRedOverlay) state.outlineColor = 0;
            ls.bodyRot = 200f;
            ls.yRot = 0;
            ls.xRot = 0;
            float size = Math.min((y2 - y1) * 0.85f / 2f, (x2 - x1) * 0.8f);
            Quaternionf pitch = new Quaternionf().rotateX(8f * (float) Math.PI / 180f);
            Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI).mul(pitch);
            g.submitEntityRenderState(state, size, new Vector3f(0, 1f, 0), rot, pitch.conjugate(new Quaternionf()), x1 + 2, y1 + 2, x2 - 2, y2 - 2);
        } finally {
            HitColorController.previewGroup = null;
        }
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }

    @Override
    public void removed() {
        HitColorController.previewUntil = 0;
        super.removed();
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("hitColor");
    }
}
