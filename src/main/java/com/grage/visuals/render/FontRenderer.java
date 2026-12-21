package com.grage.visuals.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class FontRenderer {
    private FontRenderer() {}
    public static int width(String text) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }
    public static void draw(DrawContext context, String text, int x, int y, int color) {
        context.drawText(MinecraftClient.getInstance().textRenderer, Text.literal(text), x, y, color, false);
    }
    public static void centered(DrawContext context, String text, int centerX, int y, int color) {
        draw(context, text, centerX - width(text) / 2, y, color);
    }
}
