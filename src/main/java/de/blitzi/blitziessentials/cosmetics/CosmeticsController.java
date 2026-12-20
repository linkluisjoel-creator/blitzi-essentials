package de.blitzi.blitziessentials.cosmetics;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Partikel der Cosmetics (Feuer-/Elektro-Flügel, Jetpack-Flammen, schwebender Kristall). */
public final class CosmeticsController {
    private CosmeticsController() {}

    private static final RandomSource RANDOM = RandomSource.create();
    private static int time;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(CosmeticsController::tick);
    }

    private static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused() || p.isInvisible() || p.isSpectator() || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return;
        time++;
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        Vec3 back = p.position().add(forward.scale(-0.3)).add(0, p.isCrouching() ? 1.0 : 1.25, 0);
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.002 || p.getAbilities().flying || p.isFallFlying();

        CosmeticItem wings = CosmeticSelection.selected(CosmeticItem.Category.WINGS);
        if (wings != null && !firstPerson && !CosmeticSelection.hideWings(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST))) {
            if (wings.id().equals("fire") && time % 2 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 at = back.add(right.scale(side * (0.3 + RANDOM.nextDouble() * 0.6))).add(forward.scale(-0.3)).add(0, RANDOM.nextDouble() * 0.5 - 0.1, 0);
                    spawn(mc, ParticleTypes.FLAME, at, new Vec3(0, 0.02, 0));
                }
            }
            if (wings.id().equals("electric") && time % 4 == 0) {
                Vec3 at = back.add(right.scale((RANDOM.nextBoolean() ? 1 : -1) * (0.3 + RANDOM.nextDouble() * 0.6))).add(forward.scale(-0.3));
                spawn(mc, ParticleTypes.ELECTRIC_SPARK, at, new Vec3(RANDOM.nextGaussian() * 0.1, RANDOM.nextGaussian() * 0.1, RANDOM.nextGaussian() * 0.1));
            }
            if (wings.id().equals("crystal") && time % 12 == 0) {
                spawn(mc, ParticleTypes.END_ROD, back.add(right.scale(RANDOM.nextGaussian() * 0.6)).add(forward.scale(-0.3)), new Vec3(0, 0.01, 0));
            }
        }

        CosmeticItem hat = CosmeticSelection.selected(CosmeticItem.Category.HAT);
        if (hat != null && hat.id().equals("floating_crystal") && time % 8 == 0 && !firstPerson
                && !CosmeticSelection.hideHat(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD))) {
            spawn(mc, ParticleTypes.END_ROD, p.position().add(RANDOM.nextGaussian() * 0.2, 2.6, RANDOM.nextGaussian() * 0.2), new Vec3(0, -0.01, 0));
        }

        CosmeticItem backItem = CosmeticSelection.selected(CosmeticItem.Category.BACK);
        if (backItem != null && backItem.id().equals("jetpack") && moving) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 at = p.position().add(forward.scale(-0.4)).add(right.scale(side * 0.13)).add(0, p.isCrouching() ? 0.55 : 0.75, 0);
                spawn(mc, ParticleTypes.FLAME, at, new Vec3(0, -0.06, 0));
                if (time % 3 == 0) spawn(mc, ParticleTypes.SMOKE, at.add(0, -0.15, 0), new Vec3(0, -0.03, 0));
            }
        }
    }

    private static void spawn(Minecraft mc, ParticleOptions type, Vec3 at, Vec3 vel) {
        mc.level.addParticle(type, at.x, at.y, at.z, vel.x, vel.y, vel.z);
    }
}
