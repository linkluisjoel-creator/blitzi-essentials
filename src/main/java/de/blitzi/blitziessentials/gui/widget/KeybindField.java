package de.blitzi.blitziessentials.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * Tastenbelegung: Name links, Taste rechts. Klick → "Taste drücken …", die nächste Taste wird übernommen.
 * Escape = Belegung entfernen. Doppelt belegte Tasten werden rot angezeigt.
 */
public class KeybindField extends AbstractButton implements BlitziScreen.KeyCapture, BlitziScreen.Tooltipped {

    private final KeyMapping mapping;
    private final BooleanSupplier conflict;
    private boolean listening;
    private final Anim.Clock clock = new Anim.Clock();
    private float hover;
    @Nullable private Component tooltip;

    public KeybindField(int x, int y, int w, int h, KeyMapping mapping, BooleanSupplier conflict) {
        super(x, y, w, h, Component.translatable(mapping.getName()));
        this.mapping = mapping;
        this.conflict = conflict;
    }

    public KeybindField tooltip(@Nullable Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    @Nullable
    public Component tooltip() {
        return tooltip;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        listening = !listening;
    }

    @Override
    public boolean capturing() {
        return listening;
    }

    @Override
    public boolean captureKey(KeyEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.isEscape()) {
            mapping.setKey(InputConstants.UNKNOWN);
        } else {
            mapping.setKey(InputConstants.getKey(event));
        }
        KeyMapping.resetMapping();
        mc.options.save();
        listening = false;
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) listening = false;
        super.setFocused(focused);
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        hover = Anim.approach(hover, isHoveredOrFocused() ? 1f : 0f, 14f, clock.tick());
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean bad = conflict.getAsBoolean();
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(Anim.lerpColor(Theme.BUTTON, Theme.BUTTON_HOVER, hover), a),
                RenderUtil.withAlpha(bad ? Theme.DANGER : Anim.lerpColor(Theme.BUTTON_BORDER, Theme.ACCENT, hover), a));
        Component key = listening ? Component.translatable("blitziessentials.ui.press_key")
                : mapping.isUnbound() ? Component.translatable("blitziessentials.ui.unbound") : mapping.getTranslatedKeyMessage();
        int kw = Math.max(40, font.width(key) + 12);
        int kx = x + w - kw - 3;
        int keyFill = listening ? Theme.ACCENT : 0x60000000;
        RenderUtil.roundedRect(g, kx, y + 2, kw, h - 4, Theme.radius(h - 4), RenderUtil.withAlpha(keyFill, a));
        int keyCol = listening ? Theme.TEXT_ON_ACCENT : bad ? Theme.DANGER : Theme.TEXT;
        g.drawString(font, key, kx + (kw - font.width(key)) / 2, y + (h - 8) / 2, RenderUtil.withAlpha(keyCol, a), false);
        g.drawString(font, RenderUtil.ellipsize(font, getMessage(), kx - x - 10), x + 6, y + (h - 8) / 2,
                RenderUtil.withAlpha(bad ? Theme.DANGER : Theme.TEXT, a), false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
