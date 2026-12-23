package de.blitzi.blitziessentials.companions;

import de.blitzi.blitziessentials.mixin.FoxInvoker;
import de.blitzi.blitziessentials.mixin.ParrotInvoker;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.parrot.Parrot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Eine Begleiter-Art. Neue Arten einfach unten in {@link #ALL} eintragen.
 *
 * @param id          interne ID (auch für den Übersetzungs-Schlüssel blitziessentials.companion.&lt;id&gt;)
 * @param type        Minecraft-Tier, dessen Modell benutzt wird
 * @param rarity      Seltenheit
 * @param scale       Größe (1 = normale Tiergröße); Begleiter sind "Mini"-Versionen
 * @param flying      schwebt neben mir statt zu laufen
 * @param canSit      kann sich hinsetzen (Idle-Animation)
 * @param tint        Einfärbung des Tiermodells (0xRRGGBB) oder -1
 * @param model       null = normales Tiermodell; sonst eigenes Modell ("dragon", "samurai", "ronin", "ninja", "shogun"),
 *                    das Trägertier ist dann unsichtbar
 * @param setup       stellt Variante/Baby usw. ein
 */
public record Species(String id, EntityType<? extends LivingEntity> type, Rarity rarity, float scale, boolean flying,
                      boolean canSit, int tint, String model, Consumer<LivingEntity> setup) {

    /** Minecraft-Name, dessen Skin der Begleiter "Mini-Blitzi" trägt. */
    public static final String SKIN_NAME = "Blitzi0702";

    private static final Map<String, Species> BY_ID = new LinkedHashMap<>();
    public static final List<Species> ALL;

    private static Species add(String id, EntityType<? extends LivingEntity> type, Rarity rarity, float scale, boolean flying,
                               boolean canSit, int tint, String model, Consumer<LivingEntity> setup) {
        Species s = new Species(id, type, rarity, scale, flying, canSit, tint, model, setup);
        BY_ID.put(id, s);
        return s;
    }

    private static Species simple(String id, EntityType<? extends LivingEntity> type, Rarity rarity, float scale) {
        return add(id, type, rarity, scale, false, false, -1, null, e -> {});
    }

    private static Consumer<LivingEntity> baby() {
        return e -> {
            if (e instanceof AgeableMob a) a.setBaby(true);
        };
    }

    static {
        // Samurai-Männchen (eigenes Modell auf unsichtbarem Träger)
        add("samurai", EntityType.PARROT, Rarity.RARE, 0.8f, false, false, -1, "samurai", e -> {});
        add("ronin", EntityType.PARROT, Rarity.RARE, 0.8f, false, false, -1, "ronin", e -> {});
        add("ninja", EntityType.PARROT, Rarity.EPIC, 0.8f, false, false, -1, "ninja", e -> {});
        add("shogun", EntityType.PARROT, Rarity.LEGENDARY, 0.85f, false, false, -1, "shogun", e -> {});
        // Gewöhnlich
        simple("chicken", EntityType.CHICKEN, Rarity.COMMON, 0.85f);
        simple("pig", EntityType.PIG, Rarity.COMMON, 0.6f);
        simple("sheep", EntityType.SHEEP, Rarity.COMMON, 0.5f);
        simple("rabbit", EntityType.RABBIT, Rarity.COMMON, 1.0f);
        simple("frog", EntityType.FROG, Rarity.COMMON, 1.0f);
        simple("goat", EntityType.GOAT, Rarity.COMMON, 0.45f);
        add("cat", EntityType.CAT, Rarity.COMMON, 0.85f, false, true, -1, null, e -> {});
        // Selten
        add("fox", EntityType.FOX, Rarity.RARE, 0.8f, false, true, -1, null, e -> {});
        add("wolf", EntityType.WOLF, Rarity.RARE, 0.6f, false, true, -1, null, e -> {});
        add("bee", EntityType.BEE, Rarity.RARE, 0.9f, true, false, -1, null, e -> {});
        add("parrot", EntityType.PARROT, Rarity.RARE, 1.0f, true, true, -1, null,
                e -> ((ParrotInvoker) e).blitzi$setVariant(Parrot.Variant.GREEN));
        simple("turtle", EntityType.TURTLE, Rarity.RARE, 0.35f);
        simple("ocelot", EntityType.OCELOT, Rarity.RARE, 0.85f);
        simple("armadillo", EntityType.ARMADILLO, Rarity.RARE, 0.9f);
        // Episch
        add("panda", EntityType.PANDA, Rarity.EPIC, 0.4f, false, true, -1, null, e -> {});
        simple("axolotl", EntityType.AXOLOTL, Rarity.EPIC, 0.9f);
        add("snow_fox", EntityType.FOX, Rarity.EPIC, 0.8f, false, true, -1, null,
                e -> ((FoxInvoker) e).blitzi$setVariant(Fox.Variant.SNOW));
        add("red_panda", EntityType.FOX, Rarity.EPIC, 0.85f, false, true, 0xB8483A, null, e -> {});
        add("allay", EntityType.ALLAY, Rarity.EPIC, 0.9f, true, false, -1, null, e -> {});
        add("camel_baby", EntityType.CAMEL, Rarity.EPIC, 0.7f, false, false, -1, null, baby());
        add("sniffer_baby", EntityType.SNIFFER, Rarity.EPIC, 0.7f, false, false, -1, null, baby());
        // Legendär
        add("dragon", EntityType.PARROT, Rarity.LEGENDARY, 1.0f, false, false, -1, "dragon", e -> {});
        add("snowman", EntityType.PARROT, Rarity.LEGENDARY, 0.85f, false, false, -1, "snowman", e -> {});
        add("phoenix", EntityType.PARROT, Rarity.LEGENDARY, 1.1f, true, false, 0xFF7A1A, null,
                e -> ((ParrotInvoker) e).blitzi$setVariant(Parrot.Variant.GRAY));
        // Mini-Blitzi: Spieler-Puppe mit dem Minecraft-Skin von Blitzi0702
        add("blitzi", EntityType.MANNEQUIN, Rarity.LEGENDARY, 0.5f, false, false, -1, null, e -> {
            e.getEntityData().set(de.blitzi.blitziessentials.mixin.MannequinAccessor.blitzi$profile(),
                    net.minecraft.world.item.component.ResolvableProfile.createUnresolved(SKIN_NAME));
            e.getEntityData().set(de.blitzi.blitziessentials.mixin.MannequinAccessor.blitzi$description(), java.util.Optional.empty());
        });
        ALL = Collections.unmodifiableList(new ArrayList<>(BY_ID.values()));
    }

    public static Species byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /** Hat ein eigenes Modell (Trägertier wird ausgeblendet). */
    public boolean customModel() {
        return model != null;
    }

    public Component displayName() {
        return Component.translatable("blitziessentials.companion." + id);
    }
}
