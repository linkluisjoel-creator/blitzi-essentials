package de.blitzi.blitziessentials.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Zugriff auf geschützte Felder eines Inventar-Fensters (Position, Größe, Slot unter der Maus).
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

    @Accessor("leftPos")
    int blitzi$getLeftPos();

    @Accessor("topPos")
    int blitzi$getTopPos();

    @Accessor("imageWidth")
    int blitzi$getImageWidth();

    @Accessor("hoveredSlot")
    Slot blitzi$getHoveredSlot();
}
