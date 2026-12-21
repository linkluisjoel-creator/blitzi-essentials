package de.blitzi.blitziessentials.lang;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * Hülle um die Minecraft-Sprache: Schlüssel der Mod ("blitziessentials.…") kommen aus
 * {@link BlitziLang}, alles andere (Minecraft, andere Mods, Tastenbelegungen) wie gewohnt von Minecraft.
 */
public class BlitziLanguage extends Language {
    private final Language delegate;

    public BlitziLanguage(Language delegate) {
        this.delegate = delegate;
    }

    public Language delegate() {
        return delegate;
    }

    @Override
    public String getOrDefault(String key, String fallback) {
        if (BlitziLang.handles(key)) {
            String s = BlitziLang.get(key);
            if (s != null) return s;
            String mc = delegate.getOrDefault(key, null);
            return mc != null ? mc : (fallback != null && !fallback.equals(key) ? fallback : BlitziLang.readable(key));
        }
        return delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean has(String key) {
        if (BlitziLang.handles(key) && BlitziLang.get(key) != null) return true;
        return delegate.has(key);
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return delegate.isDefaultRightToLeft();
    }

    @Override
    public FormattedCharSequence getVisualOrder(FormattedText text) {
        return delegate.getVisualOrder(text);
    }
}
