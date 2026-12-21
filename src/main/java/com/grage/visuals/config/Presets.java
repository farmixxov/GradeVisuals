package com.grage.visuals.config;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.core.ModuleManager;

import java.util.Locale;
import java.util.Set;

public final class Presets {
    public static final Set<String> NAMES = Set.of("Performance", "Balanced", "Cinematic", "Default", "PvP-Visual");
    private Presets() {}

    public static void apply(String preset, ModuleManager modules) {
        String normalized = preset == null ? "Balanced" : preset.toLowerCase(Locale.ROOT);
        for (Module module : modules.all()) {
            boolean enabled = switch (normalized) {
                case "performance" -> module.category() == Category.INTERFACE && module.id().equals("watermark");
                case "cinematic" -> module.category() == Category.VISUALS || module.category() == Category.COSMETICS;
                case "pvp-visual" -> module.category() == Category.COMBAT || module.id().equals("keystrokes")
                        || module.id().equals("crosshair");
                case "default" -> false;
                default -> module.id().equals("watermark") || module.id().equals("coordinates");
            };
            module.setEnabled(enabled);
        }
    }
}
