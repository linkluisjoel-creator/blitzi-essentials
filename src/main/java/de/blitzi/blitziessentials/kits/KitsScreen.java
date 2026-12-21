package de.blitzi.blitziessentials.kits;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Untermenü "Inventar-Kits": speichern, Liste, aktivieren, umbenennen, überschreiben,
 * löschen, Vorschau, Export und Import.
 */
public class KitsScreen extends BlitziScreen {

    private static final int ROW_H = 24;

    private final ScrollState scroll = new ScrollState();
    @Nullable private String selectedId;
    private EditBox nameBox;
    private int listX, listY, listW, listH;
    @Nullable private Component status;
    private int statusColor;

    public KitsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.kits"), parent);
    }

    @Nullable
    private Kit selected() {
        return KitManager.find(selectedId);
    }

    private void setStatus(Component text, int color) {
        status = text;
        statusColor = color;
    }

    @Override
    protected void initContent() {
        int total = Math.min(width - 30, 420);
        listX = (width - total) / 2;
        listW = total;
        int top = contentTop() + 2;

        // --- Zeile 1: Name + Speichern + Importieren ---
        int importW = 70;
        int saveW = Math.max(110, Math.min(210, total - importW - 8 - 110));
        String old = nameBox != null ? nameBox.getValue() : "";
        nameBox = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, listX, top, total - saveW - importW - 8, 18, Component.translatable("blitziessentials.kits.name"));
        nameBox.setHint(Component.translatable("blitziessentials.kits.name_hint"));
        nameBox.setMaxLength(32);
        nameBox.setValue(old);
        addRenderableWidget(nameBox);
        addRenderableWidget(new RoundedButton(listX + nameBox.getWidth() + 4, top, saveW, 18,
                Component.translatable("blitziessentials.kits.save"), b -> saveNew()).accent(Theme.GREEN));
        addRenderableWidget(new RoundedButton(listX + total - importW, top, importW, 18,
                Component.translatable("blitziessentials.kits.import"), b -> openImport()).accent(Theme.BLUE));

        // --- Aktionen (2 Reihen à 3 Buttons) unten ---
        int actionsY = contentBottom() - 40;
        listY = top + 24;
        listH = actionsY - 6 - listY;
        scroll.setBounds(KitManager.kits().size() * ROW_H + 4, listH);

        Kit sel = selected();
        boolean has = sel != null;
        boolean isActive = has && sel == KitManager.active();
        int bw = (total - 8) / 3;

        RoundedButton activate = new RoundedButton(listX, actionsY, bw, 18,
                Component.translatable(isActive ? "blitziessentials.kits.deactivate" : "blitziessentials.kits.activate"), b -> {
            Kit k = selected();
            if (k == null) return;
            boolean nowActive = k != KitManager.active();
            KitManager.setActive(nowActive ? k : null);
            setStatus(Component.translatable(nowActive ? "blitziessentials.kits.activated" : "blitziessentials.kits.deactivated", k.name), Theme.GREEN);
            refresh();
        }).accent(Theme.GREEN);
        RoundedButton rename = new RoundedButton(listX + bw + 4, actionsY, bw, 18, Component.translatable("blitziessentials.kits.rename"), b -> openRename());
        RoundedButton overwrite = new RoundedButton(listX + (bw + 4) * 2, actionsY, bw, 18, Component.translatable("blitziessentials.kits.overwrite"), b -> {
            Kit k = selected();
            if (k == null || minecraft.player == null) return;
            k.slots = new java.util.TreeMap<>(KitManager.capture(minecraft.player.getInventory()));
            KitManager.save();
            setStatus(Component.translatable("blitziessentials.kits.overwritten", k.name), Theme.GREEN);
        }).accent(Theme.ORANGE).confirm(Component.translatable("blitziessentials.common.sure"));
        RoundedButton delete = new RoundedButton(listX, actionsY + 22, bw, 18, Component.translatable("blitziessentials.kits.delete"), b -> {
            Kit k = selected();
            if (k == null) return;
            KitManager.delete(k);
            selectedId = null;
            setStatus(Component.translatable("blitziessentials.kits.deleted", k.name), Theme.RED);
            refresh();
        }).accent(Theme.RED).confirm(Component.translatable("blitziessentials.common.sure"));
        RoundedButton preview = new RoundedButton(listX + bw + 4, actionsY + 22, bw, 18, Component.translatable("blitziessentials.kits.preview"), b -> {
            Kit k = selected();
            if (k != null) navigate(new KitPreviewScreen(this, k));
        });
        RoundedButton export = new RoundedButton(listX + (bw + 4) * 2, actionsY + 22, bw, 18, Component.translatable("blitziessentials.kits.export"), b -> openExport())
                .accent(Theme.BLUE);

        for (RoundedButton button : List.of(activate, rename, overwrite, delete, preview, export)) {
            button.active = has;
            addRenderableWidget(button);
        }
        overwrite.active = has && minecraft.player != null;
    }

    // ===================== Aktionen =====================

    private void saveNew() {
        if (minecraft.player == null) {
            setStatus(Component.translatable("blitziessentials.kits.need_world"), Theme.RED);
            return;
        }
        Kit kit = new Kit();
        String name = nameBox.getValue().trim();
        kit.name = name.isEmpty() ? Component.translatable("blitziessentials.kits.default_name", KitManager.kits().size() + 1).getString() : name;
        kit.slots.putAll(KitManager.capture(minecraft.player.getInventory()));
        KitManager.add(kit);
        selectedId = kit.id;
        nameBox.setValue("");
        setStatus(Component.translatable("blitziessentials.kits.saved", kit.name, kit.slots.size()), Theme.GREEN);
        refresh();
        int i = KitManager.kits().indexOf(kit);
        scroll.ensureVisible(i * ROW_H, (i + 1) * ROW_H + 4);
    }

    private void openRename() {
        Kit k = selected();
        if (k == null) return;
        navigate(new TextInputScreen(this, Component.translatable("blitziessentials.kits.rename"),
                Component.translatable("blitziessentials.kits.rename_desc"), k.name, 32,
                Component.translatable("blitziessentials.common.ok"), text -> {
            if (text.isBlank()) return Component.translatable("blitziessentials.kits.name_empty");
            k.name = text.trim();
            KitManager.save();
            return null;
        }));
    }

    private void openExport() {
        Kit k = selected();
        if (k == null) return;
        String code = KitManager.export(k);
        minecraft.keyboardHandler.setClipboard(code);
        TextInputScreen screen = new TextInputScreen(this, Component.translatable("blitziessentials.kits.export"),
                Component.translatable("blitziessentials.kits.export_desc"), code, 32767, null, null);
        screen.extra(Component.translatable("blitziessentials.kits.copy"), s -> {
            minecraft.keyboardHandler.setClipboard(s.getValue());
            s.setStatus(Component.translatable("blitziessentials.kits.copied"), Theme.GREEN);
        });
        screen.setStatusLater(Component.translatable("blitziessentials.kits.copied"), Theme.GREEN);
        navigate(screen);
    }

    private void openImport() {
        TextInputScreen screen = new TextInputScreen(this, Component.translatable("blitziessentials.kits.import"),
                Component.translatable("blitziessentials.kits.import_desc"), "", 32767,
                Component.translatable("blitziessentials.kits.import"), text -> {
            try {
                Kit kit = KitManager.importCode(text);
                KitManager.add(kit);
                selectedId = kit.id;
                setStatus(Component.translatable("blitziessentials.kits.imported", kit.name), Theme.GREEN);
                return null;
            } catch (Exception e) {
                return Component.translatable("blitziessentials.kits.import_invalid");
            }
        });
        screen.extra(Component.translatable("blitziessentials.kits.paste"), s -> s.setValue(minecraft.keyboardHandler.getClipboard()));
        navigate(screen);
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        float a = alpha();
        RenderUtil.roundedBox(g, listX, listY, listW, listH, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));

        List<Kit> kits = KitManager.kits();
        if (kits.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.kits.empty"), listX + listW / 2, listY + listH / 2 - 4, col(Theme.TEXT_DIM));
        }
        Kit active = KitManager.active();
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM.yyyy HH:mm");

        g.enableScissor(listX + 1, listY + 1, listX + listW - 1, listY + listH - 1);
        for (int i = 0; i < kits.size(); i++) {
            Kit kit = kits.get(i);
            int y = listY + 3 + i * ROW_H - scroll.offset();
            if (y + ROW_H < listY || y > listY + listH) continue;
            boolean sel = kit.id.equals(selectedId);
            boolean hov = mouseX >= listX && mouseX < listX + listW - 8 && mouseY >= Math.max(y, listY) && mouseY < Math.min(y + ROW_H - 2, listY + listH);
            if (sel || hov) RenderUtil.roundedRect(g, listX + 3, y, listW - 12, ROW_H - 2, 5, col(sel ? Theme.SELECTED : Theme.TILE_HOVER));

            // Vorschau-Symbol: erstes Item der Hotbar bzw. des Kits
            KitItem first = kit.slots.values().stream().findFirst().orElse(null);
            if (first != null && a > 0.5f) g.renderItem(KitManager.toStack(first), listX + 7, y + 3);

            g.drawString(font, RenderUtil.ellipsize(font, Component.literal(kit.name), listW / 2), listX + 28, y + 3, col(sel ? Theme.ACCENT : Theme.TEXT), false);
            g.drawString(font, Component.translatable("blitziessentials.kits.info", kit.slots.size(), fmt.format(new Date(kit.created))),
                    listX + 28, y + 12, col(Theme.TEXT_DIM), false);
            if (kit == active) {
                Component badge = Component.translatable("blitziessentials.kits.active_badge");
                int bw = font.width(badge) + 8;
                int bx = listX + listW - 14 - bw;
                RenderUtil.roundedRect(g, bx, y + 5, bw, 12, 4, col(0xFF1F5E3A));
                g.drawString(font, badge, bx + 4, y + 7, col(Theme.GREEN), false);
            }
        }
        g.disableScissor();
        scroll.renderBar(g, listX + listW - 6, listY + 3, a * 0.8f);

        if (status != null) {
            g.drawCenteredString(font, status, width / 2, contentBottom() - 52, col(statusColor));
        }
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), listX + listW - 6, listY + 3)) return true;
        double mx = event.x(), my = event.y();
        if (mx >= listX && mx < listX + listW - 8 && my >= listY && my < listY + listH) {
            int i = (int) ((my - listY - 3 + scroll.offset()) / ROW_H);
            List<Kit> kits = KitManager.kits();
            if (i >= 0 && i < kits.size()) {
                selectedId = kits.get(i).id;
                if (doubleClick) {
                    navigate(new KitPreviewScreen(this, kits.get(i)));
                } else {
                    refresh();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() != null) return super.mouseDragged(event, dx, dy); // offenes Popup hat Vorrang
        if (scroll.drag(event.y(), listY + 3)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overlay() != null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY); // offenes Popup hat Vorrang
        scroll.scroll(scrollY);
        return true;
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        // Nur Anzeige-Optionen und das aktive Kit – gespeicherte Kits bleiben erhalten
        de.blitzi.blitziessentials.config.BlitziConfig.get().resetSection("kits");
        KitManager.setActive(null);
    }
}
