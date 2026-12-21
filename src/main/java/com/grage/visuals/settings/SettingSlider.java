package com.grage.visuals.settings;

public final class SettingSlider extends Setting<Double> {
    private final double min;
    private final double max;

    public SettingSlider(String id, String name, double value, double min, double max) {
        super(id, name, value);
        if (!Double.isFinite(min) || !Double.isFinite(max) || max <= min) {
            throw new IllegalArgumentException("Invalid slider bounds");
        }
        this.min = min;
        this.max = max;
        set(value);
    }

    public double min() { return min; }
    public double max() { return max; }
    @Override protected Double validate(Double value) {
        if (value == null || !Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
