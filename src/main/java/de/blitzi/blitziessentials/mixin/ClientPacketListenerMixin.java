package de.blitzi.blitziessentials.mixin;

import de.blitzi.blitziessentials.effects.KillTracker;
import de.blitzi.blitziessentials.effects.TotemEffect;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reagiert auf Entity-Ereignisse vom Server:
 * 35 = Totem ausgelöst, 3 = gestorben, 30 = Schild ausgeschaltet.
 * Wir greifen erst NACH dem Thread-Wechsel ein (läuft dann sicher im Spiel-Thread).
 */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Shadow
    private ClientLevel level;

    @Inject(method = "handleEntityEvent", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = At.Shift.AFTER))
    private void blitzi$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (level == null) return;
        Entity entity = packet.getEntity(level);
        if (entity == null) return;
        byte id = packet.getEventId();
        if (id == 35) {
            TotemEffect.onTotem(entity);
            if (!TotemEffect.showVanilla(entity)) ci.cancel(); // Vanilla-Totem-Effekt ausgeschaltet
        } else if (id == 3) {
            KillTracker.onDeath(entity);
        } else if (id == 30) {
            // 30 = Schild wurde durch eine Axt ausgeschaltet
            de.blitzi.blitziessentials.hitsounds.HitSoundEvents.onShieldBreak(entity);
        }
    }
}
