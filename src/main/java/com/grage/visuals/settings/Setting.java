package com.grage.visuals.settings;

import java.util.Objects;

public abstract class Setting<T> {
    private final String id;
    private final String name;
    private T value;

    protected Setting(String id, String name, T initialValue) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.value = initialValue;
    }

    public String id() { return id; }
    public String name() { return name; }
    public T get() { return value; }
    public void set(T value) { this.value = validate(value); }
    protected abstract T validate(T value);
}
