package de.blitzi.blitziessentials.invis;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.mixin.RenderSetupAccessor;
import de.blitzi.blitziessentials.mixin.RenderTypeAccessor;
import de.blitzi.blitziessentials.mixin.TextureBindingAccessor;
import de.blitzi.blitziessentials.styles.StylesWhitelist;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Invis Items: Items in der Hand (Ich-Sicht) durchsichtig zeichnen.
 * Gilt für die Items aus dem Styles-Menü: keine Rüstung/Elytra, aber der Schild; Werkzeuge und Waffen nur in Netherite.
 *
 * So funktioniert es: Minecraft "sammelt" beim Zeichnen zuerst alle Teile ein (SubmitNodeCollector).
 * Für das Hand-Item geben wir einen eigenen Sammler weiter, der jedes Teil auf eine durchsichtige
 * Zeichenart umstellt und die Deckkraft in die Farbe schreibt.
 */
public final class InvisItems {
    private InvisItems() {}

    private static List<Item> items;

    /** Alle Items, die man durchsichtig machen kann (Reihenfolge wie im Styles-Menü). */
    public static List<Item> items() {
        if (items == null) {
            List<Item> out = new ArrayList<>();
            for (StylesWhitelist.Group g : StylesWhitelist.GROUPS) {
                for (String id : g.items()) {
                    // Rüstung nein, Schild ja
                    if (g.section().equals("armor") && !id.equals("minecraft:shield")) continue;
                    // Werkzeuge und Waffen nur in Netherite (keine Holz-, Stein-, Eisen-, Gold-, Diamant-, Kupfer-Versionen)
                    if (id.matches("minecraft:(wooden|stone|iron|golden|diamond|copper)_(sword|axe|pickaxe|shovel|hoe|spear)")) continue;
                    Identifier key = Identifier.tryParse(id);
                    if (key == null || !BuiltInRegistries.ITEM.containsKey(key)) continue;
                    Item item = BuiltInRegistries.ITEM.getValue(key);
                    if (item == Items.AIR) continue;
                    if (item != Items.SHIELD && item.components().has(DataComponents.EQUIPPABLE)) continue; // keine Rüstung
                    if (!out.contains(item)) out.add(item);
                }
            }
            items = List.copyOf(out);
        }
        return items;
    }

    /** Die drei Trank-Arten – im Menü unter einem Knopf "Tränke" zusammengefasst. */
    public static final List<Item> POTIONS = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

    /** Wasserflasche als Symbol (für alle Trank-Arten). */
    public static ItemStack water(Item potion) {
        return net.minecraft.world.item.alchemy.PotionContents.createItemStack(potion, net.minecraft.world.item.alchemy.Potions.WATER);
    }

    public static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** Ist das Item eingeschaltet (in der Liste und nicht abgewählt)? */
    public static boolean isOn(Item item) {
        return items().contains(item) && !BlitziConfig.get().invisItems.off.contains(idOf(item));
    }

    /** Deckkraft 0 … 1 für dieses Item, oder 1 = normal. */
    public static float alphaFor(ItemStack stack, ItemDisplayContext context) {
        BlitziConfig.InvisItems c = BlitziConfig.get().invisItems;
        if (!c.enabled || stack.isEmpty() || !context.firstPerson() || !de.blitzi.blitziessentials.license.LicenseManager.unlocked()) return 1f;
        if (!isOn(stack.getItem())) return 1f;
        return Math.max(0.05f, 1f - c.transparency / 100f);
    }

    /** Sammler austauschen, wenn das Item durchsichtig sein soll. */
    public static SubmitNodeCollector wrap(SubmitNodeCollector collector, ItemStack stack, ItemDisplayContext context) {
        float alpha = alphaFor(stack, context);
        if (alpha >= 0.999f || collector == null) return collector;
        return (SubmitNodeCollector) proxy(collector, SubmitNodeCollector.class, Math.round(alpha * 255));
    }

    private static Object proxy(Object target, Class<?> iface, int alpha) {
        InvocationHandler h = (self, m, args) -> handle(self, target, m, args, alpha);
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, h);
    }

    private static Object handle(Object self, Object target, Method m, Object[] args, int alpha) throws Throwable {
        // Standard-Methoden über den Proxy laufen lassen, damit sie bei unseren Methoden landen
        if (m.isDefault()) return InvocationHandler.invokeDefault(self, m, args);
        if (args != null) switch (m.getName()) {
            case "submitItem" -> {
                if (args.length == 9) {
                    int[] tints = (int[]) args[5];
                    @SuppressWarnings("unchecked") List<BakedQuad> quads = (List<BakedQuad>) args[6];
                    int n = tints == null ? 0 : tints.length;
                    int[] t2 = new int[n + 1];
                    for (int i = 0; i < n; i++) t2[i] = withAlpha(tints[i], alpha);
                    t2[n] = (alpha << 24) | 0xFFFFFF;
                    args[5] = t2;
                    args[6] = retint(quads, n);
                    args[7] = translucent((RenderType) args[7]);
                }
            }
            case "submitModel" -> {
                if (args.length == 10) {
                    args[3] = translucent((RenderType) args[3]);
                    args[6] = withAlpha((int) args[6], alpha);
                }
            }
            case "submitModelPart" -> {
                if (args.length == 11) {
                    args[2] = translucent((RenderType) args[2]);
                    args[8] = withAlpha((int) args[8], alpha);
                }
            }
            default -> {
            }
        }
        Object result;
        try {
            result = m.invoke(target, args);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause();
        }
        // order(…) gibt einen weiteren Sammler zurück – den auch durchsichtig machen
        if (result instanceof OrderedSubmitNodeCollector o && !(result instanceof SubmitNodeCollector))
            return proxy(o, OrderedSubmitNodeCollector.class, alpha);
        return result;
    }

    private static int withAlpha(int argb, int alpha) {
        int a = (argb >>> 24) * alpha / 255;
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Untönte Teile bekommen die zusätzliche Farbe (Index n), damit auch sie durchsichtig werden. */
    private static final Map<BakedQuad, BakedQuad> QUADS = new IdentityHashMap<>();

    private static List<BakedQuad> retint(List<BakedQuad> quads, int index) {
        if (quads == null) return null;
        if (QUADS.size() > 20000) QUADS.clear();
        List<BakedQuad> out = new ArrayList<>(quads.size());
        for (BakedQuad q : quads) {
            if (q.isTinted()) {
                out.add(q);
                continue;
            }
            BakedQuad c = QUADS.get(q);
            if (c == null || c.tintIndex() != index) {
                c = new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(),
                        q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(),
                        index, q.direction(), q.sprite(), q.shade(), q.lightEmission());
                QUADS.put(q, c);
            }
            out.add(c);
        }
        return out;
    }

    private static final Map<RenderType, RenderType> TYPES = new IdentityHashMap<>();

    /** Passende durchsichtige Zeichenart (gleiche Textur). */
    private static RenderType translucent(RenderType type) {
        if (type == null) return null;
        return TYPES.computeIfAbsent(type, t -> {
            Identifier tex = texture(t);
            if (tex == null) return t;
            if (tex.equals(TextureAtlas.LOCATION_BLOCKS)) return Sheets.translucentBlockItemSheet();
            if (tex.equals(TextureAtlas.LOCATION_ITEMS)) return Sheets.translucentItemSheet();
            return RenderTypes.entityTranslucent(tex);
        });
    }

    private static Identifier texture(RenderType type) {
        try {
            Map<String, ?> tex = ((RenderSetupAccessor) (Object) ((RenderTypeAccessor) type).blitzi$state()).blitzi$textures();
            Object binding = tex.get("Sampler0");
            if (binding == null && !tex.isEmpty()) binding = tex.values().iterator().next();
            return binding == null ? null : ((TextureBindingAccessor) binding).blitzi$location();
        } catch (Throwable t) {
            return null;
        }
    }
}
