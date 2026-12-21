package de.blitzi.blitziessentials.styles;

import com.mojang.blaze3d.platform.NativeImage;
import de.blitzi.blitziessentials.BlitziEssentialsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Lädt Vorschaubilder (Item-Texturen, Pack-Bilder) aus der Mod und merkt sie sich. */
public final class StylesTextures {
    private StylesTextures() {}

    /** Geladene Textur mit Größe (bei Animationen zeigt die Vorschau nur das erste Bild). */
    public record Tex(Identifier id, int w, int h) {}

    private static final Map<String, Tex> CACHE = new HashMap<>();
    private static final Tex MISSING = new Tex(null, 0, 0);

    @Nullable
    public static Tex blob(String blob) {
        return load("b_" + blob, () -> StylesData.blob(blob));
    }

    @Nullable
    public static Tex packIcon(String packId) {
        return load("i_" + packId, () -> StylesData.icon(packId));
    }

    private interface Opener {
        InputStream open() throws Exception;
    }

    @Nullable
    private static Tex load(String key, Opener opener) {
        Tex t = CACHE.get(key);
        if (t != null) return t == MISSING ? null : t;
        try (InputStream in = opener.open()) {
            if (in == null) {
                CACHE.put(key, MISSING);
                return null;
            }
            NativeImage img = NativeImage.read(in);
            Identifier id = Identifier.fromNamespaceAndPath(BlitziEssentialsClient.MOD_ID,
                    "styles_preview/" + key.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
            int w = img.getWidth(), h = img.getHeight();
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "blitzi_styles_" + key, img));
            t = new Tex(id, w, h);
        } catch (Exception e) {
            t = MISSING;
        }
        CACHE.put(key, t);
        return t == MISSING ? null : t;
    }
}
