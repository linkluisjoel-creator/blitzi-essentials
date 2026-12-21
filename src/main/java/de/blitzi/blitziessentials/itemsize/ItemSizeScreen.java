package de.blitzi.blitziessentials.itemsize;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.ScrollState;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.RoundedSlider;
import de.blitzi.blitziessentials.gui.widget.ToggleSwitch;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Menü "Item-Größe".
 *
 * Links:  Suchfeld, Kategorie-Reiter und ein Raster mit ALLEN Items (Mausrad/Scrollbalken).
 *         Geänderte Items haben einen farbigen Rahmen und ihre Größe ("2.5x"). Rechtsklick = zurücksetzen.
 * Rechts: ohne Auswahl die allgemeinen Einstellungen und Presets,
 *         mit ausgewähltem Item dessen Einstellungen samt Live-Vorschau (Item auf Grasblock neben normal großem Item).
 */
public class ItemSizeScreen extends BlitziScreen {

    private static final int CELL = 20;

    // Bleibt beim Neuaufbau und beim erneuten Öffnen erhalten
    private static ItemCatalog.Category tab = ItemCatalog.Category.ALL;
    private static String query = "";
    @Nullable private static Item selected;

    private final ScrollState scroll = new ScrollState();
    private List<ItemCatalog.CatalogItem> shown = List.of();

    private int gridX, gridY, gridW, gridH, cols, tabsY, tabSize;
    private int panelX, panelW;
    private int previewX, previewY, previewW, previewH;
    @Nullable private Component status;
    private int statusColor;
    private boolean syncing;

    public ItemSizeScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.item_size"), parent);
    }

    @Override
    protected void initContent() {
        int top = contentTop();
        int bottom = contentBottom() - 2;
        panelW = Mth.clamp(width * 42 / 100, 150, 210);
        panelX = width - 10 - panelW;
        gridX = 10;
        gridW = panelX - 10 - gridX;

        // Suche (live)
        EditBox search = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, gridX, top, gridW, 18, Component.translatable("blitziessentials.itemsize.search"));
        search.setHint(Component.translatable("blitziessentials.itemsize.search_hint"));
        search.setMaxLength(50);
        search.setValue(query);
        search.setResponder(v -> {
            query = v;
            updateList();
            scroll.reset();
        });
        addRenderableWidget(search);

        // Reiter-Leiste (selbst gezeichnet) und Raster
        tabsY = top + 20;
        tabSize = Math.min(20, gridW / ItemCatalog.Category.values().length);
        gridY = tabsY + tabSize + 4;
        gridH = bottom - gridY;
        cols = Math.max(1, (gridW - 8) / CELL);
        updateList();

        if (selected == null) initGeneral(top + 14);
        else initItem(top + 14);
    }

    private void updateList() {
        shown = ItemCatalog.filter(tab, query);
        int rows = (shown.size() + cols - 1) / cols;
        scroll.setBounds(rows * CELL + 2, gridH);
    }

    // ===================== Rechts: Allgemein =====================

    private void initGeneral(int y) {
        ItemSizes.Data d = ItemSizes.data();
        int x = panelX, w = panelW;

        addRenderableWidget(new ToggleSwitch(x, y, w, 18, Component.translatable("blitziessentials.itemsize.enabled"),
                () -> d.enabled, v -> { d.enabled = v; ItemSizes.save(); }));
        y += 21;
        sizeRow(x, y, w, () -> d.global, v -> { d.global = v; ItemSizes.save(); },
                v -> Component.translatable("blitziessentials.itemsize.global", fmt(v)), true);
        y += 21;
        addRenderableWidget(new RoundedSlider(x, y, w, 18, 1.0, 3.0, 0.05, d.enchanted,
                v -> v <= 1.001 ? Component.translatable("blitziessentials.itemsize.enchanted_off")
                        : Component.translatable("blitziessentials.itemsize.enchanted", fmt((float) v)),
                v -> { d.enchanted = (float) v; ItemSizes.save(); }));
        y += 21 + 11; // Platz für die Überschrift "Presets"

        int bw3 = (w - 8) / 3;
        ItemSizePresets.Builtin[] builtins = ItemSizePresets.Builtin.values();
        for (int i = 0; i < builtins.length; i++) {
            ItemSizePresets.Builtin p = builtins[i];
            addRenderableWidget(new RoundedButton(x + i * (bw3 + 4), y, i == 2 ? w - 2 * (bw3 + 4) : bw3, 18,
                    Component.translatable("blitziessentials.itemsize.preset." + p.name().toLowerCase(Locale.ROOT)), b -> {
                ItemSizes.apply(ItemSizePresets.create(p));
                setStatus(Component.translatable("blitziessentials.itemsize.preset_applied", b.getMessage()), Theme.GREEN);
                refreshAll();
            }).accent(Theme.BLUE).confirm(Component.translatable("blitziessentials.itemsize.replace")));
        }
        y += 21;
        addRenderableWidget(new RoundedButton(x, y, bw3, 18, Component.translatable("blitziessentials.itemsize.own_presets"),
                b -> navigate(new ItemSizePresetsScreen(this))));
        addRenderableWidget(new RoundedButton(x + bw3 + 4, y, bw3, 18, Component.translatable("blitziessentials.itemsize.export"), b -> exportCode()));
        addRenderableWidget(new RoundedButton(x + 2 * (bw3 + 4), y, w - 2 * (bw3 + 4), 18, Component.translatable("blitziessentials.itemsize.import"),
                b -> importCode()));
        y += 21;
        addRenderableWidget(new RoundedButton(x, y, w, 18, Component.translatable("blitziessentials.itemsize.reset_all"), b -> {
            ItemSizes.resetAll();
            setStatus(Component.translatable("blitziessentials.itemsize.reset_done"), Theme.GREEN);
            refreshAll();
        }).accent(Theme.RED).confirm(Component.translatable("blitziessentials.common.sure")));
    }

    // ===================== Rechts: ein Item =====================

    private void initItem(int y) {
        Item item = selected;
        ItemSizes.Entry existing = ItemSizes.entry(item);
        // Werte ohne Eintrag anzeigen, ohne gleich einen Eintrag anzulegen
        ItemSizes.Entry view = existing != null ? existing : new ItemSizes.Entry(ItemSizes.data().global);
        if (existing == null) view.custom = false;

        previewX = panelX;
        previewY = y;
        previewW = Math.min(66, panelW * 2 / 5);
        previewH = 62;
        int x2 = panelX + previewW + 4, w2 = panelW - previewW - 4;

        addRenderableWidget(new ToggleSwitch(x2, y, w2, 18, Component.translatable("blitziessentials.itemsize.custom"),
                () -> currentEntry(item).custom, v -> { ItemSizes.edit(item).custom = v; ItemSizes.commit(item); refresh(); }));
        addRenderableWidget(new ToggleSwitch(x2, y + 21, w2, 18, Component.translatable("blitziessentials.itemsize.spin"),
                () -> currentEntry(item).spin, v -> { ItemSizes.edit(item).spin = v; ItemSizes.commit(item); }));
        addRenderableWidget(new RoundedButton(x2, y + 42, w2, 18, Component.translatable("blitziessentials.itemsize.back_general"), b -> {
            selected = null;
            refresh();
        }));

        y += previewH + 4;
        sizeRow(panelX, y, panelW, () -> currentEntry(item).custom ? currentEntry(item).size : ItemSizes.data().global, v -> {
            ItemSizes.Entry e = ItemSizes.edit(item);
            e.custom = true;
            e.size = v;
            ItemSizes.commit(item);
        }, v -> Component.translatable("blitziessentials.itemsize.size", fmt(v)), view.custom);
        y += 21;
        addRenderableWidget(new RoundedSlider(panelX, y, panelW, 18, ItemSizes.MIN_OFFSET, ItemSizes.MAX_OFFSET, 0.05, view.offset,
                v -> Component.translatable("blitziessentials.itemsize.offset", fmt((float) v)),
                v -> { ItemSizes.edit(item).offset = (float) v; ItemSizes.commit(item); }));
        y += 21;
        RoundedButton reset = new RoundedButton(panelX, y, panelW, 18, Component.translatable("blitziessentials.itemsize.reset_item"), b -> {
            ItemSizes.reset(item);
            refresh();
        }).accent(Theme.RED);
        reset.active = existing != null;
        addRenderableWidget(reset);
    }

    private static ItemSizes.Entry currentEntry(Item item) {
        ItemSizes.Entry e = ItemSizes.entry(item);
        if (e != null) return e;
        ItemSizes.Entry d = new ItemSizes.Entry(ItemSizes.data().global);
        d.custom = false;
        return d;
    }

    /** Schieberegler + Feld für die genaue Eingabe (beide halten sich gegenseitig aktuell). */
    private void sizeRow(int x, int y, int w, java.util.function.Supplier<Float> getter, Consumer<Float> setter,
                         java.util.function.Function<Float, Component> label, boolean enabled) {
        int fieldW = 38;
        EditBox field = new de.blitzi.blitziessentials.gui.widget.BlitziTextField(font, x + w - fieldW, y, fieldW, 18, Component.translatable("blitziessentials.itemsize.exact"));
        RoundedSlider slider = new RoundedSlider(x, y, w - fieldW - 4, 18, ItemSizes.MIN, ItemSizes.MAX, ItemSizes.STEP, getter.get(),
                v -> label.apply((float) v), v -> {
            setter.accept((float) v);
            if (!syncing) {
                syncing = true;
                field.setValue(fmt((float) v));
                syncing = false;
            }
        });
        field.setMaxLength(5);
        field.setFilter(s -> s.matches("[0-9.,]*"));
        field.setValue(fmt(getter.get()));
        field.setResponder(text -> {
            if (syncing) return;
            try {
                float v = ItemSizes.clampSize(Float.parseFloat(text.replace(',', '.')));
                syncing = true;
                slider.setRealValue(v);
                syncing = false;
                setter.accept(v);
            } catch (NumberFormatException ignored) {
            }
        });
        slider.active = enabled;
        field.setEditable(enabled);
        addRenderableWidget(slider);
        addRenderableWidget(field);
    }

    // ===================== Code / Status =====================

    private void exportCode() {
        String code = ItemSizes.exportCode();
        minecraft.keyboardHandler.setClipboard(code);
        TextInputScreen screen = new TextInputScreen(this, Component.translatable("blitziessentials.itemsize.export"),
                Component.translatable("blitziessentials.itemsize.export_desc"), code, 32767, null, null);
        screen.extra(Component.translatable("blitziessentials.kits.copy"), s -> {
            minecraft.keyboardHandler.setClipboard(s.getValue());
            s.setStatus(Component.translatable("blitziessentials.kits.copied"), Theme.GREEN);
        });
        screen.setStatusLater(Component.translatable("blitziessentials.kits.copied"), Theme.GREEN);
        navigate(screen);
    }

    private void importCode() {
        TextInputScreen screen = new TextInputScreen(this, Component.translatable("blitziessentials.itemsize.import"),
                Component.translatable("blitziessentials.itemsize.import_desc"), "", 32767,
                Component.translatable("blitziessentials.itemsize.import"), text -> {
            ItemSizes.Data d = ItemSizes.parseCode(text);
            if (d == null) return Component.translatable("blitziessentials.itemsize.bad_code");
            ItemSizes.apply(d);
            setStatus(Component.translatable("blitziessentials.itemsize.imported"), Theme.GREEN);
            return null;
        });
        screen.extra(Component.translatable("blitziessentials.license.paste"), s -> s.setValue(minecraft.keyboardHandler.getClipboard().trim()));
        navigate(screen);
    }

    void setStatus(Component text, int color) {
        status = text;
        statusColor = color;
    }

    private void refreshAll() {
        updateList();
        refresh();
    }

    // ===================== Zeichnen =====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        scroll.update();
        float a = alpha();

        // Überschrift rechts
        Component heading = selected == null ? Component.translatable("blitziessentials.itemsize.general")
                : new ItemStack(selected).getHoverName();
        g.drawString(font, RenderUtil.ellipsize(font, heading, panelW), panelX, contentTop() + 2, col(Theme.ACCENT), false);
        if (selected == null) {
            g.drawString(font, Component.translatable("blitziessentials.itemsize.presets"), panelX, contentTop() + 14 + 63 + 2, col(Theme.TEXT_DIM), false);
        } else {
            renderPreview(g, selected);
        }

        renderTabs(g, mouseX, mouseY);
        renderGrid(g, mouseX, mouseY, a);

        if (status != null) {
            g.drawString(font, RenderUtil.ellipsize(font, status, panelW), panelX, contentBottom() - 12, col(statusColor), false);
        }
    }

    private void renderTabs(GuiGraphics g, int mouseX, int mouseY) {
        ItemCatalog.Category[] cats = ItemCatalog.Category.values();
        for (int i = 0; i < cats.length; i++) {
            int x = gridX + i * tabSize;
            boolean sel = cats[i] == tab;
            boolean hov = mouseX >= x && mouseX < x + tabSize - 1 && mouseY >= tabsY && mouseY < tabsY + tabSize;
            RenderUtil.roundedBox(g, x, tabsY, tabSize - 2, tabSize, 4,
                    col(sel ? Theme.SELECTED : hov ? Theme.BUTTON_HOVER : Theme.BUTTON), col(sel ? Theme.ACCENT : Theme.BUTTON_BORDER));
            if (alpha() > 0.5f) {
                float s = Math.min(1f, (tabSize - 4) / 16f);
                RenderUtil.renderItemScaled(g, new ItemStack(cats[i].icon), x + (tabSize - 2 - 16 * s) / 2f, tabsY + (tabSize - 16 * s) / 2f, s);
            }
            if (hov) {
                Component tip = cats[i] == ItemCatalog.Category.CHANGED
                        ? Component.translatable("blitziessentials.itemsize.cat_count", cats[i].label(), ItemCatalog.filter(cats[i], "").size())
                        : cats[i].label();
                g.setTooltipForNextFrame(font, tip, mouseX, mouseY);
            }
        }
    }

    private void renderGrid(GuiGraphics g, int mouseX, int mouseY, float a) {
        RenderUtil.roundedBox(g, gridX, gridY, gridW, gridH, 6, col(Theme.PANEL), col(Theme.PANEL_BORDER));
        if (shown.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.itemsize.nothing_found"), gridX + gridW / 2, gridY + 20, col(Theme.TEXT_DIM));
            return;
        }
        int hovered = cellAt(mouseX, mouseY);
        int innerX = gridX + 3;
        g.enableScissor(gridX + 1, gridY + 1, gridX + gridW - 1, gridY + gridH - 1);
        int firstRow = Math.max(0, scroll.offset() / CELL);
        int lastRow = (scroll.offset() + gridH) / CELL + 1;
        for (int row = firstRow; row <= lastRow; row++) {
            for (int c = 0; c < cols; c++) {
                int i = row * cols + c;
                if (i >= shown.size()) break;
                ItemCatalog.CatalogItem ci = shown.get(i);
                int x = innerX + c * CELL, y = gridY + 2 + row * CELL - scroll.offset();
                ItemSizes.Entry e = ItemSizes.entry(ci.item());
                boolean sel = ci.item() == selected;
                int fill = sel ? Theme.SELECTED : i == hovered ? Theme.SLOT_HOVER : Theme.SLOT;
                int border = e != null ? Theme.ACCENT : sel ? Theme.TEXT_DIM : fill;
                RenderUtil.roundedBox(g, x, y, CELL - 2, CELL - 2, 3, col(fill), col(border));
                if (a > 0.5f) g.renderItem(ci.stack(), x + 1, y + 1);
                if (e != null) {
                    // kleine Größenangabe unten rechts
                    String label = fmt(e.custom ? e.size : ItemSizes.data().global) + "x";
                    g.pose().pushMatrix();
                    g.pose().translate(x + CELL - 2 - font.width(label) * 0.5f - 1, y + CELL - 7);
                    g.pose().scale(0.5f, 0.5f);
                    g.drawString(font, label, 0, 0, col(Theme.ACCENT), true);
                    g.pose().popMatrix();
                }
            }
        }
        g.disableScissor();
        scroll.renderBar(g, gridX + gridW - 6, gridY + 2, a * 0.8f);

        if (hovered >= 0) {
            ItemCatalog.CatalogItem ci = shown.get(hovered);
            List<Component> lines = new ArrayList<>();
            lines.add(ci.stack().getHoverName());
            lines.add(Component.literal(ci.id()).withStyle(s -> s.withColor(0x808080)));
            lines.add(Component.translatable("blitziessentials.itemsize.tip_size", fmt(ItemSizes.sizeOf(ci.item())))
                    .withStyle(s -> s.withColor(0xFFC21A)));
            if (ItemSizes.isChanged(ci.item())) lines.add(Component.translatable("blitziessentials.itemsize.tip_reset").withStyle(s -> s.withColor(0x808080)));
            g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }

    private int cellAt(double mx, double my) {
        if (mx < gridX + 3 || mx >= gridX + 3 + cols * CELL || my < gridY + 1 || my >= gridY + gridH - 1) return -1;
        int c = (int) ((mx - gridX - 3) / CELL);
        int row = (int) ((my - gridY - 2 + scroll.offset()) / CELL);
        int i = row * cols + c;
        return i >= 0 && i < shown.size() ? i : -1;
    }

    // ===================== Live-Vorschau =====================

    @Nullable private static ItemEntity bigEntity, normalEntity;
    @Nullable private static ClientLevel previewLevel;

    private void renderPreview(GuiGraphics g, Item item) {
        int x = previewX, y = previewY, w = previewW, h = previewH;
        RenderUtil.roundedBox(g, x, y, w, h, 6, col(0xFF1A2A1E), col(Theme.PANEL_BORDER));
        if (alpha() < 0.3f) return;

        ItemSizes.Entry e = currentEntry(item);
        float size = e.custom ? e.size : ItemSizes.data().global;
        float offset = e.offset;
        int bigW = w * 2 / 3;
        float time = (System.currentTimeMillis() % 3_600_000L) / 50f;

        // Pixel pro Block: so wählen, dass das große Item in seinen Bereich passt
        float ppb = Math.min(48f, Math.min((h - 16) / (0.55f * size + 0.4f + Math.max(0, offset)), bigW / (0.6f * size + 0.25f)));
        int feetY = y + h - 12;

        // Grasblöcke als Untergrund
        float blockPx = Math.min(ppb * 0.9f, 22f);
        ItemStack grass = new ItemStack(Items.GRASS_BLOCK);
        RenderUtil.renderItemScaled(g, grass, x + bigW / 2f - blockPx / 2f, feetY - blockPx * 0.28f, blockPx / 16f);
        RenderUtil.renderItemScaled(g, grass, x + bigW + (w - bigW) / 2f - blockPx / 2f, feetY - blockPx * 0.28f, blockPx / 16f);

        ClientLevel level = minecraft.level;
        if (level != null) {
            if (level != previewLevel || bigEntity == null || bigEntity.getItem().getItem() != item) {
                previewLevel = level;
                bigEntity = new ItemEntity(level, 0, 0, 0, new ItemStack(item));
                normalEntity = new ItemEntity(level, 0, 0, 0, new ItemStack(item));
            }
            submitItem(g, bigEntity, size, offset, e.spin ? time : 0f, x + 2, y + 2, x + bigW, feetY, ppb);
            submitItem(g, normalEntity, 1f, 0f, time, x + bigW, y + 2, x + w - 2, feetY, ppb);
        } else {
            // Ohne Welt (Titelbildschirm): einfache Symbole
            float s = Math.min(size, 3f);
            RenderUtil.renderItemScaled(g, new ItemStack(item), x + bigW / 2f - 8 * s, feetY - 16 * s - 4, s);
            RenderUtil.renderItemScaled(g, new ItemStack(item), x + bigW + (w - bigW) / 2f - 8, feetY - 20, 1f);
        }
        g.drawString(font, fmt(size) + "x", x + 4, y + 4, col(Theme.ACCENT), true);
        g.drawString(font, "1x", x + w - 4 - font.width("1x"), y + 4, col(Theme.TEXT_DIM), true);
    }

    /** Zeichnet ein Item-am-Boden-Modell mit fester Größe in den Bereich (Füße bei feetY). */
    private void submitItem(GuiGraphics g, ItemEntity entity, float size, float offset, float age, int x1, int y1, int x2, int feetY, float ppb) {
        EntityRenderState state = minecraft.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1f);
        state.lightCoords = LightTexture.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        state.ageInTicks = age;
        ((FabricRenderState) state).setData(ItemSizeRender.SCALE, size);
        ((FabricRenderState) state).setData(ItemSizeRender.OFFSET, offset);
        float cy = (y1 + feetY) / 2f;
        Quaternionf pitch = new Quaternionf().rotateX(12f * Mth.DEG_TO_RAD);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(pitch);
        Vector3f translation = new Vector3f(0, (feetY - cy) / ppb, 0);
        g.submitEntityRenderState(state, ppb, translation, rotation, pitch.conjugate(new Quaternionf()), x1, y1, x2, feetY);
    }

    // ===================== Eingaben =====================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (overlay() != null) return super.mouseClicked(event, doubleClick); // offenes Popup hat Vorrang
        double mx = event.x(), my = event.y();
        if (event.button() == 0 && scroll.startDrag(mx, my, gridX + gridW - 6, gridY + 2)) return true;

        // Reiter
        if (my >= tabsY && my < tabsY + tabSize && mx >= gridX && mx < gridX + tabSize * ItemCatalog.Category.values().length) {
            tab = ItemCatalog.Category.values()[(int) ((mx - gridX) / tabSize)];
            scroll.reset();
            refreshAll();
            return true;
        }
        // Raster: Links = auswählen, Rechts = zurücksetzen
        int i = cellAt(mx, my);
        if (i >= 0) {
            Item item = shown.get(i).item();
            if (event.button() == 1) {
                ItemSizes.reset(item);
                setStatus(Component.translatable("blitziessentials.itemsize.reset_one", shown.get(i).stack().getHoverName()), Theme.GREEN);
                if (tab == ItemCatalog.Category.CHANGED) updateList();
                if (item == selected) refresh();
            } else {
                selected = item == selected ? null : item;
                refresh();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (overlay() != null) return super.mouseDragged(event, dx, dy); // offenes Popup hat Vorrang
        if (scroll.drag(event.y(), gridY + 2)) return true;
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
        if (mouseX >= gridX && mouseX < gridX + gridW && mouseY >= gridY && mouseY < gridY + gridH) {
            scroll.scroll(scrollY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** 2.50 → "2.5", 1.00 → "1". */
    static String fmt(float v) {
        String s = String.format(Locale.ROOT, "%.2f", v);
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        // Größen zurück auf Standard – eigene Presets bleiben erhalten
        ItemSizes.Data d = ItemSizes.data();
        d.enabled = true;
        d.global = 1f;
        d.enchanted = 1f;
        d.items.clear();
        ItemSizes.save();
    }
}
