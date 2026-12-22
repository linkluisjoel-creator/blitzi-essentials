package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.companions.CompanionModels;
import de.blitzi.blitziessentials.render.VoxelModel;

/**
 * 3D-Modelle aller Cosmetics (aus Würfeln). Einheiten: Pixel, Y nach unten, vorne = -Z.
 *
 * Rücken-Items: Ursprung = Körper-Drehpunkt (Hals), Rücken-Oberfläche bei z=2, Körper von y=0 bis 12.
 */
public final class CosmeticModels {
    private CosmeticModels() {}

    static final int GOLD = 0xF2C23A;
    static final int STEEL = 0xD5DCE3;
    static final int DARK = 0x1C1C22;
    static final int WOOD = 0x6B4423;
    static final int CREAM = 0xEDE3C8;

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

    public static final VoxelModel BACK_BOW = VoxelModel.builder()
            .group("bow", 0, 6, 2.3f, 0, 0, 35)
                .s(-0.6f, -1.6f, 0, 1.2f, 3.2f, 1)                                    // Griff
                .p(0.2f, -4.6f, 0.1f, 0.9f, 3.2f, 0.8f).p(0.2f, 1.4f, 0.1f, 0.9f, 3.2f, 0.8f)
                .p(0.9f, -7.2f, 0.1f, 0.9f, 2.8f, 0.8f).p(0.9f, 4.4f, 0.1f, 0.9f, 2.8f, 0.8f)
                .p(1.7f, -8.8f, 0.1f, 0.8f, 1.8f, 0.8f).p(1.7f, 7.0f, 0.1f, 0.8f, 1.8f, 0.8f)
                .c(GOLD, 1.8f, -9.4f, 0.15f, 0.7f, 0.7f, 0.7f).c(GOLD, 1.8f, 8.7f, 0.15f, 0.7f, 0.7f, 0.7f)
                .c(CREAM, 2.35f, -8.8f, 0.4f, 0.15f, 17.6f, 0.15f)                    // Sehne
            .end()
            .build();

    public static final VoxelModel BACK_TRIDENT = VoxelModel.builder()
            .group("trident", 0, 6, 2.6f, 0, 0, -32)
                .p(-0.4f, -8, -0.4f, 0.8f, 19, 0.8f)                                  // Schaft
                .s(-0.6f, 2, -0.6f, 1.2f, 2, 1.2f)                                    // Griffwicklung
                .c(0x6FE0D0, -2.4f, -9, -0.5f, 4.8f, 1, 1)                            // Querstück
                .c(0x6FE0D0, -0.5f, -13.5f, -0.5f, 1, 4.5f, 1)                        // Mittelzacke
                .c(0x6FE0D0, -2.4f, -12, -0.5f, 1, 3, 1).c(0x6FE0D0, 1.4f, -12, -0.5f, 1, 3, 1)
                .c(0xBFFFF6, -0.3f, -14.4f, -0.3f, 0.6f, 1, 0.6f)
                .c(0xBFFFF6, -2.2f, -12.8f, -0.3f, 0.6f, 0.9f, 0.6f).c(0xBFFFF6, 1.6f, -12.8f, -0.3f, 0.6f, 0.9f, 0.6f)
            .end()
            .build();

    public static final VoxelModel BACK_AXE = VoxelModel.builder()
            .group("axe", 0, 6, 2.6f, 0, 0, 38)
                .c(WOOD, -0.5f, -6, -0.4f, 1, 16, 0.8f)                               // Stiel
                .s(-0.7f, 6, -0.6f, 1.4f, 3, 1.2f)                                    // Griff
                .p(-0.9f, -6.6f, -0.6f, 1.8f, 3, 1.2f)                                // Kopf
                .c(STEEL, 0.9f, -7.6f, -0.3f, 2.6f, 5, 0.6f).c(0xFFFFFF, 3.5f, -8.2f, -0.3f, 0.6f, 6.2f, 0.6f)
                .c(STEEL, -3.5f, -7.6f, -0.3f, 2.6f, 5, 0.6f).c(0xFFFFFF, -4.1f, -8.2f, -0.3f, 0.6f, 6.2f, 0.6f)
                .c(GOLD, -0.4f, -7.4f, -0.7f, 0.8f, 0.8f, 1.4f)
            .end()
            .build();

    // ========================= Weihnachten =========================

    /** Geschenk auf dem Rücken: Hauptfarbe = Papier, goldene Schleife. */
    public static final VoxelModel BACK_GIFT = VoxelModel.builder()
            .p(-3.6f, 1.5f, 2.1f, 7.2f, 7.2f, 5)
            .c(GOLD, -0.8f, 1.45f, 2.05f, 1.6f, 7.3f, 5.1f)
            .c(GOLD, -3.65f, 4.3f, 2.05f, 7.3f, 1.6f, 5.1f)
            .group("bow", 0, 1.5f, 4.6f)
                .c(GOLD, -2.6f, -1.6f, -0.6f, 2, 1.6f, 1.2f).c(GOLD, 0.6f, -1.6f, -0.6f, 2, 1.6f, 1.2f)
                .c(0xD9A520, -0.7f, -1.2f, -0.7f, 1.4f, 1.2f, 1.4f)
            .end()
            .c(0x3B2A1A, -3, -0.3f, -2.3f, 1, 1, 4.4f).c(0x3B2A1A, 2, -0.3f, -2.3f, 1, 1, 4.4f)
            .build();

    /** Zuckerstange: Hauptfarbe = Streifen. */
    public static final VoxelModel BACK_CANDY = VoxelModel.builder()
            .group("cane", 0, 6, 2.8f, 0, 0, 30)
                .c(0xFFFFFF, -0.8f, -5, -0.8f, 1.6f, 14, 1.6f)
                .p(-0.85f, 7, -0.85f, 1.7f, 1, 1.7f).p(-0.85f, 4, -0.85f, 1.7f, 1, 1.7f).p(-0.85f, 1, -0.85f, 1.7f, 1, 1.7f)
                .p(-0.85f, -2, -0.85f, 1.7f, 1, 1.7f).p(-0.85f, -5, -0.85f, 1.7f, 1, 1.7f)
                .c(0xFFFFFF, 0.8f, -6.6f, -0.8f, 2.2f, 1.6f, 1.6f)        // Bogen
                .p(1.6f, -6.65f, -0.85f, 0.8f, 1.7f, 1.7f)
                .c(0xFFFFFF, 3, -6.6f, -0.8f, 1.6f, 3.6f, 1.6f)
                .p(2.95f, -4.4f, -0.85f, 1.7f, 0.9f, 1.7f)
            .end()
            .build();

    /** Geschenkesack: Hauptfarbe = Sack, oben schauen Geschenke heraus. */
    public static final VoxelModel BACK_SACK = VoxelModel.builder()
            .p(-4, 3, 2, 8, 8, 5.4f)
            .p(-3.4f, 1.6f, 2.4f, 6.8f, 1.6f, 4.6f)
            .s(-2.4f, 0.6f, 2.8f, 4.8f, 1.2f, 3.8f)                       // zugeschnürt
            .c(0xD42A2A, -3.2f, -1.6f, 3, 3, 3, 3).c(GOLD, -1.95f, -1.65f, 2.95f, 0.5f, 3.1f, 3.1f)
            .c(0x2BB673, 0.4f, -2.4f, 3.4f, 2.6f, 3.4f, 2.6f).c(0xFFFFFF, 1.45f, -2.45f, 3.35f, 0.5f, 3.5f, 2.7f)
            .c(0x3B2A1A, -3, -0.3f, -2.3f, 1, 1, 4.4f).c(0x3B2A1A, 2, -0.3f, -2.3f, 1, 1, 4.4f)
            .build();

    /** Katana in der Scheide (vom Begleiter wiederverwendet). */
    public static VoxelModel katana() {
        return CompanionModels.KATANA;
    }
}
