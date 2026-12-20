package de.blitzi.blitziessentials.companions;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/**
 * Wird an den Render-Zustand eines Begleiters gehängt, damit Mixins und die
 * {@link CompanionLayer} wissen: "Das ist ein Begleiter – Helm, Katana usw. zeichnen".
 *
 * @param katanaDraw  0 = Katana auf dem Rücken, 1 = gezogen
 * @param time        laufende Zeit in Ticks (für Animationen wie Flügelschlag)
 * @param moving      bewegt sich gerade (z. B. stärkerer Flügelschlag beim Drachen)
 */
public record CompanionRenderInfo(Species species, int armorColor, float katanaDraw, float time, boolean moving) {
    public static final RenderStateDataKey<CompanionRenderInfo> KEY = RenderStateDataKey.create(() -> "blitziessentials:companion");
}
