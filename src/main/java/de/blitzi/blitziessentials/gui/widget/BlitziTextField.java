package de.blitzi.blitziessentials.gui.widget;

import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Textfeld im Blitzi-Design (abgerundet, Akzent-Rahmen beim Tippen).
 * Der Vanilla-Rahmen wird über den EditBoxMixin durch {@link #drawBackground} ersetzt.
 */
public class BlitziTextField extends EditBox implements BlitziScreen.Tooltipped {

    private final Anim.Clock clock = new Anim.Clock();
    private float focus, hover;
    @Nullable private Component tooltip;

    public BlitziTextField(Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, message);
        setTextColor(Theme.TEXT);
    }

    public BlitziTextField tooltip(@Nullable Component tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    @Nullable
    public Component tooltip() {
        return tooltip;
    }

    /** Hintergrund statt des Vanilla-Rahmens. */
    public void drawBackground(GuiGraphics g) {
        float dt = clock.tick();
        focus = Anim.approach(focus, isFocused() ? 1f : 0f, 14f, dt);
        hover = Anim.approach(hover, isHovered() ? 1f : 0f, 14f, dt);
        float a = BlitziScreen.alpha();
        int border = Anim.lerpColor(Anim.lerpColor(Theme.BUTTON_BORDER, Theme.TEXT_DIM, hover * 0.5f), Theme.ACCENT, focus);
        RenderUtil.roundedBox(g, getX(), getY(), getWidth(), getHeight(), Theme.radius(getHeight()),
                RenderUtil.withAlpha(Theme.FIELD, a), RenderUtil.withAlpha(border, a));
        drawExtras(g);
    }

    /** Für Unterklassen (z. B. Lupe im Suchfeld). */
    protected void drawExtras(GuiGraphics g) {
    }
}
