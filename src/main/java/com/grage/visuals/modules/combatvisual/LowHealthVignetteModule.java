package com.grage.visuals.modules.combatvisual;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.settings.SettingSlider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class LowHealthVignetteModule extends Module {
    private final SettingSlider threshold = add(new SettingSlider("threshold", "Health threshold", 6, 1, 20));
    private final SettingSlider intensity = add(new SettingSlider("intensity", "Intensity", 0.55, 0.1, 1.0));
    public LowHealthVignetteModule() {
        super("low_health_vignette", "Low Health Vignette", "Screen-edge health warning", Category.COMBAT);
    }
    public void renderHud(DrawContext context, MinecraftClient client) {
        if (client.player == null || client.player.getHealth() >= threshold.get()) return;
        double progress = 1.0 - client.player.getHealth() / threshold.get();
        int alpha = (int) (Math.min(0.35, progress * intensity.get() * 0.35) * 255);
        int color = (alpha << 24) | 0x00E33148;
        int w = client.getWindow().getScaledWidth(), h = client.getWindow().getScaledHeight();
        int edge = Math.max(2, Math.min(w, h) / 18);
        for (int i = 0; i < edge; i++) {
            int rowAlpha = (int) (alpha * (1.0 - i / (double) edge));
            int shade = (rowAlpha << 24) | 0x00E33148;
            context.fill(i, i, w - i, i + 1, shade);
            context.fill(i, h - i - 1, w - i, h - i, shade);
            context.fill(i, i, i + 1, h - i, shade);
            context.fill(w - i - 1, i, w - i, h - i, shade);
        }
    }
}
