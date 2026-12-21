package com.grage.visuals.gui;

public record Toast(String title, String message, long createdAt, long durationMillis) {
    public boolean expired(long now) { return now - createdAt >= durationMillis; }
    public double progress(long now) { return Math.max(0.0, Math.min(1.0, (now - createdAt) / (double) durationMillis)); }
}
