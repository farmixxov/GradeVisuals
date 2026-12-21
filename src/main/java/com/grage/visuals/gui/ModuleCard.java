package com.grage.visuals.gui;

import com.grage.visuals.core.Module;
import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import com.grage.visuals.render.Theme;
import com.grage.visuals.animation.Animation;
import net.minecraft.client.gui.DrawContext;

public final class ModuleCard {
    private ModuleCard() {}
    public static void render(DrawContext context, Module module, int x, int y, int width, Theme theme,
                              double hover, double toggle) {
        int base = Animation.colorLerp(0xCC1A1E29, 0xEE252B38, hover);
        Render2D.rounded(context, x, y, width, 54, 9, base);
        FontRenderer.draw(context, module.name(), x + 12, y + 10, theme.text());
        FontRenderer.draw(context, module.description(), x + 12, y + 29, theme.muted());
        String key = module.keybind() < 0 ? "N/A" : "KEY " + module.keybind();
        FontRenderer.draw(context, key, x + width - 112, y + 24, theme.muted());
        int off = 0xFF454958;
        int on = theme.accent();
        Render2D.rounded(context, x + width - 49, y + 17, 36, 20, 10, Animation.colorLerp(off, on, toggle));
        int knobX = x + width - 46 + (int) (18 * toggle);
        Render2D.rounded(context, knobX, y + 19, 16, 16, 8, 0xFFF9F9FC);
    }
}
