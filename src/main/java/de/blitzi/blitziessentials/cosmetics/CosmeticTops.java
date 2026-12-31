package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 60 Oberteile (Hoodies, Jacken, Pullis, Shirts). Sie liegen als etwas größere Hülle über Körper und Armen.
 * Gruppen: "body" (am Körper), "rarm"/"larm" (breite Arme), "rarm_s"/"larm_s" (schmale Arme, Alex-Skin).
 * Körper = 8×12×4 (x -4..4, y 0..12, z -2..2, vorne = -z). Arme 4 (bzw. 3) breit, y -2..10.
 */
public final class CosmeticTops {
    private CosmeticTops() {}

    private enum Type { HOODIE, ZIP, VARSITY, PUFFER, LEATHER, DENIM, XMAS, KNIT, TEE }

    private record Spec(String id, String de, String en, Rarity r, Type t, int a, int b, int c, String[] motif) {}

    public static final List<Wearable> ALL = build();

    private static final int WHITE = 0xF4F5F7, BLACK = 0x1A1B20, GREY = 0x8A8F99;

    private static List<Wearable> build() {
        List<Spec> s = new ArrayList<>();
        // Hoodies – 10
        hoodie(s, "black", "Schwarz", "Black", BLACK, 0xEDEDED, null, Rarity.COMMON);
        hoodie(s, "grey", "Grau", "Grey", 0x9097A3, WHITE, null, Rarity.COMMON);
        hoodie(s, "white", "Weiß", "White", 0xEEF0F3, 0x9097A3, null, Rarity.COMMON);
        hoodie(s, "red", "Rot", "Red", 0xC8202E, WHITE, null, Rarity.COMMON);
        hoodie(s, "navy", "Marine", "Navy", 0x1F2E5C, WHITE, null, Rarity.COMMON);
        hoodie(s, "pink", "Rosa", "Pink", 0xF5A3C7, WHITE, Pix.HEART, Rarity.RARE);
        hoodie(s, "bolt", "Blitz", "Lightning", 0x1B1E2B, 0xFFC21A, Pix.BOLT, Rarity.EPIC);
        hoodie(s, "skull", "Totenkopf", "Skull", BLACK, 0xEDEDED, Pix.SKULL, Rarity.RARE);
        hoodie(s, "mint", "Mint", "Mint", 0x9FE8C8, WHITE, null, Rarity.COMMON);
        hoodie(s, "flame", "Flamme", "Flame", 0x1A1B20, 0xFF6A1A, Pix.FLAME, Rarity.EPIC);
        // Trainingsjacken – 8
        zip(s, "black_white", "Schwarz/Weiß", "Black/White", BLACK, WHITE, Rarity.COMMON);
        zip(s, "red_white", "Rot/Weiß", "Red/White", 0xC8202E, WHITE, Rarity.COMMON);
        zip(s, "blue_white", "Blau/Weiß", "Blue/White", 0x1F4FC8, WHITE, Rarity.COMMON);
        zip(s, "green_white", "Grün/Weiß", "Green/White", 0x1F7A45, WHITE, Rarity.COMMON);
        zip(s, "white_black", "Weiß/Schwarz", "White/Black", WHITE, BLACK, Rarity.COMMON);
        zip(s, "purple_gold", "Lila/Gold", "Purple/Gold", 0x4B2380, 0xFFC21A, Rarity.RARE);
        zip(s, "retro", "Retro", "Retro", 0x2BB6A8, 0xFF7FB8, Rarity.RARE);
        zip(s, "neon", "Neon", "Neon", 0x1A1B20, 0xC6FF1A, Rarity.RARE);
        // College-Jacken – 8
        varsity(s, "red", "Rot", "Red", 0xA01822, CREAM(), Rarity.RARE);
        varsity(s, "blue", "Blau", "Blue", 0x1B2E6E, CREAM(), Rarity.RARE);
        varsity(s, "green", "Grün", "Green", 0x1F5E3A, CREAM(), Rarity.RARE);
        varsity(s, "black", "Schwarz", "Black", BLACK, CREAM(), Rarity.RARE);
        varsity(s, "purple", "Lila", "Purple", 0x4B2380, 0xFFC21A, Rarity.EPIC);
        varsity(s, "pink", "Pink", "Pink", 0xE8559A, WHITE, Rarity.RARE);
        varsity(s, "brown", "Braun", "Brown", 0x5A3A26, CREAM(), Rarity.RARE);
        varsity(s, "gold", "Gold", "Gold", BLACK, 0xD8A62A, Rarity.LEGENDARY);
        // Daunenjacken – 8
        puffer(s, "black", "Schwarz", "Black", BLACK, Rarity.RARE);
        puffer(s, "red", "Rot", "Red", 0xC8202E, Rarity.RARE);
        puffer(s, "orange", "Orange", "Orange", 0xFF7A1A, Rarity.RARE);
        puffer(s, "silver", "Silber", "Silver", 0xC9CED8, Rarity.EPIC);
        puffer(s, "navy", "Marine", "Navy", 0x1F2E5C, Rarity.RARE);
        puffer(s, "cream", "Creme", "Cream", 0xEFE6D2, Rarity.RARE);
        puffer(s, "green", "Olivgrün", "Olive", 0x56603A, Rarity.RARE);
        puffer(s, "gold", "Gold", "Gold", 0xD8A62A, Rarity.LEGENDARY);
        // Lederjacken – 4
        add(s, "leather_black", "Lederjacke Schwarz", "Leather Jacket Black", Rarity.EPIC, Type.LEATHER, 0x1C1D22, 0x2E3038, 0xC9CED8, null);
        add(s, "leather_brown", "Lederjacke Braun", "Leather Jacket Brown", Rarity.EPIC, Type.LEATHER, 0x5A3420, 0x6E4228, 0xD8B24A, null);
        add(s, "leather_red", "Lederjacke Rot", "Leather Jacket Red", Rarity.EPIC, Type.LEATHER, 0x7A1420, 0x8E1B2E, 0xC9CED8, null);
        add(s, "leather_white", "Lederjacke Weiß", "Leather Jacket White", Rarity.EPIC, Type.LEATHER, 0xE8E8EA, 0xFFFFFF, 0x17181C, null);
        // Jeansjacken – 4
        add(s, "denim_blue", "Jeansjacke", "Denim Jacket", Rarity.RARE, Type.DENIM, 0x3B5F9A, 0x5C80BA, 0xD8A62A, null);
        add(s, "denim_light", "Jeansjacke Hell", "Light Denim", Rarity.RARE, Type.DENIM, 0x7FA3D0, 0x9DBDE3, 0xD8A62A, null);
        add(s, "denim_black", "Jeansjacke Schwarz", "Black Denim", Rarity.RARE, Type.DENIM, 0x2E3038, 0x44474F, 0xBFC4CC, null);
        add(s, "denim_white", "Jeansjacke Weiß", "White Denim", Rarity.RARE, Type.DENIM, 0xE6E8EC, 0xF4F5F7, 0xBFC4CC, null);
        // Weihnachtspullis – 5
        add(s, "xmas_red", "Weihnachtspulli Rot", "Christmas Sweater Red", Rarity.RARE, Type.XMAS, 0xC8202E, WHITE, 0x1F7A45, Pix.TREE);
        add(s, "xmas_green", "Weihnachtspulli Grün", "Christmas Sweater Green", Rarity.RARE, Type.XMAS, 0x1F6B45, WHITE, 0xC8202E, Pix.STAR);
        add(s, "xmas_blue", "Winterpulli Blau", "Winter Sweater Blue", Rarity.RARE, Type.XMAS, 0x1F3F80, WHITE, 0x7FC8FF, Pix.STAR);
        add(s, "xmas_navy", "Rentierpulli", "Reindeer Sweater", Rarity.EPIC, Type.XMAS, 0x14234A, WHITE, 0xC8202E, Pix.HEART);
        add(s, "xmas_cream", "Strickpulli Weihnacht", "Holiday Knit", Rarity.RARE, Type.XMAS, 0xEFE6D2, 0xC8202E, 0x1F6B45, Pix.TREE);
        // Strickpullis/Rollkragen – 5
        add(s, "knit_cream", "Rollkragen Creme", "Turtleneck Cream", Rarity.COMMON, Type.KNIT, 0xEFE6D2, 0, 0, null);
        add(s, "knit_black", "Rollkragen Schwarz", "Turtleneck Black", Rarity.COMMON, Type.KNIT, BLACK, 0, 0, null);
        add(s, "knit_brown", "Strickpulli Braun", "Knit Sweater Brown", Rarity.COMMON, Type.KNIT, 0x8B5A2B, 0, 0, null);
        add(s, "knit_green", "Strickpulli Grün", "Knit Sweater Green", Rarity.COMMON, Type.KNIT, 0x3F6B3A, 0, 0, null);
        add(s, "knit_lilac", "Strickpulli Flieder", "Knit Sweater Lilac", Rarity.COMMON, Type.KNIT, 0xB9A3E3, 0, 0, null);
        // T-Shirts – 8
        tee(s, "white", "Weiß", "White", WHITE, BLACK, null, Rarity.COMMON);
        tee(s, "black", "Schwarz", "Black", BLACK, WHITE, null, Rarity.COMMON);
        tee(s, "bolt", "Blitz", "Lightning", 0x1F4FC8, 0xFFC21A, Pix.BOLT, Rarity.RARE);
        tee(s, "heart", "Herz", "Heart", WHITE, 0xE0283A, Pix.HEART, Rarity.COMMON);
        tee(s, "star", "Stern", "Star", 0x1A1B20, 0xFFC21A, Pix.STAR, Rarity.COMMON);
        tee(s, "diamond", "Diamant", "Diamond", 0x14234A, 0x4DF2FF, Pix.DIAMOND, Rarity.RARE);
        tee(s, "crown", "Krone", "Crown", 0x4B2380, 0xFFC21A, Pix.CROWN, Rarity.RARE);
        tee(s, "paw", "Pfote", "Paw", 0xF5A3C7, WHITE, Pix.PAW, Rarity.COMMON);

        List<Wearable> out = new ArrayList<>();
        for (Spec sp : s) out.add(new Wearable(sp.id, Wearable.Slot.TOP, sp.de, sp.en, sp.r, icon(sp.t), sp.a, sp.b == 0 ? sp.a : sp.b,
                new Pix.Lazy(() -> model(sp)), ""));
        return List.copyOf(out);
    }

    private static int CREAM() {
        return 0xEFE6D2;
    }

    private static Item icon(Type t) {
        return switch (t) {
            case LEATHER -> Items.LEATHER_CHESTPLATE;
            case DENIM -> Items.BLUE_DYE;
            case PUFFER -> Items.WHITE_WOOL;
            case XMAS -> Items.SPRUCE_SAPLING;
            case TEE -> Items.WHITE_BANNER;
            case VARSITY -> Items.BOOK;
            default -> Items.LEATHER_CHESTPLATE;
        };
    }

    private static void hoodie(List<Spec> s, String id, String de, String en, int a, int b, String[] motif, Rarity r) {
        s.add(new Spec("hoodie_" + id, "Hoodie " + de, "Hoodie " + en, r, Type.HOODIE, a, b, VoxelModel.darken(a, 0.82f), motif));
    }

    private static void zip(List<Spec> s, String id, String de, String en, int a, int b, Rarity r) {
        s.add(new Spec("track_" + id, "Trainingsjacke " + de, "Track Jacket " + en, r, Type.ZIP, a, b, 0xC9CED8, null));
    }

    private static void varsity(List<Spec> s, String id, String de, String en, int a, int b, Rarity r) {
        s.add(new Spec("varsity_" + id, "College-Jacke " + de, "Varsity Jacket " + en, r, Type.VARSITY, a, b, a, Pix.LETTER_B));
    }

    private static void puffer(List<Spec> s, String id, String de, String en, int a, Rarity r) {
        s.add(new Spec("puffer_" + id, "Daunenjacke " + de, "Puffer Jacket " + en, r, Type.PUFFER, a, VoxelModel.darken(a, 0.8f), 0x2A2C33, null));
    }

    private static void tee(List<Spec> s, String id, String de, String en, int a, int b, String[] motif, Rarity r) {
        s.add(new Spec("tee_" + id, "T-Shirt " + de, "T-Shirt " + en, r, Type.TEE, a, b, a, motif));
    }

    private static void add(List<Spec> s, String id, String de, String en, Rarity r, Type t, int a, int b, int c, String[] motif) {
        s.add(new Spec(id, de, en, r, t, a, b, c, motif));
    }

    // ============================================================ Modelle

    private static final float E = 0.42f;   // Abstand der Hülle zur Haut

    private static VoxelModel model(Spec s) {
        VoxelModel.Builder root = VoxelModel.builder();
        body(root.group("body", 0, 0, 0), s);
        sleeve(root.group("rarm", 0, 0, 0), s, -1, 4f);
        sleeve(root.group("larm", 0, 0, 0), s, 1, 4f);
        sleeve(root.group("rarm_s", 0, 0, 0), s, -1, 3f);
        sleeve(root.group("larm_s", 0, 0, 0), s, 1, 3f);
        return root.build();
    }

    private static void body(VoxelModel.Builder b, Spec s) {
        float x0 = -4 - E, y0 = -E, z0 = -2 - E, w = 8 + 2 * E, h = 12 + 2 * E, d = 4 + 2 * E;
        float zf = z0 - 0.12f;   // Vorderseite (Details)
        int a = s.a, dark = VoxelModel.darken(a, 0.8f), light = VoxelModel.lighten(a, 0.12f);
        switch (s.t) {
            case PUFFER -> {
                // gesteppte Wülste, abwechselnd dicker
                for (int i = 0; i < 5; i++) {
                    float yy = y0 + i * (h / 5f);
                    b.c(a, x0 - 0.35f, yy + 0.15f, z0 - 0.35f, w + 0.7f, h / 5f - 0.3f, d + 0.7f);
                    b.c(dark, x0 - 0.1f, yy + h / 5f - 0.3f, z0 - 0.1f, w + 0.2f, 0.3f, d + 0.2f);
                }
                b.c(dark, x0 - 0.2f, -1.6f, z0 - 0.2f, w + 0.4f, 1.8f, d + 0.4f);       // hoher Kragen
                b.c(0xC9CED8, -0.2f, -1.2f, zf - 0.4f, 0.4f, h + 0.6f, 0.2f);          // Reißverschluss
                b.c(s.c, -0.9f, -1.6f, zf - 0.5f, 1.8f, 0.5f, 0.3f);
            }
            default -> b.c(a, x0, y0, z0, w, h, d);
        }
        switch (s.t) {
            case HOODIE -> {
                b.c(s.c, x0 - 0.05f, h - 1.6f + y0, z0 - 0.05f, w + 0.1f, 1.6f, d + 0.1f);   // Bund
                b.c(dark, -3f, 7.2f, zf, 6f, 3.2f, 0.2f);                                     // Bauchtasche
                b.c(VoxelModel.darken(a, 0.7f), -3f, 7.2f, zf - 0.02f, 6f, 0.25f, 0.22f);
                b.c(s.b, -1.6f, 0.2f, zf - 0.05f, 0.35f, 3.6f, 0.15f);                        // Kordeln
                b.c(s.b, 1.25f, 0.2f, zf - 0.05f, 0.35f, 3.2f, 0.15f);
                b.c(s.b, -1.75f, 3.6f, zf - 0.08f, 0.65f, 0.6f, 0.2f);
                b.c(s.b, 1.1f, 3.2f, zf - 0.08f, 0.65f, 0.6f, 0.2f);
                // Kapuze hinten (liegt im Nacken)
                b.c(a, -3.8f, -1.4f, 1.4f, 7.6f, 2.0f, 1.9f);
                b.c(dark, -3.2f, -1.0f, 3.1f, 6.4f, 3.4f, 0.5f);
                b.c(VoxelModel.darken(a, 0.6f), -2.6f, -1.0f, 1.2f, 5.2f, 1.0f, 0.3f);
                if (s.motif != null) motif(b, s.motif, s.b, -3.5f, 1.4f, zf, 1f, true);
            }
            case ZIP -> {
                b.c(0xC9CED8, -0.2f, -0.6f, zf - 0.04f, 0.4f, h, 0.2f);                       // Reißverschluss
                b.c(s.c, -0.5f, 0.2f, zf - 0.1f, 1.0f, 0.8f, 0.25f);                          // Zipper
                b.c(a, -3.4f, -1.2f, z0 - 0.2f, 6.8f, 1.4f, d + 0.4f);                        // Stehkragen
                b.c(s.b, -3.4f, -1.25f, z0 - 0.25f, 6.8f, 0.35f, d + 0.5f);
                b.c(s.b, x0 - 0.05f, h - 1.3f + y0, z0 - 0.05f, w + 0.1f, 0.4f, d + 0.1f);
                b.c(dark, x0 - 0.03f, h - 0.9f + y0, z0 - 0.03f, w + 0.06f, 0.9f, d + 0.06f);
                b.c(s.b, 2.0f, 2.0f, zf - 0.02f, 1.0f, 1.0f, 0.15f);                          // kleines Logo-Feld
            }
            case VARSITY -> {
                // Ripp-Bündchen mit Streifen
                rib(b, x0, h - 1.4f + y0, z0, w, 1.4f, d, s.b, a);
                b.c(s.b, -3.2f, -1.0f, z0 - 0.2f, 6.4f, 1.2f, d + 0.4f);
                b.c(a, -3.2f, -0.6f, z0 - 0.25f, 6.4f, 0.3f, d + 0.5f);
                for (int i = 0; i < 5; i++) b.c(0xF4F5F7, -0.35f, 1f + i * 2.1f, zf - 0.05f, 0.7f, 0.7f, 0.2f); // Druckknöpfe
                motif(b, s.motif, s.b, 0.8f, 1.4f, zf, 0.45f, false);
            }
            case LEATHER -> {
                b.c(s.b, -3.6f, -0.6f, zf - 0.05f, 2.4f, 4.4f, 0.2f);                          // Revers
                b.c(s.b, 1.2f, -0.6f, zf - 0.05f, 2.4f, 4.4f, 0.2f);
                for (int i = 0; i < 10; i++) b.c(s.c, -1.6f + i * 0.32f, 1f + i * 1.0f, zf - 0.1f, 0.4f, 1.0f, 0.15f); // Schrägzip
                b.c(0x101114, x0 - 0.05f, 10.6f, z0 - 0.05f, w + 0.1f, 0.9f, d + 0.1f);       // Gürtel
                b.c(s.c, -0.6f, 10.6f, zf - 0.2f, 1.2f, 0.9f, 0.2f);
                b.c(s.c, 1.6f, 7.4f, zf - 0.04f, 1.8f, 0.2f, 0.12f);
                b.c(s.c, -3.4f, 7.4f, zf - 0.04f, 1.8f, 0.2f, 0.12f);
                b.c(VoxelModel.lighten(a, 0.25f), -3.8f, 2f, zf - 0.02f, 0.25f, 7f, 0.1f);    // Glanz
            }
            case DENIM -> {
                b.c(s.b, -3.6f, -0.9f, z0 - 0.2f, 7.2f, 1.3f, d + 0.4f);                       // Kragen
                for (float px : new float[]{-3.2f, 0.8f}) {
                    b.c(s.b, px, 2.0f, zf - 0.05f, 2.4f, 2.0f, 0.15f);                          // Brusttaschen
                    b.c(VoxelModel.darken(a, 0.75f), px, 2.0f, zf - 0.08f, 2.4f, 0.8f, 0.17f);
                    b.c(s.c, px + 1.0f, 2.4f, zf - 0.12f, 0.4f, 0.4f, 0.15f);
                }
                for (int i = 0; i < 5; i++) b.c(s.c, -0.25f, 0.6f + i * 2.2f, zf - 0.1f, 0.5f, 0.5f, 0.15f);    // Knöpfe
                b.c(s.c, -0.05f, -0.2f, zf - 0.03f, 0.1f, h, 0.08f);                           // Naht
                b.c(dark, x0 - 0.04f, 10.6f, z0 - 0.04f, w + 0.08f, 1.0f, d + 0.08f);
            }
            case XMAS -> {
                // Strickmuster-Bänder
                zigzag(b, -4.4f, 1.6f, zf, s.b, s.c);
                zigzag(b, -4.4f, 9.2f, zf, s.b, s.c);
                rib(b, x0, h - 1.2f + y0, z0, w, 1.2f, d, s.b, dark);
                motif(b, s.motif, s.b, -3.5f, 3.4f, zf, 1f, true);
                b.c(dark, -3.2f, -0.8f, z0 - 0.15f, 6.4f, 1.0f, d + 0.3f);
            }
            case KNIT -> {
                for (int i = 0; i < 7; i++) b.c(i % 2 == 0 ? light : dark, -3.6f + i * 1.15f, 0.4f, zf + 0.02f, 0.4f, 10.4f, 0.12f); // Zopfmuster
                b.c(a, -3.0f, -2.4f, -2.6f, 6.0f, 2.8f, 5.2f);                                // Rollkragen
                for (int i = 0; i < 4; i++) b.c(dark, -3.05f, -2.2f + i * 0.7f, -2.65f, 6.1f, 0.2f, 5.3f);
                rib(b, x0, h - 1.2f + y0, z0, w, 1.2f, d, dark, a);
            }
            case TEE -> {
                b.c(VoxelModel.darken(a, 0.85f), -2.4f, -0.5f, zf, 4.8f, 0.5f, 0.15f);       // Kragen
                if (s.motif != null) motif(b, s.motif, s.b, -3.5f, 2.6f, zf, 1f, true);
            }
            default -> {
            }
        }
    }

    /** Ärmel. side -1 = rechter Arm, aw = Armbreite (4 normal, 3 schmal). */
    private static void sleeve(VoxelModel.Builder b, Spec s, int side, float aw) {
        float ax = side < 0 ? -(aw - 1) : -1;                  // Arm-Box: rechts -3..1 (bzw. -2..1), links -1..3 (bzw. -1..2)
        float len = s.t == Type.TEE ? 4.6f : 11.2f;
        float x0 = ax - E, y0 = -2 - E, z0 = -2 - E, w = aw + 2 * E, d = 4 + 2 * E;
        int a = s.t == Type.VARSITY ? s.b : s.a;
        int dark = VoxelModel.darken(a, 0.8f);
        float outer = side < 0 ? x0 - 0.05f : x0 + w - 0.05f;  // Außenseite des Arms
        switch (s.t) {
            case PUFFER -> {
                for (int i = 0; i < 4; i++) {
                    float yy = y0 + i * (len / 4f);
                    b.c(a, x0 - 0.3f, yy + 0.12f, z0 - 0.3f, w + 0.6f, len / 4f - 0.24f, d + 0.6f);
                    b.c(dark, x0 - 0.05f, yy + len / 4f - 0.24f, z0 - 0.05f, w + 0.1f, 0.24f, d + 0.1f);
                }
            }
            default -> b.c(a, x0, y0, z0, w, len, d);
        }
        float cuffY = y0 + len - 1.1f;
        switch (s.t) {
            case HOODIE -> b.c(s.c, x0 - 0.05f, cuffY, z0 - 0.05f, w + 0.1f, 1.1f, d + 0.1f);
            case ZIP -> {
                b.c(s.b, outer, y0 + 0.4f, -0.9f, 0.15f, len - 1.4f, 0.5f);       // zwei Streifen
                b.c(s.b, outer, y0 + 0.4f, 0.4f, 0.15f, len - 1.4f, 0.5f);
                b.c(dark, x0 - 0.04f, cuffY, z0 - 0.04f, w + 0.08f, 1.1f, d + 0.08f);
            }
            case VARSITY -> rib(b, x0, cuffY, z0, w, 1.1f, d, s.a, s.b);
            case LEATHER -> {
                b.c(s.c, outer, cuffY - 2.5f, -0.2f, 0.15f, 2.5f, 0.4f);         // Ärmel-Zip
                b.c(VoxelModel.darken(a, 0.7f), x0 - 0.04f, cuffY + 0.4f, z0 - 0.04f, w + 0.08f, 0.7f, d + 0.08f);
            }
            case DENIM -> b.c(s.b, x0 - 0.05f, cuffY, z0 - 0.05f, w + 0.1f, 1.1f, d + 0.1f);
            case XMAS -> {
                rib(b, x0, cuffY, z0, w, 1.1f, d, s.b, dark);
                b.c(s.c, x0 - 0.04f, y0 + 3f, z0 - 0.04f, w + 0.08f, 0.6f, d + 0.08f);
            }
            case KNIT -> rib(b, x0, cuffY, z0, w, 1.1f, d, dark, a);
            case TEE -> b.c(VoxelModel.darken(a, 0.88f), x0 - 0.04f, cuffY + 0.6f, z0 - 0.04f, w + 0.08f, 0.5f, d + 0.08f);
            default -> {
            }
        }
    }

    /** Ripp-Bündchen mit zwei Streifen. */
    private static void rib(VoxelModel.Builder b, float x, float y, float z, float w, float h, float d, int stripe, int base) {
        b.c(base, x - 0.06f, y, z - 0.06f, w + 0.12f, h, d + 0.12f);
        b.c(stripe, x - 0.08f, y + h * 0.2f, z - 0.08f, w + 0.16f, h * 0.2f, d + 0.16f);
        b.c(stripe, x - 0.08f, y + h * 0.6f, z - 0.08f, w + 0.16f, h * 0.2f, d + 0.16f);
    }

    /** Zickzack-Band (Strickmuster) über die Vorderseite. */
    private static void zigzag(VoxelModel.Builder b, float x, float y, float z, int c1, int c2) {
        for (int i = 0; i < 9; i++) {
            float up = (i % 2 == 0) ? 0 : 0.5f;
            b.c(c1, x + i * 1f, y + up, z, 1f, 0.5f, 0.15f);
            b.c(c2, x + i * 1f, y + 1f - up, z, 1f, 0.5f, 0.15f);
        }
    }

    private static void motif(VoxelModel.Builder b, String[] m, int color, float x, float y, float z, float cell, boolean outline) {
        int ol = VoxelModel.darken(color, 0.45f);
        Pix.draw(b, m, x, y, z - 0.02f, cell, 0.16f, (bb, ch, xx, yy, zz, w, h, d) -> {
            switch (ch) {
                case 'X' -> bb.c(color, xx, yy, zz, w, h, d);
                case 'O' -> { if (outline) bb.c(ol, xx, yy, zz, w, h, d); }
                case 'G' -> bb.any(VoxelModel.lighten(color, 0.4f), true, 1f, xx, yy, zz, w, h, d + 0.02f);
                default -> {
                }
            }
        });
    }
}
