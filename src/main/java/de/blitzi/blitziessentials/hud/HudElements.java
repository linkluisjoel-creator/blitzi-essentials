package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Alle HUD-Elemente. Kurze Texte, einfache Symbole, keine doppelten Infos.
 * Neue Elemente einfach unten in {@link #ALL} eintragen.
 */
public final class HudElements {
    private HudElements() {}

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    // ===================== Übersetzte Beschriftungen (zwischengespeichert) =====================

    private static final Map<String, String> LABELS = new HashMap<>();
    private static String labelLang = "";

    /** Übersetzung ohne Argumente, nur bei Sprachwechsel neu erzeugt (nicht jedes Bild). */
    static String L(String key) {
        String lang = de.blitzi.blitziessentials.lang.BlitziLang.code();
        if (!lang.equals(labelLang)) {
            LABELS.clear();
            labelLang = lang;
        }
        return LABELS.computeIfAbsent(key, k -> Component.translatable(k).getString());
    }

    // ===================== Zähler (Totem, Kristalle, …) =====================

    /** Zählt ein Item im Inventar (inkl. Zweithand). */
    static int count(Item item) {
        LocalPlayer p = mc().player;
        if (p == null) return 0;
        int n = 0;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item)) n += s.getCount();
        }
        return n;
    }

    static class Counter extends HudElement {
        private final Item item;
        private final Item alt;
        private final ItemStack icon;

        Counter(String id, Item item, Item alt, boolean on, float x, float y) {
            super(id, on, x, y);
            this.item = item;
            this.alt = alt;
            this.icon = new ItemStack(item);
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            int n = count(item) + (alt != null ? count(alt) : 0);
            if (n == 0 && !preview) return; // leer → ausgeblendet
            out.add(new Line(icon, String.valueOf(n), n == 0 ? 0xFF6B6B : -1));
        }
    }

    // ===================== Rüstung =====================

    static class Armor extends HudElement {
        private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        private static final ItemStack[] PREVIEW = {new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
                new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS)};
        private static final String BAR = "          ";

        Armor() {
            super("armor", true, 0.005f, 0.62f);
        }

        @Override
        public String[] modes() {
            return new String[]{"NUMBER", "BAR"};
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            LocalPlayer p = mc().player;
            boolean any = false;
            for (int i = 0; i < SLOTS.length; i++) {
                ItemStack st = p != null ? p.getItemBySlot(SLOTS[i]) : ItemStack.EMPTY;
                if (!st.isEmpty()) {
                    any = true;
                    add(s, st, out);
                }
            }
            if (!any && preview) for (ItemStack st : PREVIEW) add(s, st, out);
        }

        private static void add(HudConfig.ElementSettings s, ItemStack st, List<Line> out) {
            if (!st.isDamageableItem()) {
                out.add(new Line(st, "", -1));
                return;
            }
            int left = st.getMaxDamage() - st.getDamageValue();
            float f = (float) left / st.getMaxDamage();
            out.add(new Line(st, "BAR".equals(s.mode) ? BAR : String.valueOf(left), conditionColor(f)));
        }

        @Override
        public void draw(GuiGraphics g, HudConfig.ElementSettings s, List<Line> lines, int w, float alpha) {
            super.draw(g, s, lines, w, alpha);
            if (!"BAR".equals(s.mode)) return;
            // schmale, ruhige Balken statt Zahlen
            int y = PAD;
            for (Line l : lines) {
                ItemStack st = l.icon();
                if (st != null && st.isDamageableItem()) {
                    float f = 1f - (float) st.getDamageValue() / st.getMaxDamage();
                    int bx = PAD + ICON + Theme.GAP, bw = w - bx - PAD;
                    int c = l.color() >= 0 ? 0xFF000000 | l.color() : Theme.ACCENT;
                    RenderUtil.roundedRect(g, bx, y + 7, bw, 3, 1, RenderUtil.withAlpha(0x40FFFFFF, alpha));
                    RenderUtil.roundedRect(g, bx, y + 7, Math.max(1, (int) (bw * f)), 3, 1, RenderUtil.withAlpha(c, alpha));
                }
                y += Theme.HUD_ICON_LINE;
            }
        }
    }

    // ===================== Item in der Hand =====================

    static class HeldItem extends HudElement {
        private static final ItemStack PREVIEW = new ItemStack(Items.NETHERITE_SWORD);

        HeldItem() {
            super("held_item", false, 0.5f, 0.72f);
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            LocalPlayer p = mc().player;
            ItemStack st = p != null ? p.getMainHandItem() : ItemStack.EMPTY;
            if (st.isEmpty()) {
                if (!preview) return;
                st = PREVIEW;
            }
            // Nur Haltbarkeit zeigen – der Name steht schon über der Hotbar
            if (!st.isDamageableItem()) return;
            int left = st.getMaxDamage() - st.getDamageValue();
            out.add(new Line(st, String.valueOf(left), conditionColor((float) left / st.getMaxDamage())));
        }
    }

    // ===================== Trank-Effekte (mit Restzeit; die Symbole zeigt Minecraft selbst) =====================

    static class Potions extends HudElement {
        Potions() {
            super("potions", false, 0.995f, 0.25f);
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            LocalPlayer p = mc().player;
            if (p != null) {
                for (MobEffectInstance e : p.getActiveEffects()) {
                    String time = e.isInfiniteDuration() ? "∞" : formatTicks(e.getDuration());
                    String name = L(e.getDescriptionId());
                    if (e.getAmplifier() > 0) name = name + " " + (e.getAmplifier() + 1);
                    int color = e.getDuration() < 200 && !e.isInfiniteDuration() ? 0xFF6B6B : -1;
                    out.add(new Line(null, name, time, color));
                }
            }
            if (out.isEmpty() && preview) {
                out.add(new Line(L("effect.minecraft.strength") + " 2", "1:30"));
                out.add(new Line(L("effect.minecraft.speed") + " 2", "2:45"));
            }
        }

        private static String formatTicks(int ticks) {
            int sec = ticks / 20;
            return sec / 60 + ":" + (sec % 60 < 10 ? "0" : "") + sec % 60;
        }
    }

    // ===================== Wert mit Beschriftung =====================

    /** Beschriftung (übersetzt) + Wert; leerer Wert = ausgeblendet. */
    static class Value extends HudElement {
        private final String labelKey;
        private final java.util.function.Supplier<String> value;

        Value(String id, boolean on, float x, float y, String labelKey, java.util.function.Supplier<String> value) {
            super(id, on, x, y);
            this.labelKey = labelKey;
            this.value = value;
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            String v = value.get();
            if (v == null || v.isEmpty()) return;
            out.add(labelKey == null ? new Line(v) : new Line(L(labelKey), v));
        }
    }

    static String ping() {
        var conn = mc().getConnection();
        if (conn == null || mc().player == null) return "0 ms";
        PlayerInfo info = conn.getPlayerInfo(mc().player.getUUID());
        return (info != null ? info.getLatency() : 0) + " ms";
    }

    /** Koordinaten: "X Y Z" und darunter Himmelsrichtung. */
    static class Coords extends HudElement {
        Coords() {
            super("coords", false, 0.005f, 0.30f);
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            LocalPlayer p = mc().player;
            if (p == null) {
                out.add(new Line("XYZ", "0 64 0"));
                return;
            }
            BlockPos pos = p.blockPosition();
            out.add(new Line("XYZ", pos.getX() + " " + pos.getY() + " " + pos.getZ()));
            Direction d = p.getDirection();
            String axis = switch (d) {
                case NORTH -> "-Z";
                case SOUTH -> "+Z";
                case EAST -> "+X";
                case WEST -> "-X";
                default -> "";
            };
            out.add(new Line(L("blitziessentials.hud.dir." + d.getName()), axis));
        }
    }

    // ===================== Keystrokes =====================

    static class Keystrokes extends HudElement {
        private static final int K = 18, KG = 2;

        Keystrokes() {
            super("keystrokes", false, 0.995f, 0.62f);
        }

        @Override
        public String[] modes() {
            return new String[]{"PLAIN", "CPS"};
        }

        @Override
        public boolean ownBackground() {
            return true;
        }

        @Override
        protected void lines(HudConfig.ElementSettings s, boolean preview, List<Line> out) {
            out.add(KEYS);
        }

        private static final Line KEYS = new Line("");

        @Override
        public void measure(HudConfig.ElementSettings s, List<Line> lines, int[] out) {
            out[0] = K * 3 + KG * 2;
            out[1] = K * 3 + KG * 3 + 10;
        }

        @Override
        public void draw(GuiGraphics g, HudConfig.ElementSettings s, List<Line> lines, int w, float alpha) {
            var o = mc().options;
            boolean cps = "CPS".equals(s.mode);
            key(g, s, K + KG, 0, K, K, "W", o.keyUp.isDown(), alpha);
            key(g, s, 0, K + KG, K, K, "A", o.keyLeft.isDown(), alpha);
            key(g, s, K + KG, K + KG, K, K, "S", o.keyDown.isDown(), alpha);
            key(g, s, 2 * (K + KG), K + KG, K, K, "D", o.keyRight.isDown(), alpha);
            int my = 2 * (K + KG);
            int half = (K * 3 + KG * 2 - KG) / 2;
            key(g, s, 0, my, half, K, cps ? String.valueOf(CpsTracker.left()) : "LMB", o.keyAttack.isDown(), alpha);
            key(g, s, half + KG, my, half, K, cps ? String.valueOf(CpsTracker.right()) : "RMB", o.keyUse.isDown(), alpha);
            key(g, s, 0, my + K + KG, K * 3 + KG * 2, 10, "", o.keyJump.isDown(), alpha);
        }

        private void key(GuiGraphics g, HudConfig.ElementSettings s, int x, int y, int w, int h, String label, boolean down, float alpha) {
            Font font = mc().font;
            int bg = down ? RenderUtil.withAlpha(Theme.ACCENT, 0.85f * alpha)
                    : s.background ? RenderUtil.withAlpha((Theme.HUD_BG & 0xFFFFFF) | 0xFF000000, s.bgAlpha * alpha) : 0;
            RenderUtil.roundedRect(g, x, y, w, h, Theme.RADIUS, bg);
            if (label.isEmpty()) { // Leertaste: kurze Linie
                g.fill(x + w / 2 - 8, y + h / 2, x + w / 2 + 8, y + h / 2 + 1, RenderUtil.withAlpha(down ? Theme.TEXT_ON_ACCENT : Theme.HUD_LABEL, alpha));
                return;
            }
            int c = down ? Theme.TEXT_ON_ACCENT : Theme.HUD_VALUE;
            g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, RenderUtil.withAlpha(c, alpha), s.shadow && !down);
        }
    }

    // ===================== Liste aller Elemente =====================

    private static final long SESSION_START = System.currentTimeMillis();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    public static final List<HudElement> ALL = List.of(
            new Value("fps", true, 0.005f, 0.01f, "blitziessentials.hud.label.fps", () -> String.valueOf(mc().getFps())),
            new Value("ping", true, 0.005f, 0.075f, "blitziessentials.hud.label.ping", HudElements::ping),
            new Value("cps", false, 0.005f, 0.14f, "blitziessentials.hud.label.cps", () -> CpsTracker.left() + " | " + CpsTracker.right()),
            new Coords(),
            new Value("speed", false, 0.005f, 0.205f, "blitziessentials.hud.label.speed", () -> String.format(Locale.ROOT, "%.1f", SpeedTracker.speed())),
            new Armor(),
            new HeldItem(),
            new Counter("totems", Items.TOTEM_OF_UNDYING, null, true, 0.995f, 0.40f),
            new Counter("crystals", Items.END_CRYSTAL, null, false, 0.995f, 0.465f),
            new Counter("pearls", Items.ENDER_PEARL, null, false, 0.995f, 0.53f),
            new Counter("gapples", Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, false, 0.995f, 0.595f),
            new Counter("obsidian", Items.OBSIDIAN, null, false, 0.94f, 0.40f),
            new Counter("anchors", Items.RESPAWN_ANCHOR, null, false, 0.94f, 0.465f),
            new Counter("glowstone", Items.GLOWSTONE, null, false, 0.94f, 0.53f),
            new Potions(),
            new Keystrokes(),
            new Value("clock", false, 0.5f, 0.01f, null, () -> LocalTime.now().format(CLOCK)),
            new Value("session", false, 0.5f, 0.075f, "blitziessentials.hud.label.session", () -> {
                long s = (System.currentTimeMillis() - SESSION_START) / 1000;
                return s / 3600 + ":" + String.format(Locale.ROOT, "%02d:%02d", (s / 60) % 60, s % 60);
            }),
            new Value("server", false, 0.5f, 0.14f, null, () -> {
                var server = mc().getCurrentServer();
                return server != null ? server.ip : L("blitziessentials.hud.singleplayer");
            })
    );

    public static HudElement byId(String id) {
        for (HudElement e : ALL) if (e.id().equals(id)) return e;
        return null;
    }

    /** Index eines Elements in {@link #ALL} (für den Zustand im Renderer). */
    public static int indexOf(HudElement e) {
        return ALL.indexOf(e);
    }

    /** Geschwindigkeit in Blöcken pro Sekunde (waagerecht). */
    static final class SpeedTracker {
        private static double lastX, lastZ;
        private static float speed;

        static void tick() {
            LocalPlayer p = mc().player;
            if (p == null) return;
            double dx = p.getX() - lastX, dz = p.getZ() - lastZ;
            float now = (float) Math.sqrt(dx * dx + dz * dz) * 20f;
            speed = now > 100 ? 0 : Mth.lerp(0.5f, speed, now); // Teleport ignorieren, leicht glätten
            lastX = p.getX();
            lastZ = p.getZ();
        }

        static float speed() {
            return speed;
        }
    }
}
