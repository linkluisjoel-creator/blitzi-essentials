package de.blitzi.blitziessentials.menu;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.cosmetics.CosmeticItem;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.hud.HudConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Katalog für das Hauptmenü: ordnet jede Funktion einer Kategorie der Seitenleiste zu
 * und kennt ihren An/Aus-Schalter. Favoriten und "zuletzt geändert" werden hier verwaltet.
 */
public final class HubFeatures {
    private HubFeatures() {}

    /** Kategorien der Seitenleiste (Reihenfolge = Anzeige). */
    public enum Category {
        START(() -> new ItemStack(Items.NETHER_STAR)),
        PVP(() -> new ItemStack(Items.NETHERITE_SWORD)),
        OPTIK(() -> new ItemStack(Items.ENDER_EYE)),
        HUD(() -> new ItemStack(Items.COMPASS)),
        COMPANIONS(() -> new ItemStack(Items.BONE)),
        COSMETICS(() -> new ItemStack(Items.LEATHER_CHESTPLATE)),
        DESIGN(() -> new ItemStack(Items.BRUSH)),
        SETTINGS(() -> new ItemStack(Items.COMPARATOR));

        public final Supplier<ItemStack> icon;

        Category(Supplier<ItemStack> icon) {
            this.icon = icon;
        }

        public Component title() {
            return Component.translatable("blitziessentials.hub.cat." + name().toLowerCase(java.util.Locale.ROOT));
        }

        /** Kategorien unten in der Seitenleiste (unter dem Trennstrich). */
        public boolean bottom() {
            return this == DESIGN || this == SETTINGS;
        }
    }

    /** Eine Funktion im Hauptmenü. on/set sind null, wenn es keinen An/Aus-Schalter gibt. */
    public record Entry(String id, Category category, Component title, Component description, Supplier<ItemStack> icon, int accent,
                        Function<Screen, Screen> factory, @Nullable BooleanSupplier on, @Nullable Consumer<Boolean> set) {
        public boolean hasToggle() {
            return on != null && set != null;
        }
    }

    /** Feste Reihenfolge innerhalb der Kategorien (wie gewünscht). */
    private static final List<String> ORDER = List.of(
            "styles", "slot_lock", "anti_elytra", "invsee", "kits", "effects", "hit_color", "hit_sounds",
            "item_display", "invis_items", "nametag", "sky", "fullbright", "colors", "zoom",
            "hud", "companions", "cosmetics", "emotes", "settings");

    private static final Map<String, Category> CATEGORY = Map.ofEntries(
            Map.entry("slot_lock", Category.PVP), Map.entry("anti_elytra", Category.PVP), Map.entry("kits", Category.PVP), Map.entry("effects", Category.PVP),
            Map.entry("invsee", Category.PVP),
            Map.entry("hit_color", Category.PVP), Map.entry("hit_sounds", Category.PVP),
            Map.entry("item_display", Category.OPTIK), Map.entry("invis_items", Category.OPTIK), Map.entry("nametag", Category.OPTIK), Map.entry("sky", Category.OPTIK),
            Map.entry("fullbright", Category.OPTIK), Map.entry("colors", Category.OPTIK), Map.entry("zoom", Category.OPTIK),
            Map.entry("hud", Category.HUD), Map.entry("companions", Category.COMPANIONS),
            Map.entry("cosmetics", Category.COSMETICS), Map.entry("emotes", Category.COSMETICS), Map.entry("settings", Category.SETTINGS));

    private static BlitziConfig cfg() {
        return BlitziConfig.get();
    }

    /** Alle Funktionen (Kacheln aus der MenuRegistry + Begleiter + Cosmetics). */
    public static List<Entry> all() {
        List<Entry> out = new ArrayList<>();
        for (MenuTile t : MenuRegistry.visibleTiles()) {
            Category c = CATEGORY.getOrDefault(t.id(), Category.OPTIK);
            out.add(new Entry(t.id(), c, t.title(), t.description(), t.icon(), t.accent(), t.factory(), getter(t.id()), setter(t.id())));
        }
        out.add(new Entry("companions", Category.COMPANIONS, Component.translatable("blitziessentials.footer.companions"),
                Component.translatable("blitziessentials.hub.desc.companions"), () -> new ItemStack(Items.BONE), Theme.BLUE,
                MenuRegistry.companionsFactory(), getter("companions"), setter("companions")));
        out.add(new Entry("cosmetics", Category.COSMETICS, Component.translatable("blitziessentials.footer.cosmetics"),
                Component.translatable("blitziessentials.hub.desc.cosmetics"), () -> new ItemStack(Items.LEATHER_CHESTPLATE), Theme.PINK,
                MenuRegistry.cosmeticsFactory(), getter("cosmetics"), setter("cosmetics")));
        // Blitzi Styles: eigener Key – ohne Key öffnet sich zuerst das Key-Fenster
        if (de.blitzi.blitziessentials.styles.StylesData.available()) {
            out.add(new Entry("styles", Category.OPTIK, Component.translatable("blitziessentials.styles.tile"),
                    Component.translatable("blitziessentials.styles.tile.desc"), () -> new ItemStack(Items.PAINTING), Theme.PINK,
                    parent -> de.blitzi.blitziessentials.license.LicenseManager.unlocked(de.blitzi.blitziessentials.license.LicenseManager.Product.STYLES)
                            ? new de.blitzi.blitziessentials.styles.StylesScreen(parent)
                            : new de.blitzi.blitziessentials.license.LicenseScreen(parent, de.blitzi.blitziessentials.license.LicenseManager.Product.STYLES,
                                    () -> new de.blitzi.blitziessentials.styles.StylesScreen(new HubScreen(null))),
                    null, null));
        }
        out.sort((a, b) -> {
            int ia = ORDER.indexOf(a.id()), ib = ORDER.indexOf(b.id());
            return Integer.compare(ia < 0 ? 99 : ia, ib < 0 ? 99 : ib);
        });
        return out;
    }

    @Nullable
    public static Entry byId(String id) {
        for (Entry e : all()) if (e.id().equals(id)) return e;
        return null;
    }

    public static List<Entry> inCategory(Category c) {
        return all().stream().filter(e -> e.category() == c).toList();
    }

    // ===================== An/Aus-Schalter =====================

    @Nullable
    private static BooleanSupplier getter(String id) {
        return switch (id) {
            case "slot_lock" -> () -> cfg().slotLock.enabled;
            case "anti_elytra" -> () -> cfg().antiElytra.enabled;
            case "invis_items" -> () -> cfg().invisItems.enabled;
            case "nametag" -> () -> cfg().nametag.enabled;
            case "invsee" -> () -> cfg().invsee.enabled;
            case "emotes" -> () -> cfg().emotes.enabled;
            case "item_display" -> () -> cfg().itemDisplay.enabled;
            case "zoom" -> () -> cfg().zoom.enabled;
            case "hit_color" -> () -> cfg().hitColor.enabled;
            case "hit_sounds" -> () -> cfg().hitSounds.enabled;
            case "hud" -> () -> HudConfig.data().enabled;
            case "sky" -> () -> cfg().sky.enabled;
            case "fullbright" -> () -> cfg().fullbright.enabled && cfg().fullbright.on;
            case "colors" -> () -> cfg().colors.enabled;
            case "kits" -> () -> cfg().kits.ghostItems || cfg().kits.header || cfg().kits.tooltips;
            case "effects" -> () -> cfg().effects.mace.enabled || cfg().effects.totem.enabled || cfg().effects.kill.enabled;
            case "companions" -> () -> cfg().companions.enabled;
            case "cosmetics" -> de.blitzi.blitziessentials.cosmetics.CosmeticSelection::any;
            default -> null;
        };
    }

    @Nullable
    private static Consumer<Boolean> setter(String id) {
        return switch (id) {
            case "slot_lock" -> v -> cfg().slotLock.enabled = v;
            case "anti_elytra" -> v -> cfg().antiElytra.enabled = v;
            case "invis_items" -> v -> cfg().invisItems.enabled = v;
            case "nametag" -> v -> cfg().nametag.enabled = v;
            case "invsee" -> v -> cfg().invsee.enabled = v;
            case "emotes" -> v -> cfg().emotes.enabled = v;
            case "item_display" -> v -> cfg().itemDisplay.enabled = v;
            case "zoom" -> v -> cfg().zoom.enabled = v;
            case "hit_color" -> v -> cfg().hitColor.enabled = v;
            case "hit_sounds" -> v -> cfg().hitSounds.enabled = v;
            case "hud" -> v -> {
                HudConfig.data().enabled = v;
                HudConfig.save();
            };
            case "sky" -> v -> cfg().sky.enabled = v;
            case "colors" -> v -> cfg().colors.enabled = v;
            case "fullbright" -> v -> {
                cfg().fullbright.on = v;
                if (v) cfg().fullbright.enabled = true;
            };
            case "kits" -> v -> {
                cfg().kits.ghostItems = v;
                cfg().kits.header = v;
                cfg().kits.tooltips = v;
            };
            case "effects" -> v -> {
                cfg().effects.mace.enabled = v;
                cfg().effects.totem.enabled = v;
                cfg().effects.kill.enabled = v;
            };
            case "companions" -> v -> cfg().companions.enabled = v;
            case "cosmetics" -> v -> {
                var c = cfg().cosmetics;
                if (!v) {
                    // alles ablegen, aber merken
                    if (!c.back.isEmpty()) c.lastBack = c.back;
                    if (!c.wings.isEmpty()) c.lastWings = c.wings;
                    if (!c.trail.isEmpty()) c.lastTrail = c.trail;
                    if (!c.head.isEmpty()) c.lastHead = c.head;
                    if (!c.cape.isEmpty()) c.lastCape = c.cape;
                    if (!c.shoes.isEmpty()) c.lastShoes = c.shoes;
                    if (!c.top.isEmpty()) c.lastTop = c.top;
                    c.back = c.wings = c.trail = c.head = c.cape = c.shoes = c.top = "";
                } else {
                    c.back = c.lastBack == null ? "" : c.lastBack;
                    c.wings = c.lastWings == null ? "" : c.lastWings;
                    c.trail = c.lastTrail == null ? "" : c.lastTrail;
                    c.head = c.lastHead == null ? "" : c.lastHead;
                    c.cape = c.lastCape == null ? "" : c.lastCape;
                    c.shoes = c.lastShoes == null ? "" : c.lastShoes;
                    c.top = c.lastTop == null ? "" : c.lastTop;
                    if (c.back.isEmpty() && c.wings.isEmpty() && c.trail.isEmpty() && c.head.isEmpty()
                            && c.cape.isEmpty() && c.shoes.isEmpty() && c.top.isEmpty()) c.back = CosmeticItem.ALL.get(0).id();
                }
            };
            default -> null;
        };
    }

    /** Schaltet eine Funktion um, speichert und merkt sie sich als "zuletzt geändert". */
    public static void toggle(Entry e) {
        if (!e.hasToggle()) return;
        e.set().accept(!e.on().getAsBoolean());
        BlitziConfig.save();
        touch(e.id());
    }

    // ===================== Favoriten & Verlauf =====================

    public static boolean isFavorite(String id) {
        return cfg().general.favorites.contains(id);
    }

    public static void toggleFavorite(String id) {
        List<String> f = cfg().general.favorites;
        if (!f.remove(id)) f.add(id);
        BlitziConfig.save();
    }

    /** Die Funktion, deren Menü gerade offen ist (Änderungen zählen dann als "zuletzt geändert"). */
    @Nullable public static String openFeature;

    /**
     * Wird beim Speichern einer Config aufgerufen: ist gerade das Menü einer Funktion offen,
     * zählt sie als "zuletzt geändert". Gibt true zurück, wenn sich die Liste geändert hat.
     */
    public static boolean noteSave() {
        if (openFeature == null || net.minecraft.client.Minecraft.getInstance().screen == null) return false;
        return touch(openFeature);
    }

    /** Merkt eine Funktion als zuletzt geändert (höchstens 6). */
    public static boolean touch(String id) {
        List<String> r = cfg().general.recentFeatures;
        if (!r.isEmpty() && r.get(0).equals(id)) return false;
        r.remove(id);
        r.add(0, id);
        while (r.size() > 6) r.remove(r.size() - 1);
        return true;
    }
}
