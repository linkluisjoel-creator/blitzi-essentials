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
public class RoundedButton extends AbstractButton implements de.blitzi.blitziessentials.gui.BlitziScreen.Tooltipped {

    /** Aussehen: normal (dunkel), Akzent (gefüllt in Akzentfarbe) oder Gefahr (rot, z. B. Löschen). */
    public enum Style { NORMAL, ACCENT, DANGER }

    private Style style = Style.NORMAL;
    @Nullable private Component tooltip;
    private long pressedAt = -1;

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

    /** Gefüllter Akzent-Button (Hauptaktion, z. B. "Speichern"). */
    public RoundedButton primary() {
        this.style = Style.ACCENT;
        return this;
    }

    /** Roter Gefahr-Button (z. B. "Löschen", "Zurücksetzen"). */
    public RoundedButton danger() {
        this.style = Style.DANGER;
        this.accentColor = Theme.DANGER;
        return this;
    }

    public RoundedButton style(Style style) {
        return style == Style.ACCENT ? primary() : style == Style.DANGER ? danger() : this;
    }

    public RoundedButton tooltip(@Nullable Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    @Nullable
    public Component tooltip() {
        return tooltip;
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
        pressedAt = Anim.now();
        onPress.accept(this);
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        float a = BlitziScreen.alpha();
        float dt = clock.tick();
        hover = Anim.approach(hover, Anim.HOVER && active && isHoveredOrFocused() ? 1f : 0f, 14f, dt);

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean confirming = isConfirming();
        int accent = confirming ? Theme.RED : accentColor;

        // Klick-Animation: kurzes Aufleuchten
        float press = pressedAt < 0 ? 0f : Math.max(0f, 1f - (Anim.now() - pressedAt) / 180f);
        if (!Anim.enabled()) press = 0f;

        int fill, border;
        int textBase = Theme.TEXT;
        if (!active) {
            fill = Theme.BUTTON_DISABLED;
            border = Theme.BUTTON_DISABLED;
        } else if (style == Style.ACCENT && !confirming) {
            int acc = Theme.ACCENT;
            fill = Anim.lerpColor(acc, 0xFFFFFFFF, hover * 0.18f);
            border = Anim.lerpColor(acc, 0xFFFFFFFF, hover * 0.4f);
            textBase = Theme.TEXT_ON_ACCENT;
        } else if (style == Style.DANGER || confirming) {
            fill = Anim.lerpColor(Theme.BUTTON, Anim.lerpColor(Theme.BUTTON, Theme.DANGER, 0.55f), Math.max(hover, confirming ? 1f : 0f));
            border = Theme.DANGER;
        } else {
            fill = Anim.lerpColor(selected ? Theme.SELECTED : Theme.BUTTON, Theme.BUTTON_HOVER, hover);
            border = Anim.lerpColor(selected || confirming ? accent : Theme.BUTTON_BORDER, accent, hover);
        }
        fill = Anim.lerpColor(fill, 0xFFFFFFFF, press * 0.25f);
        RenderUtil.roundedBox(g, x, y, w, h, Theme.radius(h), RenderUtil.withAlpha(fill, a), RenderUtil.withAlpha(border, a));

        int textColor = RenderUtil.withAlpha(active ? textBase : Theme.TEXT_DISABLED, a);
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
