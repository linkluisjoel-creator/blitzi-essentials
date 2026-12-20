package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * An/Aus-Schalter: Text links, animierter Schiebeschalter rechts.
 */
public class ToggleSwitch extends AbstractButton {

    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;
    private final Anim.Clock clock = new Anim.Clock();
    private float knob;   // 0 = aus, 1 = an (animiert)
    private float hover;

    public ToggleSwitch(int x, int y, int width, int height, Component label, BooleanSupplier getter, Consumer<Boolean> setter) {
        super(x, y, width, height, label);
        this.getter = getter;
        this.setter = setter;
        this.knob = getter.getAsBoolean() ? 1f : 0f;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        setter.accept(!getter.getAsBoolean());
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        float dt = clock.tick();
        boolean on = getter.getAsBoolean();
        knob = Anim.approach(knob, on ? 1f : 0f, 16f, dt);
        hover = Anim.approach(hover, isHoveredOrFocused() ? 1f : 0f, 14f, dt);

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        RenderUtil.roundedBox(g, x, y, w, h, Math.min(6, h / 2),
                RenderUtil.withAlpha(Anim.lerpColor(Theme.BUTTON, Theme.BUTTON_HOVER, hover), a),
                RenderUtil.withAlpha(Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ACCENT, hover), a));

        // Schalter rechts
        int sw = 22, sh = 10;
        int sx = x + w - sw - 6, sy = y + (h - sh) / 2;
        RenderUtil.roundedRect(g, sx, sy, sw, sh, 5, RenderUtil.withAlpha(Anim.lerpColor(0xFF3A3E50, Theme.GREEN, knob), a));
        int kx = sx + 1 + (int) ((sw - 10) * knob);
        RenderUtil.roundedRect(g, kx, sy + 1, 8, 8, 4, RenderUtil.withAlpha(Theme.TEXT, a));

        g.drawString(font, RenderUtil.ellipsize(font, getMessage(), w - sw - 18), x + 7, y + (h - 8) / 2,
                RenderUtil.withAlpha(Theme.TEXT, a), false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
