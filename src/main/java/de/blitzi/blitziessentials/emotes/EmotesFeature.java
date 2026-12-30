package de.blitzi.blitziessentials.emotes;

import com.mojang.blaze3d.platform.InputConstants;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.core.BlitziFeature;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.menu.MenuRegistry;
import de.blitzi.blitziessentials.menu.MenuTile;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Funktion "Emotes": Taste B öffnet das Emote-Rad, dazu eine eigene (frei belegbare) Taste pro Emote.
 * Die Animation sieht man selbst in der Außenansicht; andere Spieler sehen sie nicht (reine Client-Mod).
 */
public class EmotesFeature implements BlitziFeature {

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID, "emotes"));

    public static KeyMapping wheelKey;
    /** Direkte Tasten (Standard: nicht belegt). */
    public static final Map<Emote, KeyMapping> KEYS = new LinkedHashMap<>();

    @Override
    public String id() {
        return "emotes";
    }

    static BlitziConfig.Emotes cfg() {
        return BlitziConfig.get().emotes;
    }

    public static List<Emote> wheelList() {
        return Emote.ALL;
    }

    private static boolean usable(net.minecraft.client.Minecraft mc) {
        return cfg().enabled && LicenseManager.unlocked() && mc.player != null && mc.screen == null;
    }

    @Override
    public void init() {
        wheelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.emote_wheel",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
        for (Emote e : Emote.ALL) {
            KEYS.put(e, KeyBindingHelper.registerKeyBinding(new KeyMapping("key.blitziessentials.emote." + e.id(),
                    InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY)));
        }
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (wheelKey.consumeClick()) {
                if (usable(mc)) mc.setScreen(new EmoteWheelScreen());
            }
            for (var en : KEYS.entrySet()) {
                while (en.getValue().consumeClick()) {
                    if (usable(mc)) EmotePlayer.play(en.getKey());
                }
            }
            if (!cfg().enabled && EmotePlayer.active() != null) EmotePlayer.stop();
            EmotePlayer.tick(mc);
        });
        MenuRegistry.registerTile(new MenuTile(id(), Component.translatable("blitziessentials.tile.emotes"),
                Component.translatable("blitziessentials.tile.emotes.desc"), () -> new ItemStack(Items.ARMOR_STAND), Theme.PINK,
                EmotesScreen::new));
    }
}
