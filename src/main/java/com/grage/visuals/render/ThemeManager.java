package com.grage.visuals.render;

import java.util.Map;

public final class ThemeManager {
    private static final Map<String, Theme> THEMES = Map.of(
            "DarkGlass", Theme.DARK_GLASS,
            "Midnight", Theme.MIDNIGHT);
    private Theme current = Theme.DARK_GLASS;
    public Theme current() { return current; }
    public void set(String name) { current = THEMES.getOrDefault(name, Theme.DARK_GLASS); }
    public Map<String, Theme> themes() { return THEMES; }
}
