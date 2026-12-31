package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.lang.BlitziLang;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Ein Emote: Name, Symbol, Dauer und eine Pose-Funktion, die die Körperteile des Spielermodells bewegt.
 * Zeit t in Sekunden seit dem Start. Dauer 0 = läuft, bis man sich bewegt oder es stoppt.
 */
public record Emote(String id, String de, String en, Item icon, float seconds, Anim anim, Fx fx) {

    @FunctionalInterface
    public interface Anim {
        void apply(Pose p, float t);
    }

    /** Optionale Partikel pro Tick (age = Ticks seit Start). */
    @FunctionalInterface
    public interface Fx {
        void tick(int age);
    }

    /** Zugriff auf die Körperteile; lift verschiebt das ganze Modell nach unten (positiv) oder oben. */
    public static final class Pose {
        public final ModelPart head, body, rArm, lArm, rLeg, lLeg;
        public float lift;

        Pose(PlayerModel m) {
            head = m.head; body = m.body; rArm = m.rightArm; lArm = m.leftArm; rLeg = m.rightLeg; lLeg = m.leftLeg;
        }

        static void set(ModelPart p, double x, double y, double z) {
            p.xRot = (float) x; p.yRot = (float) y; p.zRot = (float) z;
        }

        /** Rechter Arm: x = nach vorne/oben (negativ), z = nach außen (positiv). */
        public void r(double x, double y, double z) { set(rArm, x, y, z); }

        /** Linker Arm gespiegelt: gleiche Werte bedeuten dieselbe Bewegung zur eigenen Seite. */
        public void l(double x, double y, double z) { set(lArm, x, -y, -z); }

        public void arms(double x, double y, double z) { r(x, y, z); l(x, y, z); }

        public void rl(double x, double y, double z) { set(rLeg, x, y, z); }

        public void ll(double x, double y, double z) { set(lLeg, x, -y, -z); }

        public void legs(double x, double y, double z) { rl(x, y, z); ll(x, y, z); }

        public void head(double x, double y, double z) { set(head, x, y, z); }

        public void body(double x, double y, double z) { set(body, x, y, z); }

        /** Sitzen: Modell absenken, Beine nach vorne. */
        public void sit(double spread) {
            lift = 11;
            rl(-1.45, spread, 0);
            ll(-1.45, spread, 0);
        }
    }

    // --------------------------------------------------------------------- Hilfen

    static double sin(double v) { return Math.sin(v); }

    static double cos(double v) { return Math.cos(v); }

    /** 0..1 Welle. */
    static double wave(double t, double speed) { return 0.5 + 0.5 * Math.sin(t * speed); }

    /** Sanftes Ein-/Ausblenden über die ersten/letzten 0,25 s. */
    static double ease(double t, double dur) {
        if (dur <= 0) return Math.min(1, t / 0.25);
        return Math.max(0, Math.min(1, Math.min(t / 0.25, (dur - t) / 0.25)));
    }

    static final double PI = Math.PI;

    // --------------------------------------------------------------------- Alle Emotes

    public static final List<Emote> ALL = List.of(
            new Emote("wave", "Winken", "Wave", Items.WHITE_BANNER, 2.5f,
                    (p, t) -> p.r(0, 0, 2.6 + sin(t * 10) * 0.35), null),
            new Emote("cheer", "Jubeln", "Cheer", Items.FIREWORK_ROCKET, 2.5f, (p, t) -> {
                p.r(0, 0, 2.8 + sin(t * 14) * 0.15); p.l(0, 0, 2.8 + sin(t * 14 + 1) * 0.15);
                p.lift = (float) (-Math.abs(sin(t * 7)) * 2.5);
            }, age -> { if (age % 4 == 0) EmoteFx.around(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, 1.2); }),
            new Emote("clap", "Klatschen", "Clap", Items.PAPER, 2.5f, (p, t) -> {
                double c = wave(t, 18);
                p.r(-1.25, -0.25 - c * 0.35, 0); p.l(-1.25, -0.25 - c * 0.35, 0);
            }, null),
            new Emote("dance", "Tanzen", "Dance", Items.JUKEBOX, 0, (p, t) -> {
                double s = sin(t * 8);
                p.body(0, s * 0.25, 0);
                p.r(-0.4 + s * 0.8, 0, 0.6 + Math.max(0, s) * 1.6);
                p.l(-0.4 - s * 0.8, 0, 0.6 + Math.max(0, -s) * 1.6);
                p.rl(s * 0.45, 0, 0.1); p.ll(-s * 0.45, 0, 0.1);
                p.head(Math.abs(s) * 0.2, s * 0.3, 0);
                p.lift = (float) (-Math.abs(sin(t * 8)) * 1.2);
            }, age -> { if (age % 6 == 0) EmoteFx.around(net.minecraft.core.particles.ParticleTypes.NOTE, 1.3); }),
            new Emote("floss", "Floss-Tanz", "Floss", Items.STRING, 0, (p, t) -> {
                double s = sin(t * 9);
                boolean front = cos(t * 9) > 0;
                p.r(front ? -0.35 : 0.35, 0, 0.45 + s * 0.55);
                p.l(front ? 0.35 : -0.35, 0, 0.45 - s * 0.55);
                p.body(0, 0, s * 0.12);
                p.rl(0, 0, -s * 0.12); p.ll(0, 0, s * 0.12);
            }, null),
            new Emote("dab", "Dab", "Dab", Items.LIME_DYE, 2f, (p, t) -> {
                double e = ease(t, 2);
                p.l(-1.4 * e, 0, 2.2 * e);
                p.r(-2.0 * e, -0.9 * e, -0.6 * e);
                p.head(0.55 * e, -0.55 * e, 0);
            }, null),
            new Emote("tpose", "T-Pose", "T-Pose", Items.ARMOR_STAND, 0,
                    (p, t) -> p.arms(0, 0, PI / 2 * Math.min(1, t * 4)), null),
            new Emote("bow", "Verbeugen", "Bow", Items.LEATHER_HELMET, 2.2f, (p, t) -> {
                double e = ease(t, 2.2);
                p.body(0.45 * e, 0, 0); p.head(0.8 * e, 0, 0);
                p.r(-0.2 * e, 0, -0.4 * e); p.l(0.3 * e, 0, 0.1 * e);
            }, null),
            new Emote("salute", "Salutieren", "Salute", Items.IRON_HELMET, 2.5f, (p, t) -> {
                double e = ease(t, 2.5);
                p.r(-2.45 * e, -0.2 * e, -0.95 * e); p.l(0, 0, 0);
            }, null),
            new Emote("facepalm", "Facepalm", "Facepalm", Items.SKELETON_SKULL, 2.5f, (p, t) -> {
                double e = ease(t, 2.5);
                p.r(-2.35 * e, 0, -0.55 * e); p.head(0.45 * e, sin(t * 3) * 0.15 * e, 0);
            }, null),
            new Emote("thumbsup", "Daumen hoch", "Thumbs Up", Items.EMERALD, 2f, (p, t) -> {
                double e = ease(t, 2);
                p.r(-1.3 * e, -0.2 * e, 0); p.head(-0.1 * e, 0, 0);
            }, age -> { if (age == 6) EmoteFx.burst(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, 8); }),
            new Emote("point", "Zeigen", "Point", Items.ARROW, 2f,
                    (p, t) -> p.r(-1.57 * ease(t, 2), 0, 0), null),
            new Emote("shrug", "Schulterzucken", "Shrug", Items.FEATHER, 2f, (p, t) -> {
                double e = ease(t, 2);
                p.arms(-0.55 * e, 0, 0.65 * e);
                p.rArm.y -= (float) (1.5 * e); p.lArm.y -= (float) (1.5 * e);
                p.head(0, 0, 0.25 * e);
            }, null),
            new Emote("yes", "Nicken", "Nod", Items.SLIME_BALL, 1.8f,
                    (p, t) -> p.head(p.head.xRot + sin(t * 10) * 0.4, p.head.yRot, 0), null),
            new Emote("no", "Kopfschütteln", "Shake Head", Items.BARRIER, 1.8f,
                    (p, t) -> p.head(p.head.xRot, p.head.yRot + sin(t * 10) * 0.55, 0), null),
            new Emote("sit", "Hinsetzen", "Sit", Items.OAK_STAIRS, 0, (p, t) -> {
                p.sit(0.15); p.arms(-0.45, 0, 0.1);
            }, null),
            new Emote("meditate", "Meditieren", "Meditate", Items.ENCHANTING_TABLE, 0, (p, t) -> {
                p.sit(0.7); p.rl(-1.45, 0.75, 0.25); p.ll(-1.45, 0.75, 0.25);
                p.arms(-0.6, 0, 0.35);
                p.lift = (float) (11 - sin(t * 2) * 0.6);
            }, age -> { if (age % 3 == 0) EmoteFx.around(net.minecraft.core.particles.ParticleTypes.ENCHANT, 1.0); }),
            new Emote("sleep", "Schlafen", "Sleep", Items.RED_BED, 0, (p, t) -> {
                p.sit(0.1); p.head(0.7, 0, 0.2); p.arms(-0.3, 0, 0.05);
            }, age -> { if (age % 25 == 0) EmoteFx.text("Z", 0xBFD8FF); }),
            new Emote("zombie", "Zombie", "Zombie", Items.ROTTEN_FLESH, 0, (p, t) -> {
                p.r(-1.5 + sin(t * 4) * 0.1, 0, 0); p.l(-1.5 - sin(t * 4) * 0.1, 0, 0);
                p.head(0.15, sin(t * 2) * 0.2, sin(t * 3) * 0.1);
            }, null),
            new Emote("flex", "Muskeln zeigen", "Flex", Items.IRON_INGOT, 2.5f, (p, t) -> {
                double e = ease(t, 2.5), s = wave(t, 8);
                p.arms(-0.2 * e, 0, (1.4 + s * 0.35) * e);
                p.body(0, 0, 0); p.head(-0.15 * e, 0, 0);
            }, null),
            new Emote("crossed", "Arme verschränkt", "Arms Crossed", Items.SHIELD, 0, (p, t) -> {
                double e = Math.min(1, t * 4);
                p.r(-0.95 * e, 0, -0.95 * e); p.l(-0.85 * e, 0, -0.9 * e);
            }, null),
            new Emote("surrender", "Hände hoch", "Hands Up", Items.WHITE_WOOL, 0, (p, t) -> {
                double e = Math.min(1, t * 4);
                p.arms(-0.2 * e, 0, 2.85 * e);
            }, null),
            new Emote("heart", "Herz", "Heart", Items.RED_DYE, 3f, (p, t) -> {
                double e = ease(t, 3);
                p.arms(-0.25 * e, 0, 2.55 * e);
            }, age -> { if (age % 5 == 0) EmoteFx.above(net.minecraft.core.particles.ParticleTypes.HEART); }),
            new Emote("kiss", "Kusshand", "Blow Kiss", Items.PINK_DYE, 2f, (p, t) -> {
                double k = Math.min(1, t / 0.7);
                p.r(-2.2 + k * 0.9, -0.3, -0.6 + k * 0.9);
            }, age -> { if (age == 14) EmoteFx.front(net.minecraft.core.particles.ParticleTypes.HEART, 3); }),
            new Emote("cry", "Weinen", "Cry", Items.WATER_BUCKET, 3f, (p, t) -> {
                double e = ease(t, 3);
                p.arms(-2.1 * e, 0, -0.35 * e); p.head((0.45 + sin(t * 9) * 0.06) * e, 0, 0);
            }, age -> { if (age % 2 == 0) EmoteFx.tears(); }),
            new Emote("laugh", "Lachen", "Laugh", Items.GOLDEN_APPLE, 2.5f, (p, t) -> {
                double e = ease(t, 2.5);
                p.head((-0.35 + sin(t * 18) * 0.08) * e, 0, 0);
                p.body(sin(t * 18) * 0.05 * e, 0, 0);
                p.arms(-0.7 * e, 0, -0.45 * e);
            }, age -> { if (age % 8 == 0) EmoteFx.above(net.minecraft.core.particles.ParticleTypes.NOTE); }),
            new Emote("angry", "Wütend", "Angry", Items.BLAZE_POWDER, 2.5f, (p, t) -> {
                double e = ease(t, 2.5);
                p.r((-0.4 + sin(t * 20) * 0.15) * e, 0, 0.3 * e); p.l((-0.4 - sin(t * 20) * 0.15) * e, 0, 0.3 * e);
                p.head(0.2 * e, 0, 0);
            }, age -> { if (age % 6 == 0) EmoteFx.above(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER); }),
            new Emote("think", "Nachdenken", "Think", Items.BOOK, 0, (p, t) -> {
                double e = Math.min(1, t * 4);
                p.r(-2.1 * e, 0, -0.6 * e); p.l(-0.6 * e, 0, -0.55 * e);
                p.head(0.15 * e, 0.25 * e, 0.1 * e);
            }, age -> { if (age % 30 == 10) EmoteFx.text("?", 0xFFE45C); }),
            new Emote("stretch", "Strecken", "Stretch", Items.BONE, 3f, (p, t) -> {
                double e = ease(t, 3);
                p.arms(0, 0, 2.9 * e); p.body(-0.1 * e, 0, sin(t * 2) * 0.08 * e); p.head(-0.3 * e, 0, 0);
                p.lift = (float) (-1.0 * e);
            }, null),
            new Emote("box", "Schattenboxen", "Shadow Box", Items.LEATHER, 0, (p, t) -> {
                double s = sin(t * 10);
                p.r(-0.9 - Math.max(0, s) * 0.7, -0.3 + Math.max(0, s) * 0.3, -0.2);
                p.l(-0.9 - Math.max(0, -s) * 0.7, -0.3 + Math.max(0, -s) * 0.3, -0.2);
                p.body(0, s * 0.18, 0);
                p.lift = (float) (-Math.abs(sin(t * 5)) * 0.8);
            }, null),
            new Emote("run", "Auf der Stelle laufen", "Run in Place", Items.LEATHER_BOOTS, 0, (p, t) -> {
                double s = sin(t * 12);
                p.rl(s * 0.9, 0, 0); p.ll(-s * 0.9, 0, 0);
                p.r(-s * 0.9, 0, 0.05); p.l(s * 0.9, 0, 0.05);
                p.lift = (float) (-Math.abs(s) * 0.7);
            }, null),
            new Emote("jacks", "Hampelmann", "Jumping Jacks", Items.RABBIT_FOOT, 0, (p, t) -> {
                double ph = wave(t, 8);
                p.arms(0, 0, 0.2 + 2.6 * ph); p.legs(0, 0, 0.35 * ph);
                p.lift = (float) (-1.8 * ph);
            }, null),
            new Emote("guitar", "Luftgitarre", "Air Guitar", Items.NOTE_BLOCK, 0, (p, t) -> {
                p.l(-1.25, -0.6, 0.2);
                p.r(-0.7 + sin(t * 14) * 0.35, 0.4, -0.2);
                p.head(0.2 + Math.abs(sin(t * 5)) * 0.3, 0, 0);
            }, age -> { if (age % 7 == 0) EmoteFx.above(net.minecraft.core.particles.ParticleTypes.NOTE); }),
            new Emote("headbang", "Headbangen", "Headbang", Items.GOAT_HORN, 0, (p, t) -> {
                p.head(Math.abs(sin(t * 9)) * 0.75 - 0.2, 0, 0);
                p.r(0, 0, 2.75 + sin(t * 9) * 0.1); p.l(-0.5, 0, 0.2);
            }, null),
            new Emote("drums", "Trommeln", "Drums", Items.STICK, 0, (p, t) -> {
                p.r(-0.9 - wave(t, 16) * 0.5, -0.15, 0); p.l(-0.9 - wave(t + 0.2, 16) * 0.5, -0.15, 0);
                p.head(0.25 + Math.abs(sin(t * 8)) * 0.15, 0, 0);
            }, null),
            new Emote("hug", "Umarmen", "Hug", Items.POPPY, 2.5f, (p, t) -> {
                double e = ease(t, 2.5);
                p.arms(-1.35 * e, -0.55 * e, 0); p.head(0.1 * e, 0, 0.1 * e);
            }, age -> { if (age % 10 == 0) EmoteFx.above(net.minecraft.core.particles.ParticleTypes.HEART); }),
            new Emote("pray", "Beten", "Pray", Items.TOTEM_OF_UNDYING, 0, (p, t) -> {
                double e = Math.min(1, t * 4);
                p.arms(-1.25 * e, -0.55 * e, 0); p.head(0.35 * e, 0, 0);
            }, age -> { if (age % 6 == 0) EmoteFx.around(net.minecraft.core.particles.ParticleTypes.END_ROD, 0.8); }),
            new Emote("celebrate", "Siegerpose", "Victory", Items.GOLD_INGOT, 3f, (p, t) -> {
                double e = ease(t, 3);
                p.r(0, 0, 2.9 * e); p.l(-0.4 * e, 0, 0.6 * e); p.head(-0.35 * e, 0, 0);
            }, age -> { if (age == 4 || age == 20) EmoteFx.firework(); })
    );

    public static Emote byId(String id) {
        for (Emote e : ALL) if (e.id.equals(id)) return e;
        return null;
    }

    public String name() {
        return "de".equals(BlitziLang.code()) ? de : en;
    }
}
