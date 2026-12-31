package de.blitzi.blitziessentials.nametag;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.lang.BlitziLang;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Die 50 Namensschild-Stile: einfarbig, Farbverlauf, animiert und mit Verzierung.
 * build() baut daraus den fertigen Text (ein Buchstabe = eine Farbe).
 */
public final class NametagStyles {
    private NametagStyles() {}

    /** Art der Animation. */
    public enum Anim { NONE, RAINBOW, RAINBOW_SLOW, SHINE, PULSE, FLICKER }

    /**
     * Ein Stil.
     * @param colors eine Farbe = einfarbig, mehrere = Verlauf
     * @param deco   Zeichen links und rechts vom Namen ("" = keins)
     */
    public record NStyle(String id, String de, String en, int[] colors, Anim anim, String deco, int decoColor) {
        public String title() {
            return BlitziLang.code().startsWith("de") ? de : en;
        }
    }

    /** Farbe des Blitzes neben dem Namen. */
    public static final int BOLT_COLOR = 0xFFD21A;
    public static final String BOLT = "⚡";

    private static NStyle s(String id, String de, String en, int... c) {
        return new NStyle(id, de, en, c, Anim.NONE, "", 0);
    }

    private static NStyle a(String id, String de, String en, Anim anim, int... c) {
        return new NStyle(id, de, en, c, anim, "", 0);
    }

    private static NStyle d(String id, String de, String en, String deco, int decoColor, int... c) {
        return new NStyle(id, de, en, c, Anim.NONE, deco, decoColor);
    }

    public static final List<NStyle> ALL = List.of(
            // ---- einfarbig (12) ----
            s("white", "Weiß", "White", 0xFFFFFF),
            s("gold", "Gold", "Gold", 0xFFAA00),
            s("yellow", "Gelb", "Yellow", 0xFFFF55),
            s("red", "Rot", "Red", 0xFF5555),
            s("dark_red", "Dunkelrot", "Dark red", 0xAA0000),
            s("green", "Grün", "Green", 0x55FF55),
            s("dark_green", "Dunkelgrün", "Dark green", 0x00AA00),
            s("aqua", "Türkis", "Aqua", 0x55FFFF),
            s("blue", "Blau", "Blue", 0x5555FF),
            s("sky", "Himmelblau", "Sky blue", 0x4DA3FF),
            s("pink", "Pink", "Pink", 0xFF55FF),
            s("purple", "Lila", "Purple", 0xAA00AA),
            // ---- Farbverlauf (24) ----
            s("blitz", "Blitz", "Lightning", 0xFFE14D, 0xFF9A00),
            s("sunset", "Sonnenuntergang", "Sunset", 0xFF5E62, 0xFF9966),
            s("ocean", "Ozean", "Ocean", 0x00C6FF, 0x0072FF),
            s("fire", "Feuer", "Fire", 0xFF2A00, 0xFFD200),
            s("ice", "Eis", "Ice", 0xE0F7FF, 0x6EC6FF),
            s("lava", "Lava", "Lava", 0xFF6A00, 0xB30000),
            s("toxic", "Giftig", "Toxic", 0xB6FF00, 0x00C853),
            s("galaxy", "Galaxie", "Galaxy", 0xB35CFF, 0x4A00E0),
            s("cotton", "Zuckerwatte", "Cotton candy", 0xFF9AC8, 0xA1C4FD),
            s("peach", "Pfirsich", "Peach", 0xFFD3A5, 0xFD6585),
            s("emerald", "Smaragd", "Emerald", 0x00F260, 0x0575E6),
            s("aurora", "Nordlicht", "Aurora", 0x00FFA3, 0x7A5CFF),
            s("sakura", "Kirschblüte", "Cherry blossom", 0xFFD1DC, 0xFF69B4),
            s("night", "Mitternacht", "Midnight", 0x8E9EAB, 0x3A4A6B),
            s("neon", "Neon", "Neon", 0xFF00CC, 0x3333FF),
            s("royal", "Königlich", "Royal", 0xFFE08A, 0xFFFFFF),
            s("blood", "Blut", "Blood", 0xFF3B3B, 0x6B0000),
            s("mint", "Minze", "Mint", 0xB8FFE0, 0x2ED8A3),
            s("lavender", "Lavendel", "Lavender", 0xE6CCFF, 0x9F7AEA),
            s("desert", "Wüste", "Desert", 0xFFE29F, 0xD98C4A),
            s("diamond", "Diamant", "Diamond", 0xD8FBFF, 0x4EE2EC),
            s("netherite", "Netherit", "Netherite", 0x9C8F8F, 0x4A4242),
            s("amethyst", "Amethyst", "Amethyst", 0xD9A9FF, 0x8A4FD8),
            s("xmas", "Weihnachten", "Christmas", 0xFF3B3B, 0xFFFFFF, 0x2ECC71),
            // ---- animiert (6) ----
            a("rainbow", "Regenbogen", "Rainbow", Anim.RAINBOW, 0xFFFFFF),
            a("rainbow_slow", "Regenbogen langsam", "Slow rainbow", Anim.RAINBOW_SLOW, 0xFFFFFF),
            a("shine_gold", "Gold-Glanz", "Gold shine", Anim.SHINE, 0xFFAA00),
            a("shine_ice", "Eis-Glanz", "Ice shine", Anim.SHINE, 0x4DA3FF),
            a("pulse_neon", "Neon-Puls", "Neon pulse", Anim.PULSE, 0xFF00CC, 0x00E5FF),
            a("flicker_fire", "Flackerndes Feuer", "Flickering fire", Anim.FLICKER, 0xFF4500, 0xFFD200),
            // ---- mit Verzierung (8) ----
            d("star", "Stern", "Star", "★", 0xFFD21A, 0xFFFFFF),
            d("sparkle", "Funkeln", "Sparkle", "✦", 0x9FE8FF, 0xE0F7FF, 0x6EC6FF),
            d("snow", "Schnee", "Snow", "❄", 0xBFEFFF, 0xFFFFFF, 0xA8DCFF),
            d("heart", "Herz", "Heart", "♥", 0xFF4F8B, 0xFFB7C5, 0xFF69B4),
            d("skull", "Totenkopf", "Skull", "☠", 0xD0D0D0, 0xB0B0B0, 0x555555),
            d("sword", "Schwert", "Sword", "⚔", 0xC0C0C0, 0xFF5555, 0xAA0000),
            d("crown", "Krone", "Crown", "♛", 0xFFD21A, 0xFFE08A, 0xFFAA00),
            d("flower", "Blume", "Flower", "✿", 0xFF9AC8, 0xFFD1DC, 0xC77DFF));

    @Nullable
    public static NStyle byId(String id) {
        for (NStyle st : ALL) if (st.id().equals(id)) return st;
        return null;
    }

    /** Zeichen, die man im Design-Menü neben den Namen setzen kann. */
    public static final List<String> SYMBOLS = List.of("style", "", "★", "✦", "❄", "♥", "☠", "⚔", "♛", "✿", "☀", "☾",
            "♦", "♠", "♣", "✚", "✪", "☯", "♪", "➤", "✔", "⚡", "☄", "✧", "❀", "⚜", "♞", "☘");

    /** Zeichen, das gerade benutzt wird (Einstellung oder das des Stils). */
    public static String symbolFor(NStyle st) {
        String s = BlitziConfig.get().nametag.symbol;
        return "style".equals(s) ? st.deco() : s;
    }

    /** Baut den fertigen Namen mit Farben, Zeichen, Schrift und (falls an) dem Blitz. */
    public static Component build(String name, NStyle st) {
        BlitziConfig.Nametag c = BlitziConfig.get().nametag;
        MutableComponent out = Component.empty();
        boolean boltL = c.bolt == BlitziConfig.Nametag.Bolt.LEFT || c.bolt == BlitziConfig.Nametag.Bolt.BOTH;
        boolean boltR = c.bolt == BlitziConfig.Nametag.Bolt.RIGHT || c.bolt == BlitziConfig.Nametag.Bolt.BOTH;
        String sym = symbolFor(st);
        int symColor = c.symbolColor >= 0 ? c.symbolColor : (st.decoColor() != 0 ? st.decoColor() : st.colors()[0]);
        boolean symL = !sym.isEmpty() && c.symbolSide != BlitziConfig.Nametag.Side.RIGHT;
        boolean symR = !sym.isEmpty() && c.symbolSide != BlitziConfig.Nametag.Side.LEFT;
        if (boltL) out.append(plain(BOLT + " ", BOLT_COLOR));
        if (symL) out.append(plain(sym + " ", symColor));
        long t = System.currentTimeMillis();
        int n = name.length();
        Style base = Style.EMPTY.withBold(c.bold).withItalic(c.italic).withUnderlined(c.underline);
        for (int i = 0; i < n; i++) {
            float p = n <= 1 ? 0f : i / (float) (n - 1);
            out.append(Component.literal(String.valueOf(name.charAt(i))).withStyle(base.withColor(TextColor.fromRgb(colorAt(st, p, i, t) & 0xFFFFFF))));
        }
        if (symR) out.append(plain(" " + sym, symColor));
        if (boltR) out.append(plain(" " + BOLT, BOLT_COLOR));
        return out;
    }

    private static Component plain(String text, int rgb) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb & 0xFFFFFF)));
    }

    /** Farbe eines Buchstabens an Stelle p (0..1) zur Zeit t. */
    private static int colorAt(NStyle st, float p, int i, long t) {
        int[] c = st.colors();
        return switch (st.anim()) {
            case RAINBOW -> hsv((i * 0.07f + (t % 1500) / 1500f) % 1f);
            case RAINBOW_SLOW -> hsv((i * 0.04f + (t % 5000) / 5000f) % 1f);
            case SHINE -> {
                // heller Glanz läuft über den Namen
                float pos = (t % 2200) / 1400f - 0.2f;
                float k = Math.max(0f, 1f - Math.abs(p - pos) * 5f);
                yield lerp(c[0], 0xFFFFFF, k * 0.85f);
            }
            case PULSE -> lerp(c[0], c[1], 0.5f + 0.5f * (float) Math.sin(t / 400.0 + p * 2));
            case FLICKER -> lerp(c[0], c[1], 0.5f + 0.5f * (float) Math.sin(t / 90.0 + i * 1.7));
            case NONE -> gradient(c, p);
        };
    }

    private static int gradient(int[] c, float p) {
        if (c.length == 1) return c[0];
        float f = p * (c.length - 1);
        int k = Math.min(c.length - 2, (int) f);
        return lerp(c[k], c[k + 1], f - k);
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int hsv(float h) {
        return java.awt.Color.HSBtoRGB(h, 0.75f, 1f) & 0xFFFFFF;
    }
}
