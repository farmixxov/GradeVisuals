package com.grage.visuals.gui;

import com.grage.visuals.core.Category;
import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import com.grage.visuals.render.Theme;
import net.minecraft.client.gui.DrawContext;

public final class CategorySidebar {
    public static final int WIDTH = 154;
    private CategorySidebar() {}
    public static void render(DrawContext context, int x, int y, Category selected, Theme theme, double pillOffset) {
        FontRenderer.draw(context, "G  GrageVisuals", x + 16, y + 18, theme.text());
        FontRenderer.draw(context, "CLIENT VISUALS  •  1.0.0", x + 16, y + 34, theme.muted());
        Render2D.rounded(context, x + 9, y + 71 + (int) pillOffset, WIDTH - 18, 24, 7, 0xFF333149);
        int rowY = y + 76;
        for (Category category : Category.values()) {
            FontRenderer.draw(context, category.title(), x + 19, rowY + 3,
                    category == selected ? theme.text() : theme.muted());
            rowY += 31;
        }
    }
}
