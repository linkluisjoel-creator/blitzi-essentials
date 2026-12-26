package de.blitzi.blitziessentials.invsee;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.effects.RealPlayers;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Funktion "Invsee": Taste (Standard N) drücken – die Mod erkennt den Spieler im Fadenkreuz
 * und schickt sofort den Befehl (z. B. /invsee Name). Der Server muss den Befehl erlauben.
 */
public class InvseeFeature implements BlitziFeature {

    public static KeyMapping key;

    @Override
    public String id() {
        return "invsee";
    }

    private static BlitziConfig.Invsee cfg() {
        return BlitziConfig.get().invsee;
    }

    @Override
    public void init() {
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.invsee",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, BlitziEssentialsClient.KEY_CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) {
                if (!cfg().enabled || !LicenseManager.unlocked() || mc.player == null || mc.screen != null) continue;
                run(mc);
            }
        });
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.invsee"),
                Component.translatable("blitziessentials.tile.invsee.desc"), () -> new ItemStack(Items.CHEST), Theme.ACCENT,
                InvseeScreen::new));
    }

    /** Spieler suchen und Befehl schicken. */
    public static void run(Minecraft mc) {
        Player target = find(mc);
        if (target == null) {
            if (cfg().message) mc.gui.setOverlayMessage(Component.translatable("blitziessentials.invsee.none").withStyle(ChatFormatting.RED), false);
            return;
        }
        String name = target.getGameProfile().name();
        String cmd = command(name);
        mc.player.connection.sendCommand(cmd);
        if (cfg().message) mc.gui.setOverlayMessage(Component.translatable("blitziessentials.invsee.opened", name).withStyle(ChatFormatting.GREEN), false);
    }

    /** Fertiger Befehl ohne "/" für einen Namen. */
    public static String command(String name) {
        String c = cfg().command.trim();
        if (c.startsWith("/")) c = c.substring(1);
        if (c.isEmpty()) c = "invsee {name}";
        return c.contains("{name}") ? c.replace("{name}", name) : c + " " + name;
    }

    /**
     * Spieler im Fadenkreuz (kleinster Winkel zur Blickrichtung, innerhalb der Reichweite, sichtbar).
     * Im Modus "nächster" zählt, wenn keiner im Blick ist, der nächste Spieler in Reichweite.
     */
    @Nullable
    public static Player find(Minecraft mc) {
        if (mc.level == null || mc.player == null) return null;
        BlitziConfig.Invsee c = cfg();
        Vec3 eye = mc.player.getEyePosition();
        Vec3 look = mc.player.getViewVector(1f);
        double range2 = c.range * c.range;
        Player best = null, nearest = null;
        double bestAngle = Math.toRadians(c.mode == BlitziConfig.Invsee.Mode.CROSSHAIR ? 6 : 15);
        double nearestD = Double.MAX_VALUE;
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator()) continue;
            if (c.onlyReal && !RealPlayers.isReal(p)) continue;
            Vec3 to = p.getBoundingBox().getCenter().subtract(eye);
            double d2 = to.lengthSqr();
            if (d2 > range2) continue;
            if (d2 < nearestD) {
                nearestD = d2;
                nearest = p;
            }
            double ang = Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(look))));
            // bei nahen Spielern ist der Körper breiter – etwas großzügiger
            ang -= Math.atan2(0.5, Math.sqrt(d2));
            if (ang < bestAngle && mc.player.hasLineOfSight(p)) {
                bestAngle = ang;
                best = p;
            }
        }
        if (best == null && c.mode == BlitziConfig.Invsee.Mode.NEAREST) best = nearest;
        return best;
    }
}
