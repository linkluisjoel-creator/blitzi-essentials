package de.blitzi.blitziessentials.kits;

import com.google.gson.JsonParseException;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/**
 * Verwaltet alle Kits: Laden/Speichern (config/blitziessentials/kits.json),
 * aktives Kit, Inventar erfassen, Vergleichen, Export/Import als Text-Code.
 */
public final class KitManager {
    private KitManager() {}

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("kits.json");
    /** Vorsilbe der Export-Codes (mit Formatversion). */
    public static final String CODE_PREFIX = "BLITZIKIT1:";

    /** Inhalt von kits.json. */
    private static class Store {
        int version = 1;
        @Nullable String activeKitId;
        List<Kit> kits = new ArrayList<>();
    }

    private static Store store = new Store();

    // ===================== Laden / Speichern =====================

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                Store loaded = BlitziConfig.GSON.fromJson(reader, Store.class);
                if (loaded != null) store = loaded;
            } catch (Exception e) {
                BlitziEssentialsClient.LOGGER.error("kits.json konnte nicht geladen werden", e);
            }
        }
        if (store.kits == null) store.kits = new ArrayList<>();
        store.kits.removeIf(k -> k == null || k.slots == null);
        for (Kit k : store.kits) sanitize(k);
        if (find(store.activeKitId) == null) store.activeKitId = null;
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                BlitziConfig.GSON.toJson(store, writer);
            }
        } catch (IOException e) {
            BlitziEssentialsClient.LOGGER.error("kits.json konnte nicht gespeichert werden", e);
        }
        StackCache.clear();
    }

    /** Entfernt ungültige Einträge (z. B. aus einem kaputten Import). */
    private static void sanitize(Kit kit) {
        if (kit.id == null || kit.id.isBlank()) kit.id = java.util.UUID.randomUUID().toString();
        if (kit.name == null || kit.name.isBlank()) kit.name = "Kit";
        kit.slots.entrySet().removeIf(e -> e.getKey() == null || e.getKey() < 0 || e.getKey() >= Kit.SLOT_COUNT
                || e.getValue() == null || e.getValue().id == null);
        for (KitItem item : kit.slots.values()) {
            if (item.enchantments == null) item.enchantments = new LinkedHashMap<>();
            item.count = Math.max(1, Math.min(99, item.count));
        }
    }

    // ===================== Zugriff =====================

    public static List<Kit> kits() {
        return store.kits;
    }

    @Nullable
    public static Kit find(@Nullable String id) {
        if (id == null) return null;
        for (Kit k : store.kits) if (k.id.equals(id)) return k;
        return null;
    }

    @Nullable
    public static Kit active() {
        return find(store.activeKitId);
    }

    /** Aktiviert ein Kit (null = keins aktiv). Es ist immer nur ein Kit aktiv. */
    public static void setActive(@Nullable Kit kit) {
        store.activeKitId = kit == null ? null : kit.id;
        save();
    }

    public static void add(Kit kit) {
        store.kits.add(kit);
        save();
    }

    public static void delete(Kit kit) {
        store.kits.remove(kit);
        if (kit.id.equals(store.activeKitId)) store.activeKitId = null;
        save();
    }

    // ===================== Inventar erfassen =====================

    /** Liest alle 41 Slots des Spieler-Inventars (inkl. Rüstung und Zweithand) aus. */
    public static Map<Integer, KitItem> capture(Inventory inventory) {
        Map<Integer, KitItem> slots = new java.util.TreeMap<>();
        for (int i = 0; i < Kit.SLOT_COUNT; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            slots.put(i, fromStack(stack));
        }
        return slots;
    }

    public static KitItem fromStack(ItemStack stack) {
        Map<String, Integer> enchants = new LinkedHashMap<>();
        // getEnchantmentsForCrafting liefert bei Büchern die "gespeicherten" Verzauberungen
        ItemEnchantments ench = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (var entry : ench.entrySet()) {
            entry.getKey().unwrapKey().ifPresent(key -> enchants.put(key.identifier().toString(), entry.getIntValue()));
        }
        return new KitItem(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount(), enchants);
    }

    /** Liest die Verzauberungen eines echten Items als ID → Stufe. */
    public static Map<String, Integer> enchantmentsOf(ItemStack stack) {
        return fromStack(stack).enchantments;
    }

    // ===================== Vergleichen =====================

    public enum Status {
        /** Kit hat hier nichts. */
        NONE,
        /** Slot ist leer, sollte aber etwas enthalten. */
        MISSING,
        /** Anderes Item im Slot. */
        WRONG_ITEM,
        /** Richtiges Item, aber Verzauberungen fehlen oder haben eine andere Stufe. */
        WRONG_ENCHANTS,
        /** Alles richtig. */
        CORRECT
    }

    public static Status compare(@Nullable KitItem target, ItemStack actual) {
        if (target == null) return Status.NONE;
        if (actual.isEmpty()) return Status.MISSING;
        if (!BuiltInRegistries.ITEM.getKey(actual.getItem()).toString().equals(target.id)) return Status.WRONG_ITEM;
        Map<String, Integer> have = enchantmentsOf(actual);
        for (var e : target.enchantments.entrySet()) {
            Integer level = have.get(e.getKey());
            if (level == null || !level.equals(e.getValue())) return Status.WRONG_ENCHANTS;
        }
        return Status.CORRECT;
    }

    /** Ergebnis für die Anzeige "31/36 richtig". */
    public record Progress(int correct, int total) {}

    public static Progress progress(Kit kit, Inventory inventory) {
        int correct = 0;
        for (var e : kit.slots.entrySet()) {
            if (compare(e.getValue(), inventory.getItem(e.getKey())) == Status.CORRECT) correct++;
        }
        return new Progress(correct, kit.slots.size());
    }

    // ===================== Items zum Anzeigen bauen =====================

    /** Baut aus einem KitItem ein echtes ItemStack (mit Verzauberungs-Glanz) – zwischengespeichert. */
    public static ItemStack toStack(KitItem item) {
        return StackCache.get(item);
    }

    /** Holt die Verzauberung zu einer ID aus der aktuellen Welt (oder leer, wenn keine Welt geladen ist). */
    public static Optional<Holder<Enchantment>> enchantment(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return Optional.empty();
        Identifier ident = Identifier.tryParse(id);
        if (ident == null) return Optional.empty();
        RegistryAccess access = mc.level.registryAccess();
        return access.lookupOrThrow(Registries.ENCHANTMENT)
                .get(ResourceKey.create(Registries.ENCHANTMENT, ident)).map(h -> (Holder<Enchantment>) h);
    }

    private static final class StackCache {
        private static final Map<KitItem, ItemStack> CACHE = new HashMap<>();
        @Nullable private static Object level;

        static void clear() {
            CACHE.clear();
        }

        static ItemStack get(KitItem item) {
            Object current = Minecraft.getInstance().level;
            if (current != level) {
                // Neue Welt → Verzauberungen neu auflösen
                CACHE.clear();
                level = current;
            }
            return CACHE.computeIfAbsent(item, StackCache::build);
        }

        private static ItemStack build(KitItem item) {
            Identifier ident = Identifier.tryParse(item.id);
            Item it = ident != null && BuiltInRegistries.ITEM.containsKey(ident) ? BuiltInRegistries.ITEM.getValue(ident) : Items.BARRIER;
            ItemStack stack = new ItemStack(it, Math.max(1, Math.min(item.count, it.getDefaultMaxStackSize())));
            if (!item.enchantments.isEmpty()) {
                EnchantmentHelper.updateEnchantments(stack, mutable -> {
                    for (var e : item.enchantments.entrySet()) {
                        enchantment(e.getKey()).ifPresent(h -> mutable.set(h, e.getValue()));
                    }
                });
            }
            return stack;
        }
    }

    // ===================== Export / Import =====================

    /** Wandelt ein Kit in einen Text-Code um: BLITZIKIT1:<Base64 von komprimiertem JSON>. */
    public static String export(Kit kit) {
        try {
            String json = BlitziConfig.GSON.toJson(kit);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DeflaterOutputStream out = new DeflaterOutputStream(bytes)) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
            }
            return CODE_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Liest einen Text-Code ein. Wirft eine Exception, wenn der Code ungültig ist. */
    public static Kit importCode(String code) throws IOException {
        String c = code.replaceAll("\\s", "");
        if (!c.startsWith(CODE_PREFIX)) throw new IOException("prefix");
        byte[] data;
        try {
            data = Base64.getUrlDecoder().decode(c.substring(CODE_PREFIX.length()));
        } catch (IllegalArgumentException e) {
            throw new IOException("base64", e);
        }
        String json;
        try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(data))) {
            byte[] raw = in.readNBytes(1 << 20); // max. 1 MB
            json = new String(raw, StandardCharsets.UTF_8);
        }
        Kit kit;
        try {
            kit = BlitziConfig.GSON.fromJson(json, Kit.class);
        } catch (JsonParseException e) {
            throw new IOException("json", e);
        }
        if (kit == null || kit.slots == null) throw new IOException("empty");
        Kit fresh = kit.copyWithNewId(); // immer eine neue ID vergeben
        sanitize(fresh);
        return fresh;
    }
}
