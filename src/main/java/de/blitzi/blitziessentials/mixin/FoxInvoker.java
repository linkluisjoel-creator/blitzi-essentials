package de.blitzi.blitziessentials.mixin;

import net.minecraft.world.entity.animal.fox.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Zugriff auf die private Fuchs-Variante (für den Schneefuchs-Begleiter). */
@Mixin(Fox.class)
public interface FoxInvoker {
    @Invoker("setVariant")
    void blitzi$setVariant(Fox.Variant variant);
}
