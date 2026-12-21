package com.grage.visuals.render;

import net.minecraft.client.gui.DrawContext;
import java.util.ArrayDeque;
import java.util.Deque;

public final class ScissorStack {
    private final Deque<int[]> bounds = new ArrayDeque<>();

    public void push(DrawContext context, int x, int y, int width, int height) {
        int left = x, top = y, right = x + width, bottom = y + height;
        if (!bounds.isEmpty()) {
            int[] p = bounds.peek();
            left = Math.max(left, p[0]); top = Math.max(top, p[1]);
            right = Math.min(right, p[2]); bottom = Math.min(bottom, p[3]);
        }
        bounds.push(new int[]{left, top, right, bottom});
        context.enableScissor(left, top, right, bottom);
    }

    public void pop(DrawContext context) {
        if (bounds.isEmpty()) return;
        bounds.pop();
        if (bounds.isEmpty()) context.disableScissor();
        else {
            int[] p = bounds.peek();
            context.disableScissor();
            context.enableScissor(p[0], p[1], p[2], p[3]);
        }
    }
}
