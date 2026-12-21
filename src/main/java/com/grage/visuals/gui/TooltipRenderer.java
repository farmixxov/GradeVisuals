package com.grage.visuals.gui;

import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import net.minecraft.client.gui.DrawContext;

public final class TooltipRenderer {
    private TooltipRenderer() {}
    public static void render(DrawContext context, String text, int x, int y) {
        int width = FontRenderer.width(text) + 12;
        Render2D.rounded(context, x, y, width, 22, 5, 0xEE10131C);
        FontRenderer.draw(context, text, x + 6, y + 7, 0xFFF4F4FA);
    }
}
