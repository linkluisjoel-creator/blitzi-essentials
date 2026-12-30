package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.jetbrains.annotations.Nullable;

/** Spielt das aktuelle Emote am eigenen Spieler ab (nur auf diesem Client sichtbar). */
public final class EmotePlayer {
    private EmotePlayer() {}

    @Nullable private static Emote active;
    private static long startNanos;
    private static int age;
    @Nullable private static CameraType previousCamera;

    @Nullable
    public static Emote active() {
        return active;
    }

    public static void play(Emote e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (active == e) { stop(); return; }          // gleiche Taste nochmal = stoppen
        if (active == null) {
            BlitziConfig.Emotes c = BlitziConfig.get().emotes;
            if (c.camera != BlitziConfig.Emotes.Camera.OFF && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
                previousCamera = CameraType.FIRST_PERSON;
                mc.options.setCameraType(c.camera == BlitziConfig.Emotes.Camera.FRONT ? CameraType.THIRD_PERSON_FRONT : CameraType.THIRD_PERSON_BACK);
            }
        }
        active = e;
        startNanos = System.nanoTime();
        age = 0;
    }

    public static void stop() {
        active = null;
        if (previousCamera != null) {
            Minecraft.getInstance().options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    private static float time() {
        return (System.nanoTime() - startNanos) / 1_000_000_000f;
    }

    /** Jeden Tick: Partikel, Ende, Abbruch beim Bewegen. */
    public static void tick(Minecraft mc) {
        if (active == null) return;
        if (mc.player == null || !mc.player.isAlive()) { stop(); return; }
        if (active.fx() != null) active.fx().tick(age);
        age++;
        float t = time();
        if (active.seconds() > 0 && t >= active.seconds()) { stop(); return; }
        if (BlitziConfig.get().emotes.stopOnMove && t > 0.3f && mc.screen == null) {
            var o = mc.options;
            if (o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown()
                    || o.keyJump.isDown() || o.keyShift.isDown() || o.keyAttack.isDown()) stop();
        }
    }

    /** Aus dem Mixin: Pose auf das Modell anwenden. */
    public static void apply(PlayerModel model, AvatarRenderState state) {
        Emote e;
        float t;
        float pt = EmotePreview.timeFor(state.id);
        Minecraft mc = Minecraft.getInstance();
        if (pt >= 0) {                      // Vorschau-Puppe im Menü
            e = EmotePreview.emoteFor(state.id);
            t = pt;
        } else {
            e = active;
            if (e == null || mc.player == null || state.id != mc.player.getId()) return;
            if (state.isFallFlying || state.isVisuallySwimming || state.isPassenger) return;
            t = time();
        }
        Emote.Pose p = new Emote.Pose(model);
        e.anim().apply(p, t);
        if (p.lift != 0) {
            model.head.y += p.lift; model.body.y += p.lift;
            model.rightArm.y += p.lift; model.leftArm.y += p.lift;
            model.rightLeg.y += p.lift; model.leftLeg.y += p.lift;
        }
    }
}
