package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.world.entity.EntityType;

import java.util.HashSet;
import java.util.Set;

/** Funktion "Begleiter": Samurai-Mini-Tiere, die mir folgen (fester Button unten rechts). */
public class CompanionsFeature implements BlitziFeature {

    @Override
    public String id() {
        return "companions";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void init() {
        Set<EntityType<?>> types = new HashSet<>();
        for (Species s : Species.ALL) types.add(s.type());
        // Spieler-Puppen (Mini-Blitzi) teilen sich die Renderer mit Spielern → Fabric meldet sie als PLAYER
        if (types.contains(net.minecraft.world.entity.EntityType.MANNEQUIN)) types.add(net.minecraft.world.entity.EntityType.PLAYER);
        // Helm/Katana-Ebene an alle benötigten Tier-Renderer hängen
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (types.contains(entityType)) helper.register(new CompanionLayer(renderer));
        });
        CompanionController.init();
        MenuRegistry.setCompanionsFactory(CompanionsScreen::new);
    }
}
