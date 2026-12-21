package com.grage.visuals.settings;

import java.util.List;

public final class SettingEnum extends Setting<String> {
    private final List<String> options;

    public SettingEnum(String id, String name, String initial, String... options) {
        super(id, name, initial);
        this.options = List.of(options);
        if (this.options.isEmpty()) throw new IllegalArgumentException("Enum setting needs options");
        set(initial);
    }

    public List<String> options() { return options; }
    public void cycle() { set(options.get((options.indexOf(get()) + 1) % options.size())); }
    @Override protected String validate(String value) {
        return options.contains(value) ? value : options.getFirst();
    }
}
