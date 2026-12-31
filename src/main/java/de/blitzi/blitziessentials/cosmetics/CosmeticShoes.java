package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 60 Schuhe/Stiefel. Jeder Schuh sitzt am Bein (Bein = 4×12×4 Pixel, Ursprung oben in der Mitte,
 * y nach unten, vorne = -z). Gruppen "rl" (rechtes Bein) und "ll" (linkes Bein).
 * Farben: a = Obermaterial, b = Akzent/Seitenteil, c = Sohle, d = Schnürsenkel/Details.
 */
public final class CosmeticShoes {
    private CosmeticShoes() {}

    private enum Type { COURT_LOW, COURT_HIGH, RUNNER, CHUNKY, COMBAT, COWBOY, WINTER, RAIN, ROCKET, LED, SLIPPER, SKATE }

    private record Spec(String id, String de, String en, Rarity r, Type t, int a, int b, int c, int d) {}

    public static final List<Wearable> ALL = build();

    private static final int WHITE = 0xF4F5F7, BLACK = 0x17181C, GUM = 0xB97A3E, CREAM = 0xEFE6D2;

    private static List<Wearable> build() {
        List<Spec> s = new ArrayList<>();
        // Court Low (flacher Basketball-Klassiker) – 10 Farben
        low(s, "white", "Weiß", "White", WHITE, WHITE, WHITE, WHITE, Rarity.RARE);
        low(s, "black", "Schwarz", "Black", BLACK, BLACK, BLACK, BLACK, Rarity.RARE);
        low(s, "white_red", "Weiß/Rot", "White/Red", WHITE, 0xD0202E, WHITE, WHITE, Rarity.COMMON);
        low(s, "white_blue", "Weiß/Blau", "White/Blue", WHITE, 0x1E5BD6, WHITE, WHITE, Rarity.COMMON);
        low(s, "white_green", "Weiß/Grün", "White/Green", WHITE, 0x1F8A4C, WHITE, WHITE, Rarity.COMMON);
        low(s, "panda", "Panda", "Panda", WHITE, BLACK, WHITE, WHITE, Rarity.RARE);
        low(s, "triple_pink", "Rosa", "Pink", 0xF7B6CF, 0xF29BBE, WHITE, WHITE, Rarity.COMMON);
        low(s, "gum", "Weiß/Gummisohle", "White/Gum", WHITE, CREAM, GUM, CREAM, Rarity.RARE);
        low(s, "wheat", "Weizen", "Wheat", 0xC99A5B, 0xB08245, 0xE8D7B0, 0xC99A5B, Rarity.RARE);
        low(s, "glow", "Leuchtend", "Glow", WHITE, 0x2EF2FF, 0x2EF2FF, WHITE, Rarity.EPIC);
        // Court High (hoher Basketball-Schuh) – 10 Farben
        high(s, "bred", "Schwarz/Rot", "Black/Red", BLACK, 0xC8102E, WHITE, BLACK, Rarity.EPIC);
        high(s, "chicago", "Rot/Weiß", "Red/White", WHITE, 0xC8102E, WHITE, BLACK, Rarity.EPIC);
        high(s, "royal", "Königsblau", "Royal Blue", BLACK, 0x1F4FC8, WHITE, BLACK, Rarity.EPIC);
        high(s, "university", "Hellblau", "University Blue", WHITE, 0x7EB6E8, WHITE, WHITE, Rarity.RARE);
        high(s, "panda", "Panda", "Panda", WHITE, BLACK, WHITE, BLACK, Rarity.RARE);
        high(s, "pine", "Tannengrün", "Pine Green", WHITE, 0x1F6B45, WHITE, BLACK, Rarity.RARE);
        high(s, "shadow", "Grau", "Shadow", BLACK, 0x7A7F8A, WHITE, BLACK, Rarity.RARE);
        high(s, "mocha", "Mokka", "Mocha", CREAM, 0x5A3A26, CREAM, BLACK, Rarity.EPIC);
        high(s, "court_purple", "Lila", "Court Purple", WHITE, 0x5B2A8F, WHITE, BLACK, Rarity.RARE);
        high(s, "gold", "Gold", "Gold", WHITE, 0xD8A62A, WHITE, BLACK, Rarity.LEGENDARY);
        // Laufschuhe – 5
        add(s, "runner_neon", "Laufschuh Neon", "Runner Neon", Rarity.COMMON, Type.RUNNER, 0x2B2F3A, 0xC6FF1A, WHITE, 0xC6FF1A);
        add(s, "runner_blue", "Laufschuh Blau", "Runner Blue", Rarity.COMMON, Type.RUNNER, 0x2459D6, WHITE, WHITE, WHITE);
        add(s, "runner_red", "Laufschuh Rot", "Runner Red", Rarity.COMMON, Type.RUNNER, 0xE0283A, BLACK, WHITE, BLACK);
        add(s, "runner_grey", "Laufschuh Grau", "Runner Grey", Rarity.COMMON, Type.RUNNER, 0x8A8F99, 0xFF7A1A, WHITE, WHITE);
        add(s, "runner_pink", "Laufschuh Pink", "Runner Pink", Rarity.COMMON, Type.RUNNER, 0xFF7FB8, WHITE, WHITE, WHITE);
        // Chunky Sneaker – 5
        add(s, "chunky_cream", "Chunky Creme", "Chunky Cream", Rarity.RARE, Type.CHUNKY, CREAM, 0xBFB6A2, CREAM, 0x8A8F99);
        add(s, "chunky_black", "Chunky Schwarz", "Chunky Black", Rarity.RARE, Type.CHUNKY, BLACK, 0x3A3D46, BLACK, 0xE0283A);
        add(s, "chunky_rainbow", "Chunky Bunt", "Chunky Multi", Rarity.EPIC, Type.CHUNKY, WHITE, 0x4DA3FF, 0xFF7FB8, 0xFFC21A);
        add(s, "chunky_mint", "Chunky Mint", "Chunky Mint", Rarity.RARE, Type.CHUNKY, 0xBFF2DD, WHITE, WHITE, 0x2BB673);
        add(s, "chunky_lava", "Chunky Lava", "Chunky Lava", Rarity.EPIC, Type.CHUNKY, BLACK, 0xFF5A1A, 0xFF5A1A, 0xFFC21A);
        // Kampfstiefel – 5
        add(s, "combat_black", "Kampfstiefel Schwarz", "Combat Boots Black", Rarity.RARE, Type.COMBAT, 0x1C1D22, 0x2A2C33, 0x101114, 0x8A8F99);
        add(s, "combat_tan", "Kampfstiefel Sand", "Combat Boots Tan", Rarity.RARE, Type.COMBAT, 0xB89A6A, 0x9C805A, 0x3A2E22, 0x5A4A36);
        add(s, "combat_cherry", "Kampfstiefel Kirsch", "Combat Boots Cherry", Rarity.RARE, Type.COMBAT, 0x6E1420, 0x541018, 0x101114, 0xF2C23A);
        add(s, "combat_camo", "Kampfstiefel Tarn", "Combat Boots Camo", Rarity.RARE, Type.COMBAT, 0x4E5B32, 0x6B5A3A, 0x22251A, 0x2E3520);
        add(s, "combat_white", "Kampfstiefel Weiß", "Combat Boots White", Rarity.RARE, Type.COMBAT, 0xEDEDED, 0xD6D6D6, 0x17181C, 0x17181C);
        // Cowboystiefel – 3
        add(s, "cowboy_brown", "Cowboystiefel Braun", "Cowboy Boots Brown", Rarity.RARE, Type.COWBOY, 0x7A4A26, 0xB07A44, 0x3A2414, 0xD8B24A);
        add(s, "cowboy_black", "Cowboystiefel Schwarz", "Cowboy Boots Black", Rarity.RARE, Type.COWBOY, 0x1C1D22, 0x8A8F99, 0x101114, 0xC9CED8);
        add(s, "cowboy_red", "Cowboystiefel Rot", "Cowboy Boots Red", Rarity.EPIC, Type.COWBOY, 0x9C1B24, 0xF2C23A, 0x3A1A14, 0xF2C23A);
        // Winterstiefel – 4
        add(s, "winter_brown", "Winterstiefel Braun", "Winter Boots Brown", Rarity.COMMON, Type.WINTER, 0xB07A44, 0xF2EBDD, 0x3A2E22, 0xF2EBDD);
        add(s, "winter_grey", "Winterstiefel Grau", "Winter Boots Grey", Rarity.COMMON, Type.WINTER, 0x6A6F7A, 0xEDEDED, 0x22252B, 0xEDEDED);
        add(s, "winter_pink", "Winterstiefel Rosa", "Winter Boots Pink", Rarity.COMMON, Type.WINTER, 0xF2A7C3, 0xFFFFFF, 0xC27A96, 0xFFFFFF);
        add(s, "winter_black", "Winterstiefel Schwarz", "Winter Boots Black", Rarity.COMMON, Type.WINTER, 0x1C1D22, 0xB89A6A, 0x101114, 0xB89A6A);
        // Gummistiefel – 4
        add(s, "rain_yellow", "Gummistiefel Gelb", "Rain Boots Yellow", Rarity.COMMON, Type.RAIN, 0xFFD21A, 0xE6B800, 0x2A2C33, 0xFFFFFF);
        add(s, "rain_green", "Gummistiefel Grün", "Rain Boots Green", Rarity.COMMON, Type.RAIN, 0x2E7D32, 0x1F5E24, 0x2A2C33, 0xFFFFFF);
        add(s, "rain_red", "Gummistiefel Rot", "Rain Boots Red", Rarity.COMMON, Type.RAIN, 0xD0202E, 0xA01822, 0x2A2C33, 0xFFFFFF);
        add(s, "rain_frog", "Gummistiefel Frosch", "Rain Boots Frog", Rarity.RARE, Type.RAIN, 0x6BCB3A, 0x4E9E2A, 0x2A2C33, 0xFFFFFF);
        // Raketenstiefel – 3
        add(s, "rocket_red", "Raketenstiefel", "Rocket Boots", Rarity.LEGENDARY, Type.ROCKET, 0xC9CED8, 0xD0202E, 0x3A3F4A, 0xFF8A1A);
        add(s, "rocket_blue", "Raketenstiefel Blau", "Rocket Boots Blue", Rarity.LEGENDARY, Type.ROCKET, 0xC9CED8, 0x1E5BD6, 0x3A3F4A, 0x4DD2FF);
        add(s, "rocket_gold", "Raketenstiefel Gold", "Rocket Boots Gold", Rarity.LEGENDARY, Type.ROCKET, 0xD8A62A, 0x8A5A10, 0x3A3F4A, 0xFFE45C);
        // LED-Sneaker – 5
        add(s, "led_cyan", "LED-Sneaker Cyan", "LED Sneakers Cyan", Rarity.EPIC, Type.LED, BLACK, 0x2EF2FF, 0x2EF2FF, WHITE);
        add(s, "led_pink", "LED-Sneaker Pink", "LED Sneakers Pink", Rarity.EPIC, Type.LED, BLACK, 0xFF4FB8, 0xFF4FB8, WHITE);
        add(s, "led_green", "LED-Sneaker Grün", "LED Sneakers Green", Rarity.EPIC, Type.LED, BLACK, 0x3DFF7A, 0x3DFF7A, WHITE);
        add(s, "led_purple", "LED-Sneaker Lila", "LED Sneakers Purple", Rarity.EPIC, Type.LED, WHITE, 0xB46CFF, 0xB46CFF, BLACK);
        add(s, "led_rainbow", "LED-Sneaker Regenbogen", "LED Sneakers Rainbow", Rarity.LEGENDARY, Type.LED, BLACK, 0xFF4D5E, 0x4DA3FF, 0xFFC21A);
        // Hausschuhe – 3
        add(s, "slipper_bunny", "Hasen-Hausschuhe", "Bunny Slippers", Rarity.RARE, Type.SLIPPER, 0xF4F1FF, 0xF7B6CF, 0xD6D6D6, 0x17181C);
        add(s, "slipper_bear", "Bären-Hausschuhe", "Bear Slippers", Rarity.RARE, Type.SLIPPER, 0x8B5A2B, 0xC99A5B, 0x5A3A1A, 0x17181C);
        add(s, "slipper_dino", "Dino-Hausschuhe", "Dino Slippers", Rarity.RARE, Type.SLIPPER, 0x5BBF4A, 0xF2E36B, 0x3A7A2E, 0x17181C);
        // Schlittschuhe – 3
        add(s, "skate_white", "Schlittschuhe Weiß", "Ice Skates White", Rarity.RARE, Type.SKATE, WHITE, 0xC9CED8, 0xDDE6F0, 0xC9CED8);
        add(s, "skate_black", "Schlittschuhe Schwarz", "Ice Skates Black", Rarity.RARE, Type.SKATE, BLACK, 0xC9CED8, 0xDDE6F0, 0xF2C23A);
        add(s, "skate_ice", "Eisprinzessin", "Ice Princess", Rarity.EPIC, Type.SKATE, 0xBFE9FF, 0xFFFFFF, 0xA6E4FF, 0xFFFFFF);

        List<Wearable> out = new ArrayList<>();
        for (Spec sp : s) {
            String fx = sp.t == Type.ROCKET ? "rocket" : (sp.t == Type.LED ? "led" : "");
            out.add(new Wearable(sp.id, Wearable.Slot.SHOES, sp.de, sp.en, sp.r, icon(sp.t), sp.a, sp.b,
                    new Pix.Lazy(() -> model(sp)), fx));
        }
        return List.copyOf(out);
    }

    private static Item icon(Type t) {
        return switch (t) {
            case COMBAT, COWBOY -> Items.LEATHER_BOOTS;
            case WINTER -> Items.WHITE_WOOL;
            case RAIN -> Items.WATER_BUCKET;
            case ROCKET -> Items.FIREWORK_ROCKET;
            case LED -> Items.GLOWSTONE_DUST;
            case SLIPPER -> Items.PINK_WOOL;
            case SKATE -> Items.ICE;
            default -> Items.CHAINMAIL_BOOTS;
        };
    }

    private static void low(List<Spec> s, String id, String de, String en, int a, int b, int c, int d, Rarity r) {
        s.add(new Spec("court_low_" + id, "Court Low " + de, "Court Low " + en, r, Type.COURT_LOW, a, b, c, d));
    }

    private static void high(List<Spec> s, String id, String de, String en, int a, int b, int c, int d, Rarity r) {
        s.add(new Spec("court_high_" + id, "Court High " + de, "Court High " + en, r, Type.COURT_HIGH, a, b, c, d));
    }

    private static void add(List<Spec> s, String id, String de, String en, Rarity r, Type t, int a, int b, int c, int d) {
        s.add(new Spec(id, de, en, r, t, a, b, c, d));
    }

    // ============================================================ Modelle

    private static VoxelModel model(Spec s) {
        VoxelModel.Builder root = VoxelModel.builder();
        for (int side : new int[]{-1, 1}) {
            VoxelModel.Builder leg = root.group(side < 0 ? "rl" : "ll", 0, 0, 0);
            shoe(leg, s, side);
        }
        return root.build();
    }

    /** Bein: x -2..2, z -2..2, Fuß unten bei y = 12. Schuh etwas größer als das Bein. */
    private static void shoe(VoxelModel.Builder b, Spec s, int side) {
        float X = -2.35f, Wd = 4.7f, Z = -2.9f, Dp = 5.25f; // vorne etwas länger (Zehen)
        switch (s.t) {
            case COURT_LOW, COURT_HIGH, LED -> {
                boolean high = s.t == Type.COURT_HIGH;
                float top = high ? 7.2f : 9.6f;
                // Sohle (zweistufig) + Profilkante
                b.c(s.c, X - 0.1f, 11.3f, Z - 0.1f, Wd + 0.2f, 0.95f, Dp + 0.2f);
                if (s.t == Type.LED) b.any(s.b, true, 1f, X - 0.15f, 11.55f, Z - 0.15f, Wd + 0.3f, 0.35f, Dp + 0.3f);
                else b.c(VoxelModel.darken(s.c, 0.86f), X - 0.12f, 12.05f, Z - 0.12f, Wd + 0.24f, 0.2f, Dp + 0.24f);
                // Obermaterial
                b.c(s.a, X, top, Z + 1.2f, Wd, 11.3f - top, Dp - 1.2f);
                b.c(s.a, X, 9.9f, Z, Wd, 1.4f, 1.3f);                                  // Zehenkappe
                b.c(VoxelModel.darken(s.a, 0.93f), X + 0.3f, 9.6f, Z - 0.05f, Wd - 0.6f, 0.4f, 1.2f);
                // Seitenteil (Akzent) – geschwungen: hinten hoch, vorne flach
                for (int sd : new int[]{-1, 1}) {
                    float sx = sd < 0 ? X - 0.06f : X + Wd - 0.04f;
                    b.c(s.b, sx, 10.2f, Z + 1.6f, 0.1f, 0.6f, 3.2f);
                    b.c(s.b, sx, 9.6f, Z + 3.0f, 0.1f, 0.6f, 1.9f);
                    b.c(s.b, sx, high ? 8.4f : 9.0f, Z + 4.0f, 0.1f, 0.6f, 1.0f);
                    if (high) {
                        b.c(s.b, sx, 7.4f, Z + 1.6f, 0.1f, 1.6f, Dp - 1.7f);            // Knöchel-Panel
                    }
                }
                // Ferse
                b.c(s.b, X + 0.6f, top + 0.4f, Z + Dp - 0.05f, Wd - 1.2f, 11.3f - top - 0.4f, 0.12f);
                // Zunge und Schnürung
                b.c(s.a, X + 1.2f, top - 0.6f, Z + 1.1f, Wd - 2.4f, 1.6f, 0.4f);
                for (int i = 0; i < (high ? 4 : 3); i++)
                    b.c(s.d, X + 0.9f, top + 0.4f + i * 0.8f, Z + 1.05f, Wd - 1.8f, 0.25f, 0.15f);
                if (high) b.c(s.b, X - 0.02f, top - 0.2f, Z + 1.15f, Wd + 0.04f, 0.6f, Dp - 1.1f); // Kragen
            }
            case RUNNER, CHUNKY -> {
                boolean chunky = s.t == Type.CHUNKY;
                float sole = chunky ? 1.6f : 1.1f;
                b.c(s.c, X - 0.15f, 12.1f - sole, Z - 0.2f, Wd + 0.3f, sole, Dp + 0.3f);
                if (chunky) b.c(s.d, X - 0.2f, 11.4f, Z + 1f, Wd + 0.4f, 0.35f, Dp - 1.5f);
                b.c(s.a, X, 9.4f, Z + 0.4f, Wd, 12.1f - sole - 9.4f, Dp - 0.4f);
                b.c(s.a, X + 0.2f, 9.9f, Z - 0.1f, Wd - 0.4f, 12.1f - sole - 9.9f, 0.6f);
                for (int sd : new int[]{-1, 1}) {
                    float sx = sd < 0 ? X - 0.06f : X + Wd - 0.04f;
                    b.c(s.b, sx, 9.8f, Z + 1.4f, 0.1f, 0.5f, 2.6f);
                    b.c(s.b, sx, 10.3f, Z + 2.6f, 0.1f, 0.5f, 2.0f);
                }
                b.c(s.d, X + 1f, 9.5f, Z + 0.35f, Wd - 2f, 0.25f, 0.1f);
                b.c(s.d, X + 1f, 10.2f, Z + 0.35f, Wd - 2f, 0.25f, 0.1f);
                b.c(s.b, X + 0.6f, 9.2f, Z + Dp - 0.1f, Wd - 1.2f, 1.5f, 0.2f);
            }
            case COMBAT, COWBOY -> {
                boolean cowboy = s.t == Type.COWBOY;
                float top = cowboy ? 5.2f : 6.2f;
                b.c(s.c, X - 0.1f, 11.3f, Z - 0.1f, Wd + 0.2f, 0.9f, Dp + 0.2f);
                if (cowboy) b.c(s.c, X + 0.6f, 11.3f, Z + Dp - 1.6f, Wd - 1.2f, 1.2f, 1.5f); // Absatz
                b.c(s.a, X, top, Z + 1.1f, Wd, 11.3f - top, Dp - 1.1f);
                b.c(s.a, X, 9.8f, Z, Wd, 1.5f, 1.2f);
                b.c(s.b, X - 0.05f, top, Z + 1.05f, Wd + 0.1f, 0.8f, Dp - 1f);               // Schaftrand
                if (cowboy) {
                    for (int sd : new int[]{-1, 1}) {
                        float sx = sd < 0 ? X - 0.06f : X + Wd - 0.04f;
                        b.c(s.d, sx, top + 1.5f, Z + 2.2f, 0.1f, 0.4f, 1.8f);
                        b.c(s.d, sx, top + 2.4f, Z + 1.8f, 0.1f, 1.8f, 0.4f);
                        b.c(s.d, sx, top + 2.4f, Z + 3.4f, 0.1f, 1.8f, 0.4f);
                    }
                    b.c(0xC9CED8, X + Wd - 0.2f, 10.6f, Z + Dp - 0.3f, 0.5f, 0.5f, 1.0f);     // Sporn
                } else {
                    for (int i = 0; i < 6; i++)
                        b.c(s.d, X + 0.8f, top + 0.6f + i * 0.75f, Z + 1.0f, Wd - 1.6f, 0.25f, 0.15f);
                    b.c(VoxelModel.darken(s.c, 0.8f), X - 0.12f, 12.0f, Z - 0.12f, Wd + 0.24f, 0.2f, Dp + 0.24f);
                }
            }
            case WINTER -> {
                b.c(s.c, X - 0.1f, 11.3f, Z - 0.1f, Wd + 0.2f, 0.9f, Dp + 0.2f);
                b.c(s.a, X, 6.8f, Z + 0.6f, Wd, 4.5f, Dp - 0.6f);
                b.c(s.a, X, 9.8f, Z, Wd, 1.5f, 1.0f);
                b.c(s.b, X - 0.4f, 5.6f, Z + 0.2f, Wd + 0.8f, 1.6f, Dp + 0.2f);               // Fell-Kragen
                b.c(VoxelModel.darken(s.b, 0.92f), X - 0.3f, 6.9f, Z + 0.3f, Wd + 0.6f, 0.4f, Dp);
                b.c(s.d, X - 0.42f, 6.0f, Z + 2.2f, 0.12f, 0.8f, 0.8f);                       // Bommel-Knopf
            }
            case RAIN -> {
                b.c(s.c, X - 0.1f, 11.4f, Z - 0.1f, Wd + 0.2f, 0.8f, Dp + 0.2f);
                b.c(s.a, X, 4.8f, Z + 0.6f, Wd, 6.6f, Dp - 0.6f);
                b.c(s.a, X, 9.8f, Z, Wd, 1.6f, 1.0f);
                b.c(s.b, X - 0.05f, 4.6f, Z + 0.55f, Wd + 0.1f, 0.7f, Dp - 0.5f);
                b.c(VoxelModel.lighten(s.a, 0.35f), X + 0.4f, 5.6f, Z + 0.5f, 0.6f, 4f, 0.12f);   // Glanzstreifen
                if (s.id.contains("frog")) {
                    b.c(0xFFFFFF, X + 0.5f, 9.0f, Z - 0.3f, 1.3f, 1.3f, 0.5f);
                    b.c(0xFFFFFF, X + Wd - 1.8f, 9.0f, Z - 0.3f, 1.3f, 1.3f, 0.5f);
                    b.c(0x17181C, X + 0.9f, 9.4f, Z - 0.4f, 0.6f, 0.6f, 0.2f);
                    b.c(0x17181C, X + Wd - 1.4f, 9.4f, Z - 0.4f, 0.6f, 0.6f, 0.2f);
                }
            }
            case ROCKET -> {
                b.c(s.c, X - 0.2f, 11.2f, Z - 0.2f, Wd + 0.4f, 1.0f, Dp + 0.4f);
                b.c(s.a, X, 7.0f, Z + 0.8f, Wd, 4.2f, Dp - 0.8f);
                b.c(s.a, X, 9.6f, Z, Wd, 1.6f, 1.0f);
                b.c(s.b, X - 0.1f, 7.0f, Z + 0.7f, Wd + 0.2f, 0.8f, Dp - 0.6f);
                b.c(s.b, X - 0.1f, 9.4f, Z + 0.7f, Wd + 0.2f, 0.4f, Dp - 0.6f);
                // Düsen hinten
                b.c(0x2A2C33, X + 0.6f, 9.0f, Z + Dp, 1.4f, 2.0f, 1.0f);
                b.c(0x2A2C33, X + Wd - 2.0f, 9.0f, Z + Dp, 1.4f, 2.0f, 1.0f);
                VoxelModel.Builder flame = b.group("flame", 0, 11.2f, Z + Dp + 0.5f);
                flame.any(s.d, true, 0.9f, X + 0.7f, 0, -0.4f, 1.2f, 1.8f, 0.8f);
                flame.any(s.d, true, 0.9f, X + Wd - 1.9f, 0, -0.4f, 1.2f, 1.8f, 0.8f);
                flame.any(0xFFFFFF, true, 0.8f, X + 1.0f, 0, -0.2f, 0.6f, 0.9f, 0.4f);
                flame.any(0xFFFFFF, true, 0.8f, X + Wd - 1.6f, 0, -0.2f, 0.6f, 0.9f, 0.4f);
            }
            case SLIPPER -> {
                b.c(s.c, X - 0.2f, 11.5f, Z - 0.6f, Wd + 0.4f, 0.7f, Dp + 0.6f);
                b.c(s.a, X - 0.3f, 9.6f, Z - 0.6f, Wd + 0.6f, 2.0f, Dp + 0.4f);
                b.c(s.d, X + 0.6f, 9.9f, Z - 0.75f, 0.7f, 0.7f, 0.2f);                         // Augen
                b.c(s.d, X + Wd - 1.3f, 9.9f, Z - 0.75f, 0.7f, 0.7f, 0.2f);
                switch (s.id) {
                    case "slipper_bunny" -> {
                        b.c(s.a, X + 0.3f, 6.0f, Z + 0.2f, 0.9f, 3.6f, 0.6f);
                        b.c(s.a, X + Wd - 1.2f, 6.0f, Z + 0.2f, 0.9f, 3.6f, 0.6f);
                        b.c(s.b, X + 0.5f, 6.4f, Z + 0.1f, 0.5f, 2.8f, 0.2f);
                        b.c(s.b, X + Wd - 1.0f, 6.4f, Z + 0.1f, 0.5f, 2.8f, 0.2f);
                        b.c(s.b, X + 1.9f, 10.8f, Z - 0.8f, 0.9f, 0.6f, 0.3f);
                    }
                    case "slipper_bear" -> {
                        b.c(s.a, X + 0.1f, 8.6f, Z + 0.4f, 1.2f, 1.2f, 0.6f);
                        b.c(s.a, X + Wd - 1.3f, 8.6f, Z + 0.4f, 1.2f, 1.2f, 0.6f);
                        b.c(s.b, X + 1.4f, 10.6f, Z - 0.9f, 1.9f, 1.0f, 0.4f);
                    }
                    default -> {
                        for (int i = 0; i < 3; i++) b.c(s.b, X + 1.9f, 8.8f - i * 0.2f, Z + 0.8f + i * 1.4f, 0.9f, 1.0f + i * 0.2f, 0.9f);
                        b.c(0xFFFFFF, X + 0.4f, 10.9f, Z - 0.75f, 0.5f, 0.5f, 0.2f);
                        b.c(0xFFFFFF, X + Wd - 0.9f, 10.9f, Z - 0.75f, 0.5f, 0.5f, 0.2f);
                    }
                }
            }
            case SKATE -> {
                b.c(s.a, X, 7.0f, Z + 0.6f, Wd, 4.0f, Dp - 0.6f);
                b.c(s.a, X, 9.6f, Z, Wd, 1.4f, 1.0f);
                b.c(s.b, X - 0.05f, 7.0f, Z + 0.55f, Wd + 0.1f, 0.6f, Dp - 0.5f);
                for (int i = 0; i < 4; i++) b.c(s.d, X + 0.9f, 7.8f + i * 0.8f, Z + 0.55f, Wd - 1.8f, 0.25f, 0.15f);
                b.c(0x9AA0AA, X + 1.6f, 11.0f, Z + 0.4f, 0.4f, 0.8f, 0.5f);
                b.c(0x9AA0AA, X + 1.6f, 11.0f, Z + Dp - 1f, 0.4f, 0.8f, 0.5f);
                b.c(s.c, X + 1.55f, 11.8f, Z - 0.4f, 0.5f, 0.5f, Dp + 0.6f);                  // Kufe
                b.any(0xFFFFFF, true, 0.8f, X + 1.6f, 12.15f, Z - 0.3f, 0.4f, 0.15f, Dp + 0.4f);
            }
        }
    }
}
