package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Platzhalter-Menü "Kommt bald" (z. B. für Cosmetics und Begleiter, solange sie noch nicht fertig sind).
 */
public class ComingSoonScreen extends BlitziScreen {

    private final Supplier<ItemStack> icon;
    @Nullable private final String footerId;

    public ComingSoonScreen(@Nullable Screen parent, Component title, Supplier<ItemStack> icon, @Nullable String footerId) {
        super(title, parent);
        this.icon = icon;
        this.footerId = footerId;
    }

    @Override
    protected @Nullable String footerId() {
        return footerId;
    }

    @Override
    protected void initContent() {
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cy = (contentTop() + contentBottom()) / 2;
        // leichtes Schweben des Symbols
        float bob = (float) Math.sin(System.currentTimeMillis() / 400.0) * 3f;
        if (alpha() > 0.5f) RenderUtil.renderItemScaled(g, icon.get(), width / 2f - 24, cy - 52 + bob, 3f);
        RenderUtil.drawScaledCentered(g, font, Component.translatable("blitziessentials.coming_soon"), width / 2f, cy + 6, 2f, col(Theme.ACCENT), true);
        g.drawCenteredString(font, Component.translatable("blitziessentials.coming_soon.desc"), width / 2, cy + 30, col(Theme.TEXT_DIM));
    }
}
