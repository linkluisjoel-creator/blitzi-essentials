package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Flügel-Cosmetics, gezeichnet als Pixel-Art (siehe Vorlagen unten).
 *
 * Jeder Flügel besteht aus zwei Gruppen "wl" (links) und "wr" (rechts), die am Rücken sitzen und
 * von {@link CosmeticsLayer} animiert werden (Schlagen, Anlegen beim Schleichen).
 * Aus jeder Zeile der Vorlage werden Würfel gebaut; gleiche Pixel nebeneinander werden zu einem Würfel zusammengefasst.
 *
 * Zeichen in den Vorlagen (linke Hälfte, Spalte 0 = am Rücken, nach rechts = nach außen, Zeile 0 = oben):
 *   . leer   P Hauptfarbe   S dunkler   L heller   D Knochen   W weiß   K Kontur (dunkel)
 *   G leuchtend in Hauptfarbe   H leuchtend weiß
 */
public record CosmeticWings(String id, VoxelModel model, int defaultColor, Item icon) {

    /** Größe eines Vorlagen-Pixels in Modell-Pixeln. */
    private static final float CELL = 0.8f;
    private static final int BONE = 0x2A1A24, OUTLINE = 0x1C1C22;

    private static final String ANGEL = """
            ...............LLL..
            .............LLLLLL.
            ...........LLLPPPPL.
            .........LLLPPPPPPL.
            .......LLLPPPPPPPPP.
            .....LLLPPPPPPPPPPP.
            ...LLLPPPPPPPPPPPPP.
            ..LLPPPPPPPPPPPPPPP.
            .LLPPPPPPPPPPPPPPPP.
            LLPPPSPPPPSPPPPSPPP.
            LPPPPSPPPPSPPPPSPPP.
            PPPPPSPPPPSPPPPSPPS.
            PPPPPPSPPPPSPPPPSPS.
            PPPPPPSPPPPSPPPPSP..
            .PPPPPSPPPPSPPPPSL..
            .PPPPPPSPPPPSPPPL...
            ..PPPPPSPPPPSPPL....
            ..PPPPPLSPPPPLL.....
            ...PPPL.SPPPL.......
            ...PPL...PPL........
            ....L.....L.........
            """;

    private static final String DEMON = """
            ................DW..
            ...............DD...
            .............DDDP...
            ...........DDDPPD...
            .........DDDPPPPD...
            .......DDDPPPPPPD...
            .....DDDPPPPPPPPD...
            ...DDDPPPPPPPPPPD...
            .DDDPPPPPPPPDPPPPD..
            DDPPPPPPPPPDPPPPPD..
            DPPPPPPPPPDPPPPPPPD.
            PPPPPPPPDDPPPPPPPPD.
            PPPPPPPDPPPPPPPPPPD.
            PPPPPPDPPPPPPPP.SPD.
            PPPPPDPPPPPPP....SD.
            PPPPDPPPPPPS......D.
            PPPDPPPPS..........
            PPDPPPS.............
            PDPPS...............
            SSS.................
            """;

    private static final String BUTTER = """
            ........KKKKK.......
            ......KKGGGGGKK.....
            .....KGGGGGGGGGK....
            ....KGGGGGHHGGGGK...
            ...KGGGGGHHHHGGGK...
            ..KGGGGGGHHHHGGGGK..
            ..KGGGGGGGHHGGGGGK..
            .KGGGGGGGGGGGGGGGK..
            .KGGGGGGGGGGGGGGK...
            KGGGGGGGGGGGGGKK....
            KKGGGGGGGGGGKK......
            .KKGGGGGGGKK........
            ..KGGGGGGGGK........
            ..KGGGHGGGGGK.......
            ..KGGHHHGGGGK.......
            ..KGGGHGGGGK........
            ...KGGGGGGK.........
            ....KGGGGK..........
            .....KKKK...........
            """;

    private static final String CRYSTAL = """
            .................H..
            ...............HGG..
            .............HGGG...
            ...........HGGGG.H..
            .........HGGGG..HG..
            .......HGGGGG.HGGG..
            .....HGGGGG.HGGGG...
            ...HGGGGG.HGGGGG.H..
            .HGGGGG.HGGGGG..HG..
            HGGGGG.HGGGGG.HGGG..
            GGGGG.HGGGGG.HGGGG..
            GGGG.HGGGGG.HGGGG...
            GGG.HGGGGG.HGGGG....
            GG.HGGGGG.HGGGG.....
            G.HGGGG..HGGG.......
            .HGGG...HGG.........
            .GGG....GG..........
            .GG.................
            .G..................
            """;

    private static final String SAKURA = """
            .............LLL....
            ...........LLGGGL...
            .........LLGGGGGGL..
            .......LLGGGGGGGGGL.
            .....LLGGGGGGGHGGGL.
            ...LLGGGGGGGGHWHGGL.
            ..LGGGGGGGGGGGHGGG..
            .LGGGGHGGGGGGGGGGL..
            LGGGGHWHGGGGGGGGL...
            GGGGGGHGGGGGGGGGL...
            GGGGGGGGGGGGGGGL....
            GGGGGGGGGHGGGGL.....
            .GGGGGGGHWHGGL......
            .GGGGGGGGHGGL.......
            ..GGGGGGGGGL........
            ..LGGGGGGGL.........
            ...LGGGGGL..........
            ....LLLLL...........
            """;

    public static final List<CosmeticWings> ALL = List.of(
            new CosmeticWings("angel", build(ANGEL, 10.5f, 1f), 0xF4F1FF, Items.FEATHER),
            new CosmeticWings("demon", build(DEMON, 9.5f, 1f), 0x8E1B2E, Items.CRIMSON_FUNGUS),
            new CosmeticWings("butterfly", build(BUTTER, 9.5f, 0.85f), 0x6FB8FF, Items.BLUE_ORCHID),
            new CosmeticWings("crystal", build(CRYSTAL, 10f, 0.6f), 0xA78BFF, Items.AMETHYST_SHARD),
            new CosmeticWings("sakura", build(SAKURA, 9f, 0.9f), 0xFF8FC8, Items.CHERRY_SAPLING));

    public static CosmeticWings byId(String id) {
        if (id == null) return null;
        for (CosmeticWings w : ALL) if (w.id.equals(id)) return w;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.wings." + id);
    }

    // ===================== Bauen =====================

    /**
     * @param rootRow  Zeile der Vorlage, die auf Schulterhöhe liegt (Drehpunkt)
     * @param glowAlpha Deckkraft der leuchtenden Pixel (G)
     */
    private static VoxelModel build(String mask, float rootRow, float glowAlpha) {
        String[] rows = mask.split("\n");
        VoxelModel.Builder root = VoxelModel.builder();
        VoxelModel.Builder l = root.group("wl", 1f, 4.8f, 2.6f);
        side(l, rows, rootRow, glowAlpha, 1);
        root = l.end();
        VoxelModel.Builder r = root.group("wr", -1f, 4.8f, 2.6f);
        side(r, rows, rootRow, glowAlpha, -1);
        return r.end().build();
    }

    private static void side(VoxelModel.Builder b, String[] rows, float rootRow, float glowAlpha, int m) {
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            int x = 0;
            while (x < row.length()) {
                char ch = row.charAt(x);
                if (ch == '.' || ch == ' ') {
                    x++;
                    continue;
                }
                int start = x;
                while (x < row.length() && row.charAt(x) == ch) x++;
                float w = (x - start) * CELL;
                float px = start * CELL;
                float cx = m > 0 ? px : -(px + w);
                float cy = (y - rootRow) * CELL;
                piece(b, ch, cx, cy, w, glowAlpha);
            }
        }
    }

    /** Ein Würfel je Pixel-Reihe. Dunklere/hellere Pixel stehen minimal vor, damit sie nicht flackern. */
    private static void piece(VoxelModel.Builder b, char ch, float x, float y, float w, float glowAlpha) {
        float h = CELL, d = 0.5f;
        switch (ch) {
            case 'P' -> b.p(x, y, 0, w, h, d);
            case 'S' -> b.s(x, y, -0.02f, w, h, d + 0.04f);
            case 'L' -> b.l(x, y, -0.01f, w, h, d + 0.02f);
            case 'D' -> b.c(BONE, x, y, -0.1f, w, h, d + 0.2f);
            case 'W' -> b.c(0xFFFFFF, x, y, -0.03f, w, h, d + 0.06f);
            case 'K' -> b.c(OUTLINE, x, y, -0.02f, w, h, d + 0.04f);
            case 'G' -> b.glowP(glowAlpha, x, y, 0, w, h, d);
            case 'H' -> b.glowC(0xFFFFFF, Math.min(1f, glowAlpha + 0.15f), x, y, -0.02f, w, h, d + 0.04f);
            default -> {
            }
        }
    }
}
