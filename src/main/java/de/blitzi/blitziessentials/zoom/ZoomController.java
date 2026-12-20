package de.blitzi.blitziessentials.zoom;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * Zoom-Logik: Taste C (halten oder umschalten), weiche Animation, Mausrad-Stärke.
 * Das Sichtfeld wird im GameRendererMixin durch {@link #fovDivisor()} geteilt.
 */
public final class ZoomController {
    private ZoomController() {}

    public static KeyMapping key;

    private static boolean toggled;
    /** Aktuelle Stärke dieser Zoom-Sitzung (Mausrad ändert sie). */
    private static float sessionStrength = -1;
    /** Animations-Fortschritt 0 (aus) … 1 (voll gezoomt). */
    private static float progress;
    private static long lastNanos = System.nanoTime();

    public static void init() {
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, BlitziEssentialsClient.KEY_CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) {
                if (!cfg().hold) toggled = !toggled;
            }
            if (mc.player == null) toggled = false;
        });
    }

    private static BlitziConfig.Zoom cfg() {
        return BlitziConfig.get().zoom;
    }

    /** Soll gerade gezoomt werden? */
    public static boolean wanted() {
        Minecraft mc = Minecraft.getInstance();
        if (!cfg().enabled || !LicenseManager.unlocked() || mc.player == null || mc.screen != null) return false;
        return cfg().hold ? key.isDown() : toggled;
    }

    /** Ist der Zoom (auch nur teilweise) aktiv? */
    public static boolean active() {
        return progress > 0.001f;
    }

    public static float strength() {
        return sessionStrength > 0 ? sessionStrength : cfg().strength;
    }

    /** Wird einmal pro Bild aufgerufen: Animation weiterschieben. */
    public static void update() {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        boolean want = wanted();
        if (!want && progress <= 0.001f) sessionStrength = -1; // nächste Sitzung startet wieder mit der eingestellten Stärke
        float target = want ? 1f : 0f;
        int ms = cfg().animationMs;
        if (ms <= 0) {
            progress = target;
        } else {
            float step = dt * 1000f / ms;
            progress = target > progress ? Math.min(target, progress + step) : Math.max(target, progress - step);
        }
    }

    /** Teiler für das Sichtfeld (1 = kein Zoom). Weich über eine Ease-Kurve. */
    public static float fovDivisor() {
        float eased = progress * progress * (3 - 2 * progress);
        return Mth.lerp(eased, 1f, strength());
    }

    /** Faktor für die Mausbewegung beim Zoomen. */
    public static double sensitivityFactor() {
        if (!active() || !cfg().lowerSensitivity) return 1.0;
        float d = fovDivisor();
        return 1.0 / (1.0 + (d - 1.0) * cfg().sensitivityStrength);
    }

    /** Mausrad beim Zoomen: Stärke ändern. Gibt true zurück, wenn das Scrollen verbraucht wurde. */
    public static boolean onScroll(double amount) {
        if (!wanted() || !cfg().scrollAdjust || amount == 0) return false;
        float s = Mth.clamp(strength() * (float) Math.pow(1.15, Math.signum(amount)), 2f, 50f);
        sessionStrength = s;
        if (cfg().rememberStrength) {
            cfg().strength = s;
            BlitziConfig.save();
        }
        return true;
    }
}
