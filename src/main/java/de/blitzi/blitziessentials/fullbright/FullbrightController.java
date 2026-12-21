package de.blitzi.blitziessentials.fullbright;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.lwjgl.glfw.GLFW;

/**
 * Fullbright: hellt die Lightmap auf (siehe LightTextureMixin) – kein Nachtsicht-Effekt, kein Gamma.
 * Taste G schaltet um, die Helligkeit blendet weich über.
 */
public final class FullbrightController {
    private FullbrightController() {}

    public static KeyMapping key;

    /** Aktuelle (animierte) Stärke 0 … 1. */
    private static float current;
    private static long lastNanos = System.nanoTime();

    private static BlitziConfig.Fullbright cfg() {
        return BlitziConfig.get().fullbright;
    }

    public static void init() {
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.fullbright",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, BlitziEssentialsClient.KEY_CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) {
                if (!cfg().enabled || !LicenseManager.unlocked()) continue;
                toggle();
            }
        });
    }

    public static void toggle() {
        cfg().on = !cfg().on;
        BlitziConfig.save();
        Minecraft mc = Minecraft.getInstance();
        if (cfg().message && mc.player != null) {
            mc.gui.setOverlayMessage(Component.translatable(cfg().on ? "blitziessentials.fullbright.msg_on" : "blitziessentials.fullbright.msg_off")
                    .withStyle(cfg().on ? ChatFormatting.GREEN : ChatFormatting.RED), false);
        }
    }

    /** Zielstärke in der aktuellen Dimension. */
    public static float target() {
        Minecraft mc = Minecraft.getInstance();
        if (!cfg().enabled || !cfg().on || mc.level == null || !LicenseManager.unlocked()) return 0;
        int pct;
        if (mc.level.dimension() == Level.NETHER) pct = cfg().nether;
        else if (mc.level.dimension() == Level.END) pct = cfg().end;
        else pct = cfg().overworld;
        return pct / 100f;
    }

    /** Pro Lightmap-Update: Stärke Richtung Ziel bewegen. */
    public static float update() {
        long now = System.nanoTime();
        float dt = Math.min(0.25f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        float target = target();
        int ms = cfg().fadeMs;
        if (ms <= 0) {
            current = target;
        } else {
            float step = dt * 1000f / ms;
            current = target > current ? Math.min(target, current + step) : Math.max(target, current - step);
        }
        return current;
    }

    public static float strength() {
        return current;
    }

    /** Läuft gerade eine Überblendung? (Dann muss die Lightmap jedes Bild neu berechnet werden.) */
    public static boolean fading() {
        return Math.abs(current - target()) > 0.001f;
    }
}
