package com.grage.visuals.modules.misc;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.settings.SettingColor;
import com.grage.visuals.settings.SettingSlider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class CustomCrosshairModule extends Module {
    private final SettingColor color = add(new SettingColor("color", "Color", 0xFFFF6B6B));
    private final SettingSlider size = add(new SettingSlider("size", "Size", 7, 2, 18));
    public CustomCrosshairModule() {
        super("custom_crosshair", "Custom Crosshair", "Reticle style and size", Category.MISC);
    }
    @Override public void renderHud(DrawContext context, MinecraftClient client) {
        if (client.options.getPerspective().isFirstPerson() == false) return;
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        int arm = size.get().intValue();
        int c = color.get();
        context.fill(cx - arm, cy, cx - 2, cy + 1, c);
        context.fill(cx + 2, cy, cx + arm, cy + 1, c);
        context.fill(cx, cy - arm, cx + 1, cy - 2, c);
        context.fill(cx, cy + 2, cx + 1, cy + arm, c);
    }
}
