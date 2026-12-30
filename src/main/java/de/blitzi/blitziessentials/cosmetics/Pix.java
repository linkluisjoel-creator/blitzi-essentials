package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;

import java.util.function.Supplier;

/** Helfer für Cosmetics: Pixel-Motive als Würfel und "erst bei Bedarf bauen". */
public final class Pix {
    private Pix() {}

    /** Wie ein Zeichen gezeichnet wird. */
    @FunctionalInterface
    public interface Ink {
        void cube(VoxelModel.Builder b, char c, float x, float y, float z, float w, float h, float d);
    }

    /**
     * Zeichnet ein Pixel-Motiv in die XY-Ebene (Zeile 0 = oben). Gleiche Zeichen nebeneinander
     * werden zu einem Würfel zusammengefasst. '.' und ' ' bleiben leer.
     */
    public static void draw(VoxelModel.Builder b, String[] rows, float x0, float y0, float z, float cell, float depth, Ink ink) {
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            int x = 0;
            while (x < row.length()) {
                char ch = row.charAt(x);
                if (ch == '.' || ch == ' ') { x++; continue; }
                int start = x;
                while (x < row.length() && row.charAt(x) == ch) x++;
                ink.cube(b, ch, x0 + start * cell, y0 + y * cell, z, (x - start) * cell, cell, depth);
            }
        }
    }

    /** Baut ein Modell erst beim ersten Gebrauch (spart Ladezeit bei hunderten Cosmetics). */
    public static final class Lazy implements Supplier<VoxelModel> {
        private final Supplier<VoxelModel> factory;
        private VoxelModel model;

        public Lazy(Supplier<VoxelModel> factory) {
            this.factory = factory;
        }

        @Override
        public VoxelModel get() {
            if (model == null) model = factory.get();
            return model;
        }
    }

    /** Wie Lazy, für beliebige Werte. */
    public static final class Lazy2<T> implements Supplier<T> {
        private final Supplier<T> factory;
        private T value;

        public Lazy2(Supplier<T> factory) {
            this.factory = factory;
        }

        @Override
        public T get() {
            if (value == null) value = factory.get();
            return value;
        }
    }

    public static String tr(String german, String english) {
        return "de".equals(de.blitzi.blitziessentials.lang.BlitziLang.code()) ? german : english;
    }

    /** Kleine Motive (7×7) für Capes und Shirts. 'X' = Motivfarbe, 'O' = Kontur, 'G' = leuchtend. */
    public static final String[] BOLT = {
            "...XXO.", "..XXO..", ".XXXXXO", "XXXXXO.", "...XO..", "..XO...", ".XO...."};
    public static final String[] HEART = {
            ".XX.XX.", "XXXXXXX", "XXXXXXX", "XXXXXXX", ".XXXXX.", "..XXX..", "...X..."};
    public static final String[] STAR = {
            "...X...", "...X...", "XXXXXXX", ".XXXXX.", "..XXX..", ".XX.XX.", "X.....X"};
    public static final String[] SKULL = {
            ".XXXXX.", "XXXXXXX", "XOOXOOX", "XOOXOOX", "XXXOXXX", ".XXXXX.", ".X.X.X."};
    public static final String[] CROWN = {
            "X..X..X", "XX.X.XX", "XXXXXXX", "XGXGXGX", "XXXXXXX", ".......", "......."};
    public static final String[] FLAME = {
            "...X...", "..XX...", "..XXX.X", ".XXGXXX", "XXGGGXX", "XXGGGXX", ".XXXXX."};
    public static final String[] DIAMOND = {
            "..XXX..", ".XGGGX.", "XGGGGGX", ".XGGGX.", "..XGX..", "...X...", "......."};
    public static final String[] MOON = {
            "..XXX..", ".XX....", "XX.....", "XX.....", "XX.....", ".XX....", "..XXX.."};
    public static final String[] SWORD = {
            "......X", ".....X.", "....X..", "O..X...", ".OX....", ".XO....", "X..O..."};
    public static final String[] PAW = {
            ".X...X.", "X.X.X.X", ".X...X.", "..XXX..", ".XXXXX.", ".XXXXX.", "..X.X.."};
    public static final String[] LETTER_B = {
            "XXXXX..", "XX..XX.", "XX..XX.", "XXXXX..", "XX..XX.", "XX..XX.", "XXXXX.."};
    public static final String[] TREE = {
            "...G...", "..XXX..", ".XXGXX.", "..XXX..", ".XXXXX.", "XXXGXXX", "...O..."};
}
