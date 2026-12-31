package de.blitzi.blitziessentials.cosmetics;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Partikel der Cosmetics (Jetpack-Flammen, Fuß-Spuren, Sakura-Blütenblätter). */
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
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        Vec3 back = p.position().add(forward.scale(-0.3)).add(0, p.isCrouching() ? 1.0 : 1.25, 0);
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.002 || p.getAbilities().flying || p.isFallFlying();

        trail(mc, p, forward);
        wearableFx(mc, p, forward, moving);
        wingPetals(mc, p, forward, right);

        CosmeticItem backItem = CosmeticSelection.selected();
        if (backItem != null && backItem.id().equals("jetpack") && moving) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 at = p.position().add(forward.scale(-0.4)).add(right.scale(side * 0.13)).add(0, p.isCrouching() ? 0.55 : 0.75, 0);
                spawn(mc, ParticleTypes.FLAME, at, new Vec3(0, -0.06, 0));
                if (time % 3 == 0) spawn(mc, ParticleTypes.SMOKE, at.add(0, -0.15, 0), new Vec3(0, -0.03, 0));
            }
        }
    }

    /** Fuß-Spur: nur beim Laufen am Boden, ruhig und dezent hinter den Füßen. */
    private static void trail(Minecraft mc, LocalPlayer p, Vec3 forward) {
        CosmeticTrail tr = CosmeticSelection.trail();
        if (tr == null) return;
        double speed = p.getDeltaMovement().horizontalDistance();
        boolean walking = speed > 0.03 && (p.onGround() || p.isInWater());
        boolean airborne = p.isFallFlying() || (p.getAbilities().flying && !p.onGround());
        if (!walking && !airborne) return;
        // Schneller laufen = mehr Partikel (Sprinten ~2 pro Tick, Gehen ~1 jeden 2. Tick)
        int count = speed > 0.2 ? 2 : (time % 2 == 0 ? 1 : 0);
        for (int i = 0; i < count; i++) {
            Vec3 at = p.position().add(forward.scale(-0.25))
                    .add((RANDOM.nextDouble() - 0.5) * 0.35, airborne ? 0.4 : 0.06 + RANDOM.nextDouble() * 0.08, (RANDOM.nextDouble() - 0.5) * 0.35);
            Vec3 up = new Vec3(0, 0.01 + RANDOM.nextDouble() * 0.02, 0);
            switch (tr.id()) {
                case "sakura" -> spawn(mc, ParticleTypes.CHERRY_LEAVES, at.add(0, 0.25, 0), Vec3.ZERO);
                case "flame" -> spawn(mc, ParticleTypes.SMALL_FLAME, at, up);
                case "soul" -> spawn(mc, ParticleTypes.SOUL_FIRE_FLAME, at, up.scale(0.6));
                case "spark" -> spawn(mc, ParticleTypes.ELECTRIC_SPARK, at, up.scale(2));
                case "end_rod" -> spawn(mc, ParticleTypes.END_ROD, at, up.scale(0.8));
                case "notes" -> {
                    // Noten-Partikel: x-Geschwindigkeit = Farbe (0 … 1)
                    if (time % 3 == 0) mc.level.addParticle(ParticleTypes.NOTE, at.x, at.y + 0.2, at.z, (time % 24) / 24.0, 0, 0);
                }
                case "rainbow" -> {
                    float hue = (time * 0.02f + i * 0.1f) % 1f;
                    int rgb = java.awt.Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF;
                    spawn(mc, new DustParticleOptions(rgb, 0.9f), at, up);
                }
                case "snow" -> spawn(mc, ParticleTypes.SNOWFLAKE, at, up);
                case "xmas" -> {
                    // Rot, Grün und Gold im Wechsel, ab und zu eine Schneeflocke
                    int[] pal = {0xE0262F, 0x2BB673, 0xF2C23A};
                    spawn(mc, new DustParticleOptions(pal[(time + i) % 3], 1f), at, up);
                    if (time % 4 == 0) spawn(mc, ParticleTypes.SNOWFLAKE, at.add(0, 0.2, 0), up);
                }
                case "enchant" -> spawn(mc, ParticleTypes.ENCHANT, at.add(0, 0.4, 0), new Vec3(0, -0.3, 0));
                default -> spawn(mc, new DustParticleOptions(CosmeticSelection.trailColor() & 0xFFFFFF, 1f), at, up);
            }
        }
    }

    /** Sakura-Flügel: ab und zu fällt ein Blütenblatt herunter. */
    /** Partikel für Raketenstiefel, LED-Sohlen und Glitzer-Capes. */
    private static void wearableFx(Minecraft mc, LocalPlayer p, Vec3 forward, boolean moving) {
        Wearable shoes = CosmeticSelection.wearable(Wearable.Slot.SHOES);
        if (shoes != null && moving) {
            Vec3 feet = p.position().add(forward.scale(-0.15)).add((RANDOM.nextDouble() - 0.5) * 0.3, 0.05, (RANDOM.nextDouble() - 0.5) * 0.3);
            switch (shoes.fx()) {
                case "rocket" -> {
                    spawn(mc, ParticleTypes.FLAME, feet, new Vec3(0, -0.03, 0));
                    if (time % 4 == 0) spawn(mc, ParticleTypes.SMOKE, feet, Vec3.ZERO);
                }
                case "led" -> { if (time % 3 == 0) spawn(mc, new DustParticleOptions(shoes.c2() & 0xFFFFFF, 0.6f), feet, Vec3.ZERO); }
                default -> {
                }
            }
        }
        Wearable cape = CosmeticSelection.wearable(Wearable.Slot.CAPE);
        if (cape != null && !cape.fx().isEmpty() && time % 6 == 0) {
            Vec3 at = p.position().add(forward.scale(-0.35)).add((RANDOM.nextDouble() - 0.5) * 0.5, 0.6 + RANDOM.nextDouble() * 0.8, (RANDOM.nextDouble() - 0.5) * 0.5);
            switch (cape.fx()) {
                case "snow" -> spawn(mc, ParticleTypes.SNOWFLAKE, at, Vec3.ZERO);
                case "stars" -> spawn(mc, ParticleTypes.END_ROD, at, new Vec3(0, -0.005, 0));
                default -> spawn(mc, ParticleTypes.WAX_OFF, at, Vec3.ZERO);
            }
        }
    }

    private static void wingPetals(Minecraft mc, LocalPlayer p, Vec3 forward, Vec3 right) {
        CosmeticWings w = CosmeticSelection.wings();
        if (w == null) return;
        double side = RANDOM.nextBoolean() ? 1 : -1;
        Vec3 at = p.position().add(forward.scale(-0.45)).add(right.scale(side * (0.4 + RANDOM.nextDouble() * 0.7)))
                .add(0, 1.1 + RANDOM.nextDouble() * 0.9, 0);
        // Familie = ID bis zum ersten "_" (z. B. "phoenix_blue" → "phoenix"), Partikel passend zur Farbe
        String fam = w.id().contains("_") ? w.id().substring(0, w.id().indexOf('_')) : w.id();
        int rgb = CosmeticSelection.wingsColor();
        switch (fam) {
            case "sakura" -> { if (time % 9 == 0) spawn(mc, ParticleTypes.CHERRY_LEAVES, at, Vec3.ZERO); }
            case "phoenix" -> {
                if (time % 3 == 0) spawn(mc, w.id().equals("phoenix") ? ParticleTypes.FLAME
                        : w.id().equals("phoenix_blue") ? ParticleTypes.SOUL_FIRE_FLAME : new DustParticleOptions(rgb, 1f), at, new Vec3(0, 0.01, 0));
                if (time % 11 == 0 && w.id().equals("phoenix")) spawn(mc, ParticleTypes.LAVA, at, Vec3.ZERO);
            }
            case "crystal" -> { if (time % 10 == 0) spawn(mc, ParticleTypes.END_ROD, at, new Vec3(0, -0.01, 0)); }
            case "thunder" -> { if (time % 6 == 0) spawn(mc, ParticleTypes.ELECTRIC_SPARK, at, Vec3.ZERO); }
            case "mech" -> { if (time % 14 == 0) spawn(mc, ParticleTypes.ELECTRIC_SPARK, at, Vec3.ZERO); }
            case "angel" -> { if (time % 16 == 0) spawn(mc, ParticleTypes.WHITE_ASH, at, Vec3.ZERO); }
            case "fairy" -> { if (time % 7 == 0) spawn(mc, new DustParticleOptions(rgb, 0.7f), at, new Vec3(0, -0.01, 0)); }
            case "galaxy" -> { if (time % 8 == 0) spawn(mc, ParticleTypes.END_ROD, at, Vec3.ZERO); }
            default -> {
            }
        }
    }

    private static void spawn(Minecraft mc, ParticleOptions type, Vec3 at, Vec3 vel) {
        mc.level.addParticle(type, at.x, at.y, at.z, vel.x, vel.y, vel.z);
    }
}
