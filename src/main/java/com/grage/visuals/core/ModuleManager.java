package com.grage.visuals.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final List<Module> moduleView = new ArrayList<>();
    private List<Module> sorted = List.of();
    private boolean dirty = true;

    public void register(Module module) {
        if (modules.putIfAbsent(module.id(), module) != null) {
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
        }
        moduleView.add(module);
        dirty = true;
    }

    public Module get(String id) { return modules.get(id); }
    public Collection<Module> all() { return Collections.unmodifiableList(moduleView); }
    public List<Module> byCategory(Category category) {
        return all().stream().filter(module -> module.category() == category).toList();
    }
    public List<Module> sortedByName() {
        if (dirty) {
            ArrayList<Module> next = new ArrayList<>(modules.values());
            next.sort(Comparator.comparing(Module::name, String.CASE_INSENSITIVE_ORDER));
            sorted = List.copyOf(next);
            dirty = false;
        }
        return sorted;
    }
    public void tick() { modules.values().forEach(Module::tick); }
}
