package de.blitzi.blitziessentials.colors;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Winterwelt: verschneiter Grasblock (Seiten mit Schnee) mit echter Schnee-Textur oben –
 * so sieht der Boden aus wie in einem Schnee-Biom.
 */
public record SnowTopModel(BlockStateModel base, BlockStateModel snow) implements BlockStateModel {

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> list) {
        List<BlockModelPart> top = snow.collectParts(random);
        BlockModelPart snowPart = top.isEmpty() ? null : top.get(0);
        for (BlockModelPart p : base.collectParts(random)) list.add(snowPart == null ? p : new Part(p, snowPart));
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return base.particleIcon();
    }

    /** Ein Teil, das oben die Schnee-Fläche und sonst die Grasblock-Flächen liefert. */
    private record Part(BlockModelPart base, BlockModelPart snow) implements BlockModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return direction == Direction.UP ? snow.getQuads(Direction.UP) : base.getQuads(direction);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return base.useAmbientOcclusion();
        }

        @Override
        public TextureAtlasSprite particleIcon() {
            return base.particleIcon();
        }
    }
}
