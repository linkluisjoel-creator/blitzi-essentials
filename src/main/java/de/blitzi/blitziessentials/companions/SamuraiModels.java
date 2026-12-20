package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.render.VoxelModel;

/**
 * Kleine Samurai-Männchen (Chibi-Stil: großer Kopf, kleiner Körper).
 * Einheiten: Pixel, Y nach unten, Füße bei 0, vorne = -Z.
 * Hauptfarbe = Rüstung (Dō, Schulterplatten), Zweitfarbe = Rüstungsschurz.
 * Kopfbedeckungen sind eigene Modelle und werden auf die Gruppe "head" gesetzt.
 */
public final class SamuraiModels {
    private SamuraiModels() {}

    static final int SKIN = 0xF1C27D;
    static final int HAIR = 0x1A1A1A;
    static final int HAKAMA = 0x2B2B3A;
    static final int CLOTH = 0x3A3F55;
    static final int GOLD = CompanionModels.GOLD;

    /** Körper. Gruppen: body, head, arm_l, arm_r, hand_r, leg_l, leg_r. Kopf-Oberseite bei y=-7 (in "head"), Kopf 7 breit. */
    public static final VoxelModel BODY = VoxelModel.builder()
            .group("leg_l", -1.3f, -5, 0)
                .c(HAKAMA, -1.3f, 0, -1.3f, 2.6f, 4.3f, 2.6f)
                .c(0x111111, -1.3f, 4.3f, -1.6f, 2.6f, 0.7f, 2.9f)      // Sandale
            .end()
            .group("leg_r", 1.3f, -5, 0)
                .c(HAKAMA, -1.3f, 0, -1.3f, 2.6f, 4.3f, 2.6f)
                .c(0x111111, -1.3f, 4.3f, -1.6f, 2.6f, 0.7f, 2.9f)
            .end()
            .group("body", 0, -5, 0)
                .c(CLOTH, -2.6f, -5, -1.6f, 5.2f, 5, 3.2f)              // Kimono
                .p(-2.9f, -4.8f, -1.9f, 5.8f, 3.8f, 3.8f)               // Brustpanzer (Dō)
                .c(GOLD, -2.95f, -3.4f, -1.95f, 5.9f, 0.35f, 0.1f)      // Zierlinien
                .c(GOLD, -2.95f, -2.2f, -1.95f, 5.9f, 0.35f, 0.1f)
                .c(0x1C1C22, -3, -1.1f, -2, 6, 0.8f, 4)                 // Gürtel (Obi)
                .s(-3.3f, -0.4f, -2.2f, 6.6f, 2, 4.4f)                  // Rüstungsschurz (Kusazuri)
            .end()
            .group("arm_l", -3.3f, -9.4f, 0)
                .p(-1.6f, -0.6f, -1.6f, 2.4f, 2, 3.2f)                  // Schulterplatte (Sode)
                .c(CLOTH, -1.1f, 0, -1.1f, 2.2f, 3.6f, 2.2f)
                .c(SKIN, -1, 3.6f, -1, 2, 1.3f, 2)                      // Hand
            .end()
            .group("arm_r", 3.3f, -9.4f, 0)
                .p(-0.8f, -0.6f, -1.6f, 2.4f, 2, 3.2f)
                .c(CLOTH, -1.1f, 0, -1.1f, 2.2f, 3.6f, 2.2f)
                .c(SKIN, -1, 3.6f, -1, 2, 1.3f, 2)
                .group("hand_r", 0, 4.3f, 0).end()
            .end()
            .group("head", 0, -10, 0)
                .c(SKIN, -3.5f, -7, -3.5f, 7, 7, 7)
                .c(HAIR, -3.6f, -7.2f, -3.6f, 7.2f, 2.2f, 7.2f)         // Haare oben
                .c(HAIR, -3.6f, -5, 1.5f, 7.2f, 4, 2.1f)                // Haare hinten
                .c(HAIR, -0.8f, -8.6f, -0.5f, 1.6f, 1.6f, 3)            // Haarknoten (Chonmage)
                .c(0x1A1A1A, -2.2f, -3.9f, -3.56f, 1.1f, 1.4f, 0.1f)    // Augen
                .c(0x1A1A1A, 1.1f, -3.9f, -3.56f, 1.1f, 1.4f, 0.1f)
                .c(0xFFFFFF, -2.2f, -3.9f, -3.58f, 0.5f, 0.5f, 0.1f)    // Glanzpunkte
                .c(0xFFFFFF, 1.1f, -3.9f, -3.58f, 0.5f, 0.5f, 0.1f)
                .c(0x2A1A10, -2.4f, -4.7f, -3.56f, 1.6f, 0.4f, 0.1f)    // Augenbrauen
                .c(0x2A1A10, 0.8f, -4.7f, -3.56f, 1.6f, 0.4f, 0.1f)
                .c(0xC0604A, -0.6f, -1.6f, -3.56f, 1.2f, 0.4f, 0.1f)    // Mund
            .end()
            .build();

    /** Strohhut (Kasa) für den Rōnin. Ursprung = Mitte der Kopf-Oberseite (Kopf 8 breit). */
    public static final VoxelModel KASA = VoxelModel.builder()
            .c(0xD8B76A, -7, 0, -7, 14, 0.7f, 14)
            .c(0xC9A657, -5, -0.8f, -5, 10, 0.8f, 10)
            .c(0xD8B76A, -3, -1.8f, -3, 6, 1, 6)
            .c(0xC9A657, -1.2f, -2.6f, -1.2f, 2.4f, 0.8f, 2.4f)
            .p(-5.05f, -0.5f, -5.05f, 10.1f, 0.4f, 10.1f)              // Hutband in Rüstungsfarbe
            .build();

    /** Ninja-Kapuze mit Maske und Stirnband (Stirnband/Knoten in Rüstungsfarbe). */
    public static final VoxelModel NINJA = VoxelModel.builder()
            .c(0x1E1E26, -4.2f, -0.6f, -4.2f, 8.4f, 3.2f, 8.4f)         // Kapuze oben
            .c(0x1E1E26, -4.2f, 2.6f, -1, 8.4f, 5.6f, 5.2f)             // Kapuze hinten
            .c(0x1E1E26, -4.2f, 5.2f, -4.2f, 8.4f, 3, 3.2f)             // Maske unten
            .p(-4.3f, 1.7f, -4.3f, 8.6f, 1, 8.6f)                       // Stirnband
            .c(GOLD, -1, 1.65f, -4.4f, 2, 1.1f, 0.2f)                   // Metallplatte
            .group("knot", 0, 2.2f, 4.3f, 20, 0, 0)
                .p(-1.6f, -0.4f, 0, 1, 0.8f, 3.5f)
                .p(0.6f, -0.4f, 0, 1, 0.8f, 3)
            .end()
            .build();

    /** Umhang (Jinbaori) für den Shōgun, an der Gruppe "body". */
    public static final VoxelModel CAPE = VoxelModel.builder()
            .group("cape", 0, -5, 2)
                .s(-3.4f, 0, 0, 6.8f, 6.5f, 0.6f)
                .c(GOLD, -3.4f, 6.2f, -0.05f, 6.8f, 0.4f, 0.7f)
                .c(GOLD, -0.8f, 1.5f, 0.6f, 1.6f, 1.6f, 0.1f)          // Wappen
            .end()
            .build();
}
