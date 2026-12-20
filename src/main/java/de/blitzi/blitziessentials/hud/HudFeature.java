package de.blitzi.blitziessentials.hud;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Funktion "HUD-Editor" (Taste H). */
public class HudFeature implements BlitziFeature {

    public static KeyMapping key;

    @Override
    public String id() {
        return "hud";
    }

    @Override
    public void init() {
        HudConfig.load();
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.hud",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, BlitziEssentialsClient.KEY_CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            HudElements.SpeedTracker.tick();
            while (key.consumeClick()) {
                if (mc.screen == null && LicenseManager.unlocked()) mc.setScreen(new HudEditorScreen(null));
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "hud"), HudRenderer::render);
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.hud"),
                Component.translatable("blitziessentials.tile.hud.desc"), () -> new ItemStack(Items.COMPASS), Theme.GREEN, HudEditorScreen::new));
    }
}
