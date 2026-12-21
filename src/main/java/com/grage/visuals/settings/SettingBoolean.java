package com.grage.visuals.settings;

public final class SettingBoolean extends Setting<Boolean> {
    public SettingBoolean(String id, String name, boolean value) { super(id, name, value); }
    @Override protected Boolean validate(Boolean value) { return Boolean.TRUE.equals(value); }
}
