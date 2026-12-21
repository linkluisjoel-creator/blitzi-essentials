package de.blitzi.blitziessentials.license;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.HubScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Fenster "Bitte gib deinen Blitzi-Essentials-Key ein". */
public class LicenseScreen extends Screen {

    @Nullable private final Screen parent;
    private EditBox input;
    private Component status;
    private int statusColor = Theme.TEXT_DIM;
    private int boxX, boxY, boxW, boxH;

    public LicenseScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.license.title"));
        this.parent = parent;
        if (LicenseManager.state() == LicenseManager.State.INVALID) {
            status = Component.translatable("blitziessentials.license.saved_invalid");
            statusColor = Theme.RED;
        }
    }

    @Override
    protected void init() {
        boxW = Math.min(340, width - 20);
        boxH = 150;
        boxX = (width - boxW) / 2;
        boxY = Math.max(8, (height - boxH) / 2);
        int x = boxX + 12, w = boxW - 24;
        String old = input != null ? input.getValue() : "";
        input = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, x, boxY + 58, w, 18, Component.translatable("blitziessentials.license.input"));
        input.setMaxLength(200);
        input.setValue(old);
        input.setHint(Component.literal("BLITZI-XXXXX-XXXXX-…"));
        addRenderableWidget(input);
        setInitialFocus(input);

        int bw = (w - 8) / 3;
        int by = boxY + 84;
        addRenderableWidget(new RoundedButton(x, by, bw, 20, Component.translatable("blitziessentials.license.paste"), b -> {
            input.setValue(minecraft.keyboardHandler.getClipboard().trim());
        }));
        addRenderableWidget(new RoundedButton(x + bw + 4, by, bw, 20, Component.translatable("blitziessentials.license.activate"), b -> activate())
                .accent(Theme.GREEN));
        addRenderableWidget(new RoundedButton(x + 2 * (bw + 4), by, w - 2 * (bw + 4), 20, Component.translatable("blitziessentials.common.close"),
                b -> onClose()));
    }

    private void activate() {
        if (LicenseManager.activate(input.getValue())) {
            status = Component.translatable("blitziessentials.license.ok", LicenseManager.ign());
            statusColor = Theme.GREEN;
            // kurz die Erfolgsmeldung zeigen, dann ins Hauptmenü
            openHubLater = 30;
        } else {
            status = Component.translatable("blitziessentials.license.bad", LicenseManager.ign());
            statusColor = Theme.RED;
        }
    }

    private int openHubLater = -1;

    @Override
    public void tick() {
        if (openHubLater > 0 && --openHubLater == 0) minecraft.setScreen(new HubScreen(null));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xC0000000);
        RenderUtil.roundedBox(g, boxX, boxY, boxW, boxH, 8, Theme.PANEL, Theme.ACCENT);
        g.drawCenteredString(font, Component.translatable("blitziessentials.license.title"), width / 2, boxY + 12, Theme.ACCENT);
        g.drawCenteredString(font, Component.translatable("blitziessentials.license.desc"), width / 2, boxY + 28, Theme.TEXT_DIM);
        g.drawCenteredString(font, Component.translatable("blitziessentials.license.ign", LicenseManager.ign()), width / 2, boxY + 42, Theme.TEXT);
        if (status != null) {
            g.drawCenteredString(font, status, width / 2, boxY + 116, statusColor);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Kein Blur – wir zeichnen den Hintergrund selbst
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
