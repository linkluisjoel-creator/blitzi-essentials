package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.companions.CompanionModels;
import de.blitzi.blitziessentials.render.VoxelModel;

/**
 * 3D-Modelle aller Cosmetics (aus Würfeln). Einheiten: Pixel, Y nach unten, vorne = -Z.
 *
 * Flügel: EIN Flügel (der linke, zeigt nach +X); der rechte wird gespiegelt gezeichnet.
 * Kopfbedeckungen: Ursprung = Kopf-Drehpunkt (Hals), Kopf reicht von y=-8 bis 0, x/z von -4 bis 4.
 * Rücken: Ursprung = Körper-Drehpunkt (Hals), Rücken-Oberfläche bei z=2, Körper von y=0 bis 12.
 */
public final class CosmeticModels {
    private CosmeticModels() {}

    static final int GOLD = 0xF2C23A;
    static final int STEEL = 0xD5DCE3;
    static final int DARK = 0x1C1C22;
    static final int WOOD = 0x6B4423;
    static final int CREAM = 0xEDE3C8;

    // ========================= Flügel =========================

    public static final VoxelModel WING_ANGEL = featherWing(false);

    public static final VoxelModel WING_DEMON = VoxelModel.builder()
            .p(0, -1, -0.3f, 13, 1.2f, 1.2f)                 // Knochen
            .c(0x222222, 12.5f, -2.5f, 0, 1, 2, 0.6f)         // Kralle
            .s(0, 0, 0.1f, 4, 9, 0.4f)                        // Flughaut, gezackt
            .s(4, 0, 0.1f, 3, 7, 0.4f)
            .s(7, 0, 0.1f, 3, 8, 0.4f)
            .s(10, 0, 0.1f, 3, 5, 0.4f)
            .p(3.8f, 0, -0.1f, 0.6f, 7, 0.8f)                 // Fingerknochen
            .p(6.8f, 0, -0.1f, 0.6f, 8, 0.8f)
            .p(9.8f, 0, -0.1f, 0.6f, 5, 0.8f)
            .build();

    public static final VoxelModel WING_DRAGON = VoxelModel.builder()
            .p(0, -1.5f, -0.4f, 15, 1.6f, 1.6f)
            .c(CREAM, 14.5f, -3.2f, 0, 1.2f, 2.2f, 0.8f)
            .s(0, 0, 0.1f, 4, 11, 0.5f)
            .s(4, 0, 0.1f, 4, 9, 0.5f)
            .s(8, 0, 0.1f, 4, 10, 0.5f)
            .s(12, 0, 0.1f, 3, 6, 0.5f)
            .p(3.7f, 0, -0.2f, 0.8f, 9, 1)
            .p(7.7f, 0, -0.2f, 0.8f, 10, 1)
            .p(11.7f, 0, -0.2f, 0.8f, 6, 1)
            .c(CREAM, 4, -2.6f, 0.2f, 0.8f, 1.2f, 0.6f)       // Stacheln
            .c(CREAM, 8, -2.6f, 0.2f, 0.8f, 1.2f, 0.6f)
            .build();

    public static final VoxelModel WING_BUTTERFLY = VoxelModel.builder()
            .glassP(0.85f, 0, -7, 0, 8, 7, 0.3f)
            .glassP(0.85f, 2, -9, 0, 6, 2, 0.3f)
            .glassP(0.85f, 0, 0, 0, 6, 5, 0.3f)
            .glassP(0.85f, 1, 5, 0, 4, 2, 0.3f)
            .c(DARK, 0, -7.2f, 0.32f, 8.2f, 0.4f, 0.1f)       // dunkle Ränder
            .c(DARK, 7.8f, -9, 0.32f, 0.4f, 9, 0.1f)
            .c(0xFFFFFF, 4.5f, -5, 0.32f, 1.5f, 1.5f, 0.1f)   // Punkte
            .c(0xFFFFFF, 2.5f, 2, 0.32f, 1.2f, 1.2f, 0.1f)
            .s(5.5f, -7.5f, 0.31f, 1.8f, 1.8f, 0.1f)
            .build();

    public static final VoxelModel WING_FIRE = featherWing(true);

    public static final VoxelModel WING_CRYSTAL = VoxelModel.builder()
            .group("s1", 0, 0, 0, 0, 0, -20).glassP(0.75f, 0, -1, 0, 10, 2.5f, 1.2f).glowP(0.5f, 1, -0.5f, 0.3f, 8, 1.2f, 0.6f).end()
            .group("s2", 0, 1.5f, 0, 0, 0, 5).glassP(0.75f, 0, -1, 0, 12, 2.5f, 1.2f).glowP(0.5f, 1, -0.5f, 0.3f, 10, 1.2f, 0.6f).end()
            .group("s3", 0, 3, 0, 0, 0, 25).glassP(0.75f, 0, -1, 0, 9, 2.5f, 1.2f).glowP(0.5f, 1, -0.5f, 0.3f, 7, 1.2f, 0.6f).end()
            .group("s4", 0, 4.5f, 0, 0, 0, 45).glassP(0.75f, 0, -1, 0, 6, 2, 1.2f).end()
            .build();

    public static final VoxelModel WING_ELECTRIC = VoxelModel.builder()
            .glowP(1f, 0, -1, 0, 4, 0.8f, 0.8f)
            .glowP(1f, 3.4f, -4, 0, 0.8f, 3.8f, 0.8f)
            .glowP(1f, 3.4f, -4, 0, 5, 0.8f, 0.8f)
            .glowP(1f, 7.6f, -4, 0, 0.8f, 3, 0.8f)
            .glowP(1f, 7.6f, -1.6f, 0, 5, 0.8f, 0.8f)
            .glowP(1f, 11.8f, -1.6f, 0, 0.8f, 6, 0.8f)
            .glowP(1f, 8, 3.6f, 0, 4.6f, 0.8f, 0.8f)
            .glowP(1f, 8, 3.6f, 0, 0.8f, 4, 0.8f)
            .glowP(1f, 2, 6.8f, 0, 6.8f, 0.8f, 0.8f)
            .glowP(1f, 2, 2, 0, 0.8f, 5.6f, 0.8f)
            .glowC(0xFFFFFF, 0.35f, 0.5f, -3.5f, 0.2f, 11, 10, 0.3f) // Energiefeld
            .build();

    /**
     * Gefiederter Flügel (Engel oder Feuer), prozedural erzeugt:
     * gebogener Flügelknochen oben, darunter lange Schwungfedern und kürzere Deckfedern mit hellen Spitzen.
     */
    private static VoxelModel featherWing(boolean fire) {
        VoxelModel.Builder b = VoxelModel.builder();
        int n = 8;
        for (int i = 0; i < n; i++) {
            float x = i * 1.75f;
            float arc = (float) Math.sin(Math.PI * (i + 0.5f) / (n + 1));
            float top = -1.2f - 4.2f * arc;                                  // Bogen nach oben
            float len = 4.5f + 7.5f * (float) Math.sin(Math.PI * (i + 1.5f) / (n + 2.5f)); // längste Federn außen-mittig
            float z = (i % 2) * 0.18f;
            if (fire) {
                float a = 0.95f - i * 0.05f;
                b.glowP(a, x, top, z, 1.9f, len, 0.9f);
                b.glowC(0xFFE066, a, x + 0.45f, top + len - 1.6f, z - 0.05f, 1f, 1.6f, 0.95f); // glühende Spitze
            } else {
                b.p(x, top, z, 1.9f, len, 0.9f);
                b.l(x + 0.2f, top + len - 1.4f, z - 0.04f, 1.5f, 1.4f, 0.98f);   // helle Federspitze
            }
            // Deckfedern (kürzer, eine Lage davor)
            if (i < n - 1) {
                if (fire) b.glowP(0.8f, x - 0.2f, top - 0.4f, -0.45f, 2.3f, len * 0.42f, 0.5f);
                else b.s(x - 0.2f, top - 0.4f, -0.45f, 2.3f, len * 0.42f, 0.5f);
            }
            // Flügelknochen
            if (fire) b.glowC(0xFFE066, 1f, x - 0.1f, top - 0.9f, -0.2f, 2.1f, 1, 1.3f);
            else b.l(x - 0.1f, top - 0.9f, -0.2f, 2.1f, 1, 1.3f);
        }
        return b.build();
    }

    /** Heiligenschein als glatter Ring aus 16 Segmenten. */
    private static VoxelModel halo() {
        VoxelModel.Builder b = VoxelModel.builder().group("halo", 0, -11.5f, 0);
        int seg = 16;
        float r = 3.6f;
        for (int i = 0; i < seg; i++) {
            float a = (float) (Math.PI * 2 * i / seg);
            float deg = (float) Math.toDegrees(-a);
            b = b.group("h" + i, (float) Math.cos(a) * r, 0, (float) Math.sin(a) * r, 0, deg, 0)
                    .glowP(0.95f, -0.45f, -0.3f, -0.8f, 0.9f, 0.6f, 1.6f)
                    .end();
        }
        return b.end().build();
    }

    // ========================= Kopfbedeckungen =========================

    public static final VoxelModel HAT_CROWN = VoxelModel.builder()
            // Reif (leicht breiter als der Kopf), unten dunklerer Rand
            .p(-4.5f, -9.4f, -4.5f, 9, 1.8f, 0.7f).p(-4.5f, -9.4f, 3.8f, 9, 1.8f, 0.7f)
            .p(-4.5f, -9.4f, -3.8f, 0.7f, 1.8f, 7.6f).p(3.8f, -9.4f, -3.8f, 0.7f, 1.8f, 7.6f)
            .s(-4.6f, -7.9f, -4.6f, 9.2f, 0.5f, 9.2f)
            // Zacken mit Kugel an der Spitze
            .l(-4.5f, -10.8f, -4.5f, 1.2f, 1.4f, 0.7f).l(-0.6f, -11.4f, -4.5f, 1.2f, 2, 0.7f).l(3.3f, -10.8f, -4.5f, 1.2f, 1.4f, 0.7f)
            .l(-4.5f, -10.8f, 3.8f, 1.2f, 1.4f, 0.7f).l(-0.6f, -11.4f, 3.8f, 1.2f, 2, 0.7f).l(3.3f, -10.8f, 3.8f, 1.2f, 1.4f, 0.7f)
            .l(-4.5f, -10.8f, -0.6f, 0.7f, 1.4f, 1.2f).l(3.8f, -10.8f, -0.6f, 0.7f, 1.4f, 1.2f)
            .p(-0.45f, -12.2f, -4.45f, 0.9f, 0.9f, 0.6f).p(-0.45f, -12.2f, 3.85f, 0.9f, 0.9f, 0.6f)
            // Edelsteine
            .glowC(0xE0245E, 1f, -0.7f, -9.1f, -4.75f, 1.4f, 1.1f, 0.3f)
            .glowC(0x2F7DE1, 1f, -3.2f, -9, -4.7f, 0.9f, 0.9f, 0.2f)
            .glowC(0x2BB673, 1f, 2.3f, -9, -4.7f, 0.9f, 0.9f, 0.2f)
            .glowC(0xE0245E, 1f, -0.7f, -9.1f, 4.45f, 1.4f, 1.1f, 0.3f)
            .build();

    public static final VoxelModel HAT_HALO = halo();

    public static final VoxelModel HAT_HORNS = VoxelModel.builder()
            .group("horn_l", -2.6f, -8, -1, 0, 0, -20)
                .p(-0.9f, -2, -0.9f, 1.8f, 2.2f, 1.8f)
                .group("tip_l", 0, -2, 0, 0, 0, 25).p(-0.65f, -1.8f, -0.65f, 1.3f, 1.9f, 1.3f).s(-0.4f, -3, -0.4f, 0.8f, 1.3f, 0.8f).end()
            .end()
            .group("horn_r", 2.6f, -8, -1, 0, 0, 20)
                .p(-0.9f, -2, -0.9f, 1.8f, 2.2f, 1.8f)
                .group("tip_r", 0, -2, 0, 0, 0, -25).p(-0.65f, -1.8f, -0.65f, 1.3f, 1.9f, 1.3f).s(-0.4f, -3, -0.4f, 0.8f, 1.3f, 0.8f).end()
            .end()
            .build();

    public static final VoxelModel HAT_CAT_EARS = VoxelModel.builder()
            .p(-4.2f, -9.4f, -1, 3, 1.6f, 1.2f).p(-3.8f, -10.6f, -1, 2.2f, 1.3f, 1.2f).p(-3.4f, -11.6f, -1, 1.2f, 1.1f, 1.2f)
            .c(0xF4A6B8, -3.6f, -10.2f, -1.05f, 1.6f, 1.4f, 0.2f)
            .p(1.2f, -9.4f, -1, 3, 1.6f, 1.2f).p(1.6f, -10.6f, -1, 2.2f, 1.3f, 1.2f).p(2.2f, -11.6f, -1, 1.2f, 1.1f, 1.2f)
            .c(0xF4A6B8, 2, -10.2f, -1.05f, 1.6f, 1.4f, 0.2f)
            .p(-4.3f, -8.5f, -1.2f, 8.6f, 0.6f, 1.6f)        // Haarreif
            .build();

    public static final VoxelModel HAT_WITCH = VoxelModel.builder()
            .p(-6.5f, -8.6f, -6.5f, 13, 0.6f, 13)
            .p(-4.2f, -11.2f, -4.2f, 8.4f, 2.7f, 8.4f)
            .s(-4.3f, -9.8f, -4.3f, 8.6f, 1.1f, 8.6f)
            .c(GOLD, -1, -9.9f, -4.45f, 2, 1.3f, 0.3f)
            .p(-3.2f, -13.4f, -2.7f, 6.4f, 2.3f, 6.4f)
            .p(-2.2f, -15.4f, -1.5f, 4.4f, 2.1f, 4.4f)
            .p(-1.3f, -17, -0.2f, 2.6f, 1.7f, 2.6f)
            .p(-0.6f, -18, 1.2f, 1.2f, 1.2f, 1.8f)
            .build();

    public static final VoxelModel HAT_TOP = VoxelModel.builder()
            .p(-5.8f, -8.6f, -5.8f, 11.6f, 0.6f, 11.6f)
            .p(-3.8f, -15.5f, -3.8f, 7.6f, 7, 7.6f)
            .c(0x8B1A1A, -3.9f, -10, -3.9f, 7.8f, 1.3f, 7.8f)
            .build();

    public static final VoxelModel HAT_VIKING = VoxelModel.builder()
            .p(-4.5f, -10.4f, -4.5f, 9, 2.8f, 9)
            .p(-3.6f, -11.4f, -3.6f, 7.2f, 1, 7.2f)
            .s(-4.7f, -8, -4.7f, 9.4f, 0.9f, 9.4f)
            .s(-0.6f, -10.6f, -4.8f, 1.2f, 3, 0.4f)
            .s(-0.6f, -8, -4.9f, 1.2f, 3, 0.6f)               // Nasenschutz
            .group("vh_l", -4.4f, -9.4f, 0, 0, 0, -10)
                .c(CREAM, -2.4f, -1, -0.9f, 2.4f, 1.8f, 1.8f)
                .c(CREAM, -3.8f, -3, -0.7f, 1.6f, 2.4f, 1.4f)
                .c(CREAM, -4.4f, -5, -0.5f, 1.1f, 2.2f, 1)
            .end()
            .group("vh_r", 4.4f, -9.4f, 0, 0, 0, 10)
                .c(CREAM, 0, -1, -0.9f, 2.4f, 1.8f, 1.8f)
                .c(CREAM, 2.2f, -3, -0.7f, 1.6f, 2.4f, 1.4f)
                .c(CREAM, 3.3f, -5, -0.5f, 1.1f, 2.2f, 1)
            .end()
            .build();

    public static final VoxelModel HAT_CAP = VoxelModel.builder()
            .p(-4.3f, -9, -4.3f, 8.6f, 1.6f, 8.6f)
            .p(-3.8f, -9.6f, -3.8f, 7.6f, 0.6f, 7.6f)
            .p(-4, -7.6f, -8.2f, 8, 0.5f, 4)
            .s(-0.6f, -10, -0.6f, 1.2f, 0.5f, 1.2f)
            .c(0xFFFFFF, -1.5f, -8.8f, -4.4f, 3, 1.2f, 0.2f) // Logo
            .build();

    public static final VoxelModel HAT_CRYSTAL = VoxelModel.builder()
            .group("crystal", 0, -13, 0)
                .glassP(0.8f, -1, -3, -1, 2, 6, 2)
                .glassP(0.7f, -1.6f, -1.8f, -1.6f, 3.2f, 3.6f, 3.2f)
                .glowP(0.7f, -0.5f, -2.2f, -0.5f, 1, 4.4f, 1)
            .end()
            .build();

    // ========================= Rücken =========================

    public static final VoxelModel BACK_CROSSED = VoxelModel.builder()
            .group("sword1", 0, 6, 2.6f, 0, 0, 40)
                .c(STEEL, -0.5f, -9, -0.3f, 1, 12, 0.6f).c(0xFFFFFF, -0.15f, -9, -0.35f, 0.3f, 12, 0.1f)
                .c(GOLD, -2, 3, -0.6f, 4, 0.8f, 1.2f).p(-0.5f, 3.8f, -0.5f, 1, 3.2f, 1).c(GOLD, -0.7f, 7, -0.7f, 1.4f, 0.8f, 1.4f)
            .end()
            .group("sword2", 0, 6, 3.4f, 0, 0, -40)
                .c(STEEL, -0.5f, -9, -0.3f, 1, 12, 0.6f).c(0xFFFFFF, -0.15f, -9, -0.35f, 0.3f, 12, 0.1f)
                .c(GOLD, -2, 3, -0.6f, 4, 0.8f, 1.2f).p(-0.5f, 3.8f, -0.5f, 1, 3.2f, 1).c(GOLD, -0.7f, 7, -0.7f, 1.4f, 0.8f, 1.4f)
            .end()
            .build();

    public static final VoxelModel BACK_CAPE = VoxelModel.builder()
            .group("cape", 0, 0, 2.2f)
                .p(-5, 0, 0, 10, 16, 0.8f)
                .s(-5, 15, -0.05f, 10, 1, 0.9f)
                .c(GOLD, -5.1f, -0.2f, -0.05f, 10.2f, 0.8f, 0.9f)
                .c(GOLD, -1, 4, 0.8f, 2, 2, 0.1f)
            .end()
            .build();

    public static final VoxelModel BACK_BACKPACK = VoxelModel.builder()
            .p(-3.6f, 1, 2, 7.2f, 8.5f, 3.2f)
            .s(-3.7f, 0.6f, 2, 7.4f, 3, 3.4f)                 // Klappe
            .s(-2.6f, 5.5f, 5.2f, 5.2f, 3, 1)                 // Seitentasche
            .c(GOLD, -0.6f, 3.2f, 5.4f, 1.2f, 0.8f, 0.2f)
            .c(0x3B2A1A, -3, -0.3f, -2.3f, 1.2f, 1, 4.6f)      // Träger
            .c(0x3B2A1A, 1.8f, -0.3f, -2.3f, 1.2f, 1, 4.6f)
            .c(0x3B2A1A, -3, 0, -2.3f, 1.2f, 7, 0.4f)
            .c(0x3B2A1A, 1.8f, 0, -2.3f, 1.2f, 7, 0.4f)
            .build();

    public static final VoxelModel BACK_QUIVER = VoxelModel.builder()
            .group("q", 1, 5, 2.2f, 0, 0, 25)
                .p(-1.6f, -4, 0, 3.2f, 11, 3.2f)
                .s(-1.7f, -4.3f, -0.1f, 3.4f, 1, 3.4f)
                .s(-1.7f, 5, -0.1f, 3.4f, 1, 3.4f)
                .c(0x8B6B3A, -1, -7, 0.8f, 0.5f, 3, 0.5f).c(0xEEEEEE, -1.2f, -8, 0.6f, 0.9f, 1.4f, 0.9f)
                .c(0x8B6B3A, 0.3f, -7.6f, 1.6f, 0.5f, 3.6f, 0.5f).c(0xE04040, 0.1f, -8.6f, 1.4f, 0.9f, 1.4f, 0.9f)
                .c(0x8B6B3A, 0.6f, -6.6f, 0.5f, 0.5f, 2.6f, 0.5f).c(0xEEEEEE, 0.4f, -7.6f, 0.3f, 0.9f, 1.4f, 0.9f)
            .end()
            .c(0x3B2A1A, -4.2f, -0.2f, -2.2f, 8.4f, 0.8f, 0.4f)
            .build();

    public static final VoxelModel BACK_GUITAR = VoxelModel.builder()
            .group("g", 0, 6, 2.2f, 0, 0, -35)
                .p(-3.2f, 2, 0, 6.4f, 6.5f, 1.8f)
                .p(-2.5f, -1, 0, 5, 3.2f, 1.8f)
                .c(0x222222, -0.9f, 2.4f, 1.81f, 1.8f, 1.8f, 0.1f)
                .c(WOOD, -0.6f, -10, 0.4f, 1.2f, 9.2f, 1)
                .s(-0.9f, -12.2f, 0.3f, 1.8f, 2.4f, 1.2f)
                .c(0xEEEEEE, -0.35f, -10, 1.42f, 0.15f, 15, 0.1f)
                .c(0xEEEEEE, 0.2f, -10, 1.42f, 0.15f, 15, 0.1f)
                .c(WOOD, -1.5f, 6.5f, 1.81f, 3, 0.6f, 0.15f)
            .end()
            .build();

    public static final VoxelModel BACK_JETPACK = VoxelModel.builder()
            .p(-3.8f, 1, 2, 3.2f, 8, 3.2f)
            .p(0.6f, 1, 2, 3.2f, 8, 3.2f)
            .s(-3.8f, 0.4f, 2, 3.2f, 1, 3.2f).s(0.6f, 0.4f, 2, 3.2f, 1, 3.2f)
            .c(0x444444, -0.6f, 2, 2, 1.2f, 6, 2.4f)
            .c(0x444444, -3.2f, 9, 2.6f, 2, 1.2f, 2).c(0x444444, 1.2f, 9, 2.6f, 2, 1.2f, 2)
            .glowC(0xFF3B30, 1f, -0.3f, 3, 4.45f, 0.6f, 0.6f, 0.1f)
            .glowC(0x2BB673, 1f, -0.3f, 4.2f, 4.45f, 0.6f, 0.6f, 0.1f)
            .group("flame", 0, 10.2f, 3.6f)
                .glowC(0xFF8A1A, 0.9f, -3, 0, -0.8f, 1.6f, 3, 1.6f).glowC(0xFFE066, 0.9f, -2.6f, 0, -0.4f, 0.8f, 1.8f, 0.8f)
                .glowC(0xFF8A1A, 0.9f, 1.4f, 0, -0.8f, 1.6f, 3, 1.6f).glowC(0xFFE066, 0.9f, 1.8f, 0, -0.4f, 0.8f, 1.8f, 0.8f)
            .end()
            .build();

    public static final VoxelModel BACK_SHIELD = VoxelModel.builder()
            .s(-4.2f, 0.6f, 2.2f, 8.4f, 10, 0.8f)
            .p(-3.6f, 1.2f, 2.9f, 7.2f, 8.8f, 0.7f)
            .p(-2.6f, 10, 2.9f, 5.2f, 1, 0.7f)
            .c(GOLD, -1.1f, 4.4f, 3.5f, 2.2f, 2.2f, 0.6f)
            .c(0xEEEEEE, -0.4f, 1.6f, 3.55f, 0.8f, 8, 0.1f)
            .c(0xEEEEEE, -3.2f, 5.1f, 3.55f, 6.4f, 0.8f, 0.1f)
            .build();

    /** Katana in der Scheide (vom Begleiter wiederverwendet). */
    public static VoxelModel katana() {
        return CompanionModels.KATANA;
    }

    /** Samurai-Helm (vom Begleiter wiederverwendet). */
    public static VoxelModel kabuto() {
        return CompanionModels.KABUTO;
    }
}
