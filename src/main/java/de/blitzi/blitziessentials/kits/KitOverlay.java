package de.blitzi.blitziessentials.kits;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.mixin.AbstractContainerScreenAccessor;
import de.blitzi.blitziessentials.slotlock.SlotLockHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Zeichnet das aktive Kit ins Inventar:
 *  - leere Slots: halbdurchsichtiges Geister-Item
 *  - falsches Item: roter Rahmen + kleines Geister-Item in der Ecke
 *  - Verzauberungen falsch: orangefarbener Rahmen
 *  - richtig: grüner Rahmen
 *  - oben: "Kit: <Name> – 31/36 richtig"
 */
public final class KitOverlay {
    private KitOverlay() {}

    /** Hintergrundfarbe eines Vanilla-Slots, halbdurchsichtig → lässt Items "geisterhaft" wirken. */
    private static final int GHOST_FADE = 0xA08B8B8B;

    /** Aktives Kit für die Anzeige im Inventar (ohne gültigen Key: keins). */
    private static Kit activeKit() {
        return de.blitzi.blitziessentials.license.LicenseManager.unlocked() ? KitManager.active() : null;
    }

    /** Wird nach dem Zeichnen jedes Slots aufgerufen (Koordinaten relativ zum Fenster). */
    public static void renderSlot(GuiGraphics g, Slot slot) {
        Kit kit = activeKit();
        if (kit == null) return;
        int index = SlotLockHandler.playerInventoryIndex(slot);
        if (index < 0 || index >= Kit.SLOT_COUNT) return;
        KitItem target = kit.slots.get(index);
        if (target == null) return;

        BlitziConfig.Kits cfg = BlitziConfig.get().kits;
        int x = slot.x, y = slot.y;
        switch (KitManager.compare(target, slot.getItem())) {
            case MISSING -> {
                if (cfg.ghostItems) {
                    g.renderItem(KitManager.toStack(target), x, y);
                    g.fill(x, y, x + 16, y + 16, GHOST_FADE); // darüber → wirkt halbdurchsichtig
                }
            }
            case WRONG_ITEM -> {
                if (cfg.ghostItems) {
                    // kleines Geister-Item oben rechts
                    g.fill(x + 8, y, x + 16, y + 8, 0xC0202020);
                    RenderUtil.renderItemScaled(g, KitManager.toStack(target), x + 8, y, 0.5f);
                }
                RenderUtil.outline(g, x, y, 16, 16, Theme.RED);
            }
            case WRONG_ENCHANTS -> RenderUtil.outline(g, x, y, 16, 16, Theme.ORANGE);
            case CORRECT -> RenderUtil.outline(g, x, y, 16, 16, Theme.GREEN);
            default -> {
            }
        }
    }

    /**
     * Zeigt den Kit-Tooltip für den Slot unter der Maus.
     *
     * @return true, wenn der normale Tooltip ersetzt wurde
     */
    public static boolean renderTooltip(AbstractContainerScreen<?> screen, GuiGraphics g, int mouseX, int mouseY) {
        if (!BlitziConfig.get().kits.tooltips) return false;
        Kit kit = activeKit();
        Slot slot = ((AbstractContainerScreenAccessor) screen).blitzi$getHoveredSlot();
        if (kit == null || slot == null || !screen.getMenu().getCarried().isEmpty()) return false;
        int index = SlotLockHandler.playerInventoryIndex(slot);
        KitItem target = index >= 0 ? kit.slots.get(index) : null;
        if (target == null) return false;

        ItemStack actual = slot.getItem();
        KitManager.Status status = KitManager.compare(target, actual);
        if (status == KitManager.Status.CORRECT) return false; // alles richtig → normaler Tooltip

        Font font = Minecraft.getInstance().font;
        g.setComponentTooltipForNextFrame(font, tooltipLines(kit, target, actual, status), mouseX, mouseY);
        return true;
    }

    /** Baut die Tooltip-Zeilen (auch für die Kit-Vorschau benutzt). */
    public static List<Component> tooltipLines(Kit kit, KitItem target, ItemStack actual, KitManager.Status status) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("blitziessentials.kits.tooltip.kit", kit.name).withStyle(ChatFormatting.GOLD));
        ItemStack want = KitManager.toStack(target);
        lines.add(Component.translatable("blitziessentials.kits.tooltip.target",
                want.getHoverName().copy().withStyle(ChatFormatting.AQUA), target.count).withStyle(ChatFormatting.GRAY));

        boolean sameItem = status == KitManager.Status.WRONG_ENCHANTS || status == KitManager.Status.CORRECT;
        Map<String, Integer> have = sameItem ? KitManager.enchantmentsOf(actual) : Map.of();
        for (var e : target.enchantments.entrySet()) {
            MutableComponent name = enchantName(e.getKey(), e.getValue());
            Integer level = have.get(e.getKey());
            if (status == KitManager.Status.NONE) {
                lines.add(Component.literal("  ").append(name.withStyle(ChatFormatting.GRAY)));
            } else if (level != null && level.equals(e.getValue())) {
                lines.add(Component.literal("  ✔ ").append(name).withStyle(ChatFormatting.GREEN));
            } else if (level == null) {
                lines.add(Component.literal("  ✘ ").append(name).append(Component.translatable("blitziessentials.kits.tooltip.missing"))
                        .withStyle(ChatFormatting.RED));
            } else {
                lines.add(Component.literal("  ✘ ").append(name).append(Component.translatable("blitziessentials.kits.tooltip.has_level", level))
                        .withStyle(ChatFormatting.RED));
            }
        }

        switch (status) {
            case MISSING -> lines.add(Component.translatable("blitziessentials.kits.tooltip.status_missing").withStyle(ChatFormatting.YELLOW));
            case WRONG_ITEM -> {
                lines.add(Component.translatable("blitziessentials.kits.tooltip.actual", actual.getHoverName()).withStyle(ChatFormatting.RED));
                lines.add(Component.translatable("blitziessentials.kits.tooltip.status_wrong").withStyle(ChatFormatting.RED));
            }
            case WRONG_ENCHANTS -> lines.add(Component.translatable("blitziessentials.kits.tooltip.status_enchants").withStyle(ChatFormatting.GOLD));
            default -> {
            }
        }
        return lines;
    }

    /** Name einer Verzauberung inkl. Stufe, z. B. "Schärfe V". */
    public static MutableComponent enchantName(String id, int level) {
        return KitManager.enchantment(id)
                .map(h -> Enchantment.getFullname(h, level).copy())
                .orElseGet(() -> Component.literal(id + " " + level));
    }

    /** Anzeige oben über dem Inventar: "Kit: <Name> – 31/36 richtig". */
    public static void renderHeader(Screen screen, GuiGraphics g) {
        if (!(screen instanceof AbstractContainerScreen<?> container)) return;
        Kit kit = activeKit();
        Minecraft mc = Minecraft.getInstance();
        if (kit == null || mc.player == null || !BlitziConfig.get().kits.header) return;

        KitManager.Progress p = KitManager.progress(kit, mc.player.getInventory());
        boolean done = p.correct() == p.total();
        Component text = Component.translatable("blitziessentials.kits.header", kit.name, p.correct(), p.total());

        AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor) container;
        Font font = mc.font;
        int w = font.width(text) + 14;
        int cx = acc.blitzi$getLeftPos() + acc.blitzi$getImageWidth() / 2;
        int y = Math.max(2, acc.blitzi$getTopPos() - 18);
        int x = cx - w / 2;

        g.nextStratum();
        RenderUtil.roundedBox(g, x, y, w, 14, 5, 0xE0181A22, done ? Theme.GREEN : Theme.ACCENT);
        g.drawString(font, text, x + 7, y + 3, done ? Theme.GREEN : Theme.TEXT, false);
    }
}
