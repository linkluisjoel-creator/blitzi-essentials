package de.blitzi.blitziessentials.itemdisplay;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.Anim;
import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.ColorPalette;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Untermenü "Item-Darstellung".
 * Links: Liste "Alle Items" + eigene Regeln pro Item (hinzufügen per ID oder Item in der Hand).
 * Rechts: Einstellungen für den ausgewählten Eintrag (Größe, Glow, Farbe).
 */
public class ItemDisplayScreen extends BlitziScreen {

    private static final int ROW_H = 20;

    private final ScrollState scroll = new ScrollState();
    /** -1 = "Alle Items" (global), sonst Index in der Regel-Liste. */
    private int selected = -1;

    private int listX, listY, listW, listH, editX, editW;
    private EditBox idBox;
    private EditBox hexBox;
    @Nullable private Component status;
    private int statusColor;

    public ItemDisplayScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.item_display"), parent);
    }

    private BlitziConfig.ItemDisplay cfg() {
        return BlitziConfig.get().itemDisplay;
    }

    @Nullable
    private BlitziConfig.ItemRule selectedRule() {
        List<BlitziConfig.ItemRule> rules = cfg().rules;
        return selected >= 0 && selected < rules.size() ? rules.get(selected) : null;
    }

    private void changed() {
        ItemDisplayLogic.invalidate();
        BlitziConfig.save();
    }

    @Override
    protected void initContent() {
        int total = Math.min(width - 30, 400);
        listW = Math.min(180, total * 45 / 100);
        editW = total - listW - 14;
        listX = (width - total) / 2;
        editX = listX + listW + 14;
        int top = contentTop() + 4;

        // --- Links oben: Item hinzufügen ---
        String oldId = idBox != null ? idBox.getValue() : "";
        idBox = new EditBox(font, listX, top, listW - 70, 18, Component.translatable("blitziessentials.itemdisplay.item_id"));
        idBox.setHint(Component.translatable("blitziessentials.itemdisplay.item_id_hint"));
        idBox.setMaxLength(100);
        idBox.setValue(oldId);
        addRenderableWidget(idBox);
        addRenderableWidget(new RoundedButton(listX + listW - 66, top, 20, 18, Component.literal("+"), b -> addRule(idBox.getValue()))
                .accent(Theme.GREEN));
        addRenderableWidget(new RoundedButton(listX + listW - 42, top, 42, 18, Component.translatable("blitziessentials.itemdisplay.hand"), b -> {
            ItemStack hand = minecraft.player != null ? minecraft.player.getMainHandItem() : ItemStack.EMPTY;
            if (hand.isEmpty()) {
                setStatus(Component.translatable("blitziessentials.itemdisplay.hand_empty"), Theme.RED);
            } else {
                addRule(ItemDisplayLogic.idOf(hand.getItem()));
            }
        }));

        // --- Liste ---
        listY = top + 24;
        listH = contentBottom() - listY - 24;
        scroll.setBounds((cfg().rules.size() + 1) * ROW_H, listH);

        // Entfernen-Button unter der Liste
        RoundedButton remove = new RoundedButton(listX, contentBottom() - 18, listW, 18,
                Component.translatable("blitziessentials.itemdisplay.remove"), b -> {
            if (selectedRule() != null) {
                cfg().rules.remove(selected);
                selected = -1;
                changed();
                refresh();
            }
        }).accent(Theme.RED).confirm(Component.translatable("blitziessentials.common.sure"));
        remove.active = selectedRule() != null;
        addRenderableWidget(remove);

        // --- Rechts: Editor ---
        initEditor(top + 14);
    }

    private void initEditor(int y) {
        BlitziConfig.ItemDisplay cfg = cfg();
        BlitziConfig.ItemRule rule = selectedRule();

        if (rule == null) {
            // Globale Einstellungen
            addRenderableWidget(new ToggleSwitch(editX, y, editW, 18, Component.translatable("blitziessentials.itemdisplay.enabled"),
                    () -> cfg.enabled, v -> { cfg.enabled = v; changed(); }));
            y += 22;
            addRenderableWidget(scaleSlider(y, cfg.globalScale, v -> cfg.globalScale = v));
            y += 22;
            addRenderableWidget(new ToggleSwitch(editX, y, editW, 18, Component.translatable("blitziessentials.itemdisplay.glow"),
                    () -> cfg.glowEnabled, v -> { cfg.glowEnabled = v; changed(); }));
            y += 22;
            y = addColorEditor(y, () -> cfg.glowColor, c -> cfg.glowColor = c);
        } else {
            // Regel für ein Item
            addRenderableWidget(scaleSlider(y, rule.scale, v -> rule.scale = v));
            y += 22;
            addRenderableWidget(new RoundedButton(editX, y, editW, 18, glowLabel(rule), b -> {
                // Standard → An → Aus → Standard
                rule.glow = rule.glow == null ? Boolean.TRUE : (rule.glow ? Boolean.FALSE : null);
                b.setMessage(glowLabel(rule));
                changed();
            }));
            y += 22;
            y = addColorEditor(y, () -> rule.glowColor != null ? rule.glowColor : cfg.glowColor, c -> rule.glowColor = c);
            addRenderableWidget(new RoundedButton(editX + editW - 70, y - 20, 70, 18,
                    Component.translatable("blitziessentials.itemdisplay.default_color"), b -> {
                rule.glowColor = null;
                hexBox.setValue(RenderUtil.toHex(cfg.glowColor));
                changed();
            }));
        }
    }

    private RoundedSlider scaleSlider(int y, float current, java.util.function.Consumer<Float> setter) {
        return new RoundedSlider(editX, y, editW, 18, BlitziConfig.ItemDisplay.MIN_SCALE, BlitziConfig.ItemDisplay.MAX_SCALE,
                0.05, current, v -> Component.translatable("blitziessentials.itemdisplay.scale", String.format("%.2f", v)),
                v -> { setter.accept((float) v); changed(); });
    }

    /** Farbpalette + Hex-Eingabe. Gibt die nächste freie y-Position zurück. */
    private int addColorEditor(int y, java.util.function.IntSupplier getter, java.util.function.IntConsumer setter) {
        ColorPalette palette = new ColorPalette(editX, y + 10, editW, getter, c -> {
            setter.accept(c);
            hexBox.setValue(RenderUtil.toHex(c));
            changed();
        });
        addRenderableWidget(palette);
        y += 10 + palette.getHeight() + 4;
        hexBox = new EditBox(font, editX, y, editW - 76, 18, Component.literal("Hex"));
        hexBox.setMaxLength(7);
        hexBox.setValue(RenderUtil.toHex(getter.getAsInt()));
        hexBox.setResponder(text -> {
            int c = RenderUtil.parseHex(text);
            if (c >= 0) {
                setter.accept(c);
                changed();
            }
        });
        addRenderableWidget(hexBox);
        return y + 22;
    }

    private static Component glowLabel(BlitziConfig.ItemRule rule) {
        String key = rule.glow == null ? "blitziessentials.itemdisplay.glow_default"
                : (rule.glow ? "blitziessentials.itemdisplay.glow_on" : "blitziessentials.itemdisplay.glow_off");
        return Component.translatable(key);
    }

    private void addRule(String text) {
        Item item = ItemDisplayLogic.parseItem(text);
        if (item == null) {
            setStatus(Component.translatable("blitziessentials.itemdisplay.unknown_item", text), Theme.RED);
            return;
        }
        String id = ItemDisplayLogic.idOf(item);
        BlitziConfig.ItemRule existing = cfg().findRule(id);
        if (existing == null) {
            existing = new BlitziConfig.ItemRule(id);
            cfg().rules.add(existing);
            changed();
            setStatus(Component.translatable("blitziessentials.itemdisplay.added", new ItemStack(item).getHoverName()), Theme.GREEN);
        }
        selected = cfg().rules.indexOf(existing);
        idBox.setValue("");
        refresh();
        scroll.ensureVisible((selected + 1) * ROW_H, (selected + 2) * ROW_H);
    }

    private void setStatus(Component text, int color) {
        status = text;
        statusColor = color;
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        float a = alpha();

        // Listen-Hintergrund
        RenderUtil.roundedBox(g, listX, listY, listW, listH, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        g.enableScissor(listX + 1, listY + 1, listX + listW - 1, listY + listH - 1);
        int count = cfg().rules.size() + 1;
        for (int i = 0; i < count; i++) {
            int y = listY + 2 + i * ROW_H - scroll.offset();
            if (y + ROW_H < listY || y > listY + listH) continue;
            int index = i - 1;
            boolean sel = index == selected;
            boolean hov = mouseX >= listX && mouseX < listX + listW - 6 && mouseY >= y && mouseY < y + ROW_H
                    && mouseY >= listY && mouseY < listY + listH;
            if (sel || hov) {
                RenderUtil.roundedRect(g, listX + 3, y, listW - 12, ROW_H - 2, 4, col(sel ? Theme.SELECTED : Theme.TILE_HOVER));
            }
            ItemStack icon;
            Component name;
            if (index < 0) {
                icon = new ItemStack(Items.CHEST);
                name = Component.translatable("blitziessentials.itemdisplay.all_items");
            } else {
                BlitziConfig.ItemRule rule = cfg().rules.get(index);
                Item item = ItemDisplayLogic.parseItem(rule.item);
                icon = item != null ? new ItemStack(item) : new ItemStack(Items.BARRIER);
                name = item != null ? icon.getHoverName() : Component.literal(rule.item);
            }
            if (a > 0.5f) g.renderItem(icon, listX + 6, y + 1);
            g.drawString(font, RenderUtil.ellipsize(font, name, listW - 60), listX + 26, y + 5, col(sel ? Theme.ACCENT : Theme.TEXT), false);
            if (index >= 0) {
                String sc = String.format("%.2fx", cfg().rules.get(index).scale);
                g.drawString(font, sc, listX + listW - 12 - font.width(sc), y + 5, col(Theme.TEXT_DIM), false);
            }
        }
        g.disableScissor();
        scroll.renderBar(g, listX + listW - 6, listY + 2, a * 0.8f);

        // Editor-Überschrift
        BlitziConfig.ItemRule rule = selectedRule();
        Component heading = rule == null ? Component.translatable("blitziessentials.itemdisplay.all_items")
                : Component.translatable("blitziessentials.itemdisplay.rule_for", nameOf(rule));
        g.drawString(font, RenderUtil.ellipsize(font, heading, editW), editX, contentTop() + 4, col(Theme.ACCENT), false);

        // Farb-Vorschau neben dem Hex-Feld
        if (hexBox != null) {
            int c = RenderUtil.parseHex(hexBox.getValue());
            if (c >= 0) {
                RenderUtil.roundedBox(g, hexBox.getX() + hexBox.getWidth() + 4, hexBox.getY() + 1, 16, 16, 4, col(RenderUtil.opaque(c)), col(Theme.TEXT));
            }
        }
        if (rule == null) {
            g.drawString(font, Component.translatable("blitziessentials.itemdisplay.color"), editX, contentTop() + 4 + 14 + 66 + 1, col(Theme.TEXT_DIM), false);
        } else {
            g.drawString(font, Component.translatable("blitziessentials.itemdisplay.color"), editX, contentTop() + 4 + 14 + 44 + 1, col(Theme.TEXT_DIM), false);
        }

        if (status != null) {
            g.drawString(font, RenderUtil.ellipsize(font, status, width - editX - 10), editX, contentBottom() - 12, col(statusColor), false);
        }
    }

    private Component nameOf(BlitziConfig.ItemRule rule) {
        Item item = ItemDisplayLogic.parseItem(rule.item);
        return item != null ? new ItemStack(item).getHoverName() : Component.literal(rule.item);
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && scroll.startDrag(event.x(), event.y(), listX + listW - 6, listY + 2)) return true;
        double mx = event.x(), my = event.y();
        if (mx >= listX && mx < listX + listW - 6 && my >= listY && my < listY + listH) {
            int i = (int) ((my - listY - 2 + scroll.offset()) / ROW_H);
            if (i >= 0 && i <= cfg().rules.size()) {
                selected = i - 1;
                status = null;
                refresh();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (scroll.drag(event.y(), listY + 2)) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        scroll.stopDrag();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= listX && mouseX < listX + listW) {
            scroll.scroll(scrollY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
