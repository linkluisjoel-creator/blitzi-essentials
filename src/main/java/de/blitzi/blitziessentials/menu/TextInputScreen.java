package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Allgemeines Eingabe-Fenster mit einem Textfeld (z. B. Umbenennen, Import, Export).
 *
 * onConfirm gibt null zurück, wenn alles ok ist (dann geht es zurück),
 * sonst eine Fehlermeldung, die rot angezeigt wird.
 */
public class TextInputScreen extends BlitziScreen {

    private final Component message;
    private final String initialValue;
    private final int maxLength;
    @Nullable private final Component confirmLabel;
    @Nullable private final Function<String, Component> onConfirm;
    private final List<Extra> extras = new ArrayList<>();

    private EditBox box;
    @Nullable private Component status;
    private int statusColor = Theme.RED;

    /** Zusätzlicher Button (z. B. "Einfügen" oder "Kopieren"). */
    private record Extra(Component label, Consumer<TextInputScreen> action) {}

    public TextInputScreen(@Nullable Screen parent, Component title, Component message, String initialValue, int maxLength,
                           @Nullable Component confirmLabel, @Nullable Function<String, Component> onConfirm) {
        super(title, parent);
        this.message = message;
        this.initialValue = initialValue;
        this.maxLength = maxLength;
        this.confirmLabel = confirmLabel;
        this.onConfirm = onConfirm;
    }

    public TextInputScreen extra(Component label, Consumer<TextInputScreen> action) {
        extras.add(new Extra(label, action));
        return this;
    }

    public String getValue() {
        return box.getValue();
    }

    public void setValue(String value) {
        box.setValue(value);
    }

    /** Setzt eine Meldung, die beim Öffnen angezeigt wird. */
    public TextInputScreen setStatusLater(Component text, int color) {
        setStatus(text, color);
        return this;
    }

    public void setStatus(Component text, int color) {
        status = text;
        statusColor = color;
    }

    @Override
    protected void initContent() {
        int w = Math.min(300, width - 40);
        int x = (width - w) / 2;
        int y = contentTop() + 30;

        String old = box != null ? box.getValue() : initialValue;
        box = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, x, y, w, 20, title);
        box.setMaxLength(maxLength);
        box.setValue(old);
        addRenderableWidget(box);
        setInitialFocus(box);

        int buttons = extras.size() + (onConfirm != null ? 1 : 0);
        if (buttons == 0) return;
        int bw = (w - (buttons - 1) * 6) / buttons;
        int bx = x;
        int by = y + 28;
        for (Extra extra : extras) {
            addRenderableWidget(new RoundedButton(bx, by, bw, 20, extra.label(), b -> extra.action().accept(this)));
            bx += bw + 6;
        }
        if (onConfirm != null) {
            addRenderableWidget(new RoundedButton(bx, by, bw, 20, confirmLabel, b -> {
                Component error = onConfirm.apply(box.getValue());
                if (error == null) {
                    onClose();
                } else {
                    setStatus(error, Theme.RED);
                }
            }).accent(Theme.GREEN));
        }
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawCenteredString(font, message, width / 2, contentTop() + 14, col(Theme.TEXT_DIM));
        if (status != null) {
            g.drawCenteredString(font, status, width / 2, contentTop() + 86, col(statusColor));
        }
    }
}
