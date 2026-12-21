package de.blitzi.blitziessentials.settings;

import de.blitzi.blitziessentials.config.BlitziConfig;
import de.blitzi.blitziessentials.design.DesignScreen;
import de.blitzi.blitziessentials.gui.OptionsScreen;
import de.blitzi.blitziessentials.gui.RenderUtil;
import de.blitzi.blitziessentials.gui.Theme;
import de.blitzi.blitziessentials.gui.Toasts;
import de.blitzi.blitziessentials.gui.widget.KeybindField;
import de.blitzi.blitziessentials.gui.widget.RoundedButton;
import de.blitzi.blitziessentials.gui.widget.ScrollList;
import de.blitzi.blitziessentials.gui.widget.Tabs;
import de.blitzi.blitziessentials.lang.BlitziLang;
import de.blitzi.blitziessentials.license.LicenseManager;
import de.blitzi.blitziessentials.menu.TextInputScreen;
import de.blitzi.blitziessentials.update.UpdateChecker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Einstellungen mit Reitern:
 *  - Allgemein: Sprache, Design öffnen, Leistungsmodus, Menü, Kits und Einträge anderer Funktionen
 *  - Tasten: alle Tasten der Mod auf einer Seite, doppelte Belegungen rot
 *  - Profile: speichern/wechseln, als Code teilen, alles zurücksetzen
 *  - Backups: automatische Sicherungen beim Start (die letzten 5), wiederherstellbar
 *  - Über: Version, Update-Status, Key-Status
 *
 * Andere Funktionen können sich mit {@link #addEntry(SettingsEntry)} unter "Allgemein" eintragen.
 */
public class SettingsScreen extends OptionsScreen {

    /** Ein zusätzlicher Schalter, den andere Funktionen hier anmelden können. */
    public record SettingsEntry(Component label, BooleanSupplier getter, Consumer<Boolean> setter) {}

    private static final List<SettingsEntry> EXTRA = new ArrayList<>();
    private static int tab = 0;

    public static void addEntry(SettingsEntry entry) {
        EXTRA.add(entry);
    }

    public SettingsScreen(@Nullable Screen parent) {
        super(Component.translatable("blitziessentials.tile.settings"), parent);
    }

    @Override
    protected @Nullable String footerId() {
        return "settings";
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("blitziessentials.settings." + key, args);
    }

    @Override
    protected int topReserved() {
        return 24;
    }

    @Override
    protected void changed() {
        BlitziConfig.save();
    }

    @Override
    protected void initExtra() {
        int w = Math.min(width - 24, 440);
        int x0 = (width - w) / 2;
        List<Component> labels = List.of(t("tab.general"), t("tab.keys"), t("tab.profiles"), t("tab.backups"), t("tab.about"));
        addRenderableWidget(new Tabs(x0, contentTop(), w, 18, labels, tab, i -> {
            tab = i;
            refresh();
        }));
    }

    @Override
    protected void build(Builder b) {
        switch (tab) {
            case 0 -> buildGeneral(b);
            case 1 -> buildKeys(b);
            case 2 -> buildProfiles(b);
            case 3 -> buildBackups(b);
            default -> buildAbout(b);
        }
    }

    // ===================== Allgemein =====================

    private void buildGeneral(Builder b) {
        BlitziConfig cfg = BlitziConfig.get();
        var lang = BlitziLang.byCode(BlitziLang.code());
        // Titel absichtlich immer zweisprachig, damit man ihn in jeder Sprache findet
        b.tip(Component.translatable("blitziessentials.lang.tip")).button(
                Component.literal("Language / Sprache: " + (lang != null ? lang.nativeName() : "English")),
                btn -> navigate(new LanguageScreen(this))).primary();
        b.tip(Component.translatable("blitziessentials.design.open.tip")).button(
                Component.translatable("blitziessentials.design.open"), btn -> navigate(new DesignScreen(this))).primary();

        b.header(t("menu"));
        b.tip(t("performance.tip")).toggle("blitziessentials.settings.performance", () -> cfg.general.performanceMode, v -> cfg.general.performanceMode = v);
        b.tip(t("animations.tip")).toggle("blitziessentials.settings.animations", () -> cfg.general.animations, v -> cfg.general.animations = v);
        b.tip(t("particles.tip")).toggle("blitziessentials.settings.particles", () -> cfg.general.menuParticles, v -> cfg.general.menuParticles = v);
        b.tip(t("opacity.tip")).slider(0.3, 1.0, 0.05, () -> cfg.general.backgroundOpacity, v -> cfg.general.backgroundOpacity = (float) v,
                v -> t("opacity", Math.round(v * 100)));
        b.tip(t("reload.tip")).button(t("reload"), btn -> {
            ConfigProfiles.reloadAll();
            Toasts.success(t("reload.done"));
            refresh();
        });

        b.header(t("kits"));
        b.tip(t("kit_ghosts.tip")).toggle("blitziessentials.settings.kit_ghosts", () -> cfg.kits.ghostItems, v -> cfg.kits.ghostItems = v);
        b.tip(t("kit_header.tip")).toggle("blitziessentials.settings.kit_header", () -> cfg.kits.header, v -> cfg.kits.header = v);
        b.tip(t("kit_tooltips.tip")).toggle("blitziessentials.settings.kit_tooltips", () -> cfg.kits.tooltips, v -> cfg.kits.tooltips = v);

        if (!EXTRA.isEmpty()) {
            b.header(t("more"));
            for (SettingsEntry e : EXTRA) {
                b.add(new de.blitzi.blitziessentials.gui.widget.ToggleSwitch(0, 0, 100, 18, e.label(), e.getter(), e.setter()));
            }
        }
    }

    // ===================== Tasten =====================

    /** Alle Tasten der Mod (Namen beginnen mit "key.blitziessentials."). */
    private List<KeyMapping> modKeys() {
        List<KeyMapping> out = new ArrayList<>();
        for (KeyMapping k : minecraft.options.keyMappings) {
            if (k.getName().startsWith("key.blitziessentials.")) out.add(k);
        }
        return out;
    }

    /** F3-Tastenkombinationen (z. B. F3+H) wirken nur zusammen mit F3 und zählen nicht als Doppelbelegung. */
    private static boolean isDebug(KeyMapping k) {
        return k.getName().startsWith("key.debug.");
    }

    /** Ist die Taste doppelt belegt (mit irgendeiner anderen Minecraft- oder Mod-Taste)? */
    private boolean conflict(KeyMapping k) {
        if (k.isUnbound()) return false;
        for (KeyMapping o : minecraft.options.keyMappings) {
            if (o != k && !o.isUnbound() && !isDebug(o) && o.same(k)) return true;
        }
        return false;
    }

    /** Tooltip; bei doppelter Belegung steht dabei, mit welcher Taste sie sich überschneidet. */
    private Component keyTip(KeyMapping k, Component base) {
        if (!conflict(k)) return base;
        List<String> others = new ArrayList<>();
        for (KeyMapping o : minecraft.options.keyMappings) {
            if (o != k && !o.isUnbound() && !isDebug(o) && o.same(k)) others.add(Component.translatable(o.getName()).getString());
        }
        return base.copy().append("\n").append(t("key.conflict", String.join(", ", others)).copy().withStyle(net.minecraft.ChatFormatting.RED));
    }

    private void buildKeys(Builder b) {
        b.header(t("keys"));
        for (KeyMapping k : modKeys()) {
            KeybindField f = new KeybindField(0, 0, 100, 18, k, () -> conflict(k));
            // Name in der Mod-Sprache (Minecrafts Steuerung zeigt ihn in der Minecraft-Sprache)
            f.setMessage(Component.translatable("blitziessentials.keyname." + k.getName().substring("key.blitziessentials.".length())));
            b.tip(keyTip(k, t("key.tip"))).add(f);
        }
        // Slot Lock benutzt die normale Wegwerf-Taste (doppelt drücken)
        KeyMapping drop = minecraft.options.keyDrop;
        KeybindField df = new KeybindField(0, 0, 100, 18, drop, () -> conflict(drop));
        df.setMessage(Component.translatable("blitziessentials.keyname.drop"));
        b.tip(keyTip(drop, t("drop_key.tip"))).add(df);
        b.header(t("keys.hint_header"));
        b.tip(t("keys.reset.tip")).button(t("keys.reset"), btn -> {
            for (KeyMapping k : modKeys()) k.setKey(k.getDefaultKey());
            KeyMapping.resetMapping();
            minecraft.options.save();
            Toasts.success(t("keys.reset.done"));
        }).confirm(t("sure"));
    }

    // ===================== Profile =====================

    private void buildProfiles(Builder b) {
        String active = BlitziConfig.get().general.profile;
        b.header(t("profiles"));
        b.tip(t("profile.save.tip")).button(t("profile.save"), btn -> saveProfile()).primary();
        List<String> names = ConfigProfiles.profiles();
        ScrollList<String> list = new ScrollList<>(0, 0, 100, 22, 22, ConfigProfiles::profiles,
                (g, name, x, y, w, h, hov, mx, my) -> {
                    if (hov) RenderUtil.roundedRect(g, x + 1, y + 1, w - 2, h - 2, 4, col(Theme.TILE_HOVER));
                    boolean on = name.equals(active);
                    Component label = on ? Component.literal(name + "  ").append(t("profile.active")) : Component.literal(name);
                    g.drawString(font, RenderUtil.ellipsize(font, label, w - 96), x + 8, y + 7, col(on ? Theme.ACCENT : Theme.TEXT), false);
                    mini(g, x + w - 84, y + 3, 54, t("profile.load"), hov && mx >= x + w - 84 && mx < x + w - 30, Theme.BUTTON);
                    mini(g, x + w - 28, y + 3, 26, Component.literal("✕"), hov && mx >= x + w - 28, Theme.DANGER);
                },
                (name, i, mx, my) -> {
                    int w = listWidth();
                    if (mx >= w - 28) {
                        ConfigProfiles.deleteProfile(name);
                        Toasts.show(t("profile.deleted", name));
                        refresh();
                    } else if (mx >= w - 84) {
                        if (ConfigProfiles.loadProfile(name)) Toasts.success(t("profile.loaded", name));
                        refresh();
                    }
                });
        if (names.isEmpty()) {
            b.header(t("profile.none"));
        } else {
            b.tip(t("profile.list.tip")).wide(list);
            list.setHeight(Math.min(88, names.size() * 22));
            b.space(Math.max(0, list.getHeight() - row()) + 4);
        }

        b.header(t("share"));
        b.tip(t("export.tip")).button(t("export"), btn -> {
            minecraft.setScreen(new TextInputScreen(this, t("export"), t("export.msg"), ConfigProfiles.exportCode(), 1 << 20, null, null)
                    .extra(t("copy"), s -> {
                        minecraft.keyboardHandler.setClipboard(s.getValue());
                        s.setStatus(t("copied"), Theme.GREEN);
                    }));
        });
        b.tip(t("import.tip")).button(t("import"), btn -> {
            minecraft.setScreen(new TextInputScreen(this, t("import"), t("import.msg"), "", 1 << 20, t("import"), code -> {
                if (!ConfigProfiles.importCode(code)) return t("error.code");
                Toasts.success(t("import.done"));
                return null;
            }).extra(t("paste"), s -> s.setValue(minecraft.keyboardHandler.getClipboard())));
        });
        b.header(t("reset_header"));
        b.tip(t("reset_all.tip")).wide(new RoundedButton(0, 0, 100, 18, t("reset_all"), btn -> {
            ConfigProfiles.resetAll();
            Toasts.success(t("reset_all.done"));
            refresh();
        }).danger().confirm(t("reset_all.confirm")));
    }

    private void saveProfile() {
        minecraft.setScreen(new TextInputScreen(this, t("profile.save"), t("profile.save.msg"), "", 24, t("save"), name -> {
            if (name.trim().isEmpty()) return t("error.empty");
            ConfigProfiles.saveProfile(name);
            BlitziConfig.get().general.profile = ConfigProfiles.safe(name);
            BlitziConfig.save();
            Toasts.success(t("profile.saved", name.trim()));
            return null;
        }));
    }

    private int listWidth() {
        for (var c : children()) if (c instanceof ScrollList<?> l) return l.getWidth();
        return 0;
    }

    private void mini(GuiGraphics g, int x, int y, int w, Component text, boolean hov, int color) {
        RenderUtil.roundedBox(g, x, y, w, 16, 4, col(hov ? Theme.BUTTON_HOVER : Theme.BUTTON), col(color == Theme.DANGER ? Theme.DANGER : Theme.BUTTON_BORDER));
        g.drawString(font, text, x + (w - font.width(text)) / 2, y + 4, col(Theme.TEXT), false);
    }

    // ===================== Backups =====================

    private void buildBackups(Builder b) {
        b.header(t("backups"));
        List<String> names = ConfigProfiles.backups();
        if (names.isEmpty()) {
            b.header(t("backup.none"));
            return;
        }
        ScrollList<String> list = new ScrollList<>(0, 0, 100, 22, 22, ConfigProfiles::backups,
                (g, name, x, y, w, h, hov, mx, my) -> {
                    if (hov) RenderUtil.roundedRect(g, x + 1, y + 1, w - 2, h - 2, 4, col(Theme.TILE_HOVER));
                    g.drawString(font, ConfigProfiles.pretty(name), x + 8, y + 7, col(Theme.TEXT), false);
                    mini(g, x + w - 92, y + 3, 88, t("backup.restore"), hov && mx >= x + w - 92, Theme.BUTTON);
                },
                (name, i, mx, my) -> {
                    if (mx >= listWidth() - 92) {
                        if (ConfigProfiles.restoreBackup(name)) Toasts.success(t("backup.restored", ConfigProfiles.pretty(name)));
                        refresh();
                    }
                });
        b.tip(t("backup.tip")).wide(list);
        list.setHeight(Math.min(110, names.size() * 22));
    }

    // ===================== Über =====================

    private void buildAbout(Builder b) {
        b.header(t("about"));
        int y = b.space(70);
        aboutY = y;
        b.tip(t("check_update.tip")).button(t("check_update"), btn -> {
            UpdateChecker.checkAsync();
            Toasts.show(t("checking"));
        });
    }

    private int aboutY = -1;

    @Override
    protected void renderExtra(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (tab != 4 || aboutY < 0) return;
        int y = areaTop() + aboutY - scrollOffset();
        int w = Math.min(width - 24, 440);
        int x = (width - w) / 2;
        if (y < areaTop() - 4 || y + 60 > contentBottom()) return;
        line(g, x, y, t("about.version"), Component.literal(UpdateChecker.currentVersion()), Theme.TEXT);
        UpdateChecker.State s = UpdateChecker.state();
        int uc = switch (s) {
            case UP_TO_DATE -> Theme.GREEN;
            case AVAILABLE, DOWNLOADING, STAGED -> Theme.ACCENT;
            case FAILED -> Theme.DANGER;
            default -> Theme.TEXT_DIM;
        };
        line(g, x, y + 14, t("about.update"), t("update." + s.name().toLowerCase(java.util.Locale.ROOT), UpdateChecker.latestVersion() == null ? "" : UpdateChecker.latestVersion()), uc);
        boolean valid = LicenseManager.state() == LicenseManager.State.VALID;
        line(g, x, y + 28, t("about.key"), valid ? t("key.active", LicenseManager.ign()) : t("key." + LicenseManager.state().name().toLowerCase(java.util.Locale.ROOT)),
                valid ? Theme.GREEN : Theme.TEXT_DIM);
        String prof = BlitziConfig.get().general.profile;
        line(g, x, y + 42, t("about.profile"), prof.isEmpty() ? t("about.profile.none") : Component.literal(prof), Theme.TEXT);
        line(g, x, y + 56, t("about.language"), Component.literal(BlitziLang.byCode(BlitziLang.code()).nativeName()), Theme.TEXT);
    }

    private void line(GuiGraphics g, int x, int y, Component label, Component value, int color) {
        g.drawString(font, label, x + 4, y, col(Theme.TEXT_DIM), false);
        g.drawString(font, value, x + 110, y, col(color), false);
    }

    @Override
    protected boolean canResetPage() {
        return true;
    }

    @Override
    protected void resetPage() {
        BlitziConfig.get().resetSection("general");
    }
}
