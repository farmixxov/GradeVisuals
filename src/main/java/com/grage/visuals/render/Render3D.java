package com.grage.visuals.render;

import net.minecraft.util.math.Vec3d;

public final class Render3D {
    private Render3D() {}
    public static boolean withinDistance(Vec3d camera, Vec3d position, double maxDistance) {
        return camera.squaredDistanceTo(position) <= maxDistance * maxDistance;
    }
}
