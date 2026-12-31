package de.blitzi.blitziessentials.emotes;

import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Emote-Rad: B gedrückt halten, mit der Maus auf ein Emote zeigen, B loslassen = abspielen.
 * Oder kurz B drücken und anklicken. Mausrad blättert die Seiten (8 Emotes pro Seite).
 */
public class EmoteWheelScreen extends Screen {
    private static final int PER_PAGE = 8;
    private static final int SLOT_W = 62, SLOT_H = 74;

    private final List<Emote> emotes;
    private final long openedAt = System.currentTimeMillis();
    private int page;
    private int hovered = -1;

    public EmoteWheelScreen() {
        super(Component.literal("Emotes"));
        emotes = EmotesFeature.wheelList();
    }

    private int pages() {
        return Math.max(1, (emotes.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private int radius() {
        return Math.max(70, Math.min(118, Math.min(width, height) / 2 - SLOT_H / 2 - 12));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x70000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int cx = width / 2, cy = height / 2, r = radius();
        float open = Math.min(1f, (System.currentTimeMillis() - openedAt) / 120f);
        int rr = (int) (r * (0.85f + 0.15f * open));

        // Auswahl nach Mauswinkel
        double dx = mouseX - cx, dy = mouseY - cy;
        hovered = -1;
        int count = Math.min(PER_PAGE, emotes.size() - page * PER_PAGE);
        if (dx * dx + dy * dy > 30 * 30 && count > 0) {
            double ang = Math.atan2(dy, dx) + Math.PI / 2;           // 0 = oben
            if (ang < 0) ang += Math.PI * 2;
            int slot = (int) Math.round(ang / (Math.PI * 2 / PER_PAGE)) % PER_PAGE;
            if (slot < count) hovered = slot;
        }

        // Ring im Hintergrund
        RenderUtil.roundedBox(g, cx - rr - SLOT_W / 2 - 8, cy - rr - SLOT_H / 2 - 8, (rr + SLOT_W / 2 + 8) * 2, (rr + SLOT_H / 2 + 8) * 2, 16, 0x90101218, 0x40FFFFFF);

        for (int i = 0; i < count; i++) {
            Emote e = emotes.get(page * PER_PAGE + i);
            double a = i * Math.PI * 2 / PER_PAGE - Math.PI / 2;
            int x = cx + (int) Math.round(Math.cos(a) * rr), y = cy + (int) Math.round(Math.sin(a) * rr);
            boolean hov = i == hovered, act = EmotePlayer.active() == e;
            int w = SLOT_W, h = SLOT_H;
            int fill = hov ? Theme.SELECTED : Theme.TILE;
            int border = hov ? Theme.ACCENT : (act ? Theme.GREEN : Theme.PANEL_BORDER);
            RenderUtil.roundedBox(g, x - w / 2, y - h / 2, w, h, 6, fill, border);
            // Live-Vorschau: Blitzi macht das Emote im Feld vor (schaut nach vorne)
            int mx = x, my = y - h / 2 + 4;
            EmotePreview.render(g, i, x - w / 2 + 1, y - h / 2 + 1, x + w / 2 - 1, y + h / 2 - 10, e, mx, my);
            String name = font.plainSubstrByWidth(e.name(), w - 4);
            g.drawCenteredString(font, name, x, y + h / 2 - 10, hov ? Theme.ACCENT : Theme.TEXT);
        }

        // Mitte: Name des Emotes, Seite
        RenderUtil.roundedBox(g, cx - 40, cy - 22, 80, 44, 12, 0xE0181A22, Theme.PANEL_BORDER);
        Component mid = hovered >= 0 ? Component.literal(emotes.get(page * PER_PAGE + hovered).name())
                : (EmotePlayer.active() != null ? Component.translatable("blitziessentials.emotes.wheel.stop") : Component.literal("Emotes"));
        g.drawCenteredString(font, font.plainSubstrByWidth(mid.getString(), 76), cx, cy - 10, hovered >= 0 ? Theme.ACCENT : Theme.TEXT);
        g.drawCenteredString(font, (page + 1) + " / " + pages(), cx, cy + 4, Theme.TEXT_DIM);

        Component hint = Component.translatable("blitziessentials.emotes.wheel.hint");
        g.drawCenteredString(font, hint, cx, Math.max(2, cy - rr - SLOT_H / 2 - 20), Theme.TEXT_DIM);
    }

    private void choose() {
        if (hovered >= 0) EmotePlayer.play(emotes.get(page * PER_PAGE + hovered));
        else if (EmotePlayer.active() != null) EmotePlayer.stop();
        onClose();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) { onClose(); return true; }
        choose();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int n = pages();
        page = Math.floorMod(page + (scrollY < 0 ? 1 : -1), n);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Pfeiltasten / A-D blättern
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { page = (page + 1) % pages(); return true; }
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT) { page = Math.floorMod(page - 1, pages()); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        // B gehalten und losgelassen = Auswahl abspielen; kurzes Tippen lässt das Rad offen
        if (EmotesFeature.wheelKey != null && EmotesFeature.wheelKey.matches(event)
                && System.currentTimeMillis() - openedAt > 250) {
            choose();
            return true;
        }
        return super.keyReleased(event);
    }
}
