package de.blitzi.blitziessentials.mixin;

import net.minecraft.world.entity.animal.parrot.Parrot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Zugriff auf die private Papageien-Farbe. */
@Mixin(Parrot.class)
public interface ParrotInvoker {
    @Invoker("setVariant")
    void blitzi$setVariant(Parrot.Variant variant);
}
