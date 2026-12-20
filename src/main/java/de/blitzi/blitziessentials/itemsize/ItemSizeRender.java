package de.blitzi.blitziessentials.itemsize;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/** Zusatzdaten im Render-Zustand eines Items am Boden (siehe ItemEntityRendererMixin). */
public final class ItemSizeRender {
    private ItemSizeRender() {}

    /** Größe (1 = normal). */
    public static final RenderStateDataKey<Float> SCALE = RenderStateDataKey.create(() -> "blitziessentials:item_scale");
    /** Höhen-Versatz in Blöcken. */
    public static final RenderStateDataKey<Float> OFFSET = RenderStateDataKey.create(() -> "blitziessentials:item_offset");
}
