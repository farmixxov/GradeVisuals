package com.grage.visuals.modules.interfacemod;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.render.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public final class KeystrokesModule extends Module {
    public KeystrokesModule() { super("keystrokes", "Keystrokes", "Local key and mouse state display", Category.INTERFACE); }
    public void renderHud(DrawContext context, MinecraftClient client) {
        if (client.player == null) return;
        int x = 14, y = 16, cell = 20;
        key(context, client, "W", x + cell, y, GLFW.GLFW_KEY_W, cell);
        key(context, client, "A", x, y + cell, GLFW.GLFW_KEY_A, cell);
        key(context, client, "S", x + cell, y + cell, GLFW.GLFW_KEY_S, cell);
        key(context, client, "D", x + cell * 2, y + cell, GLFW.GLFW_KEY_D, cell);
        key(context, client, "SPACE", x, y + cell * 2, GLFW.GLFW_KEY_SPACE, cell * 3);
    }
    private static void key(DrawContext context, MinecraftClient client, String label, int x, int y, int code, int width) {
        boolean pressed = GLFW.glfwGetKey(client.getWindow().getHandle(), code) == GLFW.GLFW_PRESS;
        Render2D.rounded(context, x, y, width, 18, 4, pressed ? 0xFF8A72FF : 0xCC171B25);
        context.drawText(client.textRenderer, label, x + 4, y + 5, 0xFFF3F4FA, false);
    }
}
