package com.grage.visuals.settings;

public final class SettingKeybind extends Setting<Integer> {
    public SettingKeybind(String id, String name, int keyCode) { super(id, name, keyCode); }
    @Override protected Integer validate(Integer value) { return value == null ? -1 : value; }
}
