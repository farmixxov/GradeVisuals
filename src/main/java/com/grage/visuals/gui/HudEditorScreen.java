package com.grage.visuals.gui;

import com.grage.visuals.GrageVisualsClient;
import com.grage.visuals.hud.HudElement;
import com.grage.visuals.hud.SnapGuides;
import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class HudEditorScreen extends Screen {
    private final SnapGuides snap = new SnapGuides(4);
    private HudElement selected;
    private double dragX, dragY;

    public HudEditorScreen() { super(Text.literal("GrageVisuals HUD Editor")); }
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA60A0D14);
        for (int x = 0; x < width; x += 16) context.fill(x, 0, x + 1, height, 0x182D3240);
        for (int y = 0; y < height; y += 16) context.fill(0, y, width, y + 1, 0x182D3240);
        GrageVisualsClient.hud().renderPreview(context, client);
        if (selected != null) {
            Render2D.border(context, (int) selected.x() - 2, (int) selected.y() - 2,
                    selected.width() + 4, selected.height() + 4, 0xFF9B84FF);
            if (Math.abs(selected.x() + selected.width() / 2.0 - width / 2.0) < 1.0) {
                context.fill(width / 2, 0, width / 2 + 1, height, 0x669B84FF);
            }
            if (Math.abs(selected.y() + selected.height() / 2.0 - height / 2.0) < 1.0) {
                context.fill(0, height / 2, width, height / 2 + 1, 0x669B84FF);
            }
            FontRenderer.draw(context, selected.label() + "  " + (int) selected.x() + ", " + (int) selected.y(),
                    (int) selected.x(), (int) selected.y() - 15, 0xFFFFFFFF);
        }
        FontRenderer.draw(context, "HUD Editor  •  ЛКМ: двигать  •  ПКМ: видимость  •  Средняя: сброс  •  ESC: сохранить",
                12, 12, 0xFFF3F4FA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean isDoubleClick) {
        double mouseX = click.x(), mouseY = click.y();
        int button = click.button();
        for (int i = GrageVisualsClient.hud().elements().size() - 1; i >= 0; i--) {
            HudElement element = GrageVisualsClient.hud().elements().get(i);
            if (mouseX < element.x() || mouseY < element.y() || mouseX > element.x() + element.width()
                    || mouseY > element.y() + element.height()) continue;
            selected = element;
            if (button == 1) element.setVisible(!element.visible());
            else if (button == 2) element.reset();
            else if (button == 0 && !element.locked()) {
                dragX = mouseX - element.x();
                dragY = mouseY - element.y();
            }
            return true;
        }
        selected = null;
        return true;
    }

    @Override public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x(), mouseY = click.y();
        int button = click.button();
        if (selected != null && button == 0 && !selected.locked()) {
            double x = snap.alignX(mouseX - dragX, selected.width(), width);
            double y = snap.alignY(mouseY - dragY, selected.height(), height);
            selected.setPosition(x, y);
            selected.tick(1.0 / 60.0);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selected == null) return true;
        if (Math.abs(verticalAmount) > 0) selected.setScale(selected.scale() + Math.signum(verticalAmount) * 0.05);
        GrageVisualsClient.config().save();
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (selected != null && keyCode == GLFW.GLFW_KEY_L) {
            selected.setLocked(!selected.locked());
            GrageVisualsClient.config().save();
            return true;
        }
        if (selected != null && keyCode == GLFW.GLFW_KEY_O) {
            selected.setOpacity(selected.opacity() - 0.1);
            GrageVisualsClient.config().save();
            return true;
        }
        if (selected != null && keyCode == GLFW.GLFW_KEY_P) {
            selected.setOpacity(selected.opacity() + 0.1);
            GrageVisualsClient.config().save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public void close() {
        GrageVisualsClient.config().save();
        client.setScreen(null);
    }
    @Override public boolean shouldPause() { return false; }
}
