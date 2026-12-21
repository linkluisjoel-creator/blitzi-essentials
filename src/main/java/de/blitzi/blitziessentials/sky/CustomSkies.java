package de.blitzi.blitziessentials.sky;

import com.mojang.blaze3d.platform.NativeImage;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Eigene Himmel aus dem Ordner config/blitziessentials/skies:
 *  - Panorama: eine PNG-Datei (am besten 2:1, z. B. 4096×2048), z. B. "Mein Himmel.png"
 *  - Würfel: ein Ordner mit 6 Bildern: up.png, down.png, north.png, south.png, east.png, west.png
 */
public final class CustomSkies {
    private CustomSkies() {}

    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("blitziessentials").resolve("skies");
    public static final String PREFIX = "custom:";

    private static final List<SkyDefinition> LOADED = new ArrayList<>();

    public static List<SkyDefinition> all() {
        return LOADED;
    }

    /** Liest den Ordner neu ein. Alte Bilder werden freigegeben. */
    public static synchronized void reload() {
        for (SkyDefinition d : LOADED) {
            if (d instanceof ImageSky s) s.close();
        }
        LOADED.clear();
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> files = Files.list(DIR)) {
                for (Path p : files.sorted().toList()) {
                    try {
                        String file = p.getFileName().toString();
                        if (Files.isDirectory(p)) {
                            NativeImage[] faces = new NativeImage[6];
                            boolean any = false;
                            for (int f = 0; f < 6; f++) {
                                for (String n : FACE_NAMES[f]) {
                                    Path img = p.resolve(n + ".png");
                                    if (Files.exists(img)) {
                                        faces[f] = read(img);
                                        any = true;
                                        break;
                                    }
                                }
                            }
                            if (any) LOADED.add(new CubeSky(file, faces));
                        } else if (file.toLowerCase(Locale.ROOT).endsWith(".png")) {
                            LOADED.add(new PanoramaSky(file.substring(0, file.length() - 4), read(p)));
                        }
                    } catch (Exception e) {
                        BlitziEssentialsClient.LOGGER.warn("Himmel {} konnte nicht geladen werden: {}", p, e.toString());
                    }
                }
            }
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("Himmel-Ordner konnte nicht gelesen werden", e);
        }
        BlitziEssentialsClient.LOGGER.info("{} eigene Himmel geladen", LOADED.size());
    }

    private static NativeImage read(Path p) throws Exception {
        try (InputStream in = Files.newInputStream(p)) {
            return NativeImage.read(in);
        }
    }

    /** Dateinamen pro Würfelseite (Reihenfolge wie {@link SkyTexture#FACES}). */
    private static final String[][] FACE_NAMES = {
            {"north", "front"}, {"south", "back"}, {"east", "right"}, {"west", "left"}, {"up", "top"}, {"down", "bottom"}
    };

    /** Bilinear abtasten (u, v in 0 … 1). */
    static int sample(NativeImage img, float u, float v) {
        int w = img.getWidth(), h = img.getHeight();
        float fx = u * w - 0.5f, fy = v * h - 0.5f;
        int x0 = (int) Math.floor(fx), y0 = (int) Math.floor(fy);
        float tx = fx - x0, ty = fy - y0;
        int c00 = px(img, x0, y0), c10 = px(img, x0 + 1, y0), c01 = px(img, x0, y0 + 1), c11 = px(img, x0 + 1, y0 + 1);
        int top = SkyMath.mix(c00, c10, tx), bottom = SkyMath.mix(c01, c11, tx);
        return 0xFF000000 | SkyMath.mix(top, bottom, ty);
    }

    private static int px(NativeImage img, int x, int y) {
        x = Math.floorMod(x, img.getWidth());
        y = Math.max(0, Math.min(img.getHeight() - 1, y));
        return img.getPixel(x, y) & 0xFFFFFF;
    }

    private abstract static class ImageSky extends SkyDefinition {
        private final String display;

        ImageSky(String name) {
            super(PREFIX + name);
            this.display = name;
        }

        @Override
        public Component name() {
            return Component.literal(display);
        }

        @Override
        public int faceSize() {
            return 512;
        }

        abstract void close();
    }

    /** Panorama (equirektangular): waagerecht 360°, senkrecht 180°. Mitte des Bildes = Norden. */
    private static final class PanoramaSky extends ImageSky {
        private final NativeImage img;

        PanoramaSky(String name, NativeImage img) {
            super(name);
            this.img = img;
        }

        @Override
        public int color(float x, float y, float z, float t) {
            float lon = (float) Math.atan2(x, -z); // 0 = Norden, + = Osten
            float lat = (float) Math.asin(Math.max(-1, Math.min(1, y)));
            return sample(img, 0.5f + lon / (float) (2 * Math.PI), 0.5f - lat / (float) Math.PI);
        }

        @Override
        void close() {
            img.close();
        }
    }

    /** 6 einzelne Bilder (Würfel). Fehlende Seiten bleiben schwarz. */
    private static final class CubeSky extends ImageSky {
        private final NativeImage[] faces;

        CubeSky(String name, NativeImage[] faces) {
            super(name);
            this.faces = faces;
        }

        @Override
        public int color(float x, float y, float z, float t) {
            int f = SkyTexture.faceOf(x, y, z);
            NativeImage img = faces[f];
            if (img == null) return 0xFF000000;
            float[] uv = SkyTexture.uvOf(f, x, y, z);
            return sample(img, uv[0], uv[1]);
        }

        @Override
        void close() {
            for (NativeImage i : faces) if (i != null) i.close();
        }
    }
}
