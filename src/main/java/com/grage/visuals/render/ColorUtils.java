package com.grage.visuals.render;

import com.grage.visuals.animation.Animation;

public final class ColorUtils {
    private ColorUtils() {}
    public static int withAlpha(int argb, int alpha) { return (argb & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24); }
    public static int lerp(int from, int to, double delta) { return Animation.colorLerp(from, to, delta); }
}
