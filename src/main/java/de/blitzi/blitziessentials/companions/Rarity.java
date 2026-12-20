package de.blitzi.blitziessentials.companions;

import net.minecraft.network.chat.Component;

/** Seltenheit eines Begleiters (bestimmt die Rahmenfarbe). */
public enum Rarity {
    COMMON(0xFF9E9E9E),
    RARE(0xFF3B82F6),
    EPIC(0xFFA855F7),
    LEGENDARY(0xFFF59E0B);

    public final int color;

    Rarity(int color) {
        this.color = color;
    }

    public Component label() {
        return Component.translatable("blitziessentials.rarity." + name().toLowerCase());
    }
}
