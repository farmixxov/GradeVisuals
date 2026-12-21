package com.grage.visuals.animation;

public final class Animation {
    private Animation() {}

    public static double expLerp(double current, double target, double speed, double deltaSeconds) {
        double alpha = 1.0 - Math.exp(-Math.max(0.0, speed) * Math.max(0.0, deltaSeconds));
        return current + (target - current) * alpha;
    }

    public static double easeOutCubic(double t) {
        double x = clamp01(t);
        return 1.0 - Math.pow(1.0 - x, 3.0);
    }

    public static double easeInOutCubic(double t) {
        double x = clamp01(t);
        return x < 0.5 ? 4.0 * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 3.0) / 2.0;
    }

    public static double spring(double current, double target, double velocity, double stiffness, double damping, double dt) {
        double step = Math.min(0.05, Math.max(0.0, dt));
        double acceleration = (target - current) * stiffness - velocity * damping;
        return current + (velocity + acceleration * step) * step;
    }

    public static double sine(double t) { return (Math.sin(t) + 1.0) * 0.5; }
    public static double expo(double t) {
        double x = clamp01(t);
        return x >= 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * x);
    }
    public static double lerp(double from, double to, double delta) { return from + (to - from) * delta; }
    public static int colorLerp(int from, int to, double delta) {
        double t = clamp01(delta);
        int alpha = (int) lerp(from >>> 24, to >>> 24, t);
        int red = (int) lerp((from >>> 16) & 255, (to >>> 16) & 255, t);
        int green = (int) lerp((from >>> 8) & 255, (to >>> 8) & 255, t);
        int blue = (int) lerp(from & 255, to & 255, t);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }
    public static double clamp01(double value) { return Math.max(0.0, Math.min(1.0, value)); }
}
