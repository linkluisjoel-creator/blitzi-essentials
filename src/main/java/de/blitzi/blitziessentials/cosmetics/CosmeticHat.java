package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Kopf-Cosmetics (Weihnachtsmütze, Rentier-Geweih, …). Modell-Ursprung = Mitte der Kopf-Oberseite
 * (Kopf 8×8×8 Pixel, Y nach unten, vorne = -Z). Name: blitziessentials.hat.&lt;id&gt;.
 */
public record CosmeticHat(String id, String de, String en, Rarity rarity, Item icon, int defaultColor, int accent,
                          java.util.function.Supplier<VoxelModel> lazy) {

    public VoxelModel model() {
        return lazy.get();
    }

    static final int WHITE = 0xF6F7FB;
    static final int GOLD = 0xF2C23A;

    /** Weihnachtsmütze: Hauptfarbe = Mütze, Spitze mit Bommel knickt nach hinten ab. */
    static VoxelModel santa() {
        return VoxelModel.builder()
            .c(WHITE, -4.5f, -0.8f, -4.5f, 9, 2, 9)
            .p(-4f, -2.8f, -4f, 8, 2, 8)
            .p(-3.2f, -4.4f, -3.2f, 6.4f, 1.6f, 6.4f)
            .group("tip", 0, -4.4f, 0.4f, -32, 0, -14)
                .s(-2.3f, -1.6f, -2.3f, 4.6f, 1.6f, 4.6f)
                .s(-1.5f, -3f, -1.5f, 3, 1.4f, 3)
                .s(-0.9f, -4.2f, -0.9f, 1.8f, 1.2f, 1.8f)
                .c(WHITE, -1.5f, -6.4f, -1.5f, 3, 2.6f, 3)
            .end()
            .build();
    }

    /** Rentier-Geweih mit leuchtender roter Nase. Hauptfarbe = Geweih. */
    static VoxelModel antlers() {
        return VoxelModel.builder()
            .group("l", -2.6f, 0, 0, 0, 0, -18)
                .p(-0.5f, -4, -0.5f, 1, 4, 1).p(-2.2f, -4.6f, -0.5f, 2.2f, 1, 1).p(-2.6f, -6.6f, -0.5f, 1, 2.6f, 1)
                .p(-0.5f, -6.8f, -0.5f, 1, 2.8f, 1).p(-1.2f, -7.4f, -0.5f, 1, 1, 1)
            .end()
            .group("r", 2.6f, 0, 0, 0, 0, 18)
                .p(-0.5f, -4, -0.5f, 1, 4, 1).p(0, -4.6f, -0.5f, 2.2f, 1, 1).p(1.6f, -6.6f, -0.5f, 1, 2.6f, 1)
                .p(-0.5f, -6.8f, -0.5f, 1, 2.8f, 1).p(0.2f, -7.4f, -0.5f, 1, 1, 1)
            .end()
            .c(0x3B2A1A, -4.3f, -0.4f, -0.6f, 8.6f, 0.6f, 1.2f)          // Haarreif
            .glowC(0xFF2A2A, 1f, -1f, 4.2f, -4.9f, 2, 1.8f, 1.2f)          // rote Nase
            .build();
    }

    /** Elfenmütze: lange spitze Mütze mit goldenem Glöckchen. Hauptfarbe = Mütze. */
    static VoxelModel elf() {
        return VoxelModel.builder()
            .c(0xD42A2A, -4.4f, -0.8f, -4.4f, 8.8f, 1.6f, 8.8f)
            .c(WHITE, -4.45f, -0.5f, -4.45f, 8.9f, 0.4f, 8.9f)
            .p(-3.6f, -3f, -3.6f, 7.2f, 2.2f, 7.2f)
            .group("tip", 0, -3f, 0, -12, 0, 0)
                .p(-2.6f, -2.4f, -2.6f, 5.2f, 2.4f, 5.2f)
                .p(-1.8f, -4.6f, -1.8f, 3.6f, 2.2f, 3.6f)
                .group("tip2", 0, -4.6f, 0, -35, 0, 0)
                    .p(-1.1f, -2.4f, -1.1f, 2.2f, 2.4f, 2.2f)
                    .p(-0.6f, -4.4f, -0.6f, 1.2f, 2, 1.2f)
                    .c(GOLD, -0.9f, -6f, -0.9f, 1.8f, 1.6f, 1.8f)
                .end()
            .end()
            .build();
    }

    /** Ohrenschützer. Hauptfarbe = Fell. */
    static VoxelModel earmuffs() {
        return VoxelModel.builder()
            .c(0x3B3B46, -4.6f, -0.9f, -0.6f, 9.2f, 1, 1.2f)
            .c(0x3B3B46, -4.9f, -0.4f, -0.6f, 0.6f, 4, 1.2f)
            .c(0x3B3B46, 4.3f, -0.4f, -0.6f, 0.6f, 4, 1.2f)
            .p(-5.8f, 3, -1.8f, 1.8f, 3.4f, 3.6f).l(-5.9f, 3.4f, -1.4f, 0.4f, 2.6f, 2.8f)
            .p(4f, 3, -1.8f, 1.8f, 3.4f, 3.6f).l(5.5f, 3.4f, -1.4f, 0.4f, 2.6f, 2.8f)
            .build();
    }

    // ============================================================ Helfer

    /** Rundliche Scheibe (Kreuz aus zwei Würfeln) mit Mitte (cx, cz), Radius r, oben bei y, Höhe h. */
    private static void disc(VoxelModel.Builder b, float cx, float y, float cz, float r, float h, int rgb, boolean glow) {
        b.any(rgb, glow, 1f, cx - r, y, cz - r * 0.72f, r * 2, h, r * 1.44f);
        b.any(rgb, glow, 1f, cx - r * 0.72f, y, cz - r, r * 1.44f, h, r * 2);
    }

    /** Ring (Hohlscheibe) aus 8 Stücken. */
    private static void ring(VoxelModel.Builder b, float y, float r, float t, float h, int rgb, boolean glow, float alpha) {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            float x = (float) Math.cos(a) * r, z = (float) Math.sin(a) * r;
            b.any(rgb, glow, alpha, x - t, y, z - t, t * 2, h, t * 2);
        }
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            float x = (float) Math.cos(a) * r * 0.98f, z = (float) Math.sin(a) * r * 0.98f;
            b.any(rgb, glow, alpha, x - t * 0.8f, y, z - t * 0.8f, t * 1.6f, h, t * 1.6f);
        }
    }

    // ============================================================ Modelle

    /** Basecap: Kappe mit Schirm vorne (back = Schirm hinten, Snapback). */
    private static VoxelModel cap(int a, int b2, boolean back) {
        VoxelModel.Builder m = VoxelModel.builder();
        int dark = VoxelModel.darken(a, 0.8f);
        m.c(a, -4.35f, -1.4f, -4.35f, 8.7f, 3.6f, 8.7f);
        m.c(a, -3.6f, -2.1f, -3.6f, 7.2f, 0.8f, 7.2f);
        m.c(dark, -0.15f, -2.15f, -3.65f, 0.3f, 3.5f, 7.3f);              // Naht
        m.c(b2, -0.6f, -2.5f, -0.6f, 1.2f, 0.5f, 1.2f);                  // Knopf
        float zB = back ? 4.2f : -7.6f;
        m.c(b2, -3.8f, 1.7f, zB, 7.6f, 0.5f, 3.4f);                       // Schirm
        m.c(VoxelModel.darken(b2, 0.75f), -3.6f, 2.15f, zB + 0.2f, 7.2f, 0.12f, 3.0f);
        if (back) {
            m.c(VoxelModel.darken(a, 0.6f), -2f, 0.4f, -4.45f, 4f, 1.4f, 0.2f);   // Verschluss vorne sichtbar
            m.c(b2, -1.6f, -0.9f, -4.5f, 3.2f, 1.2f, 0.2f);
        } else {
            m.c(b2, -1.6f, -0.9f, -4.5f, 3.2f, 2.2f, 0.2f);                       // Aufnäher
            m.c(0xFFFFFF, -0.9f, -0.4f, -4.6f, 1.8f, 1.2f, 0.12f);
        }
        return m.build();
    }

    private static VoxelModel beanie(int a, int b2) {
        VoxelModel.Builder m = VoxelModel.builder();
        int dark = VoxelModel.darken(a, 0.82f);
        m.c(a, -4.4f, -2.4f, -4.4f, 8.8f, 4.2f, 8.8f);
        m.c(a, -3.6f, -3.4f, -3.6f, 7.2f, 1.1f, 7.2f);
        for (int i = 0; i < 6; i++) m.c(dark, -4.45f + i * 1.6f, -2.3f, -4.5f, 0.4f, 3.0f, 9.0f);   // Rippen
        m.c(b2, -4.6f, 0.6f, -4.6f, 9.2f, 1.8f, 9.2f);                   // Umschlag
        m.c(VoxelModel.darken(b2, 0.85f), -4.65f, 1.2f, -4.65f, 9.3f, 0.3f, 9.3f);
        disc(m, 0, -5.4f, 0, 1.6f, 2.2f, VoxelModel.lighten(b2, 0.2f), false);                 // Bommel
        disc(m, 0, -5.0f, 0, 1.9f, 1.4f, b2, false);
        return m.build();
    }

    private static VoxelModel crown(int metal, int gem) {
        VoxelModel.Builder m = VoxelModel.builder();
        int dark = VoxelModel.darken(metal, 0.75f);
        m.c(metal, -4.5f, -1.6f, -4.5f, 9, 2.0f, 9);
        m.c(dark, -4.55f, -0.1f, -4.55f, 9.1f, 0.4f, 9.1f);
        for (int i = 0; i < 4; i++) {
            float x = -4.5f + i * 2.67f;
            m.c(metal, x, -3.6f, -4.5f, 1.2f, 2.0f, 0.6f);
            m.c(metal, x, -3.6f, 3.9f, 1.2f, 2.0f, 0.6f);
            m.c(metal, -4.5f, -3.6f, x, 0.6f, 2.0f, 1.2f);
            m.c(metal, 3.9f, -3.6f, x, 0.6f, 2.0f, 1.2f);
            m.c(VoxelModel.lighten(metal, 0.3f), x + 0.2f, -4.2f, -4.6f, 0.8f, 0.7f, 0.7f);
        }
        m.any(gem, true, 1f, -0.8f, -1.2f, -4.75f, 1.6f, 1.4f, 0.4f);
        m.any(gem, true, 1f, -3.4f, -1.0f, -4.7f, 1.0f, 1.0f, 0.3f);
        m.any(gem, true, 1f, 2.4f, -1.0f, -4.7f, 1.0f, 1.0f, 0.3f);
        m.any(gem, true, 1f, -4.75f, -1.1f, -0.6f, 0.4f, 1.2f, 1.2f);
        m.any(gem, true, 1f, 4.35f, -1.1f, -0.6f, 0.4f, 1.2f, 1.2f);
        return m.build();
    }

    private static VoxelModel halo(int rgb) {
        VoxelModel.Builder m = VoxelModel.builder();
        VoxelModel.Builder h = m.group("halo", 0, -3.2f, 0);
        ring(h, 0, 3.6f, 0.55f, 0.6f, rgb, true, 0.95f);
        ring(h, -0.05f, 3.6f, 0.25f, 0.7f, 0xFFFFFF, true, 0.6f);
        return m.build();
    }

    private static VoxelModel horns(String type, int a, int b2) {
        VoxelModel.Builder m = VoxelModel.builder();
        switch (type) {
            case "devil" -> {
                for (int sd : new int[]{-1, 1}) {
                    VoxelModel.Builder h = m.group("h" + sd, sd * 2.6f, -0.2f, -1.5f, 0, 0, sd * 18);
                    h.c(a, -0.9f, -1.6f, -0.9f, 1.8f, 1.8f, 1.8f);
                    h.c(a, -0.7f, -3.0f, -0.6f, 1.4f, 1.6f, 1.4f);
                    h.c(VoxelModel.lighten(a, 0.15f), sd * 0.2f - 0.5f, -4.2f, -0.3f, 1.0f, 1.4f, 1.0f);
                    h.c(b2, sd * 0.5f - 0.3f, -5.0f, -0.1f, 0.6f, 1.0f, 0.6f);
                }
            }
            case "ram" -> {
                for (int sd : new int[]{-1, 1}) {
                    float x = sd * 4.2f;
                    m.c(a, x - 1f, -1.2f, -2.0f, 2.0f, 2.0f, 2.4f);
                    m.c(a, x + sd * 0.6f - 1f, -1.6f, 0.2f, 2.0f, 2.2f, 2.2f);
                    m.c(a, x + sd * 1.2f - 1f, 0.4f, 1.6f, 2.0f, 2.2f, 2.0f);
                    m.c(VoxelModel.darken(a, 0.8f), x + sd * 1.2f - 1f, 2.4f, 0.4f, 2.0f, 1.8f, 1.8f);
                    m.c(b2, x + sd * 0.8f - 0.9f, 2.6f, -1.2f, 1.8f, 1.4f, 1.6f);
                    for (int i = 0; i < 3; i++) m.c(VoxelModel.darken(a, 0.75f), x - 1.05f, -1.0f + i * 0.6f, -2.05f, 2.1f, 0.2f, 2.5f);
                }
            }
            case "unicorn" -> {
                VoxelModel.Builder h = m.group("horn", 0, -0.2f, -3.0f, -22, 0, 0);
                for (int i = 0; i < 6; i++) {
                    float w = 1.8f - i * 0.25f;
                    h.any(i % 2 == 0 ? a : b2, true, 1f, -w / 2, -1.2f - i * 1.1f, -w / 2, w, 1.1f, w);
                }
                h.any(0xFFFFFF, true, 1f, -0.25f, -8.2f, -0.25f, 0.5f, 0.9f, 0.5f);
            }
            default -> { // oni
                for (int sd : new int[]{-1, 1}) {
                    VoxelModel.Builder h = m.group("h" + sd, sd * 2.2f, -0.2f, -2.2f, -10, 0, sd * 8);
                    h.c(a, -0.9f, -2.2f, -0.9f, 1.8f, 2.4f, 1.8f);
                    h.c(a, -0.7f, -4.0f, -0.7f, 1.4f, 1.9f, 1.4f);
                    h.c(b2, -0.45f, -5.3f, -0.45f, 0.9f, 1.4f, 0.9f);
                    for (int i = 0; i < 2; i++) h.c(VoxelModel.darken(a, 0.8f), -0.95f, -1.4f - i * 1.4f, -0.95f, 1.9f, 0.25f, 1.9f);
                }
            }
        }
        return m.build();
    }

    private static VoxelModel topHat(int a, int band) {
        VoxelModel.Builder m = VoxelModel.builder();
        m.c(a, -6.2f, -0.6f, -6.2f, 12.4f, 0.7f, 12.4f);                       // Krempe
        m.c(VoxelModel.darken(a, 0.8f), -6.0f, 0.1f, -6.0f, 12f, 0.15f, 12f);
        m.c(a, -4.0f, -8.4f, -4.0f, 8f, 7.9f, 8f);
        m.c(band, -4.05f, -2.4f, -4.05f, 8.1f, 1.6f, 8.1f);                      // Band
        m.c(VoxelModel.lighten(a, 0.2f), -4.05f, -8.45f, -4.05f, 8.1f, 0.35f, 8.1f);
        m.c(VoxelModel.lighten(a, 0.25f), -3.7f, -7.6f, -4.1f, 0.4f, 5f, 0.1f);    // Glanz
        return m.build();
    }

    private static VoxelModel wizard(int a, int star) {
        VoxelModel.Builder m = VoxelModel.builder();
        m.c(a, -7f, -0.6f, -7f, 14f, 0.7f, 14f);
        m.c(VoxelModel.darken(a, 0.8f), -4.4f, -2.2f, -4.4f, 8.8f, 1.7f, 8.8f);
        m.c(a, -4.0f, -4.2f, -4.0f, 8f, 2.1f, 8f);
        VoxelModel.Builder t = m.group("tip", 0, -4.2f, 0, -14, 0, 0);
        t.c(a, -3.0f, -2.4f, -3.0f, 6f, 2.4f, 6f);
        t.c(a, -2.0f, -4.6f, -2.0f, 4f, 2.3f, 4f);
        VoxelModel.Builder t2 = t.group("tip2", 0, -4.6f, 0, -26, 0, 0);
        t2.c(a, -1.2f, -2.4f, -1.2f, 2.4f, 2.4f, 2.4f);
        t2.c(a, -0.6f, -4.0f, -0.6f, 1.2f, 1.7f, 1.2f);
        for (float[] p : new float[][]{{-3.5f, -3.4f, -4.15f}, {1.6f, -1.6f, -4.15f}, {2.4f, -3.8f, -4.15f}, {-1.2f, -1.0f, 4.05f}})
            m.any(star, true, 1f, p[0], p[1], p[2], 1f, 1f, 0.15f);
        t.any(star, true, 1f, -0.5f, -3.4f, -2.15f, 1f, 1f, 0.15f);
        return m.build();
    }

    private static VoxelModel ears(String type, int a, int b2) {
        VoxelModel.Builder m = VoxelModel.builder();
        m.c(0x2A2C33, -4.5f, -0.9f, -0.6f, 9f, 0.9f, 1.2f);                    // Haarreif
        for (int sd : new int[]{-1, 1}) {
            float x = sd * 2.6f;
            switch (type) {
                case "bunny" -> {
                    VoxelModel.Builder e = m.group("e" + sd, x, -0.8f, 0, -8, 0, sd * 10);
                    e.c(a, -0.9f, -7.6f, -0.5f, 1.8f, 7.6f, 1.0f);
                    e.c(b2, -0.5f, -6.8f, -0.6f, 1.0f, 6.0f, 0.2f);
                }
                case "bear" -> {
                    disc(m, x + sd * 0.4f, -2.6f, 0, 1.5f, 2.0f, a, false);
                    m.c(b2, x + sd * 0.4f - 0.7f, -2.2f, -1.15f, 1.4f, 1.2f, 0.2f);
                }
                default -> { // cat, fox, wolf: spitze Ohren
                    float big = type.equals("fox") ? 1.2f : 1f;
                    VoxelModel.Builder e = m.group("e" + sd, x, -0.8f, 0, 0, 0, sd * 12);
                    e.c(a, -1.4f * big, -1.4f, -0.5f, 2.8f * big, 1.4f, 1.0f);
                    e.c(a, -1.0f * big, -2.7f * big, -0.5f, 2.0f * big, 1.3f * big, 1.0f);
                    e.c(a, -0.5f * big, -3.8f * big, -0.5f, 1.0f * big, 1.1f * big, 1.0f);
                    e.c(b2, -0.7f * big, -2.4f * big, -0.6f, 1.4f * big, 2.0f, 0.2f);
                    if (type.equals("fox")) e.c(0xFFFFFF, -0.4f, -4.4f * big, -0.55f, 0.8f, 0.7f, 1.1f);
                }
            }
        }
        return m.build();
    }

    private static VoxelModel headphones(int a, int led) {
        VoxelModel.Builder m = VoxelModel.builder();
        m.c(a, -4.7f, -1.3f, -1.0f, 9.4f, 1.0f, 2.0f);
        m.c(VoxelModel.darken(a, 0.6f), -3.6f, -0.9f, -0.8f, 7.2f, 0.5f, 1.6f);
        for (int sd : new int[]{-1, 1}) {
            float x = sd < 0 ? -5.8f : 4.4f;
            m.c(a, x + (sd < 0 ? 0.6f : 0), -0.4f, -0.8f, 0.8f, 3.2f, 1.6f);
            m.c(a, x, 2.4f, -2.2f, 1.4f, 4.2f, 4.4f);
            m.c(VoxelModel.darken(a, 0.55f), x + (sd < 0 ? 1.2f : -0.2f), 2.8f, -1.8f, 0.4f, 3.4f, 3.6f);
            m.any(led, true, 1f, x + (sd < 0 ? -0.1f : 1.3f), 3.4f, -1.2f, 0.2f, 2.2f, 2.4f);
        }
        return m.build();
    }

    private static VoxelModel misc(String type, int a, int b2) {
        VoxelModel.Builder m = VoxelModel.builder();
        switch (type) {
            case "cowboy" -> {
                m.c(a, -7.4f, -0.6f, -6.4f, 14.8f, 0.7f, 12.8f);
                m.c(a, -7.4f, -1.6f, -6.4f, 1.4f, 1.0f, 12.8f);                 // hochgebogene Seiten
                m.c(a, 6.0f, -1.6f, -6.4f, 1.4f, 1.0f, 12.8f);
                m.c(a, -4.0f, -4.6f, -4.4f, 8f, 4.1f, 8.8f);
                m.c(VoxelModel.darken(a, 0.75f), -1.0f, -4.7f, -4.4f, 2f, 1.2f, 8.8f); // Delle
                m.c(b2, -4.05f, -1.6f, -4.45f, 8.1f, 1.0f, 8.9f);
            }
            case "bucket" -> {
                m.c(a, -5.6f, 0.2f, -5.6f, 11.2f, 1.8f, 11.2f);
                m.c(a, -4.4f, -2.6f, -4.4f, 8.8f, 3.0f, 8.8f);
                m.c(VoxelModel.darken(a, 0.85f), -4.45f, -0.8f, -4.45f, 8.9f, 0.4f, 8.9f);
                m.c(b2, -1.2f, -1.8f, -4.55f, 2.4f, 1.4f, 0.2f);
            }
            case "straw" -> {
                m.c(a, -7.0f, -0.4f, -7.0f, 14f, 0.6f, 14f);
                for (int i = 0; i < 5; i++) m.c(VoxelModel.darken(a, 0.85f), -7.0f + i * 3.2f, -0.45f, -7.05f, 0.4f, 0.62f, 14.1f);
                m.c(a, -4.0f, -3.2f, -4.0f, 8f, 2.8f, 8f);
                m.c(b2, -4.05f, -1.4f, -4.05f, 8.1f, 1.0f, 8.1f);
            }
            case "chef" -> {
                m.c(a, -4.4f, -2.8f, -4.4f, 8.8f, 3.4f, 8.8f);
                disc(m, 0, -7.4f, 0, 5.2f, 4.8f, a, false);
                m.c(VoxelModel.darken(a, 0.9f), -4.45f, -2.9f, -4.45f, 8.9f, 0.3f, 8.9f);
                for (int i = 0; i < 4; i++) m.c(VoxelModel.darken(a, 0.92f), -3.6f + i * 2.4f, -7.5f, -5.25f, 0.3f, 4.6f, 0.2f);
            }
            default -> { // party
                VoxelModel.Builder t = m.group("party", 0, 0, -0.5f, -8, 0, 8);
                for (int i = 0; i < 6; i++) {
                    float w = 5.6f - i * 0.9f;
                    t.c(i % 2 == 0 ? a : b2, -w / 2, -1.4f - i * 1.4f, -w / 2, w, 1.4f, w);
                }
                t.c(0xFFFFFF, -0.8f, -10.0f, -0.8f, 1.6f, 1.4f, 1.6f);
                t.c(0xFFC21A, -2.9f, -1.0f, -2.95f, 0.9f, 0.9f, 0.1f);
            }
        }
        return m.build();
    }

    private static VoxelModel flowerCrown() {
        VoxelModel.Builder m = VoxelModel.builder();
        int[] fl = {0xFF8FC8, 0xFFFFFF, 0xFFE45C, 0xB46CFF, 0xFF6A6A};
        m.c(0x3F8B3A, -4.6f, -0.9f, -4.6f, 9.2f, 0.8f, 9.2f);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI * 2 / 10;
            float x = (float) Math.cos(a) * 4.6f, z = (float) Math.sin(a) * 4.6f;
            m.c(fl[i % fl.length], x - 0.9f, -1.6f, z - 0.9f, 1.8f, 1.2f, 1.8f);
            m.c(0xFFD21A, x - 0.35f, -1.7f, z - 0.35f, 0.7f, 0.3f, 0.7f);
            m.c(0x5BBF4A, x - 0.4f + (float) Math.cos(a + 1) * 1.0f, -1.1f, z - 0.4f + (float) Math.sin(a + 1) * 1.0f, 0.8f, 0.5f, 0.8f);
        }
        return m.build();
    }

    // ============================================================ Katalog

    public static final List<CosmeticHat> ALL = build();

    private static void add(List<CosmeticHat> l, String id, String de, String en, Rarity r, Item icon, int a, int b,
                            java.util.function.Supplier<VoxelModel> f) {
        l.add(new CosmeticHat(id, de, en, r, icon, a, b, new Pix.Lazy(f)));
    }

    private static List<CosmeticHat> build() {
        List<CosmeticHat> l = new ArrayList<>();
        // Weihnachten (bisherige IDs bleiben)
        add(l, "santa", "Weihnachtsmütze", "Santa Hat", Rarity.RARE, Items.RED_WOOL, 0xD42A2A, WHITE, CosmeticHat::santa);
        add(l, "elf", "Elfenmütze", "Elf Hat", Rarity.RARE, Items.GREEN_WOOL, 0x2BB673, GOLD, CosmeticHat::elf);
        add(l, "antlers", "Rentier-Geweih", "Reindeer Antlers", Rarity.RARE, Items.DEAD_BUSH, 0x8B5A2B, 0xFF2A2A, CosmeticHat::antlers);
        add(l, "earmuffs", "Ohrenschützer", "Earmuffs", Rarity.COMMON, Items.WHITE_WOOL, 0xFFFFFF, 0x3B3B46, CosmeticHat::earmuffs);
        add(l, "flower_crown", "Blumenkranz", "Flower Crown", Rarity.EPIC, Items.POPPY, 0x3F8B3A, 0xFF8FC8, CosmeticHat::flowerCrown);
        // Caps
        String[][] cn = {{"Schwarz", "Black"}, {"Weiß", "White"}, {"Rot", "Red"}, {"Blau", "Blue"}, {"Grün", "Green"}};
        int[][] cc = {{0x1A1B20, 0x1A1B20}, {0xF4F5F7, 0x1A1B20}, {0xC8202E, 0xF4F5F7}, {0x1F4FC8, 0xF4F5F7}, {0x1F7A45, 0xEFE6D2}};
        for (int i = 0; i < 5; i++) {
            int a = cc[i][0], b = cc[i][1];
            add(l, "cap_" + i, "Cap " + cn[i][0], "Cap " + cn[i][1], Rarity.COMMON, Items.LEATHER_HELMET, a, b, () -> cap(a, b, false));
        }
        int[][] sc = {{0x1A1B20, 0xFFC21A}, {0x4B2380, 0xFFC21A}, {0xF4F5F7, 0xE0283A}, {0x2E3038, 0x3DDC84}, {0xFF7FB8, 0xF4F5F7}};
        String[][] sn = {{"Schwarz/Gold", "Black/Gold"}, {"Lila/Gold", "Purple/Gold"}, {"Weiß/Rot", "White/Red"}, {"Grau/Grün", "Grey/Green"}, {"Pink", "Pink"}};
        for (int i = 0; i < 5; i++) {
            int a = sc[i][0], b = sc[i][1];
            add(l, "snapback_" + i, "Snapback " + sn[i][0], "Snapback " + sn[i][1], Rarity.COMMON, Items.LEATHER_HELMET, a, b, () -> cap(a, b, true));
        }
        // Beanies
        int[][] bc = {{0x1A1B20, 0xE0283A}, {0xC8202E, 0xF4F5F7}, {0x1F3F80, 0xF4F5F7}, {0xEFE6D2, 0x8B5A2B}, {0xFFC21A, 0x1A1B20}};
        String[][] bn = {{"Schwarz", "Black"}, {"Rot", "Red"}, {"Blau", "Blue"}, {"Creme", "Cream"}, {"Gelb", "Yellow"}};
        for (int i = 0; i < 5; i++) {
            int a = bc[i][0], b = bc[i][1];
            add(l, "beanie_" + i, "Beanie " + bn[i][0], "Beanie " + bn[i][1], Rarity.COMMON, Items.LEATHER_HELMET, a, b, () -> beanie(a, b));
        }
        // Kronen
        Object[][] cr = {{"gold", "Goldkrone", "Gold Crown", 0xF2C23A, 0xE0283A, Rarity.LEGENDARY},
                {"silver", "Silberkrone", "Silver Crown", 0xD6DAE2, 0x3A8BFF, Rarity.EPIC},
                {"rose", "Rosenkrone", "Rose Crown", 0xF0B8A8, 0xFF4FB8, Rarity.EPIC},
                {"obsidian", "Schattenkrone", "Shadow Crown", 0x2A1A3A, 0xB46CFF, Rarity.LEGENDARY},
                {"ice", "Eiskrone", "Ice Crown", 0xBFE9FF, 0xFFFFFF, Rarity.LEGENDARY}};
        for (Object[] c : cr) {
            int a = (int) c[3], b = (int) c[4];
            add(l, "crown_" + c[0], (String) c[1], (String) c[2], (Rarity) c[5], Items.GOLDEN_HELMET, a, b, () -> crown(a, b));
        }
        // Heiligenscheine
        Object[][] ha = {{"gold", "Heiligenschein", "Halo", 0xFFE45C}, {"white", "Weißer Schein", "White Halo", 0xFFFFFF},
                {"blue", "Blauer Schein", "Blue Halo", 0x6FD8FF}, {"pink", "Rosa Schein", "Pink Halo", 0xFF8FC8},
                {"red", "Teufelsschein", "Devil Halo", 0xFF2A3A}};
        for (Object[] h : ha) {
            int a = (int) h[3];
            add(l, "halo_" + h[0], (String) h[1], (String) h[2], Rarity.LEGENDARY, Items.GLOWSTONE_DUST, a, 0xFFFFFF, () -> halo(a));
        }
        // Hörner
        add(l, "horns_devil", "Teufelshörner", "Devil Horns", Rarity.EPIC, Items.REDSTONE, 0xB01E2E, 0x2A1A1A, () -> horns("devil", 0xB01E2E, 0x2A1A1A));
        add(l, "horns_ram", "Widderhörner", "Ram Horns", Rarity.EPIC, Items.GOAT_HORN, 0xD8CDB5, 0xA89A7C, () -> horns("ram", 0xD8CDB5, 0xA89A7C));
        add(l, "horns_unicorn", "Einhorn", "Unicorn Horn", Rarity.LEGENDARY, Items.END_ROD, 0xFFE8F6, 0xB9E6FF, () -> horns("unicorn", 0xFFE8F6, 0xB9E6FF));
        add(l, "horns_oni", "Oni-Hörner", "Oni Horns", Rarity.EPIC, Items.BONE, 0xF2E36B, 0xFFFFFF, () -> horns("oni", 0xF2E36B, 0xFFFFFF));
        add(l, "horns_shadow", "Schattenhörner", "Shadow Horns", Rarity.LEGENDARY, Items.WITHER_SKELETON_SKULL, 0x1A1A20, 0xB46CFF, () -> horns("devil", 0x1A1A20, 0xB46CFF));
        // Zylinder
        Object[][] th = {{"black", "Zylinder", "Top Hat", 0x1A1B20, 0xC8202E}, {"white", "Zylinder Weiß", "White Top Hat", 0xF4F5F7, 0x1A1B20},
                {"purple", "Zauberer-Zylinder", "Magician Hat", 0x4B2380, 0xFFC21A}, {"brown", "Gentleman", "Gentleman", 0x5A3A26, 0xEFE6D2},
                {"red", "Zirkusdirektor", "Ringmaster", 0xA01822, 0xFFC21A}};
        for (Object[] t : th) {
            int a = (int) t[3], b = (int) t[4];
            add(l, "tophat_" + t[0], (String) t[1], (String) t[2], Rarity.RARE, Items.BLACK_WOOL, a, b, () -> topHat(a, b));
        }
        // Zauberhüte
        Object[][] wz = {{"blue", "Zauberhut Blau", "Wizard Hat Blue", 0x1F3F80, 0xFFE45C}, {"purple", "Zauberhut Lila", "Wizard Hat Purple", 0x4B2380, 0xFFE45C},
                {"witch", "Hexenhut", "Witch Hat", 0x1A1B20, 0x3DFF7A}, {"red", "Feuermagier", "Fire Mage", 0xA01822, 0xFF8A1A},
                {"white", "Weißer Magier", "White Mage", 0xEEF0F3, 0x6FD8FF}};
        for (Object[] w : wz) {
            int a = (int) w[3], b = (int) w[4];
            add(l, "wizard_" + w[0], (String) w[1], (String) w[2], Rarity.EPIC, Items.ENCHANTED_BOOK, a, b, () -> wizard(a, b));
        }
        // Tierohren
        add(l, "ears_cat", "Katzenohren", "Cat Ears", Rarity.RARE, Items.STRING, 0x1A1B20, 0xFF8FC8, () -> ears("cat", 0x1A1B20, 0xFF8FC8));
        add(l, "ears_fox", "Fuchsohren", "Fox Ears", Rarity.RARE, Items.SWEET_BERRIES, 0xE8742A, 0x3A2414, () -> ears("fox", 0xE8742A, 0x3A2414));
        add(l, "ears_bunny", "Hasenohren", "Bunny Ears", Rarity.RARE, Items.RABBIT_FOOT, 0xF4F5F7, 0xFFB6D2, () -> ears("bunny", 0xF4F5F7, 0xFFB6D2));
        add(l, "ears_bear", "Bärenohren", "Bear Ears", Rarity.RARE, Items.HONEYCOMB, 0x7A4A26, 0xC99A5B, () -> ears("bear", 0x7A4A26, 0xC99A5B));
        add(l, "ears_wolf", "Wolfsohren", "Wolf Ears", Rarity.RARE, Items.BONE, 0x8A8F99, 0xEDEDED, () -> ears("wolf", 0x8A8F99, 0xEDEDED));
        // Kopfhörer
        Object[][] hp = {{"black", "Schwarz", "Black", 0x1A1B20, 0x2AF5FF}, {"white", "Weiß", "White", 0xF4F5F7, 0xFF4FB8},
                {"red", "Rot", "Red", 0xC8202E, 0xFFFFFF}, {"gold", "Gold", "Gold", 0xD8A62A, 0xFFFFFF}, {"gamer", "Gamer", "Gamer", 0x2E3038, 0x3DFF7A}};
        for (Object[] h : hp) {
            int a = (int) h[3], b = (int) h[4];
            add(l, "headphones_" + h[0], "Kopfhörer " + h[1], "Headphones " + h[2], Rarity.RARE, Items.NOTE_BLOCK, a, b, () -> headphones(a, b));
        }
        // Weitere Hüte
        add(l, "hat_cowboy", "Cowboyhut", "Cowboy Hat", Rarity.RARE, Items.LEATHER, 0x8B5A2B, 0x3A2414, () -> misc("cowboy", 0x8B5A2B, 0x3A2414));
        add(l, "hat_bucket", "Fischerhut", "Bucket Hat", Rarity.COMMON, Items.BROWN_WOOL, 0xEFE6D2, 0x1A1B20, () -> misc("bucket", 0xEFE6D2, 0x1A1B20));
        add(l, "hat_straw", "Strohhut", "Straw Hat", Rarity.COMMON, Items.WHEAT, 0xE8CF7A, 0xC8202E, () -> misc("straw", 0xE8CF7A, 0xC8202E));
        add(l, "hat_chef", "Kochmütze", "Chef Hat", Rarity.COMMON, Items.CAKE, 0xF4F5F7, 0xF4F5F7, () -> misc("chef", 0xF4F5F7, 0xF4F5F7));
        add(l, "hat_party", "Partyhut", "Party Hat", Rarity.COMMON, Items.FIREWORK_STAR, 0x4DA3FF, 0xFF4FB8, () -> misc("party", 0x4DA3FF, 0xFF4FB8));
        return List.copyOf(l);
    }

    public static CosmeticHat byId(String id) {
        if (id == null) return null;
        for (CosmeticHat h : ALL) if (h.id.equals(id)) return h;
        return null;
    }

    public Component displayName() {
        return Component.literal(Pix.tr(de, en));
    }
}
