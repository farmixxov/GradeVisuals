package com.grage.visuals.gui;

import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class NotificationManager {
    private final ArrayDeque<Toast> toasts = new ArrayDeque<>();
    public void add(String title, String message) {
        if (toasts.size() == 5) toasts.removeFirst();
        toasts.addLast(new Toast(title, message, System.currentTimeMillis(), 3000));
    }
    public List<Toast> active() {
        long now = System.currentTimeMillis();
        toasts.removeIf(toast -> toast.expired(now));
        return List.copyOf(new ArrayList<>(toasts));
    }

    public void render(DrawContext context, int screenWidth) {
        long now = System.currentTimeMillis();
        toasts.removeIf(toast -> toast.expired(now));
        int y = 12;
        Iterator<Toast> iterator = toasts.descendingIterator();
        while (iterator.hasNext()) {
            Toast toast = iterator.next();
            int width = Math.max(FontRenderer.width(toast.title()), FontRenderer.width(toast.message())) + 24;
            int x = screenWidth - width - 12;
            Render2D.rounded(context, x, y, width, 38, 7, 0xE8171D28);
            FontRenderer.draw(context, toast.title(), x + 8, y + 6, 0xFFF4F4FA);
            FontRenderer.draw(context, toast.message(), x + 8, y + 20, 0xFF9299A8);
            context.fill(x + 4, y + 35, x + width - 4, y + 36, 0x553F4654);
            context.fill(x + 4, y + 35, x + 4 + (int) ((width - 8) * (1.0 - toast.progress(now))), y + 36, 0xFF8A72FF);
            y += 44;
        }
    }

    public int countActive() {
        toasts.removeIf(toast -> toast.expired(System.currentTimeMillis()));
        return toasts.size();
    }
}
