package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.render.VoxelModel;

/**
 * Eigene 3D-Modelle der Begleiter (aus Würfeln gebaut).
 * Einheiten: Pixel (1/16 Block), Y zeigt nach unten, vorne = -Z.
 */
public final class CompanionModels {
    private CompanionModels() {}

    static final int GOLD = 0xE8B83A;
    static final int DARK = 0x1C1C22;
    static final int STEEL = 0xDDE3EA;
    static final int CREAM = 0xEDE3C8;

    /**
     * Samurai-Helm (Kabuto) für einen 8 Pixel breiten Kopf.
     * Ursprung = Mitte der Kopf-Oberseite. Hauptfarbe = Rüstungsfarbe.
     */
    public static final VoxelModel KABUTO = VoxelModel.builder()
            // Helmschale
            .p(-4.3f, -2, -4.3f, 8.6f, 2.5f, 8.6f)
            .p(-3.3f, -3, -3.3f, 6.6f, 1, 6.6f)
            .s(-0.6f, -3.6f, -3, 1.2f, 0.6f, 6)            // Mittelkamm
            // Nackenschutz (Shikoro): zwei kurze Stufen am Hinterkopf
            .s(-4.7f, 0.5f, -0.5f, 9.4f, 1, 5)
            .p(-5, 1.5f, 0.5f, 10, 1, 4.2f)
            // Seitenklappen (Fukigaeshi)
            .s(-5.1f, -0.4f, -4.3f, 0.9f, 2, 2)
            .s(4.2f, -0.4f, -4.3f, 0.9f, 2, 2)
            // Stirnrand in Gold
            .c(GOLD, -4.4f, 0.2f, -4.7f, 8.8f, 0.6f, 0.6f)
            // Stirnplatte + Hörner (Kuwagata) – zur Drehung in Gruppen
            .group("crest", 0, -1, -4.6f)
                .c(GOLD, -0.9f, -0.9f, -0.6f, 1.8f, 1.8f, 0.6f)
                .glowC(0xFF3B30, 1f, -0.4f, -0.4f, -0.9f, 0.8f, 0.8f, 0.4f)
                .group("horn_l", -0.8f, -0.3f, -0.3f, 0, 0, 28)
                    .c(GOLD, -0.4f, -5.5f, -0.3f, 0.8f, 5.5f, 0.5f)
                .end()
                .group("horn_r", 0.8f, -0.3f, -0.3f, 0, 0, -28)
                    .c(GOLD, -0.4f, -5.5f, -0.3f, 0.8f, 5.5f, 0.5f)
                .end()
            .end()
            .build();

    /**
     * Mini-Katana. Ursprung = Stichblatt (Tsuba). Griff zeigt nach -Y, Klinge/Scheide nach +Y.
     * Gruppen "sheath" (Scheide) und "blade" (Klinge) werden je nach Zustand ein-/ausgeblendet.
     */
    public static final VoxelModel KATANA = VoxelModel.builder()
            // Griff mit Wicklung (Hauptfarbe) und Knauf
            .p(-0.5f, -4.4f, -0.5f, 1, 4.4f, 1)
            .c(GOLD, -0.6f, -5, -0.6f, 1.2f, 0.6f, 1.2f)
            .c(0xF2F2F2, -0.55f, -3.4f, -0.55f, 1.1f, 0.3f, 1.1f)
            .c(0xF2F2F2, -0.55f, -1.8f, -0.55f, 1.1f, 0.3f, 1.1f)
            // Stichblatt
            .c(GOLD, -1.3f, -0.1f, -1.3f, 2.6f, 0.5f, 2.6f)
            .group("sheath", 0, 0, 0)
                .c(DARK, -0.7f, 0.4f, -0.9f, 1.4f, 10.5f, 1.8f)
                .s(-0.75f, 3, -0.95f, 1.5f, 0.5f, 1.9f)
                .c(GOLD, -0.75f, 10.5f, -0.95f, 1.5f, 0.7f, 1.9f)
            .end()
            .group("blade", 0, 0, 0)
                .c(STEEL, -0.3f, 0.4f, -0.8f, 0.6f, 10, 1.6f)
                .c(0xFFFFFF, -0.35f, 0.4f, -0.95f, 0.7f, 10, 0.3f)
                .c(STEEL, -0.2f, 10.4f, -0.4f, 0.4f, 0.8f, 0.8f)
            .end()
            .build();

    /**
     * Drachenbaby. Ursprung = Boden unter der Mitte. Hauptfarbe = Schuppen, Zweitfarbe = Bauch/Flügelhaut.
     * Animierbare Gruppen: neck, head, jaw, wing_l, wing_r, tail, tail2, leg_fl, leg_fr, leg_bl, leg_br.
     */
    public static final VoxelModel DRAGON = VoxelModel.builder()
            .group("body", 0, -5.5f, 0)
                .p(-3, -2.5f, -4.5f, 6, 5, 9)
                .s(-2.5f, 1.8f, -3.5f, 5, 1, 7)                 // Bauch
                .s(-0.5f, -3.5f, -3, 1, 1, 1)                  // Rückenstacheln
                .s(-0.5f, -3.5f, -0.5f, 1, 1, 1)
                .s(-0.5f, -3.5f, 2, 1, 1, 1)
                .group("neck", 0, -1, -4)
                    .p(-1.5f, -4, -2.5f, 3, 4.5f, 3)
                    .s(-0.5f, -4.5f, -0.5f, 1, 1, 1)
                    .group("head", 0, -4, -1)
                        .p(-2.5f, -3.5f, -4, 5, 4, 5)
                        .p(-1.6f, -2, -7, 3.2f, 2, 3.2f)          // Schnauze
                        .c(0x111111, -1.2f, -1.9f, -7.05f, 0.6f, 0.5f, 0.2f) // Nasenlöcher
                        .c(0x111111, 0.6f, -1.9f, -7.05f, 0.6f, 0.5f, 0.2f)
                        .glowC(0xFFE24A, 1f, -2.55f, -2.6f, -3.2f, 0.3f, 1, 1.2f) // Augen
                        .glowC(0xFFE24A, 1f, 2.25f, -2.6f, -3.2f, 0.3f, 1, 1.2f)
                        .c(CREAM, -2, -5.5f, 0, 1, 2.5f, 1)           // Hörner
                        .c(CREAM, 1, -5.5f, 0, 1, 2.5f, 1)
                        .group("jaw", 0, 0.5f, -3.5f)
                            .s(-1.4f, 0, -3.3f, 2.8f, 0.8f, 3.3f)
                        .end()
                    .end()
                .end()
                .group("wing_l", 3, -2, -1.5f)
                    .p(0, -0.5f, -0.5f, 9, 1, 1)
                    .glassP(0.9f, 0, 0, 0.5f, 9, 0.3f, 6)
                    .s(0.5f, 0.05f, 0.5f, 8, 0.25f, 5)
                .end()
                .group("wing_r", -3, -2, -1.5f)
                    .p(-9, -0.5f, -0.5f, 9, 1, 1)
                    .glassP(0.9f, -9, 0, 0.5f, 9, 0.3f, 6)
                    .s(-8.5f, 0.05f, 0.5f, 8, 0.25f, 5)
                .end()
                .group("tail", 0, -0.5f, 4.5f)
                    .p(-1.5f, -1.5f, 0, 3, 3, 4.5f)
                    .group("tail2", 0, 0, 4.5f)
                        .p(-1, -1, 0, 2, 2, 4.5f)
                        .s(-1.8f, -0.4f, 3.5f, 3.6f, 0.8f, 2.5f)
                    .end()
                .end()
            .end()
            .group("leg_fl", -2, -3.2f, -2.5f).s(-1, 0, -1, 2, 3.2f, 2).end()
            .group("leg_fr", 2, -3.2f, -2.5f).s(-1, 0, -1, 2, 3.2f, 2).end()
            .group("leg_bl", -2, -3.2f, 2.5f).s(-1, 0, -1, 2, 3.2f, 2).end()
            .group("leg_br", 2, -3.2f, 2.5f).s(-1, 0, -1, 2, 3.2f, 2).end()
            .build();
}
