package com.grage.visuals.animation;

public final class AnimationUtils {
    private AnimationUtils() {}
    public static float smooth(float current, float target, float speed, float dt) {
        return (float) Animation.expLerp(current, target, speed, dt);
    }
    public static int color(int from, int to, float progress) {
        return Animation.colorLerp(from, to, progress);
    }
}
