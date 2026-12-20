package de.blitzi.blitziessentials.hitsounds;

import de.blitzi.blitziessentials.effects.EffectEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Erkennt die Ereignisse für die Treffer-Sounds. */
public final class HitSoundEvents {
    private HitSoundEvents() {}

    private static int lastHurtTime;

    public static void init() {
        EffectEvents.onKill(victim -> HitSoundPlayer.fire("kill"));
        EffectEvents.onTotem(entity -> HitSoundPlayer.fire(entity == Minecraft.getInstance().player ? "own_totem" : "enemy_totem"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            LocalPlayer p = mc.player;
            if (p == null) {
                lastHurtTime = 0;
                return;
            }
            // Ich wurde getroffen: hurtTime springt nach oben
            if (p.hurtTime > lastHurtTime && p.hurtTime > 0) HitSoundPlayer.fire("hurt");
            lastHurtTime = p.hurtTime;
        });
    }

    /** Ich schlage zu (aus dem MultiPlayerGameModeMixin). */
    public static void onAttack(Player me, Entity target) {
        if (!(target instanceof Player)) return;
        HitSoundPlayer.fire(isCrit(me) ? "crit" : "hit");
    }

    /** Ein Schild wurde ausgeschaltet (Entity-Ereignis 30). */
    public static void onShieldBreak(Entity entity) {
        HitSoundPlayer.fire("shield_break");
    }

    /** Gleiche Regeln wie Minecraft für einen kritischen Treffer. */
    private static boolean isCrit(Player p) {
        return p.fallDistance > 0 && !p.onGround() && !p.onClimbable() && !p.isInWater() && !p.hasEffect(MobEffects.BLINDNESS)
                && !p.isPassenger() && !p.isSprinting() && p.getAttackStrengthScale(0.5f) > 0.9f;
    }
}
