package de.blitzi.blitziessentials.cosmetics;

import de.blitzi.blitziessentials.render.VoxelModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Kopf-Cosmetics (Weihnachtsmütze, Rentier-Geweih, …). Modell-Ursprung = Mitte der Kopf-Oberseite
 * (Kopf 8×8×8 Pixel, Y nach unten, vorne = -Z). Name: blitziessentials.hat.&lt;id&gt;.
 */
public record CosmeticHat(String id, VoxelModel model, int defaultColor, Item icon) {

    static final int WHITE = 0xF6F7FB;
    static final int GOLD = 0xF2C23A;

    /** Weihnachtsmütze: Hauptfarbe = Mütze, Spitze mit Bommel knickt nach hinten ab. */
    static final VoxelModel SANTA = VoxelModel.builder()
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

    /** Rentier-Geweih mit leuchtender roter Nase. Hauptfarbe = Geweih. */
    static final VoxelModel ANTLERS = VoxelModel.builder()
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

    /** Elfenmütze: lange spitze Mütze mit goldenem Glöckchen. Hauptfarbe = Mütze. */
    static final VoxelModel ELF = VoxelModel.builder()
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

    /** Ohrenschützer. Hauptfarbe = Fell. */
    static final VoxelModel EARMUFFS = VoxelModel.builder()
            .c(0x3B3B46, -4.6f, -0.9f, -0.6f, 9.2f, 1, 1.2f)
            .c(0x3B3B46, -4.9f, -0.4f, -0.6f, 0.6f, 4, 1.2f)
            .c(0x3B3B46, 4.3f, -0.4f, -0.6f, 0.6f, 4, 1.2f)
            .p(-5.8f, 3, -1.8f, 1.8f, 3.4f, 3.6f).l(-5.9f, 3.4f, -1.4f, 0.4f, 2.6f, 2.8f)
            .p(4f, 3, -1.8f, 1.8f, 3.4f, 3.6f).l(5.5f, 3.4f, -1.4f, 0.4f, 2.6f, 2.8f)
            .build();

    public static final List<CosmeticHat> ALL = List.of(
            new CosmeticHat("santa", SANTA, 0xD42A2A, Items.RED_WOOL),
            new CosmeticHat("antlers", ANTLERS, 0x8B5A2B, Items.DEAD_BUSH),
            new CosmeticHat("elf", ELF, 0x2BB673, Items.GREEN_WOOL),
            new CosmeticHat("earmuffs", EARMUFFS, 0xFFFFFF, Items.WHITE_WOOL));

    public static CosmeticHat byId(String id) {
        if (id == null) return null;
        for (CosmeticHat h : ALL) if (h.id.equals(id)) return h;
        return null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.hat." + id);
    }
}
