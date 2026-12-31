package de.blitzi.blitziessentials.cosmetics;

/** Seltenheit eines Cosmetics (Rahmenfarbe auf der Karte). */
public enum Rarity {
    COMMON("Gewöhnlich", "Common", 0xFF9AA0B4),
    RARE("Selten", "Rare", 0xFF4DA3FF),
    EPIC("Episch", "Epic", 0xFFB46CFF),
    LEGENDARY("Legendär", "Legendary", 0xFFFFC21A);

    public final String de, en;
    public final int color;

    Rarity(String de, String en, int color) {
        this.de = de;
        this.en = en;
        this.color = color;
    }

    public String label() {
        return Pix.tr(this.de, this.en);
    }
}
