package com.grage.visuals.render;

public record Theme(String name, int background, int panel, int accent, int text, int muted) {
    public static final Theme DARK_GLASS = new Theme("DarkGlass", 0xD90C1018, 0xE8171D28, 0xFF8A72FF, 0xFFF4F4FA, 0xFF9299A8);
    public static final Theme MIDNIGHT = new Theme("Midnight", 0xE6081018, 0xEE101B28, 0xFF42C6B5, 0xFFF1FAFA, 0xFF8CA4AA);
}
