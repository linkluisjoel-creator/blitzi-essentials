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
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Moderner Button mit abgerundeten Ecken und Hover-Animation.
 * Optional: Item-Symbol, zweite Textzeile, "Ausgewählt"-Zustand und Sicherheitsabfrage.
 */
public class RoundedButton extends AbstractButton {

    private final Consumer<RoundedButton> onPress;
    private int accentColor = Theme.ACCENT;
    @Nullable private Supplier<ItemStack> icon;
    @Nullable private Component description;
    private boolean selected;

    /** Sicherheitsabfrage: erster Klick zeigt confirmText, zweiter Klick führt aus. */
    @Nullable private Component confirmText;
    private long confirmUntil;

    private final Anim.Clock clock = new Anim.Clock();
    private float hover;

    public RoundedButton(int x, int y, int width, int height, Component message, Consumer<RoundedButton> onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    public RoundedButton accent(int color) {
        this.accentColor = color;
        return this;
    }

    public RoundedButton icon(@Nullable Supplier<ItemStack> icon) {
        this.icon = icon;
        return this;
    }

    public RoundedButton description(@Nullable Component description) {
        this.description = description;
        return this;
    }

    public RoundedButton selected(boolean selected) {
        this.selected = selected;
        return this;
    }

    public boolean isSelected() {
        return selected;
    }

    /** Aktiviert eine Sicherheitsabfrage (z. B. "Sicher?") vor dem Ausführen. */
    public RoundedButton confirm(Component confirmText) {
        this.confirmText = confirmText;
        return this;
    }

    private boolean isConfirming() {
        return confirmText != null && Anim.now() < confirmUntil;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (confirmText != null && !isConfirming()) {
            confirmUntil = Anim.now() + 3000; // 3 Sekunden Zeit zum Bestätigen
            return;
        }
        confirmUntil = 0;
        onPress.accept(this);
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        float dt = clock.tick();
        hover = Anim.approach(hover, active && isHoveredOrFocused() ? 1f : 0f, 14f, dt);

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean confirming = isConfirming();
        int accent = confirming ? Theme.RED : accentColor;

        int fill, border;
        if (!active) {
            fill = Theme.BUTTON_DISABLED;
            border = Theme.BUTTON_DISABLED;
        } else {
            fill = Anim.lerpColor(selected ? Theme.SELECTED : Theme.BUTTON, Theme.BUTTON_HOVER, hover);
            border = Anim.lerpColor(selected || confirming ? accent : Theme.BUTTON_BORDER, accent, hover);
        }
        RenderUtil.roundedBox(g, x, y, w, h, Math.min(6, h / 2), RenderUtil.withAlpha(fill, a), RenderUtil.withAlpha(border, a));

        int textColor = RenderUtil.withAlpha(active ? Theme.TEXT : Theme.TEXT_DISABLED, a);
        Component label = confirming ? confirmText : getMessage();

        if (icon != null) {
            // Symbol links, Text daneben
            if (a > 0.5f) g.renderItem(icon.get(), x + 6, y + (h - 16) / 2);
            int textX = x + 27;
            int maxW = w - 27 - 5;
            if (description != null) {
                int top = y + (h - 19) / 2;
                g.drawString(font, RenderUtil.ellipsize(font, label, maxW), textX, top, textColor, false);
                g.drawString(font, RenderUtil.ellipsize(font, description, maxW), textX, top + 11, RenderUtil.withAlpha(Theme.TEXT_DIM, a), false);
            } else {
                g.drawString(font, RenderUtil.ellipsize(font, label, maxW), textX, y + (h - 8) / 2, textColor, false);
            }
        } else {
            var text = RenderUtil.ellipsize(font, label, w - 6);
            g.drawString(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, textColor, false);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
