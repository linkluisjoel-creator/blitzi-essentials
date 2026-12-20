package de.blitzi.blitziessentials.itemsize;

import de.blitzi.blitziessentials.gui.BlitziScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Eigene Presets der Item-Größe: aktuelle Einstellungen speichern, anwenden, als Code kopieren, löschen. */
public class ItemSizePresetsScreen extends BlitziScreen {

    private int page;
    @Nullable private Component status;
    private int statusColor;

    public ItemSizePresetsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.itemsize.own_presets"), parent);
    }

    @Override
    protected void initContent() {
        ItemSizes.Data d = ItemSizes.data();
        int w = Math.min(320, width - 20);
        int x = (width - w) / 2;
        int y = contentTop() + 4;

        addRenderableWidget(new RoundedButton(x, y, w, 18, Component.translatable("blitziessentials.itemsize.save_preset"), b ->
                navigate(new TextInputScreen(this, Component.translatable("blitziessentials.itemsize.save_preset"),
                        Component.translatable("blitziessentials.itemsize.preset_name"), "", 24,
                        Component.translatable("blitziessentials.common.ok"), text -> {
                    String name = text.trim();
                    if (name.isEmpty()) return Component.translatable("blitziessentials.kits.name_empty");
                    d.presets.put(name, ItemSizes.exportCode());
                    ItemSizes.save();
                    status = Component.translatable("blitziessentials.itemsize.preset_saved", name);
                    statusColor = Theme.GREEN;
                    return null;
                }))).accent(Theme.GREEN));
        y += 26;

        List<String> names = new ArrayList<>(d.presets.keySet());
        int perPage = Math.max(1, (contentBottom() - 30 - y) / 22);
        int pages = Math.max(1, (names.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        for (int i = page * perPage; i < Math.min(names.size(), (page + 1) * perPage); i++) {
            String name = names.get(i);
            String code = d.presets.get(name);
            int bw = 62;
            addRenderableWidget(new RoundedButton(x, y, w - 2 * (bw + 4), 18, Component.literal(name), b -> {
                ItemSizes.Data p = ItemSizes.parseCode(code);
                if (p != null) {
                    ItemSizes.apply(p);
                    status = Component.translatable("blitziessentials.itemsize.preset_applied", name);
                    statusColor = Theme.GREEN;
                }
            }).confirm(Component.translatable("blitziessentials.itemsize.replace")));
            addRenderableWidget(new RoundedButton(x + w - 2 * bw - 4, y, bw, 18, Component.translatable("blitziessentials.kits.copy"), b -> {
                minecraft.keyboardHandler.setClipboard(code);
                status = Component.translatable("blitziessentials.kits.copied");
                statusColor = Theme.GREEN;
            }));
            addRenderableWidget(new RoundedButton(x + w - bw, y, bw, 18, Component.translatable("blitziessentials.itemsize.delete"), b -> {
                d.presets.remove(name);
                ItemSizes.save();
                refresh();
            }).accent(Theme.RED).confirm(Component.translatable("blitziessentials.common.sure")));
            y += 22;
        }
        if (pages > 1) {
            int by = contentBottom() - 22;
            RoundedButton prev = new RoundedButton(x, by, 40, 18, Component.literal("◀"), b -> { page--; refresh(); });
            prev.active = page > 0;
            RoundedButton next = new RoundedButton(x + w - 40, by, 40, 18, Component.literal("▶"), b -> { page++; refresh(); });
            next.active = page < pages - 1;
            addRenderableWidget(prev);
            addRenderableWidget(next);
        }
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (ItemSizes.data().presets.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("blitziessentials.itemsize.no_presets"), width / 2, contentTop() + 44, col(Theme.TEXT_DIM));
        }
        if (status != null) {
            g.drawCenteredString(font, RenderUtil.ellipsize(font, status, width - 120), width / 2, contentBottom() - 17, col(statusColor));
        }
    }
}
