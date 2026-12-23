package de.blitzi.blitziessentials.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

/** Zugriff auf Profil (Skin) und Beschriftung der Spieler-Puppe – für den Skin-Begleiter. */
@Mixin(Mannequin.class)
public interface MannequinAccessor {
    @Accessor("DATA_PROFILE")
    static EntityDataAccessor<ResolvableProfile> blitzi$profile() {
        throw new AssertionError();
    }

    @Accessor("DATA_DESCRIPTION")
    static EntityDataAccessor<Optional<Component>> blitzi$description() {
        throw new AssertionError();
    }
}
