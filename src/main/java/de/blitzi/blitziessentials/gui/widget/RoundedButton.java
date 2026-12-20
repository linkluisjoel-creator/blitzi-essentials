package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Moderner Button mit abgerundeten Ecken.
 * Optional mit Item-Symbol links und einer zweiten, grauen Textzeile (Beschreibung).
 */
public class RoundedButton extends AbstractButton {

    private final Consumer<RoundedButton> onPress;
    private int accentColor = Theme.ACCENT;
    @Nullable private Supplier<ItemStack> icon;
    @Nullable private Component description;

    public RoundedButton(int x, int y, int width, int height, Component message, Consumer<RoundedButton> onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    /** Setzt die Farbe des Rahmens beim Drüberfahren mit der Maus. */
    public RoundedButton accent(int color) {
        this.accentColor = color;
        return this;
    }

    /** Setzt ein Item als Symbol (wird links im Button gezeichnet). */
    public RoundedButton icon(@Nullable Supplier<ItemStack> icon) {
        this.icon = icon;
        return this;
    }

    /** Setzt eine zweite Textzeile (kleiner Beschreibungstext). */
    public RoundedButton description(@Nullable Component description) {
        this.description = description;
        return this;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.accept(this);
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        // Hintergrund + Rahmen je nach Zustand
        int fill, border;
        if (!active) {
            fill = Theme.BUTTON_DISABLED;
            border = Theme.BUTTON_DISABLED;
        } else if (isHoveredOrFocused()) {
            fill = Theme.BUTTON_HOVER;
            border = accentColor;
        } else {
            fill = Theme.BUTTON;
            border = Theme.BUTTON_BORDER;
        }
        RenderUtil.roundedBox(g, x, y, w, h, 6, fill, border);

        int textColor = active ? Theme.TEXT : Theme.TEXT_DISABLED;

        if (icon != null) {
            // Karten-Layout: Symbol links, Titel + Beschreibung rechts daneben
            ItemStack stack = icon.get();
            int iconY = y + (h - 16) / 2;
            g.renderItem(stack, x + 8, iconY);

            int textX = x + 30;
            int maxTextWidth = w - 30 - 6;
            if (description != null) {
                int top = y + (h - 20) / 2;
                g.drawString(font, ellipsize(font, getMessage(), maxTextWidth), textX, top, textColor, false);
                g.drawString(font, ellipsize(font, description, maxTextWidth), textX, top + 11, Theme.TEXT_DIM, false);
            } else {
                g.drawString(font, ellipsize(font, getMessage(), maxTextWidth), textX, y + (h - 8) / 2, textColor, false);
            }
        } else {
            // Normaler Button: Text zentriert
            int textWidth = font.width(getMessage());
            g.drawString(font, getMessage(), x + (w - textWidth) / 2, y + (h - 8) / 2, textColor, false);
        }
    }

    /** Kürzt zu lange Texte und hängt "..." an, damit nichts über den Button hinausragt. */
    private static FormattedCharSequence ellipsize(Font font, Component text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text.getVisualOrderText();
        }
        FormattedText cut = font.substrByWidth(text, maxWidth - font.width("..."));
        return Language.getInstance().getVisualOrder(FormattedText.composite(cut, FormattedText.of("...")));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
