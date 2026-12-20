package de.blitzi.blitziessentials.mixin;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

/** Zugriff auf Würfel und Kinder eines Modellteils (um Kopf/Körper bei Tieren zu finden). */
@Mixin(ModelPart.class)
public interface ModelPartAccessor {
    @Accessor("cubes")
    List<ModelPart.Cube> blitzi$getCubes();

    @Accessor("children")
    Map<String, ModelPart> blitzi$getChildren();
}
