package com.grage.visuals.settings;

public final class SettingColor extends Setting<Integer> {
    public SettingColor(String id, String name, int argb) { super(id, name, argb); }
    @Override protected Integer validate(Integer value) { return value == null ? 0xFFFFFFFF : value; }
}
