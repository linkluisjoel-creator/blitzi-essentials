package de.blitzi.blitziessentials.hud;

import de.blitzi.blitziessentials.mixin.BossHealthOverlayAccessor;
import de.blitzi.blitziessentials.mixin.ChatComponentAccessor;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Bereiche, die das HUD frei lassen muss: Fadenkreuz/Bildschirmmitte, Hotbar mit Leisten,
 * Chat, Bossleisten, Scoreboard und die Trank-Symbole oben rechts.
 *
 * Die Zonen werden einmal pro Bild in feste Arrays geschrieben (keine neuen Objekte pro Bild).
 * Das Scoreboard wird nur alle 10 Ticks neu vermessen.
 */
public final class SafeZones {
    private SafeZones() {}

    private static final int MAX = 8;
    /** Zonen als {x0, y0, x1, y1}. */
    private static final float[][] Z = new float[MAX][4];
    private static int count;

    // Scoreboard-Größe (zwischengespeichert)
    private static int sbW, sbLines;
    private static long sbTick = -100;

    public static int count() {
        return count;
    }

    public static float[] zone(int i) {
        return Z[i];
    }

    private static void add(float x0, float y0, float x1, float y1) {
        if (count >= MAX || x1 <= x0 || y1 <= y0) return;
        float[] z = Z[count++];
        z[0] = x0;
        z[1] = y0;
        z[2] = x1;
        z[3] = y1;
    }

    /** Berechnet alle Zonen für die aktuelle Bildschirmgröße (GUI-Pixel). */
    public static void update(int w, int h) {
        count = 0;
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        float cx = w / 2f, cy = h / 2f;

        // Fadenkreuz und Bildschirmmitte
        add(cx - 24, cy - 24, cx + 24, cy + 24);

        // Hotbar (mit Zweithand) und Leisten darüber (Herzen, Hunger, Rüstung, Luft, Erfahrung, Item-Name)
        if (p != null && !p.isSpectator()) {
            int rows = (int) Math.ceil((p.getMaxHealth() + p.getAbsorptionAmount()) / 20f);
            int extra = rows > 1 ? (rows - 1) * Math.max(10 - (rows - 2), 3) : 0;
            add(cx - 91 - 30, h - 62 - extra, cx + 91 + 30, h);
        }

        // Chat (nur wenn er gerade sichtbar ist)
        var o = mc.options;
        double scale = o.chatScale().get();
        boolean focused = mc.screen instanceof ChatScreen;
        if (o.chatVisibility().get() != net.minecraft.world.entity.player.ChatVisiblity.HIDDEN) {
            int lineH = (int) (9.0 * (o.chatLineSpacing().get() + 1.0));
            int visibleH;
            if (focused) {
                visibleH = ChatComponent.getHeight(o.chatHeightFocused().get());
            } else {
                int maxLines = ChatComponent.getHeight(o.chatHeightUnfocused().get()) / Math.max(1, lineH);
                int now = mc.gui.getGuiTicks(), n = 0;
                for (GuiMessage.Line line : ((ChatComponentAccessor) mc.gui.getChat()).blitzi$lines()) {
                    if (n >= maxLines || now - line.addedTime() >= 200) break; // neueste Zeilen stehen vorne
                    n++;
                }
                visibleH = n * lineH;
            }
            if (visibleH > 0) {
                float cw = (float) (ChatComponent.getWidth(o.chatWidth().get()) * scale) + 12;
                add(0, h - 40 - (float) (visibleH * scale) - 4, cw, h - (focused ? 0 : 40) + (focused ? 0 : 2));
            }
        }

        // Bossleisten oben in der Mitte
        int bosses = ((BossHealthOverlayAccessor) mc.gui.getBossOverlay()).blitzi$events().size();
        if (bosses > 0) add(cx - 100, 0, cx + 100, Math.min(h / 3f, 12 + bosses * 19));

        // Scoreboard rechts
        if (mc.level != null && p != null) {
            long tick = mc.level.getGameTime();
            if (Math.abs(tick - sbTick) >= 10) {
                sbTick = tick;
                measureScoreboard(mc, p);
            }
            if (sbLines > 0) {
                int n = sbLines * 9;
                int bottom = h / 2 + n / 3;
                int top = bottom - n - 10;
                add(w - sbW - 3 - 4, top - 2, w, bottom + 2);
            }
        }

        // Trank-Symbole oben rechts (Vanilla)
        if (p != null && (mc.screen == null || !mc.screen.showsActiveEffects())) {
            int good = 0, bad = 0;
            for (MobEffectInstance e : p.getActiveEffects()) {
                if (!e.showIcon()) continue;
                if (e.getEffect().value().isBeneficial()) good++; else bad++;
            }
            int top = mc.isDemo() ? 15 : 0;
            if (good > 0) add(w - 25 * good - 2, top, w, top + 26);
            if (bad > 0) add(w - 25 * bad - 2, top + 26, w, top + 52);
        }
    }

    private static void measureScoreboard(Minecraft mc, Player p) {
        sbLines = 0;
        Scoreboard sb = mc.level.getScoreboard();
        Objective obj = null;
        PlayerTeam team = sb.getPlayersTeam(p.getScoreboardName());
        if (team != null) {
            DisplaySlot slot = DisplaySlot.teamColorToSlot(team.getColor());
            if (slot != null) obj = sb.getDisplayObjective(slot);
        }
        if (obj == null) obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (obj == null) return;
        var font = mc.font;
        int width = font.width(obj.getDisplayName());
        int colon = font.width(": ");
        int lines = 0;
        var fmt = obj.numberFormatOrDefault(net.minecraft.network.chat.numbers.StyledFormat.SIDEBAR_DEFAULT);
        for (var entry : sb.listPlayerScores(obj)) {
            if (entry.isHidden()) continue;
            var name = PlayerTeam.formatNameForTeam(sb.getPlayersTeam(entry.owner()), entry.ownerName());
            int sw = font.width(entry.formatValue(fmt));
            width = Math.max(width, font.width(name) + (sw > 0 ? colon + sw : 0));
            if (++lines >= 15) break;
        }
        sbW = width;
        sbLines = lines;
    }

    /**
     * Schiebt ein Rechteck aus allen Zonen heraus (kürzester Weg, im Bildschirm bleibend).
     * Ergebnis steht in out[0], out[1] (neues x, y).
     */
    public static void resolve(float x, float y, float w, float h, int sw, int sh, float[] out) {
        resolve(x, y, w, h, sw, sh, Z, count, out);
    }

    /**
     * Wie oben, aber gegen eine beliebige Liste von Rechtecken {x0, y0, x1, y1} (z. B. Zonen + schon gezeichnete Elemente).
     * Sucht den nächsten Platz, der nichts überdeckt: erst direkt neben jedem Hindernis, sonst schrittweise
     * nach oben/unten und links/rechts. Keine neuen Objekte.
     */
    public static void resolve(float x, float y, float w, float h, int sw, int sh, float[][] rects, int n, float[] out) {
        out[0] = x;
        out[1] = y;
        if (free(x, y, w, h, sw, sh, rects, n)) return;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            float[] r = rects[i];
            best = tryAt(r[0] - w, y, x, y, w, h, sw, sh, rects, n, best, out);
            best = tryAt(r[2], y, x, y, w, h, sw, sh, rects, n, best, out);
            best = tryAt(x, r[1] - h, x, y, w, h, sw, sh, rects, n, best, out);
            best = tryAt(x, r[3], x, y, w, h, sw, sh, rects, n, best, out);
        }
        if (best < Float.MAX_VALUE) return;
        // nichts direkt daneben frei: schrittweise suchen
        for (int d = 2; d < Math.max(sw, sh); d += 2) {
            if (free(x, y - d, w, h, sw, sh, rects, n)) { out[1] = y - d; return; }
            if (free(x, y + d, w, h, sw, sh, rects, n)) { out[1] = y + d; return; }
            if (free(x - d, y, w, h, sw, sh, rects, n)) { out[0] = x - d; return; }
            if (free(x + d, y, w, h, sw, sh, rects, n)) { out[0] = x + d; return; }
        }
    }

    private static float tryAt(float cx, float cy, float x, float y, float w, float h, int sw, int sh,
                               float[][] rects, int n, float best, float[] out) {
        float dist = Math.abs(cx - x) + Math.abs(cy - y);
        if (dist < best && free(cx, cy, w, h, sw, sh, rects, n)) {
            out[0] = cx;
            out[1] = cy;
            return dist;
        }
        return best;
    }

    /** Liegt das Rechteck ganz im Bildschirm und überdeckt nichts? */
    private static boolean free(float x, float y, float w, float h, int sw, int sh, float[][] rects, int n) {
        if (x < 0 || y < 0 || x + w > sw || y + h > sh) return false;
        for (int i = 0; i < n; i++) {
            float[] r = rects[i];
            if (x < r[2] && x + w > r[0] && y < r[3] && y + h > r[1]) return false;
        }
        return true;
    }
}
