package com.grage.visuals.modules.visuals;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.settings.SettingColor;
import com.grage.visuals.settings.SettingSlider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class FirefliesModule extends Module {
    private final SettingSlider density = add(new SettingSlider("density", "Density", 18, 4, 48));
    private final SettingColor color = add(new SettingColor("color", "Color", 0xFFB8F2A5));
    public FirefliesModule() {
        super("fireflies", "Fireflies", "Decorative screen-space ambient particles", Category.VISUALS);
    }
    public void renderHud(DrawContext context, MinecraftClient client, long timeMillis) {
        if (client.player == null || client.currentScreen != null) return;
        int width = client.getWindow().getScaledWidth(), height = client.getWindow().getScaledHeight();
        int count = density.get().intValue(), baseColor = color.get();
        double time = timeMillis / 1000.0;
        for (int i = 0; i < count; i++) {
            double seed = i * 127.1 + 311.7;
            int x = (int) Math.floor((Math.sin(time * (0.25 + i * 0.003) + seed) * 0.5 + 0.5) * width);
            int y = (int) Math.floor((Math.cos(time * (0.19 + i * 0.002) + seed * 0.7) * 0.5 + 0.5) * height);
            int alpha = 90 + (int) ((Math.sin(time * 2.0 + seed) * 0.5 + 0.5) * 140);
            context.fill(x, y, x + 2, y + 2, (alpha << 24) | (baseColor & 0x00FFFFFF));
        }
    }
}
