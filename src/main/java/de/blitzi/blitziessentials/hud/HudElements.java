package de.blitzi.blitziessentials.hud;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Alle HUD-Elemente. Neue Elemente einfach unten in {@link #ALL} eintragen. */
public final class HudElements {
    private HudElements() {}

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    private static String tr(String key, Object... args) {
        return Component.translatable(key, args).getString();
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

        Counter(String id, Item item, Item alt, boolean on, float x, float y) {
            super(id, on, x, y);
            this.item = item;
            this.alt = alt;
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            int n = count(item) + (alt != null ? count(alt) : 0);
            if (n == 0 && !preview) return List.of();
            return List.of(new Line(new ItemStack(item), String.valueOf(n), n == 0 ? 0xFF5555 : -1));
        }
    }

    // ===================== Rüstung =====================

    static class Armor extends HudElement {
        Armor() {
            super("armor", true, 0.01f, 0.55f);
        }

        @Override
        public String[] modes() {
            return new String[]{"NUMBER", "BAR"};
        }

        private List<ItemStack> pieces(boolean preview) {
            List<ItemStack> l = new ArrayList<>();
            LocalPlayer p = mc().player;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack s = p != null ? p.getItemBySlot(slot) : ItemStack.EMPTY;
                if (!s.isEmpty()) l.add(s);
            }
            if (l.isEmpty() && preview) {
                l = List.of(new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
                        new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS));
            }
            return l;
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            List<Line> out = new ArrayList<>();
            for (ItemStack st : pieces(preview)) {
                if (!st.isDamageableItem()) {
                    out.add(new Line(st, "", -1));
                    continue;
                }
                int left = st.getMaxDamage() - st.getDamageValue();
                float f = (float) left / st.getMaxDamage();
                String text = s.mode.equals("BAR") ? "          " : String.valueOf(left);
                out.add(new Line(st, text, conditionColor(f)));
            }
            return out;
        }

        @Override
        public void draw(GuiGraphics g, HudConfig.ElementSettings s, int w, boolean preview) {
            super.draw(g, s, w, preview);
            if (!s.mode.equals("BAR")) return;
            // Balken statt Zahlen
            int y = PAD;
            for (ItemStack st : pieces(preview)) {
                if (st.isDamageableItem()) {
                    float f = 1f - (float) st.getDamageValue() / st.getMaxDamage();
                    int bx = s.align.equals("RIGHT") ? PAD : PAD + 18, bw = w - PAD * 2 - 18;
                    g.fill(bx, y + 6, bx + bw, y + 10, 0xFF202020);
                    g.fill(bx, y + 6, bx + (int) (bw * f), y + 10, 0xFF000000 | conditionColor(f));
                }
                y += 17;
            }
        }
    }

    // ===================== Item in der Hand =====================

    static class HeldItem extends HudElement {
        HeldItem() {
            super("held_item", false, 0.5f, 0.74f);
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            LocalPlayer p = mc().player;
            ItemStack st = p != null ? p.getMainHandItem() : ItemStack.EMPTY;
            if (st.isEmpty()) {
                if (!preview) return List.of();
                st = new ItemStack(Items.NETHERITE_SWORD);
            }
            if (!st.isDamageableItem()) return List.of(new Line(st, st.getHoverName().getString(), -1));
            int left = st.getMaxDamage() - st.getDamageValue();
            return List.of(new Line(st, left + "/" + st.getMaxDamage(), conditionColor((float) left / st.getMaxDamage())));
        }
    }

    // ===================== Trank-Effekte =====================

    static class Potions extends HudElement {
        Potions() {
            super("potions", true, 0.99f, 0.01f);
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            LocalPlayer p = mc().player;
            List<Line> out = new ArrayList<>();
            if (p != null) {
                for (MobEffectInstance e : p.getActiveEffects()) {
                    String time = e.isInfiniteDuration() ? "∞" : formatTicks(e.getDuration());
                    String lvl = e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "";
                    int color = e.getDuration() < 200 && !e.isInfiniteDuration() ? 0xFF5555 : -1;
                    out.add(new Line(null, Component.translatable(e.getDescriptionId()).getString() + lvl + "  " + time, color));
                }
            }
            if (out.isEmpty() && preview) {
                out.add(new Line(tr("effect.minecraft.strength") + " 2  1:30"));
                out.add(new Line(tr("effect.minecraft.speed") + " 2  2:45"));
            }
            return out;
        }

        private static String formatTicks(int ticks) {
            int sec = ticks / 20;
            return sec / 60 + ":" + String.format(Locale.ROOT, "%02d", sec % 60);
        }
    }

    // ===================== Einfache Text-Elemente =====================

    static class Text extends HudElement {
        private final java.util.function.Supplier<String> text;

        Text(String id, boolean on, float x, float y, java.util.function.Supplier<String> text) {
            super(id, on, x, y);
            this.text = text;
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            String t = text.get();
            return t == null || t.isEmpty() ? List.of() : List.of(new Line(t));
        }
    }

    static String ping() {
        var conn = mc().getConnection();
        if (conn == null || mc().player == null) return tr("blitziessentials.hud.ping", "0");
        PlayerInfo info = conn.getPlayerInfo(mc().player.getUUID());
        return tr("blitziessentials.hud.ping", info != null ? info.getLatency() : 0);
    }

    static String coords() {
        LocalPlayer p = mc().player;
        if (p == null) return "X 0  Y 64  Z 0";
        BlockPos pos = p.blockPosition();
        Direction d = p.getDirection();
        String axis = switch (d) {
            case NORTH -> "-Z";
            case SOUTH -> "+Z";
            case EAST -> "+X";
            case WEST -> "-X";
            default -> "";
        };
        String biome = mc().level != null ? mc().level.getBiome(pos).unwrapKey()
                .map(k -> Component.translatable("biome." + k.identifier().getNamespace() + "." + k.identifier().getPath()).getString()).orElse("") : "";
        return "X " + pos.getX() + "  Y " + pos.getY() + "  Z " + pos.getZ() + "\n"
                + tr("blitziessentials.hud.dir." + d.getName()) + " (" + axis + ")  " + biome;
    }

    /** Text mit mehreren Zeilen ("\n"). */
    static class MultiText extends HudElement {
        private final java.util.function.Supplier<String> text;

        MultiText(String id, boolean on, float x, float y, java.util.function.Supplier<String> text) {
            super(id, on, x, y);
            this.text = text;
        }

        @Override
        protected List<Line> lines(HudConfig.ElementSettings s, boolean preview) {
            List<Line> l = new ArrayList<>();
            for (String t : text.get().split("\n")) l.add(new Line(t));
            return l;
        }
    }

    // ===================== Keystrokes =====================

    static class Keystrokes extends HudElement {
        private static final int K = 18, GAP = 2;

        Keystrokes() {
            super("keystrokes", true, 0.99f, 0.99f);
        }

        @Override
        public int[] measure(HudConfig.ElementSettings s, boolean preview) {
            return new int[]{K * 3 + GAP * 2 + PAD * 2, K * 3 + GAP * 3 + 12 + PAD * 2};
        }

        @Override
        public void draw(GuiGraphics g, HudConfig.ElementSettings s, int w, boolean preview) {
            var o = mc().options;
            int x0 = PAD, y0 = PAD;
            key(g, s, x0 + K + GAP, y0, K, K, "W", o.keyUp.isDown());
            key(g, s, x0, y0 + K + GAP, K, K, "A", o.keyLeft.isDown());
            key(g, s, x0 + K + GAP, y0 + K + GAP, K, K, "S", o.keyDown.isDown());
            key(g, s, x0 + 2 * (K + GAP), y0 + K + GAP, K, K, "D", o.keyRight.isDown());
            int my = y0 + 2 * (K + GAP);
            int half = (K * 3 + GAP * 2 - GAP) / 2;
            key(g, s, x0, my, half, K, "LMB " + CpsTracker.left(), o.keyAttack.isDown());
            key(g, s, x0 + half + GAP, my, half, K, "RMB " + CpsTracker.right(), o.keyUse.isDown());
            key(g, s, x0, my + K + GAP, K * 3 + GAP * 2, 12, "▬▬", o.keyJump.isDown());
        }

        private void key(GuiGraphics g, HudConfig.ElementSettings s, int x, int y, int w, int h, String label, boolean down) {
            Font font = mc().font;
            g.fill(x, y, x + w, y + h, down ? 0xC0FFFFFF : ((int) (Math.max(0.25f, s.bgAlpha) * 255) << 24));
            int c = down ? 0xFF000000 : 0xFF000000 | s.color;
            String t = font.width(label) > w - 2 ? label.split(" ")[0] : label;
            g.drawString(font, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2, c, s.shadow && !down);
        }
    }

    // ===================== Liste aller Elemente =====================

    private static final long SESSION_START = System.currentTimeMillis();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    public static final List<HudElement> ALL = List.of(
            new Armor(),
            new HeldItem(),
            new Counter("totems", Items.TOTEM_OF_UNDYING, null, true, 0.99f, 0.30f),
            new Counter("crystals", Items.END_CRYSTAL, null, true, 0.99f, 0.41f),
            new Counter("pearls", Items.ENDER_PEARL, null, true, 0.99f, 0.52f),
            new Counter("gapples", Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, true, 0.99f, 0.63f),
            new Counter("obsidian", Items.OBSIDIAN, null, false, 0.90f, 0.30f),
            new Counter("anchors", Items.RESPAWN_ANCHOR, null, false, 0.90f, 0.41f),
            new Counter("glowstone", Items.GLOWSTONE, null, false, 0.90f, 0.52f),
            new Potions(),
            new Text("fps", true, 0.01f, 0.01f, () -> mc().getFps() + " FPS"),
            new Text("ping", true, 0.01f, 0.085f, HudElements::ping),
            new Text("cps", true, 0.01f, 0.16f, () -> CpsTracker.left() + " | " + CpsTracker.right() + " CPS"),
            new MultiText("coords", false, 0.01f, 0.235f, HudElements::coords),
            new Text("clock", false, 0.5f, 0.01f, () -> LocalTime.now().format(CLOCK)),
            new Text("session", false, 0.5f, 0.085f, () -> {
                long s = (System.currentTimeMillis() - SESSION_START) / 1000;
                return tr("blitziessentials.hud.session", s / 3600 + ":" + String.format(Locale.ROOT, "%02d:%02d", (s / 60) % 60, s % 60));
            }),
            new Text("speed", false, 0.01f, 0.36f, () -> String.format(Locale.ROOT, "%.2f m/s", SpeedTracker.speed())),
            new Keystrokes(),
            new Text("server", false, 0.5f, 0.16f, () -> {
                var server = mc().getCurrentServer();
                return server != null ? server.ip : tr("blitziessentials.hud.singleplayer");
            })
    );

    public static HudElement byId(String id) {
        for (HudElement e : ALL) if (e.id().equals(id)) return e;
        return null;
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
