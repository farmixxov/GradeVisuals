package com.grage.visuals.core;

import com.grage.visuals.settings.Setting;
import java.util.ArrayList;
import java.util.List;

public class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int keybind = -1;

    public Module(String id, String name, String description, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public boolean isEnabled() { return enabled; }
    public int keybind() { return keybind; }
    public void keybind(int keybind) { this.keybind = keybind; }
    public List<Setting<?>> settings() { return List.copyOf(settings); }
    public <T extends Setting<?>> T add(T setting) { settings.add(setting); return setting; }
    public void toggle() { setEnabled(!enabled); }
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        onEnabledChanged(enabled);
    }
    protected void onEnabledChanged(boolean enabled) {}
    public void tick() {}
}
