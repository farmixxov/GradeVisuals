package com.grage.visuals.gui;

import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import com.grage.visuals.render.Theme;
import com.grage.visuals.settings.*;
import net.minecraft.client.gui.DrawContext;

public final class SettingWidgets {
    private SettingWidgets() {}
    public static void activate(Setting<?> setting) {
        if (setting instanceof SettingBoolean bool) bool.set(!bool.get());
        else if (setting instanceof SettingEnum enumeration) enumeration.cycle();
        else if (setting instanceof SettingSlider slider) {
            double next = slider.get() + (slider.max() - slider.min()) * 0.1;
            slider.set(next > slider.max() ? slider.min() : next);
        } else if (setting instanceof SettingColor color) color.set(color.get() == 0xFFFF6B6B ? 0xFF8A72FF : 0xFFFF6B6B);
    }

    public static void setSliderPosition(SettingSlider setting, double mouseX, int left, int width) {
        double progress = Math.max(0.0, Math.min(1.0, (mouseX - left) / width));
        setting.set(setting.min() + (setting.max() - setting.min()) * progress);
    }

    public static void render(DrawContext context, Setting<?> setting, int x, int y, int width, Theme theme, double progress) {
        Render2D.rounded(context, x, y, width, 20, 5, 0xAA202532);
        FontRenderer.draw(context, setting.name(), x + 8, y + 6, theme.text());
        if (setting instanceof SettingSlider slider) {
            double ratio = (slider.get() - slider.min()) / (slider.max() - slider.min());
            Render2D.rounded(context, x + width - 116, y + 8, 72, 4, 2, 0xFF434958);
            Render2D.rounded(context, x + width - 116, y + 8, (int) (72 * ratio * progress), 4, 2, theme.accent());
            FontRenderer.draw(context, String.format("%.2f", slider.get()), x + width - 38, y + 6, theme.muted());
        } else if (setting instanceof SettingColor color) {
            Render2D.rounded(context, x + width - 24, y + 4, 16, 12, 4, color.get());
        } else {
            String value = setting instanceof SettingKeybind key && key.get() < 0 ? "N/A" : String.valueOf(setting.get());
            FontRenderer.draw(context, value, x + width - FontRenderer.width(value) - 8, y + 6, theme.muted());
        }
    }
}
