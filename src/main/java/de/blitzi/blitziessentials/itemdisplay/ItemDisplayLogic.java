package de.blitzi.blitziessentials.itemdisplay;

import de.blitzi.blitziessentials.config.BlitziConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Berechnet für ein Item am Boden den Glow-Umriss (globale Einstellung oder eigene Regel pro Item).
 */
public final class ItemDisplayLogic {
    private ItemDisplayLogic() {}

    /** Regeln nach Item sortiert, damit pro Bild nicht die ganze Liste durchsucht werden muss. */
    private static Map<Item, BlitziConfig.ItemRule> cache;

    /** Nach jeder Änderung an den Regeln aufrufen. */
    public static void invalidate() {
        cache = null;
    }

    private static Map<Item, BlitziConfig.ItemRule> rules() {
        if (cache == null) {
            Map<Item, BlitziConfig.ItemRule> map = new HashMap<>();
            for (BlitziConfig.ItemRule rule : BlitziConfig.get().itemDisplay.rules) {
                Item item = parseItem(rule.item);
                if (item != null) map.put(item, rule);
            }
            cache = map;
        }
        return cache;
    }

    @Nullable
    private static BlitziConfig.ItemRule ruleFor(ItemStack stack) {
        return rules().get(stack.getItem());
    }

    /** Glow-Farbe als 0xRRGGBB oder -1 für "kein Glow". */
    public static int glowColor(ItemStack stack) {
        BlitziConfig.ItemDisplay cfg = BlitziConfig.get().itemDisplay;
        if (!cfg.enabled || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return -1;
        BlitziConfig.ItemRule rule = ruleFor(stack);
        boolean glow = rule != null && rule.glow != null ? rule.glow : cfg.glowEnabled;
        if (!glow) return -1;
        return rule != null && rule.glowColor != null ? rule.glowColor : cfg.glowColor;
    }

    /** Letztes Ergebnis der Sicht-Prüfung pro Item: [Tick, 1 = sichtbar]. */
    private static final Map<Integer, long[]> SEEN = new HashMap<>();

    /**
     * Sieht die Kamera das Item (keine Wand dazwischen)? Geprüft werden Mitte und Oberkante des Items,
     * alle 3 Ticks neu. Glas, Laub und andere durchsichtige Blöcke zählen nicht als Wand.
     */
    public static boolean visible(net.minecraft.world.entity.Entity item, float partialTick) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null) return true;
        long now = mc.level.getGameTime();
        long[] e = SEEN.get(item.getId());
        if (e != null && now - e[0] < 3 && now >= e[0]) return e[1] == 1;
        if (SEEN.size() > 2000) SEEN.clear();
        net.minecraft.world.phys.Vec3 eye = mc.gameRenderer.getMainCamera().position();
        net.minecraft.world.phys.Vec3 pos = item.getPosition(partialTick);
        boolean seen = lineFree(mc, eye, pos.add(0, 0.25, 0), item) || lineFree(mc, eye, pos.add(0, 0.5, 0), item);
        SEEN.put(item.getId(), new long[]{now, seen ? 1 : 0});
        return seen;
    }

    private static boolean lineFree(net.minecraft.client.Minecraft mc, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to,
                                    net.minecraft.world.entity.Entity item) {
        net.minecraft.world.phys.Vec3 start = from;
        for (int i = 0; i < 8; i++) {   // durch durchsichtige Blöcke "hindurch" weiter prüfen
            var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(start, to, net.minecraft.world.level.ClipContext.Block.VISUAL,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, item));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return true;
            var state = mc.level.getBlockState(hit.getBlockPos());
            if (state.canOcclude()) return false;
            net.minecraft.world.phys.Vec3 dir = to.subtract(start).normalize();
            start = hit.getLocation().add(dir.scale(0.05));
            if (start.distanceToSqr(to) < 0.01) return true;
        }
        return true;
    }

    /** "elytra" oder "minecraft:elytra" → Item (oder null, wenn es das Item nicht gibt). */
    @Nullable
    public static Item parseItem(String text) {
        String id = text.trim().toLowerCase(java.util.Locale.ROOT).replace(' ', '_');
        if (id.isEmpty()) return null;
        if (!id.contains(":")) id = "minecraft:" + id;
        Identifier identifier = Identifier.tryParse(id);
        if (identifier == null || !BuiltInRegistries.ITEM.containsKey(identifier)) return null;
        Item item = BuiltInRegistries.ITEM.getValue(identifier);
        return item == Items.AIR ? null : item;
    }

    public static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
