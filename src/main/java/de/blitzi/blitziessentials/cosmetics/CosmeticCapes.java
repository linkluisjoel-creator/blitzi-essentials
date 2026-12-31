package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 60 Capes: 10×16 Pixel große Umhänge mit Rand, Verlauf und Motiv. Jedes Pixel ist ein Würfel,
 * Motiv und Rand stehen minimal vor (echtes Relief). Physik wie beim Vanilla-Umhang.
 * Modell-Ursprung = oben in der Mitte am Rücken, Umhang hängt nach unten (+y), Außenseite = +z.
 */
public final class CosmeticCapes {
    private CosmeticCapes() {}

    private static final int W = 10, H = 16;
    private static final float CELL = 1f, D = 0.7f;

    /** Muster des Hintergrunds. */
    private enum Bg { SOLID, GRADIENT, STRIPES_H, STRIPES_V, DIAGONAL, CHECKER, GALAXY, SPLIT, FLAG3H, FLAG3V }

    private record Spec(String id, String de, String en, Rarity rarity, Item icon, int c1, int c2, int c3,
                        Bg bg, String[] motif, boolean glowTrim, String fx) {}

    public static final List<Wearable> ALL = build();

    private static List<Wearable> build() {
        List<Spec> s = new ArrayList<>();
        // ---- Motiv-Capes (12 Motive × 3 Farben) ----
        Object[][] motifs = {
                {"bolt", "Blitz", "Lightning", Pix.BOLT, Items.LIGHTNING_ROD},
                {"heart", "Herz", "Heart", Pix.HEART, Items.RED_DYE},
                {"star", "Stern", "Star", Pix.STAR, Items.NETHER_STAR},
                {"skull", "Totenkopf", "Skull", Pix.SKULL, Items.SKELETON_SKULL},
                {"crown", "Krone", "Crown", Pix.CROWN, Items.GOLD_INGOT},
                {"flame", "Flamme", "Flame", Pix.FLAME, Items.BLAZE_POWDER},
                {"diamond", "Diamant", "Diamond", Pix.DIAMOND, Items.DIAMOND},
                {"moon", "Mond", "Moon", Pix.MOON, Items.CLOCK},
                {"sword", "Schwert", "Sword", Pix.SWORD, Items.IRON_SWORD},
                {"paw", "Pfote", "Paw", Pix.PAW, Items.BONE},
                {"tree", "Tanne", "Pine", Pix.TREE, Items.SPRUCE_SAPLING},
                {"letter", "Buchstabe B", "Letter B", Pix.LETTER_B, Items.BOOK}};
        int[][] schemes = {
                {0x1B1E2B, 0xFFC21A, 0x2E3350},   // Nacht + Gold
                {0xB01E2E, 0xFFFFFF, 0x6E0F19},   // Rot + Weiß
                {0x1F6FD1, 0xFFFFFF, 0x0F3F80}};  // Blau + Weiß
        String[][] schemeNames = {{"Nacht", "Night"}, {"Rot", "Red"}, {"Blau", "Blue"}};
        Rarity[] mr = {Rarity.RARE, Rarity.COMMON, Rarity.COMMON};
        for (Object[] m : motifs) {
            for (int k = 0; k < schemes.length; k++) {
                int[] c = schemes[k];
                boolean special = m[0].equals("bolt") || m[0].equals("crown") || m[0].equals("diamond");
                s.add(new Spec("cape_" + m[0] + "_" + k, m[1] + "-Cape " + schemeNames[k][0], m[2] + " Cape " + schemeNames[k][1],
                        special && k == 0 ? Rarity.EPIC : mr[k], (Item) m[4], c[0], c[1], c[2],
                        k == 0 ? Bg.GRADIENT : Bg.SOLID, (String[]) m[3], special && k == 0, special && k == 0 ? "glint" : ""));
            }
        }
        // ---- Muster-Capes ----
        add(s, "cape_gradient_sunset", "Sonnenuntergang", "Sunset", Rarity.RARE, Items.ORANGE_DYE, 0xFF7A1A, 0x8A1BB8, 0, Bg.GRADIENT);
        add(s, "cape_gradient_ocean", "Ozean", "Ocean", Rarity.RARE, Items.HEART_OF_THE_SEA, 0x13B5C9, 0x0B2A6E, 0, Bg.GRADIENT);
        add(s, "cape_gradient_toxic", "Gift", "Toxic", Rarity.RARE, Items.SLIME_BALL, 0x9BFF2E, 0x0F3D16, 0, Bg.GRADIENT);
        add(s, "cape_gradient_candy", "Zuckerwatte", "Cotton Candy", Rarity.RARE, Items.PINK_DYE, 0xFF8FC8, 0x7FD8FF, 0, Bg.GRADIENT);
        add(s, "cape_stripes_bee", "Biene", "Bee", Rarity.COMMON, Items.HONEYCOMB, 0xFFC21A, 0x1B1B1B, 0, Bg.STRIPES_H);
        add(s, "cape_stripes_candy", "Zuckerstange", "Candy Cane", Rarity.COMMON, Items.RED_DYE, 0xFFFFFF, 0xD42A2A, 0, Bg.DIAGONAL);
        add(s, "cape_stripes_navy", "Marine", "Navy", Rarity.COMMON, Items.BLUE_DYE, 0xF4F4F4, 0x1B2E6E, 0, Bg.STRIPES_V);
        add(s, "cape_checker_bw", "Zielflagge", "Racing Flag", Rarity.RARE, Items.WHITE_BANNER, 0xFFFFFF, 0x141414, 0, Bg.CHECKER);
        add(s, "cape_checker_pink", "Pink-Schach", "Pink Checker", Rarity.COMMON, Items.PINK_WOOL, 0xFF8FC8, 0xFFE3F1, 0, Bg.CHECKER);
        add(s, "cape_split_yinyang", "Hell & Dunkel", "Light & Dark", Rarity.RARE, Items.ENDER_EYE, 0xF4F4F4, 0x141414, 0, Bg.SPLIT);
        add(s, "cape_galaxy", "Galaxie", "Galaxy", Rarity.LEGENDARY, Items.END_CRYSTAL, 0x14082E, 0x6B2BD9, 0xFFFFFF, Bg.GALAXY, "stars");
        add(s, "cape_galaxy_aurora", "Nordlicht", "Aurora", Rarity.LEGENDARY, Items.GLOW_INK_SAC, 0x061A24, 0x2EF2A0, 0xB0FFF0, Bg.GALAXY, "stars");
        add(s, "cape_galaxy_nebula", "Nebel", "Nebula", Rarity.LEGENDARY, Items.AMETHYST_CLUSTER, 0x1E0820, 0xFF4FB8, 0xFFD1F0, Bg.GALAXY, "stars");
        // ---- Flaggen ----
        add(s, "cape_flag_de", "Deutschland", "Germany", Rarity.COMMON, Items.BLACK_BANNER, 0x141414, 0xDD0000, 0xFFCE00, Bg.FLAG3H);
        add(s, "cape_flag_at", "Österreich", "Austria", Rarity.COMMON, Items.RED_BANNER, 0xC8102E, 0xFFFFFF, 0xC8102E, Bg.FLAG3H);
        add(s, "cape_flag_fr", "Frankreich", "France", Rarity.COMMON, Items.BLUE_BANNER, 0x0055A4, 0xFFFFFF, 0xEF4135, Bg.FLAG3V);
        add(s, "cape_flag_it", "Italien", "Italy", Rarity.COMMON, Items.GREEN_BANNER, 0x009246, 0xFFFFFF, 0xCE2B37, Bg.FLAG3V);
        add(s, "cape_flag_nl", "Niederlande", "Netherlands", Rarity.COMMON, Items.ORANGE_BANNER, 0xAE1C28, 0xFFFFFF, 0x21468B, Bg.FLAG3H);
        add(s, "cape_flag_pride", "Regenbogen", "Rainbow", Rarity.RARE, Items.PRISMARINE_CRYSTALS, 0xE40303, 0xFF8C00, 0x732982, Bg.STRIPES_H);
        // ---- Einfarbig edel ----
        add(s, "cape_royal", "Königlich", "Royal", Rarity.EPIC, Items.GOLDEN_HELMET, 0x5B1A8F, 0xFFC21A, 0, Bg.SOLID, "", true);
        add(s, "cape_vampire", "Vampir", "Vampire", Rarity.EPIC, Items.REDSTONE, 0x141414, 0xB01E2E, 0, Bg.SOLID, "", true);
        add(s, "cape_knight", "Ritter", "Knight", Rarity.RARE, Items.IRON_CHESTPLATE, 0x3A4A8C, 0xC9CED8, 0, Bg.SOLID, "", false);
        add(s, "cape_forest", "Waldläufer", "Ranger", Rarity.COMMON, Items.OAK_LEAVES, 0x2E5A2E, 0x6B4A2B, 0, Bg.SOLID, "", false);
        add(s, "cape_snow", "Schneeflocke", "Snowflake", Rarity.RARE, Items.SNOWBALL, 0xEAF6FF, 0x7FC8FF, 0, Bg.GRADIENT, "snow", false);
        return toWearables(s);
    }

    private static void add(List<Spec> s, String id, String de, String en, Rarity r, Item icon, int c1, int c2, int c3, Bg bg) {
        add(s, id, de, en, r, icon, c1, c2, c3, bg, "", false);
    }

    private static void add(List<Spec> s, String id, String de, String en, Rarity r, Item icon, int c1, int c2, int c3, Bg bg, String fx) {
        add(s, id, de, en, r, icon, c1, c2, c3, bg, fx, false);
    }

    private static void add(List<Spec> s, String id, String de, String en, Rarity r, Item icon, int c1, int c2, int c3, Bg bg, String fx, boolean glowTrim) {
        s.add(new Spec(id, de + (de.endsWith("Cape") ? "" : "-Cape"), en + " Cape", r, icon, c1, c2, c3, bg, null, glowTrim, fx));
    }

    private static List<Wearable> toWearables(List<Spec> specs) {
        List<Wearable> out = new ArrayList<>();
        for (Spec sp : specs)
            out.add(new Wearable(sp.id, Wearable.Slot.CAPE, sp.de, sp.en, sp.rarity, sp.icon, sp.c1, sp.c2,
                    new Pix.Lazy(() -> model(sp)), sp.fx));
        return List.copyOf(out);
    }

    /** Farbe eines Pixels im Hintergrund. */
    private static int bg(Spec s, int x, int y, long seed) {
        float t = y / (H - 1f);
        return switch (s.bg) {
            case SOLID -> VoxelModel.shade(s.c1, 1f - t * 0.18f);
            case GRADIENT -> mix(s.c1, s.c3 != 0 && s.motif != null ? s.c3 : s.c2, t);
            case STRIPES_H -> s.id.contains("pride") ? new int[]{0xE40303, 0xFF8C00, 0xFFED00, 0x008026, 0x004DFF, 0x750787}[Math.min(5, y * 6 / H)]
                    : ((y / 2) % 2 == 0 ? s.c1 : s.c2);
            case STRIPES_V -> ((x / 2) % 2 == 0 ? s.c1 : s.c2);
            case DIAGONAL -> (((x + y) / 2) % 2 == 0 ? s.c1 : s.c2);
            case CHECKER -> (((x / 2) + (y / 2)) % 2 == 0 ? s.c1 : s.c2);
            case SPLIT -> x < W / 2 ? s.c1 : s.c2;
            case FLAG3H -> y < H / 3 ? s.c1 : (y < 2 * H / 3 ? s.c2 : s.c3);
            case FLAG3V -> x < W / 3 + (x == 3 ? 0 : 0) ? s.c1 : (x < 2 * W / 3 + 1 ? s.c2 : s.c3);
            case GALAXY -> {
                // dunkler Grund mit weichen Farbwolken
                double n = Math.sin(x * 0.9 + seed) * Math.cos(y * 0.55 + seed * 0.3) + Math.sin((x + y) * 0.4);
                yield mix(s.c1, s.c2, (float) Math.max(0, Math.min(1, 0.35 + n * 0.3)));
            }
        };
    }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static VoxelModel model(Spec s) {
        VoxelModel.Builder root = VoxelModel.builder();
        VoxelModel.Builder cape = root.group("cape", 0, 0, 2.2f);
        long seed = s.id.hashCode();
        java.util.Random rnd = new java.util.Random(seed);
        // Grund: Zeile für Zeile, gleiche Farben zusammenfassen
        for (int y = 0; y < H; y++) {
            int x = 0;
            while (x < W) {
                int c = bg(s, x, y, seed);
                int start = x;
                while (x < W && bg(s, x, y, seed) == c) x++;
                cape.c(c, -W / 2f + start * CELL, y * CELL, 0, (x - start) * CELL, CELL, D);
            }
        }
        // Innenseite dunkler (zum Körper hin)
        cape.c(VoxelModel.darken(s.c1, 0.55f), -W / 2f + 0.2f, 0.2f, -0.05f, W - 0.4f, H - 0.4f, 0.06f);
        // Rand (oben Kragen, Seiten, unten Saum)
        int trim = s.motif != null ? s.c2 : VoxelModel.shade(s.bg == Bg.SOLID ? s.c2 : s.c1, s.bg == Bg.SOLID ? 1f : 0.7f);
        boolean trimOn = s.bg == Bg.SOLID || s.bg == Bg.GRADIENT || s.bg == Bg.GALAXY || s.motif != null;
        if (trimOn) {
            cape.any(trim, s.glowTrim, 1f, -W / 2f - 0.1f, -0.1f, D - 0.05f, W + 0.2f, 1.1f, 0.2f);          // Kragen
            cape.any(trim, s.glowTrim, 1f, -W / 2f - 0.1f, H - 0.9f, D - 0.05f, W + 0.2f, 1f, 0.2f);         // Saum
            cape.any(trim, s.glowTrim, 1f, -W / 2f - 0.1f, 1, D - 0.05f, 0.6f, H - 1.9f, 0.2f);
            cape.any(trim, s.glowTrim, 1f, W / 2f - 0.5f, 1, D - 0.05f, 0.6f, H - 1.9f, 0.2f);
        }
        // Spangen am Hals
        cape.c(0xD8B24A, -W / 2f + 0.6f, 0.1f, -0.6f, 1.2f, 1.2f, 0.8f);
        cape.c(0xD8B24A, W / 2f - 1.8f, 0.1f, -0.6f, 1.2f, 1.2f, 0.8f);
        // Motiv in der Mitte (Relief)
        if (s.motif != null) {
            int fg = s.c2, outline = VoxelModel.darken(s.c1, 0.5f);
            Pix.draw(cape, s.motif, -3.5f, 4.5f, D, CELL, 0.25f, (b, ch, x, y, z, w, h, d) -> {
                switch (ch) {
                    case 'X' -> b.c(fg, x, y, z, w, h, d);
                    case 'O' -> b.c(outline, x, y, z, w, h, d);
                    case 'G' -> b.any(VoxelModel.lighten(fg, 0.4f), true, 1f, x, y, z, w, h, d + 0.05f);
                    default -> {
                    }
                }
            });
        }
        // Sterne für Galaxie-Capes (leuchtend)
        if (s.bg == Bg.GALAXY) {
            for (int i = 0; i < 16; i++) {
                float x = -W / 2f + 0.5f + rnd.nextInt(W - 1), y = 1 + rnd.nextInt(H - 2);
                float sz = rnd.nextFloat() < 0.25f ? 0.7f : 0.4f;
                cape.any(s.c3, true, 1f, x, y, D, sz, sz, 0.15f);
            }
        }
        return root.build();
    }
}
