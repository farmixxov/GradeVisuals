package com.grage.visuals.render;

import net.minecraft.client.gui.DrawContext;

public final class Render2D {
    private Render2D() {}

    public static void rounded(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }
        for (int row = 0; row < height; row++) {
            double dy = row < r ? r - row - 0.5 : row >= height - r ? row - (height - r) + 0.5 : 0.0;
            int inset = dy == 0.0 ? 0 : (int) Math.ceil(r - Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            context.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    public static void gradient(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
        context.fillGradient(x, y, x + width, y + height, top, bottom);
    }

    public static void border(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }

    public static void scissor(DrawContext context, int x, int y, int width, int height) {
        context.enableScissor(x, y, x + width, y + height);
    }
    public static void endScissor(DrawContext context) { context.disableScissor(); }
}
