package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.effects.KillTracker;
import de.blitzi.blitziessentials.effects.MaceEffect;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Erkennt meine Angriffe: für Kill-Erkennung (letzter Treffer) und den Mace-Smash-Effekt. */
@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

    @Inject(method = "attack", at = @At("HEAD"))
    private void blitzi$onAttack(Player player, Entity target, CallbackInfo ci) {
        // Effekte dürfen einen Schlag nie zum Absturz bringen
        try {
            de.blitzi.blitziessentials.hitsounds.HitSoundEvents.onAttack(player, target);
            // Bots, NPCs und Lobby-Hitboxen bekommen keine Effekte (Einstellung im Effekte-Menü)
            if (!de.blitzi.blitziessentials.effects.RealPlayers.allowsEffects(target)) return;
            KillTracker.onAttack(target);
            de.blitzi.blitziessentials.effects.HitMarker.onHit();
            de.blitzi.blitziessentials.effects.XmasFx.onAttack(player, target);
            // Smash-Treffer: Mace in der Hand und tief genug gefallen
            if (MaceItem.canSmashAttack(player)) {
                MaceEffect.play(target.position(), false);
            }
        } catch (Throwable t) {
            de.blitzi.blitziessentials.BlitziEssentialsClient.LOGGER.warn("Fehler beim Schlag-Effekt", t);
        }
    }
}
