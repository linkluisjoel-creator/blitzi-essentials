package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

/** Funktion "Cosmetics": Flügel, Kopfbedeckungen und Rücken-Items (fester Button unten links). */
public class CosmeticsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "cosmetics";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void init() {
        // Ebene an alle Spieler-Renderer hängen (zeichnet aber nur auf meinem eigenen Spieler)
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer avatar) helper.register(new CosmeticsLayer(avatar));
        });
        CosmeticsController.init();
        MenuRegistry.setCosmeticsFactory(CosmeticsScreen::new);
    }
}
