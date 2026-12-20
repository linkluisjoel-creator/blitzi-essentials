package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.kits.KitOverlay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Inventar-Kits im Inventar anzeigen:
 *  - nach jedem Slot: Geister-Item und farbiger Rahmen
 *  - Tooltip: Soll-Item mit Verzauberungen
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenKitMixin {

    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void blitzi$afterRenderSlot(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        KitOverlay.renderSlot(graphics, slot);
    }

    @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true)
    private void blitzi$renderTooltip(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (KitOverlay.renderTooltip(self, graphics, mouseX, mouseY)) {
            ci.cancel(); // eigenen Kit-Tooltip statt des normalen anzeigen
        }
    }
}
