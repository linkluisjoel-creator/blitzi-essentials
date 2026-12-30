package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Hochwertige Flügel-Cosmetics als 3D-Gerüst:
 * Schulter ("wl"/"wr") → Oberarm ("l_arm") → Hand ("l_hand"), daran einzelne Federn, Finger mit Flughaut,
 * Kristalle oder Platten. Jede Feder ist eine eigene Gruppe mit Farbverlauf (dunkle Wurzel, helle Spitze)
 * und kann sich beim Fliegen auffächern bzw. beim Schleichen anlegen (siehe {@link CosmeticsLayer}).
 *
 * Koordinaten in Modell-Pixeln am Rücken: x = zur Seite (links +), y = nach unten, z = nach hinten.
 */
public record CosmeticWings(String id, VoxelModel model, Rig rig, int defaultColor, Item icon) {

    /** Art des Flügels – bestimmt die Animation. */
    public enum Kind { FEATHER, MEMBRANE, BUTTERFLY, CRYSTAL, MECH }

    /** Bewegliche Teile eines Flügels (für die Animation). */
    public record Rig(Kind kind, List<Feather> feathers) {}

    /** Eine Feder/Platte: Gruppe, Grundwinkel und Winkel im angelegten Zustand (Grad, relativ zum Knochen). */
    public record Feather(String group, float base, float fold, int side) {}

    private static final int BONE = 0x2A1A24, CLAW = 0xEDE6DA, METAL = 0x3A3F4A, METAL_LIGHT = 0x6A7180;

    public static final List<CosmeticWings> ALL = List.of(
            build("angel", Kind.FEATHER, 0xF4F1FF, Items.FEATHER),
            build("phoenix", Kind.FEATHER, 0xFF6A00, Items.BLAZE_POWDER),
            build("sakura", Kind.FEATHER, 0xFF8FC8, Items.CHERRY_SAPLING),
            build("demon", Kind.MEMBRANE, 0x8E1B2E, Items.CRIMSON_FUNGUS),
            build("dragon", Kind.MEMBRANE, 0x2E8B57, Items.DRAGON_HEAD),
            build("butterfly", Kind.BUTTERFLY, 0x6FB8FF, Items.BLUE_ORCHID),
            build("crystal", Kind.CRYSTAL, 0xA78BFF, Items.AMETHYST_SHARD),
            build("mech", Kind.MECH, 0x2AF5FF, Items.NETHERITE_INGOT));

    public static CosmeticWings byId(String id) {
        if (id == null) return null;
        for (CosmeticWings w : ALL) if (w.id.equals(id)) return w;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.wings." + id);
    }

    // ============================================================ Bauen

    private static CosmeticWings build(String id, Kind kind, int color, Item icon) {
        VoxelModel.Builder root = VoxelModel.builder();
        List<Feather> feathers = new ArrayList<>();
        for (int side : new int[]{1, -1}) {
            String p = side > 0 ? "l_" : "r_";
            VoxelModel.Builder shoulder = root.group(side > 0 ? "wl" : "wr", side * 1.2f, 2.4f, 2.3f);
            switch (id) {
                case "angel" -> feathered(shoulder, p, side, feathers, Look.ANGEL);
                case "phoenix" -> feathered(shoulder, p, side, feathers, Look.FLAME);
                case "sakura" -> feathered(shoulder, p, side, feathers, Look.PETAL);
                case "demon" -> membrane(shoulder, p, side, feathers, false);
                case "dragon" -> membrane(shoulder, p, side, feathers, true);
                case "butterfly" -> butterfly(shoulder, p, side, feathers);
                case "crystal" -> crystal(shoulder, p, side, feathers);
                case "mech" -> mech(shoulder, p, side, feathers);
                default -> {
                }
            }
        }
        return new CosmeticWings(id, root.build(), new Rig(kind, List.copyOf(feathers)), color, icon);
    }

    private enum Look { ANGEL, FLAME, PETAL }

    /** Box entlang der Feder (lokal +x zur Seite), gespiegelt für rechts. */
    private static float bx(int side, float x0, float len) {
        return side > 0 ? x0 : -(x0 + len);
    }

    private static VoxelModel.Builder feather(VoxelModel.Builder parent, String name, int side, float at, float z,
                                              float angle, float fold, List<Feather> out) {
        out.add(new Feather(name, angle, fold, side));
        return parent.group(name, side * at, 0, z, 0, 0, side * angle);
    }

    /** Knochen/Vorderkante als längliche Box. */
    private static void bone(VoxelModel.Builder b, int side, float len, float w, float z, float d, int rgb, float shade, boolean fixed) {
        if (fixed) b.c(rgb, bx(side, 0, len), -w / 2, z, len, w, d);
        else b.sh(shade, bx(side, 0, len), -w / 2, z, len, w, d);
    }

    /** Eine Feder mit Verlauf: Wurzel dunkler, Mitte, schmalere helle Spitze, dazu ein heller Kiel. */
    private static void plume(VoxelModel.Builder f, int side, float len, float w, float d, Look look, float idx) {
        float a = len * 0.34f, b = len * 0.46f, c = len - a - b;
        switch (look) {
            case ANGEL -> {
                f.sh(0.78f, bx(side, 0, a), -w / 2, 0, a, w, d);
                f.sh(0.92f, bx(side, a, b), -w / 2, 0, b, w, d);
                f.sh(1.0f, bx(side, a + b, c), -w * 0.34f, 0, c, w * 0.68f, d);
                f.sh(1.0f, bx(side, 0.4f, len * 0.86f), -0.12f, d, len * 0.86f, 0.24f, 0.12f); // Kiel
            }
            case PETAL -> {
                f.sh(0.86f, bx(side, 0, a), -w * 0.4f, 0, a, w * 0.8f, d);
                f.sh(1.0f, bx(side, a, b), -w / 2, 0, b, w, d);
                f.sh(1.45f, bx(side, a + b, c), -w * 0.4f, 0, c, w * 0.8f, d);          // weiße Blütenspitze
                f.sh(1.25f, bx(side, a * 0.6f, b), -0.15f, d, b, 0.3f, 0.1f);
            }
            case FLAME -> {
                f.glowSh(0.75f, 0.95f, bx(side, 0, a), -w / 2, 0, a, w, d);
                f.glowSh(1.1f, 0.9f, bx(side, a, b), -w * 0.45f, 0, b, w * 0.9f, d);
                f.glowSh(1.6f, 0.85f, bx(side, a + b, c), -w * 0.3f, 0, c, w * 0.6f, d);  // gelb-weiße Spitze
                f.glowSh(1.8f, 0.6f, bx(side, a, b), -0.15f, d, b, 0.3f, 0.1f);
            }
        }
    }

    /** Federflügel: Engel, Phönix, Sakura. */
    private static void feathered(VoxelModel.Builder sh, String p, int side, List<Feather> out, Look look) {
        boolean petal = look == Look.PETAL;
        float A = 6.5f, H = 7.5f;
        VoxelModel.Builder arm = sh.group(p + "arm", 0, 0, 0, 0, 0, side * -52f);
        VoxelModel.Builder hand = arm.group(p + "hand", side * A, 0, 0, 0, 0, side * 34f);
        if (look == Look.FLAME) {
            arm.glowSh(1.4f, 0.95f, bx(side, 0, A + 0.6f), -1.1f, 0.5f, A + 0.6f, 2.2f, 0.7f);
            hand.glowSh(1.5f, 0.95f, bx(side, 0, H), -0.9f, 0.5f, H, 1.8f, 0.7f);
        } else {
            bone(arm, side, A + 0.6f, 2.4f, 0.55f, 0.8f, 0, 1.08f, false);
            bone(hand, side, H, 1.9f, 0.55f, 0.8f, 0, 1.05f, false);
        }
        // Armschwingen (lang, hängen nach unten), darüber Deckfedern
        int ns = 7;
        for (int i = 0; i < ns; i++) {
            float t = i / (ns - 1f);
            float at = 0.4f + t * (A - 0.6f);
            float ang = 134f - t * 30f;
            float len = (petal ? 7.5f : 8.5f) + t * 2.2f;
            VoxelModel.Builder f = feather(arm, p + "s" + i, side, at, 0.02f * i, ang, 150f, out);
            plume(f, side, len, petal ? 2.9f : 2.3f, 0.32f, look, i);
            VoxelModel.Builder cv = feather(arm, p + "c" + i, side, at, 0.36f + 0.02f * i, ang - 6f, 150f, out);
            plume(cv, side, len * 0.48f, petal ? 2.7f : 2.4f, 0.3f, look, i);
        }
        // Handschwingen (die langen Federn an der Spitze)
        int np = 7;
        float[] lens = petal ? new float[]{10, 10.5f, 11, 11.5f, 11.5f, 11, 9.5f} : new float[]{11, 12, 13, 14, 15, 14.5f, 12.5f};
        for (int i = 0; i < np; i++) {
            float t = i / (np - 1f);
            float at = 0.3f + t * (H - 0.6f);
            float ang = 66f - t * 58f;
            VoxelModel.Builder f = feather(hand, p + "p" + i, side, at, -0.1f + 0.025f * i, ang, 140f - t * 20f, out);
            plume(f, side, lens[i], petal ? 2.6f : 2.1f, 0.3f, look, i);
            VoxelModel.Builder cv = feather(hand, p + "pc" + i, side, at, 0.34f + 0.02f * i, ang + 4f, 140f, out);
            plume(cv, side, lens[i] * 0.4f, 2.2f, 0.28f, look, i);
        }
    }

    /** Fledermaus-/Drachenflügel: Knochenfinger mit Flughaut dazwischen. */
    private static void membrane(VoxelModel.Builder sh, String p, int side, List<Feather> out, boolean dragon) {
        float A = 6f, H = 5f;
        VoxelModel.Builder arm = sh.group(p + "arm", 0, 0, 0, 0, 0, side * -52f);
        VoxelModel.Builder hand = arm.group(p + "hand", side * A, 0, 0, 0, 0, side * 26f);
        int boneRgb = dragon ? 0 : BONE;
        bone(arm, side, A + 0.5f, 1.6f, 0.5f, 1.1f, boneRgb, 0.55f, !dragon);
        bone(hand, side, H, 1.3f, 0.5f, 1.0f, boneRgb, 0.55f, !dragon);
        // Kralle am Handgelenk
        hand.c(CLAW, bx(side, -0.3f, 1.2f), -2.6f, 0.6f, 1.2f, 2f, 0.8f);
        float[] fAng = {12f, 46f, 82f, 118f};
        float[] fLen = dragon ? new float[]{15, 14, 12, 9} : new float[]{14, 12.5f, 10.5f, 8};
        VoxelModel.Builder[] fingers = new VoxelModel.Builder[fAng.length];
        for (int k = 0; k < fAng.length; k++) {
            fingers[k] = feather(hand, p + "f" + k, side, H, 0.55f, fAng[k], 150f, out);
            bone(fingers[k], side, fLen[k], 0.9f, 0, 0.9f, boneRgb, 0.55f, !dragon);
            if (dragon) fingers[k].sh(1.35f, bx(side, fLen[k] - 0.4f, 1.6f), -0.6f, 0, 1.6f, 1.2f, 0.9f); // Spitze
        }
        // Flughaut: Streifen zwischen den Fingern, in der Mitte leicht eingebuchtet
        for (int k = 0; k < fAng.length - 1; k++) {
            for (int j = 1; j <= 4; j++) {
                float t = j / 5f;
                float ang = fAng[k] + (fAng[k + 1] - fAng[k]) * t;
                float len = (fLen[k] + (fLen[k + 1] - fLen[k]) * t) * (0.86f + 0.14f * Math.abs(t - 0.5f) * 2f);
                VoxelModel.Builder m = feather(hand, p + "m" + k + "_" + j, side, H, 0.2f + 0.01f * j, ang, 150f, out);
                m.sh(0.78f, bx(side, 0, len * 0.5f), -1.6f, 0, len * 0.5f, 3.2f, 0.25f);
                m.sh(0.95f, bx(side, len * 0.5f, len * 0.5f), -1.4f, 0, len * 0.5f, 2.8f, 0.25f);
            }
        }
        // Haut zwischen Arm und Körper
        for (int i = 0; i < 6; i++) {
            float t = i / 5f;
            float len = 9f + t * 2.5f;
            VoxelModel.Builder m = feather(arm, p + "a" + i, side, 0.3f + t * (A - 0.4f), 0.2f + 0.01f * i, 130f - t * 10f, 150f, out);
            m.sh(0.72f, bx(side, 0, len * 0.55f), -1.6f, 0, len * 0.55f, 3.2f, 0.25f);
            m.sh(0.9f, bx(side, len * 0.55f, len * 0.45f), -1.4f, 0, len * 0.45f, 2.8f, 0.25f);
        }
        if (dragon) {
            // Stacheln entlang der Vorderkante
            for (int i = 0; i < 3; i++) arm.sh(1.3f, bx(side, 1f + i * 2f, 0.9f), -2.4f, 0.6f, 0.9f, 1.6f, 0.8f);
            for (int i = 0; i < 2; i++) hand.sh(1.3f, bx(side, 1f + i * 2f, 0.8f), -2.1f, 0.6f, 0.8f, 1.4f, 0.8f);
        }
    }

    /** Schmetterling: zwei große Flügelhälften (oben und unten) aus Fächerstreifen mit Augenflecken. */
    private static void butterfly(VoxelModel.Builder sh, String p, int side, List<Feather> out) {
        VoxelModel.Builder arm = sh.group(p + "arm", 0, 1f, 0);
        // obere Hälfte
        for (int i = 0; i < 9; i++) {
            float t = i / 8f;
            float ang = -62f + t * 64f;
            float len = 8f + (float) Math.sin(t * Math.PI) * 6f + t * 1.5f;
            VoxelModel.Builder s = feather(arm, p + "u" + i, side, 0, 0.02f * i, ang, ang * 0.3f + 40f, out);
            s.sh(0.7f, bx(side, 0, len * 0.3f), -1.3f, 0, len * 0.3f, 2.6f, 0.3f);
            s.glowSh(1.0f, 0.95f, bx(side, len * 0.3f, len * 0.55f), -1.3f, 0, len * 0.55f, 2.6f, 0.3f);
            s.c(0x15131C, bx(side, len * 0.85f, len * 0.15f + 0.6f), -1.3f, 0.01f, len * 0.15f + 0.6f, 2.6f, 0.3f);
            if (i == 3 || i == 4) s.glowC(0xFFFFFF, 0.95f, bx(side, len * 0.55f, 1.6f), -0.8f, -0.02f, 1.6f, 1.6f, 0.36f);
        }
        // untere Hälfte
        for (int i = 0; i < 6; i++) {
            float t = i / 5f;
            float ang = 28f + t * 58f;
            float len = 6f + (float) Math.sin(t * Math.PI) * 3.5f;
            VoxelModel.Builder s = feather(arm, p + "d" + i, side, 0, 0.18f + 0.02f * i, ang, ang * 0.3f + 60f, out);
            s.sh(0.7f, bx(side, 0, len * 0.35f), -1.2f, 0, len * 0.35f, 2.4f, 0.3f);
            s.glowSh(1.25f, 0.95f, bx(side, len * 0.35f, len * 0.5f), -1.2f, 0, len * 0.5f, 2.4f, 0.3f);
            s.c(0x15131C, bx(side, len * 0.85f, len * 0.15f + 0.5f), -1.2f, 0.01f, len * 0.15f + 0.5f, 2.4f, 0.3f);
        }
    }

    /** Kristallflügel: leuchtende Splitter mit hellem Kern. */
    private static void crystal(VoxelModel.Builder sh, String p, int side, List<Feather> out) {
        float A = 6f;
        VoxelModel.Builder arm = sh.group(p + "arm", 0, 0, 0, 0, 0, side * -50f);
        VoxelModel.Builder hand = arm.group(p + "hand", side * A, 0, 0, 0, 0, side * 32f);
        arm.glowSh(1.5f, 0.9f, bx(side, 0, A + 0.5f), -0.9f, 0.4f, A + 0.5f, 1.8f, 1.0f);
        hand.glowSh(1.5f, 0.9f, bx(side, 0, 6f), -0.8f, 0.4f, 6f, 1.6f, 1.0f);
        float[] ang = {118f, 100f, 84f, 66f, 46f, 26f, 8f};
        float[] len = {8f, 10f, 12f, 13.5f, 15.5f, 16.5f, 14f};
        for (int i = 0; i < ang.length; i++) {
            VoxelModel.Builder parent = i < 3 ? arm : hand;
            float at = i < 3 ? 1f + i * 2.2f : (i - 3) * 1.8f + 0.5f;
            VoxelModel.Builder s = feather(parent, p + "k" + i, side, at, 0.05f * i, ang[i], 140f, out);
            float l = len[i];
            s.glowSh(0.85f, 0.7f, bx(side, 0, l * 0.8f), -1.3f, 0, l * 0.8f, 2.6f, 1.2f);
            s.glowSh(1.2f, 0.75f, bx(side, l * 0.8f, l * 0.2f), -0.6f, 0.2f, l * 0.2f, 1.2f, 0.6f);
            s.glowC(0xFFFFFF, 0.85f, bx(side, 0.5f, l * 0.75f), -0.25f, 0.35f, l * 0.75f, 0.5f, 0.3f); // Kern
        }
    }

    /** Mech-Flügel: Metallplatten mit Neon-Linien. */
    private static void mech(VoxelModel.Builder sh, String p, int side, List<Feather> out) {
        float A = 6f, H = 6f;
        VoxelModel.Builder arm = sh.group(p + "arm", 0, 0, 0, 0, 0, side * -48f);
        VoxelModel.Builder hand = arm.group(p + "hand", side * A, 0, 0, 0, 0, side * 28f);
        arm.c(METAL_LIGHT, bx(side, 0, A + 0.5f), -1.2f, 0.4f, A + 0.5f, 2.4f, 1.2f);
        arm.glowSh(1.0f, 1f, bx(side, 0.5f, A - 0.5f), -0.25f, 1.6f, A - 0.5f, 0.5f, 0.1f);
        hand.c(METAL_LIGHT, bx(side, 0, H), -1f, 0.4f, H, 2f, 1.1f);
        hand.glowSh(1.0f, 1f, bx(side, 0.5f, H - 1f), -0.2f, 1.5f, H - 1f, 0.4f, 0.1f);
        // Gelenk
        hand.glowSh(1.3f, 1f, bx(side, -0.8f, 1.6f), -0.8f, 1.5f, 1.6f, 1.6f, 0.15f);
        for (int i = 0; i < 9; i++) {
            float t = i / 8f;
            boolean onHand = i >= 4;
            VoxelModel.Builder parent = onHand ? hand : arm;
            float at = onHand ? 0.4f + (i - 4) * 1.3f : 0.6f + i * 1.5f;
            float ang = onHand ? 70f - (i - 4) * 15f : 120f - i * 8f;
            float l = 7f + t * 6f;
            VoxelModel.Builder s = feather(parent, p + "q" + i, side, at, 0.04f * i, ang, 150f, out);
            s.c(METAL, bx(side, 0, l), -1.2f, 0, l, 2.4f, 0.5f);
            s.c(METAL_LIGHT, bx(side, 0, l * 0.25f), -1.25f, -0.02f, l * 0.25f, 2.5f, 0.54f);
            s.glowSh(1.0f, 1f, bx(side, l * 0.3f, l * 0.62f), -0.4f, 0.5f, l * 0.62f, 0.8f, 0.2f);      // Neon-Linie
            s.glowSh(1.0f, 1f, bx(side, 0.4f, l - 0.8f), 1.0f, 0.1f, l - 0.8f, 0.4f, 0.45f);          // Neon-Unterkante
            s.glowSh(1.5f, 1f, bx(side, l - 1.0f, 1.0f), -1.2f, 0.5f, 1.0f, 2.4f, 0.2f);
        }
    }
}
