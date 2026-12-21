package com.grage.visuals.hud;

public final class SnapGuides {
    private final int grid;
    public SnapGuides(int grid) { this.grid = Math.max(1, grid); }
    public double snap(double value) { return Math.round(value / grid) * grid; }
    public double clampX(double x, int width, int screenWidth) { return Math.max(0, Math.min(screenWidth - width, snap(x))); }
    public double clampY(double y, int height, int screenHeight) { return Math.max(0, Math.min(screenHeight - height, snap(y))); }
    public double alignX(double x, int width, int screenWidth) {
        double center = (screenWidth - width) / 2.0;
        return Math.abs(snap(x) - center) <= grid * 2 ? center : clampX(x, width, screenWidth);
    }
    public double alignY(double y, int height, int screenHeight) {
        double center = (screenHeight - height) / 2.0;
        return Math.abs(snap(y) - center) <= grid * 2 ? center : clampY(y, height, screenHeight);
    }
}
