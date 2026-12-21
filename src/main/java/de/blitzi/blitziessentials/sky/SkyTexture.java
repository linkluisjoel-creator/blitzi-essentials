package de.blitzi.blitziessentials.sky;

import com.mojang.blaze3d.platform.NativeImage;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Die 6 Würfelseiten-Texturen eines Himmels. Werden im Hintergrund erzeugt
 * und dann auf dem Render-Thread hochgeladen. Animierte Ebenen werden laufend neu erzeugt.
 *
 * Seiten (Blick von innen): 0 Norden, 1 Süden, 2 Osten, 3 Westen, 4 oben, 5 unten.
 * Pixel (u, v) einer Seite zeigt in Richtung N + (2u-1)·U + (2v-1)·V.
 */
public final class SkyTexture implements AutoCloseable {

    /** Pro Seite: Normale N, Achse U (nach rechts im Bild), Achse V (nach unten im Bild). */
    public static final float[][][] FACES = {
            {{0, 0, -1}, {1, 0, 0}, {0, -1, 0}},   // Norden
            {{0, 0, 1}, {-1, 0, 0}, {0, -1, 0}},   // Süden
            {{1, 0, 0}, {0, 0, 1}, {0, -1, 0}},    // Osten
            {{-1, 0, 0}, {0, 0, -1}, {0, -1, 0}},  // Westen
            {{0, 1, 0}, {1, 0, 0}, {0, 0, 1}},     // oben (oberer Bildrand = Norden)
            {{0, -1, 0}, {1, 0, 0}, {0, 0, -1}},   // unten
    };

    private static final long START = System.nanoTime();

    public final SkyDefinition def;
    @Nullable private DynamicTexture[] faces;
    @Nullable private volatile NativeImage[] pending;
    @Nullable private CompletableFuture<Void> job;
    private long lastJobStart;
    private volatile int horizonColor = 0x808080;
    private boolean closed;

    public SkyTexture(SkyDefinition def) {
        this.def = def;
    }

    /** Welche Seite trifft die Richtung? */
    public static int faceOf(float x, float y, float z) {
        float ax = Math.abs(x), ay = Math.abs(y), az = Math.abs(z);
        if (ay >= ax && ay >= az) return y > 0 ? 4 : 5;
        if (ax >= az) return x > 0 ? 2 : 3;
        return z > 0 ? 1 : 0;
    }

    /** Bildkoordinaten (0 … 1) der Richtung auf Seite f. */
    public static float[] uvOf(int f, float x, float y, float z) {
        float[][] b = FACES[f];
        float d = x * b[0][0] + y * b[0][1] + z * b[0][2];
        float u = (x * b[1][0] + y * b[1][1] + z * b[1][2]) / d;
        float v = (x * b[2][0] + y * b[2][1] + z * b[2][2]) / d;
        return new float[]{(u + 1) / 2, (v + 1) / 2};
    }

    /** Farbe am Horizont (für den Nebel). */
    public int horizonColor() {
        return horizonColor;
    }

    /** Fertig zum Zeichnen? */
    public boolean ready() {
        return faces != null;
    }

    @Nullable
    public DynamicTexture face(int i) {
        return faces != null ? faces[i] : null;
    }

    /** Einmal pro Bild auf dem Render-Thread: fertige Bilder hochladen, neue Erzeugung starten. */
    public void update() {
        if (closed) return;
        NativeImage[] imgs = pending;
        if (imgs != null) {
            pending = null;
            if (faces == null) {
                faces = new DynamicTexture[6];
                for (int i = 0; i < 6; i++) {
                    final int idx = i;
                    faces[i] = new DynamicTexture(() -> "blitzi_sky_" + def.id() + "_" + idx, imgs[i]);
                }
            } else {
                for (int i = 0; i < 6; i++) {
                    faces[i].setPixels(imgs[i]);
                    faces[i].upload();
                }
            }
        }
        long now = System.currentTimeMillis();
        boolean idle = job == null || job.isDone();
        if (job == null || (def.animated() && !de.blitzi.blitziessentials.config.BlitziConfig.get().general.performanceMode && idle && pending == null && now - lastJobStart > 80)) {
            lastJobStart = now;
            float t = (System.nanoTime() - START) / 1_000_000_000f;
            boolean first = job == null;
            job = CompletableFuture.runAsync(() -> generate(t, first), Util.backgroundExecutor());
        }
    }

    /** Wartet, bis eine laufende Erzeugung fertig ist (z. B. vor dem Neuladen). */
    public void join() {
        CompletableFuture<Void> j = job;
        if (j != null) {
            try {
                j.join();
            } catch (Exception ignored) {
            }
        }
    }

    private void generate(float t, boolean first) {
        try {
            int size = def.faceSize();
            NativeImage[] imgs = new NativeImage[6];
            // alle 6 Seiten gleichzeitig erzeugen (schneller auf Mehrkern-CPUs)
            java.util.stream.IntStream.range(0, 6).parallel().forEach(f -> {
                NativeImage img = new NativeImage(size, size, false);
                float[][] b = FACES[f];
                for (int py = 0; py < size; py++) {
                    float v = (py + 0.5f) / size * 2 - 1;
                    for (int px = 0; px < size; px++) {
                        float u = (px + 0.5f) / size * 2 - 1;
                        float x = b[0][0] + u * b[1][0] + v * b[2][0];
                        float y = b[0][1] + u * b[1][1] + v * b[2][1];
                        float z = b[0][2] + u * b[1][2] + v * b[2][2];
                        float len = (float) Math.sqrt(x * x + y * y + z * z);
                        img.setPixel(px, py, def.color(x / len, y / len, z / len, t));
                    }
                }
                imgs[f] = img;
            });
            if (first) horizonColor = computeHorizon(def);
            if (closed) {
                for (NativeImage i : imgs) i.close();
                return;
            }
            NativeImage[] old = pending;
            pending = imgs;
            if (old != null) for (NativeImage i : old) i.close();
        } catch (Exception e) {
            BlitziEssentialsClient.LOGGER.warn("Himmel {} konnte nicht erzeugt werden", def.id(), e);
        }
    }

    /** Mittlere Farbe knapp über dem Horizont. */
    static int computeHorizon(SkyDefinition def) {
        long r = 0, g = 0, b = 0;
        int n = 0;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI * 2 / 32;
            for (float y : new float[]{0.03f, 0.08f, 0.15f}) {
                float h = (float) Math.sqrt(1 - y * y);
                int c = def.color((float) Math.cos(a) * h, y, (float) Math.sin(a) * h, 0);
                r += (c >> 16) & 255;
                g += (c >> 8) & 255;
                b += c & 255;
                n++;
            }
        }
        return (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    @Override
    public void close() {
        closed = true;
        join();
        if (faces != null) for (DynamicTexture d : faces) d.close();
        faces = null;
        NativeImage[] p = pending;
        pending = null;
        if (p != null) for (NativeImage i : p) i.close();
    }
}
