package de.blitzi.blitziessentials.sky;

import com.mojang.blaze3d.platform.NativeImage;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.license.LicenseManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Verwaltet die Himmel: Auswahl je Dimension/Tageszeit, Texturen, Vorschaubilder, Nebelfarbe. */
public final class SkyManager {
    private SkyManager() {}

    private static final Map<String, SkyTexture> TEXTURES = new HashMap<>();
    private static final Map<String, Preview> PREVIEWS = new HashMap<>();

    /** Eine zu zeichnende Himmel-Ebene mit Deckkraft. */
    public record Layer(SkyTexture texture, float alpha) {}

    private static BlitziConfig.Sky cfg() {
        return BlitziConfig.get().sky;
    }

    /** Alle wählbaren Himmel (eingebaute + eigene). */
    public static List<SkyDefinition> all() {
        List<SkyDefinition> l = new ArrayList<>(BuiltinSkies.ALL);
        l.addAll(CustomSkies.all());
        return l;
    }

    public static SkyDefinition find(String id) {
        for (SkyDefinition d : all()) if (d.id().equals(id)) return d;
        return BuiltinSkies.SUNSET;
    }

    /** Liest eigene Himmel neu ein (Button im Menü). */
    public static void reload() {
        for (SkyTexture t : TEXTURES.values()) t.close();
        TEXTURES.clear();
        for (Preview p : PREVIEWS.values()) p.close();
        PREVIEWS.clear();
        CustomSkies.reload();
    }

    // ===================== Welcher Himmel gerade? =====================

    /** Einstellungen der Dimension oder null, wenn dort kein eigener Himmel gezeigt wird. */
    @Nullable
    private static String fixedSkyFor(ClientLevel level) {
        if (level.dimension() == Level.NETHER) return cfg().nether.enabled ? cfg().nether.sky : null;
        if (level.dimension() == Level.END) return cfg().end.enabled ? cfg().end.sky : null;
        return "";
    }

    public static boolean active(@Nullable ClientLevel level) {
        return level != null && cfg().enabled && LicenseManager.unlocked() && fixedSkyFor(level) != null;
    }

    public static boolean isOverworldLike(ClientLevel level) {
        return level.dimension() != Level.NETHER && level.dimension() != Level.END;
    }

    // Tageszeit-Wechsel: (Zeit, Himmel 0=Tag 1=Abend 2=Nacht) – dazwischen wird überblendet
    private static final int[][] KEYS = {
            {500, 0}, {11500, 0}, {12500, 1}, {13200, 1}, {14200, 2}, {22000, 2}, {23000, 1}, {23500, 1}, {24500, 0}
    };

    /** Die Ebenen für diesen Moment (1 oder 2 zum Überblenden). */
    public static List<Layer> layers(ClientLevel level) {
        List<Layer> out = new ArrayList<>();
        String fixed = fixedSkyFor(level);
        if (fixed == null) return out;
        if (!fixed.isEmpty() || !"TIME".equals(cfg().mode)) {
            add(out, fixed.isEmpty() ? cfg().sky : fixed, 1f);
            return out;
        }
        String[] skies = {cfg().daySky, cfg().sunsetSky, cfg().nightSky};
        long t = Math.floorMod(level.getDayTime(), 24000L);
        if (t < 500) t += 24000;
        for (int i = 1; i < KEYS.length; i++) {
            if (t <= KEYS[i][0]) {
                float f = (float) (t - KEYS[i - 1][0]) / (KEYS[i][0] - KEYS[i - 1][0]);
                String a = skies[KEYS[i - 1][1]], b = skies[KEYS[i][1]];
                add(out, a, 1f);
                if (!a.equals(b) && f > 0.001f) add(out, b, f * f * (3 - 2 * f));
                return out;
            }
        }
        add(out, skies[0], 1f);
        return out;
    }

    private static void add(List<Layer> out, String id, float alpha) {
        SkyDefinition def = find(id);
        SkyTexture tex = texture(def);
        tex.update();
        if (!tex.ready()) return;
        out.add(new Layer(tex, alpha));
        SkyDefinition ov = def.overlay();
        if (ov != null) {
            SkyTexture o = texture(ov);
            o.update();
            if (o.ready()) out.add(new Layer(o, alpha));
        }
    }

    private static SkyTexture texture(SkyDefinition def) {
        return TEXTURES.computeIfAbsent(def.id(), k -> new SkyTexture(def));
    }

    /** Lädt einen Himmel vorab (z. B. beim Auswählen), damit er sofort da ist. */
    public static void warmUp(String id) {
        texture(find(id)).update();
    }

    /** Horizont-Farbe der aktuellen Himmel (für den Nebel), -1 wenn noch nichts da ist. */
    public static int fogColor(ClientLevel level) {
        int c = -1;
        for (Layer l : layers(level)) {
            if (l.texture().def.animated()) continue;
            int h = l.texture().horizonColor();
            c = c < 0 ? h : SkyMath.mix(c, h, l.alpha());
        }
        return c;
    }

    /** Drehung des Himmels in Grad. */
    public static float rotationDegrees() {
        double minutes = (Util.getMillis() % 86_400_000L) / 60000.0;
        return (float) ((minutes * cfg().rotationSpeed) % 360.0);
    }

    // ===================== Vorschaubilder =====================

    public static final int PREVIEW_W = 128, PREVIEW_H = 64;

    private static final class Preview {
        @Nullable volatile NativeImage image;
        @Nullable DynamicTexture texture;
        final Identifier id;

        Preview(String skyId) {
            id = Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID,
                    "sky_preview/" + skyId.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
        }

        void close() {
            if (texture != null) Minecraft.getInstance().getTextureManager().release(id);
            texture = null;
        }
    }

    /** Vorschau (Rundumblick, oben Himmel, unten Horizont) oder null, solange sie noch erzeugt wird. */
    @Nullable
    public static Identifier preview(SkyDefinition def) {
        Preview p = PREVIEWS.get(def.id());
        if (p == null) {
            Preview np = new Preview(def.id());
            PREVIEWS.put(def.id(), np);
            CompletableFuture.runAsync(() -> np.image = renderPreview(def), Util.backgroundExecutor());
            return null;
        }
        if (p.texture == null && p.image != null) {
            p.texture = new DynamicTexture(() -> "blitzi_sky_preview", p.image);
            Minecraft.getInstance().getTextureManager().register(p.id, p.texture);
        }
        return p.texture != null ? p.id : null;
    }

    private static NativeImage renderPreview(SkyDefinition def) {
        NativeImage img = new NativeImage(PREVIEW_W, PREVIEW_H, false);
        SkyDefinition ov = def.overlay();
        for (int py = 0; py < PREVIEW_H; py++) {
            // von oben (Höhe 80°) bis knapp unter den Horizont
            float lat = (float) Math.toRadians(80 - (py + 0.5f) / PREVIEW_H * 95);
            float y = (float) Math.sin(lat), h = (float) Math.cos(lat);
            for (int px = 0; px < PREVIEW_W; px++) {
                float lon = (float) ((px + 0.5f) / PREVIEW_W * Math.PI * 2 - Math.PI);
                float x = (float) Math.sin(lon) * h, z = (float) -Math.cos(lon) * h;
                int c = def.color(x, y, z, 0);
                if (ov != null) {
                    int o = ov.color(x, y, z, 12);
                    c = SkyMath.mix(c & 0xFFFFFF, o & 0xFFFFFF, ((o >>> 24) & 255) / 255f);
                }
                img.setPixel(px, py, 0xFF000000 | c);
            }
        }
        return img;
    }
}
