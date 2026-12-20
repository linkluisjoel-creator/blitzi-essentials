package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.effects.EffectEvents;
import de.blitzi.blitziessentials.fx.FxContext;
import de.blitzi.blitziessentials.fx.FxManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Steuert meinen Begleiter: Folgen, Blickrichtung, Idle-Animationen, Jubeln und Katana-Ziehen.
 * Der Begleiter ist ein Tier-Objekt, das NICHT in der Welt existiert – es wird nur von uns
 * bewegt und gezeichnet. Andere Spieler sehen nichts davon.
 */
public final class CompanionController {
    private CompanionController() {}

    private enum Idle { NONE, SIT, LOOK, HOP }

    private static final RandomSource RANDOM = RandomSource.create();

    private static LivingEntity entity;
    private static Species species;
    private static Vec3 pos;
    private static float bodyYaw, headYaw, pitch;
    private static boolean moving;
    private static int stillTicks, idleTicks, cheerTicks, katanaTicks;
    private static Idle idle = Idle.NONE;
    private static float hopY, hopVel;
    private static float katanaDraw, katanaDrawO;
    private static int time;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(CompanionController::tick);
        FxManager.addWorldRenderer(CompanionController::render);
        EffectEvents.onKill(victim -> cheer());
        EffectEvents.onTotem(e -> {
            if (e == Minecraft.getInstance().player) drawKatana();
        });
    }

    /** Begleiter jubelt (z. B. nach einem Kill). */
    public static void cheer() {
        cheerTicks = 40;
    }

    /** Begleiter zieht kurz das Katana (z. B. bei meinem Totem-Pop). */
    public static void drawKatana() {
        katanaTicks = 45;
        if (entity != null) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null) {
                level.addParticle(ParticleTypes.SWEEP_ATTACK, entity.getX(), entity.getY() + entity.getBbHeight() * species.scale(), entity.getZ(), 0, 0, 0);
            }
        }
    }

    /** Erzeugt ein (nicht in die Welt eingefügtes) Tier für eine Art. */
    public static LivingEntity create(Species s, ClientLevel level) {
        LivingEntity e = s.type().create(level, EntitySpawnReason.LOAD);
        if (e == null) return null;
        try {
            s.setup().accept(e);
        } catch (Exception ignored) {
            // Variante konnte nicht gesetzt werden → Standard-Aussehen
        }
        e.setNoGravity(true);
        e.setSilent(true);
        return e;
    }

    private static void tick(Minecraft mc) {
        BlitziConfig.Companions cfg = BlitziConfig.get().companions;
        LocalPlayer player = mc.player;
        Species wanted = cfg.enabled && de.blitzi.blitziessentials.license.LicenseManager.unlocked() ? Species.byId(cfg.species) : null;
        if (player == null || mc.level == null || wanted == null) {
            entity = null;
            return;
        }
        if (entity == null || species != wanted || entity.level() != mc.level) {
            species = wanted;
            entity = create(wanted, mc.level);
            if (entity == null) return;
            pos = target(player, cfg);
            entity.setPos(pos);
            entity.setOldPosAndRot();
            bodyYaw = headYaw = player.yBodyRot;
            idle = Idle.NONE;
        }
        if (mc.isPaused()) return;
        time++;
        entity.tickCount++;

        // Alte Werte merken (für flüssige Zwischenbilder)
        entity.setOldPosAndRot();
        entity.yBodyRotO = entity.yBodyRot;
        entity.yHeadRotO = entity.yHeadRot;
        katanaDrawO = katanaDraw;

        // ---- Bewegung ----
        Vec3 target = target(player, cfg);
        Vec3 delta = target.subtract(pos);
        double horiz = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (delta.length() > 16) {
            pos = target; // zu weit weg → hinterher "teleportieren"
            entity.setPos(pos);
            entity.setOldPosAndRot();
            horiz = 0;
        }
        double step = 0;
        if (horiz > 0.12) {
            step = Math.min(horiz, Mth.clamp(horiz * 0.2, 0.05, 0.7));
            pos = pos.add(delta.x / horiz * step, 0, delta.z / horiz * step);
        }
        double y = pos.y + (target.y - pos.y) * (species.flying() ? 0.2 : 0.5);
        pos = new Vec3(pos.x, y, pos.z);
        moving = step > 0.02;

        // ---- Idle / Jubeln / Katana ----
        if (moving) {
            stillTicks = 0;
            setIdle(Idle.NONE);
        } else {
            stillTicks++;
        }
        if (idleTicks > 0 && --idleTicks == 0) setIdle(Idle.NONE);
        if (!moving && stillTicks > 60 && idle == Idle.NONE && RANDOM.nextInt(80) == 0) {
            Idle next = switch (RANDOM.nextInt(3)) {
                case 0 -> species.canSit() ? Idle.SIT : Idle.HOP;
                case 1 -> Idle.LOOK;
                default -> Idle.HOP;
            };
            setIdle(next);
            idleTicks = 60 + RANDOM.nextInt(80);
        }
        if (cheerTicks > 0) {
            cheerTicks--;
            setIdle(Idle.NONE);
            if (cheerTicks % 10 == 0) hop(0.32f);
            if (cheerTicks % 4 == 0) {
                mc.level.addParticle(cheerTicks % 8 == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.NOTE,
                        pos.x + RANDOM.nextGaussian() * 0.3, pos.y + 0.8, pos.z + RANDOM.nextGaussian() * 0.3, RANDOM.nextFloat(), 0, 0);
            }
        }
        if (idle == Idle.HOP && idleTicks % 14 == 0) hop(0.22f);
        if (katanaTicks > 0) katanaTicks--;
        katanaDraw = Mth.approach(katanaDraw, katanaTicks > 0 ? 1f : 0f, 0.25f);

        // Hüpfen
        hopY += hopVel;
        hopVel -= 0.06f;
        if (hopY <= 0) {
            hopY = 0;
            hopVel = 0;
        }

        // ---- Blickrichtung ----
        Vec3 eye = player.getEyePosition();
        double lookX = eye.x - pos.x, lookZ = eye.z - pos.z;
        float toPlayer = (float) (Mth.atan2(lookZ, lookX) * Mth.RAD_TO_DEG) - 90f;
        if (cheerTicks > 0) {
            bodyYaw += 18f; // Freudentanz: im Kreis drehen
        } else if (moving) {
            float moveYaw = (float) (Mth.atan2(delta.z, delta.x) * Mth.RAD_TO_DEG) - 90f;
            bodyYaw = Mth.approachDegrees(bodyYaw, moveYaw, 20f);
        } else if (Math.abs(Mth.wrapDegrees(toPlayer - bodyYaw)) > 60) {
            bodyYaw = Mth.approachDegrees(bodyYaw, toPlayer, 6f);
        }
        float wantHead = idle == Idle.LOOK ? bodyYaw + Mth.sin(time * 0.07f) * 65f : toPlayer;
        float rel = Mth.clamp(Mth.wrapDegrees(wantHead - bodyYaw), -75f, 75f);
        headYaw = Mth.approachDegrees(headYaw, bodyYaw + rel, 15f);
        double dy = eye.y - (pos.y + entity.getEyeHeight() * species.scale());
        pitch = idle == Idle.LOOK ? 0 : Mth.clamp((float) (-Mth.atan2(dy, Math.sqrt(lookX * lookX + lookZ * lookZ)) * Mth.RAD_TO_DEG), -40, 40);

        // ---- Auf das Tier übertragen ----
        entity.setPos(pos.x, pos.y + hopY, pos.z);
        entity.setYRot(bodyYaw);
        entity.yBodyRot = bodyYaw;
        entity.yHeadRot = headYaw;
        entity.setXRot(pitch);
        entity.setOnGround(!species.flying() && hopY <= 0);
        entity.walkAnimation.update(moving ? (float) Math.min(1.0, step * 5) : 0f, 0.4f, 1f);

        // ---- Partikel ----
        if (cfg.trail && moving && time % 2 == 0) {
            mc.level.addParticle(new DustParticleOptions(cfg.armorColor & 0xFFFFFF, 0.7f), pos.x, pos.y + 0.15, pos.z, 0, 0, 0);
        }
        if (species.id().equals("phoenix") && time % 2 == 0) {
            mc.level.addParticle(ParticleTypes.FLAME, pos.x + RANDOM.nextGaussian() * 0.12, pos.y + 0.3, pos.z + RANDOM.nextGaussian() * 0.12, 0, 0.01, 0);
            if (time % 10 == 0) mc.level.addParticle(ParticleTypes.LAVA, pos.x, pos.y + 0.3, pos.z, 0, 0, 0);
        }
        if (species.id().equals("dragon") && time % 40 == 0) {
            mc.level.addParticle(ParticleTypes.SMOKE, pos.x, pos.y + 0.6, pos.z, 0, 0.02, 0);
        }
    }

    private static void hop(float v) {
        if (hopY <= 0) hopVel = v;
    }

    private static void setIdle(Idle next) {
        if (idle == next) return;
        idle = next;
        boolean sit = next == Idle.SIT;
        if (entity instanceof Fox fox) fox.setSitting(sit);
        else if (entity instanceof TamableAnimal t) t.setInSittingPose(sit);
        else if (entity instanceof Panda p) p.sit(sit);
        if (next == Idle.NONE) idleTicks = 0;
    }

    /** Zielposition neben mir (je nach Einstellung links, rechts oder hinter mir). */
    private static Vec3 target(LocalPlayer player, BlitziConfig.Companions cfg) {
        float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        double dist = 1.0 + 0.35 * cfg.size;
        Vec3 offset = switch (cfg.position) {
            case "LEFT" -> right.scale(-dist).add(forward.scale(-0.3));
            case "BEHIND" -> forward.scale(-(dist + 0.4));
            default -> right.scale(dist).add(forward.scale(-0.3));
        };
        Vec3 t = player.position().add(offset);
        if (species != null && species.flying()) {
            return new Vec3(t.x, player.getY() + 1.1 + Mth.sin(time * 0.1f) * 0.12, t.z);
        }
        boolean airborne = player.getAbilities().flying || player.isFallFlying();
        double ground = airborne ? player.getY() : groundY(player, t);
        return new Vec3(t.x, ground, t.z);
    }

    /** Bodenhöhe an einer Stelle (sucht von etwas über mir nach unten). */
    private static double groundY(LocalPlayer player, Vec3 at) {
        ClientLevel level = (ClientLevel) player.level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(at.x), Mth.floor(player.getY() + 1.5), Mth.floor(at.z));
        for (int i = 0; i < 6; i++) {
            BlockState state = level.getBlockState(p);
            VoxelShape shape = state.getCollisionShape(level, p);
            if (!shape.isEmpty()) {
                double top = p.getY() + shape.max(Direction.Axis.Y);
                if (top <= player.getY() + 1.6) return top;
            }
            p.move(Direction.DOWN);
        }
        return player.getY();
    }

    /** Gesamtgröße (Art × Einstellung). */
    private static float totalScale() {
        return species.scale() * BlitziConfig.get().companions.size;
    }

    private static void render(FxContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == null || mc.player == null || mc.player.isInvisible() || mc.player.isSpectator()) return;
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        EntityRenderState state = dispatcher.extractEntity(entity, ctx.partialTick());
        float scale = totalScale();
        if (state instanceof LivingEntityRenderState ls) {
            ls.scale *= scale;
            if (species.customModel()) ls.isInvisibleToPlayer = true;
        }
        state.nameTag = null; // Name wird nur im Menü angezeigt, nicht in der Welt
        state.shadowPieces.clear();
        float draw = Mth.lerp(ctx.partialTick(), katanaDrawO, katanaDraw);
        ((FabricRenderState) state).setData(CompanionRenderInfo.KEY,
                new CompanionRenderInfo(species, BlitziConfig.get().companions.armorColor, draw, time + ctx.partialTick(), moving));
        Vec3 cam = ctx.camera().pos;
        dispatcher.submit(state, ctx.camera(), state.x - cam.x, state.y - cam.y, state.z - cam.z, ctx.pose(), ctx.collector());
    }
}
