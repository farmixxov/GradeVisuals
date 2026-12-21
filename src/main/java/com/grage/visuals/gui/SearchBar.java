package com.grage.visuals.gui;

import com.grage.visuals.render.Render2D;
import com.grage.visuals.render.Theme;
import net.minecraft.client.gui.DrawContext;

public final class SearchBar {
    private SearchBar() {}
    public static void render(DrawContext context, int x, int y, int width, String query, boolean focused, Theme theme) {
        Render2D.rounded(context, x, y, width, 24, 7, focused ? 0xFF25283A : 0xCC202430);
        context.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                "⌕ " + (query.isEmpty() ? "Поиск модулей..." : query), x + 8, y + 8,
                query.isEmpty() ? theme.muted() : theme.text(), false);
    }
}
