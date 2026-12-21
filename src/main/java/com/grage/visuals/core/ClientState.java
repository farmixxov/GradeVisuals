package com.grage.visuals.core;

import net.minecraft.client.MinecraftClient;

public final class ClientState {
    private static long lastTickNanos = System.nanoTime();
    private static double deltaSeconds = 1.0 / 60.0;

    private ClientState() {}

    public static void updateDelta() {
        long now = System.nanoTime();
        deltaSeconds = Math.min(0.1, Math.max(0.0, (now - lastTickNanos) / 1_000_000_000.0));
        lastTickNanos = now;
    }

    public static double deltaSeconds() { return deltaSeconds; }
    public static MinecraftClient client() { return MinecraftClient.getInstance(); }
}
