package com.grage.visuals.settings;

public final class SettingString extends Setting<String> {
    private final int maxLength;
    public SettingString(String id, String name, String value, int maxLength) {
        super(id, name, value);
        this.maxLength = Math.max(1, maxLength);
    }
    @Override protected String validate(String value) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
