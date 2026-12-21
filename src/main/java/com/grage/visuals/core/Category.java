package com.grage.visuals.core;

public enum Category {
    COMBAT("Бой (визуал)"),
    VISUALS("Визуалы"),
    INTERFACE("Интерфейс"),
    COSMETICS("Косметика"),
    MISC("Утилиты"),
    THEMES("Темы"),
    MARKERS("Метки"),
    SETTINGS("Настройки");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
