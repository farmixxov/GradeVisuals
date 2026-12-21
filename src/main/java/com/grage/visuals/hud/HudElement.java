package com.grage.visuals.hud;

import com.grage.visuals.animation.Animation;
import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import net.minecraft.client.gui.DrawContext;

public final class HudElement {
    private final String id;
    private final String label;
    private double x;
    private double y;
    private double targetX;
    private double targetY;
    private double scale = 1.0;
    private double opacity = 1.0;
    private int contentWidth;
    private boolean visible = true;
    private boolean locked;

    public HudElement(String id, String label, int x, int y) {
        this.id = id;
        this.label = label;
        this.contentWidth = label.length() * 6 + 16;
        this.x = targetX = x;
        this.y = targetY = y;
    }

    public String id() { return id; }
    public String label() { return label; }
    public double x() { return x; }
    public double y() { return y; }
    public double scale() { return scale; }
    public double opacity() { return opacity; }
    public boolean visible() { return visible; }
    public boolean locked() { return locked; }
    public void setPosition(double x, double y) { targetX = x; targetY = y; }
    public void setScale(double scale) { this.scale = Math.max(0.5, Math.min(2.0, scale)); }
    public void setOpacity(double opacity) { this.opacity = Math.max(0.1, Math.min(1.0, opacity)); }
    public void setVisible(boolean visible) { this.visible = visible; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public void reset() { targetX = 8; targetY = 8; }
    public void tick(double dt) {
        x = Animation.expLerp(x, targetX, 22.0, dt);
        y = Animation.expLerp(y, targetY, 22.0, dt);
    }
    public int width() { return (int) (contentWidth * scale); }
    public int height() { return (int) (24 * scale); }

    public void render(DrawContext context, String content) {
        render(context, content, false);
    }

    public void render(DrawContext context, String content, boolean editorPreview) {
        if (!visible && !editorPreview) return;
        int alpha = (int) (opacity * (visible ? 230 : 105));
        int bg = (alpha << 24) | 0x00111722;
        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate((float) x, (float) y);
        matrices.scale((float) scale, (float) scale);
        contentWidth = Math.max(label.length() * 6 + 16, FontRenderer.width(content) + 16);
        Render2D.rounded(context, 0, 0, contentWidth, 24, 6, bg);
        FontRenderer.draw(context, content, 8, 8, (Math.min(255, alpha + 25) << 24) | 0x00F2F3F8);
        matrices.popMatrix();
    }
}
