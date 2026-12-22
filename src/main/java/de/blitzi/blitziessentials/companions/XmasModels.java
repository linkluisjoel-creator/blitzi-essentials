package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.render.VoxelModel;

/**
 * Weihnachts-Outfit der Begleiter (Weihnachtsmütze, Schal) und der Schneemann.
 * Einheiten: Pixel (1/16 Block), Y nach unten, vorne = -Z.
 */
public final class XmasModels {
    private XmasModels() {}

    static final int RED = 0xD42A2A;
    static final int RED_DARK = 0xA81E22;
    static final int WHITE = 0xF6F7FB;
    static final int SNOW = 0xF2F6FF;
    static final int SNOW_SHADE = 0xD8E2F0;
    static final int COAL = 0x1E1E24;
    static final int CARROT = 0xF08A24;
    static final int STICK = 0x6B4A2B;

    /**
     * Weihnachtsmütze für einen 8 Pixel breiten Kopf. Ursprung = Mitte der Kopf-Oberseite.
     * Die Spitze knickt nach hinten-rechts ab und trägt einen Bommel.
     */
    public static final VoxelModel SANTA_HAT = VoxelModel.builder()
            .c(WHITE, -4.4f, -0.6f, -4.4f, 8.8f, 1.8f, 8.8f)          // weißer Rand
            .c(RED, -3.8f, -2.6f, -3.8f, 7.6f, 2, 7.6f)               // Mütze unten
            .c(RED, -3f, -4.2f, -3f, 6, 1.6f, 6)
            .group("tip", 0, -4.2f, 0, -25, 0, -30)                   // Spitze kippt ab
                .c(RED_DARK, -2.2f, -1.6f, -2.2f, 4.4f, 1.6f, 4.4f)
                .c(RED_DARK, -1.4f, -3f, -1.4f, 2.8f, 1.4f, 2.8f)
                .c(RED_DARK, -0.8f, -4.2f, -0.8f, 1.6f, 1.2f, 1.6f)
                .c(WHITE, -1.4f, -6.2f, -1.4f, 2.8f, 2.4f, 2.8f)      // Bommel
            .end()
            .build();

    /** Schal um den Hals der Samurai-Männchen (Gruppe "body", Hals bei y=-5). Hauptfarbe = Rüstungsfarbe nicht genutzt: fest Rot/Weiß. */
    public static final VoxelModel SCARF = VoxelModel.builder()
            .c(RED, -3.1f, -5.6f, -2.1f, 6.2f, 1.3f, 4.2f)
            .c(WHITE, -3.15f, -5.1f, -2.15f, 6.3f, 0.35f, 4.3f)
            .group("end", -1.6f, -4.4f, -2.1f, -8, 0, 6)
                .c(RED, -0.8f, 0, -0.5f, 1.6f, 3.6f, 0.6f)
                .c(WHITE, -0.85f, 1.2f, -0.55f, 1.7f, 0.4f, 0.7f)
                .c(WHITE, -0.85f, 3.2f, -0.55f, 1.7f, 0.5f, 0.7f)
            .end()
            .build();

    /**
     * Schneemann. Ursprung = Boden unter der Mitte. Zweitfarbe = Schal (Rüstungsfarbe).
     * Gruppen: body (wackelt), head, arm_l, arm_r, hat (Zylinder).
     */
    public static final VoxelModel SNOWMAN = VoxelModel.builder()
            .group("body", 0, 0, 0)
                // untere Kugel (8×7×8, mit abgerundeten Kanten)
                .c(SNOW, -4, -7, -4, 8, 7, 8)
                .c(SNOW, -4.6f, -5.8f, -3.4f, 9.2f, 4.6f, 6.8f)
                .c(SNOW, -3.4f, -5.8f, -4.6f, 6.8f, 4.6f, 9.2f)
                .c(SNOW_SHADE, -3.6f, -0.4f, -3.6f, 7.2f, 0.4f, 7.2f)
                // mittlere Kugel
                .c(SNOW, -3, -12, -3, 6, 5.2f, 6)
                .c(SNOW, -3.5f, -11.2f, -2.5f, 7, 3.6f, 5)
                .c(SNOW, -2.5f, -11.2f, -3.5f, 5, 3.6f, 7)
                // Kohle-Knöpfe
                .c(COAL, -0.6f, -10.6f, -3.6f, 1.2f, 1.2f, 0.4f)
                .c(COAL, -0.6f, -8.6f, -3.6f, 1.2f, 1.2f, 0.4f)
                .c(COAL, -0.6f, -5.4f, -4.7f, 1.2f, 1.2f, 0.4f)
                // Schal in Rüstungsfarbe
                .s(-3.2f, -12.6f, -3.2f, 6.4f, 1.4f, 6.4f)
                .group("scarf_end", 1.6f, -11.4f, -3.2f, -6, 0, -8)
                    .s(-0.8f, 0, -0.6f, 1.6f, 3.8f, 0.6f)
                    .c(WHITE, -0.85f, 3.2f, -0.65f, 1.7f, 0.6f, 0.7f)
                .end()
                .group("arm_l", -3.2f, -10, 0, 0, 0, 40)
                    .c(STICK, -0.4f, 0, -0.4f, 0.8f, 5.5f, 0.8f)
                    .c(STICK, -0.35f, 3.6f, -0.35f, 0.7f, 0.7f, 2.2f)
                .end()
                .group("arm_r", 3.2f, -10, 0, 0, 0, -40)
                    .c(STICK, -0.4f, 0, -0.4f, 0.8f, 5.5f, 0.8f)
                    .c(STICK, -0.35f, 3.2f, -1.8f, 0.7f, 0.7f, 2.2f)
                .end()
                .group("head", 0, -12.6f, 0)
                    .c(SNOW, -2.5f, -5, -2.5f, 5, 5, 5)
                    .c(SNOW, -2.9f, -4.4f, -2.1f, 5.8f, 3.8f, 4.2f)
                    .c(SNOW, -2.1f, -4.4f, -2.9f, 4.2f, 3.8f, 5.8f)
                    .c(COAL, -1.7f, -3.6f, -2.95f, 0.9f, 0.9f, 0.3f)    // Augen
                    .c(COAL, 0.8f, -3.6f, -2.95f, 0.9f, 0.9f, 0.3f)
                    .c(CARROT, -0.45f, -2.6f, -5.2f, 0.9f, 0.9f, 2.4f)  // Karottennase
                    .c(CARROT, -0.3f, -2.45f, -6, 0.6f, 0.6f, 0.9f)
                    .c(COAL, -1.6f, -1.3f, -2.95f, 0.6f, 0.6f, 0.3f)    // Lächeln
                    .c(COAL, -0.8f, -0.9f, -2.95f, 0.6f, 0.6f, 0.3f)
                    .c(COAL, 0.2f, -0.9f, -2.95f, 0.6f, 0.6f, 0.3f)
                    .c(COAL, 1.0f, -1.3f, -2.95f, 0.6f, 0.6f, 0.3f)
                    .group("hat", 0, -5, 0)
                        .c(COAL, -3.4f, -0.5f, -3.4f, 6.8f, 0.6f, 6.8f)  // Krempe
                        .c(COAL, -2.3f, -4.4f, -2.3f, 4.6f, 4, 4.6f)
                        .s(-2.35f, -1.5f, -2.35f, 4.7f, 0.9f, 4.7f)     // Hutband
                    .end()
                .end()
            .end()
            .build();
}
