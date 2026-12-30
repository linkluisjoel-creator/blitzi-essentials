package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

/**
 * Ein tragbares Cosmetic mit festem Design (Cape, Schuhe, Oberteil).
 * c1/c2 = Haupt- und Zweitfarbe (für Vorschau-Farbpunkte und das Modell), fx = Partikel-Art (oder "").
 */
public record Wearable(String id, Slot slot, String de, String en, Rarity rarity, Item icon, int c1, int c2,
                       Supplier<VoxelModel> model, String fx) {

    public enum Slot { CAPE, SHOES, TOP }

    public Component displayName() {
        return Component.literal(Pix.tr(de, en));
    }

    public VoxelModel.Colors colors() {
        return new VoxelModel.Colors(0xFF000000 | c1, 0xFF000000 | c2);
    }

    public static Wearable byId(List<Wearable> all, String id) {
        if (id == null || id.isEmpty()) return null;
        for (Wearable w : all) if (w.id.equals(id)) return w;
        return null;
    }
}
