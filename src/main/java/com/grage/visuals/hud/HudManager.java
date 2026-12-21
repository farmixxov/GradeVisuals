package com.grage.visuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HudManager {
    private final List<HudElement> elements = new ArrayList<>();
    private final List<HudElement> elementView = Collections.unmodifiableList(elements);

    public HudManager() {
        add("watermark", "Watermark / Session", 8, 8);
        add("coordinates", "Coordinates / BPS", 8, 38);
        add("target", "Target HUD", 8, 68);
        add("potion", "Potion HUD", 8, 98);
        add("cooldowns", "Cooldown HUD", 8, 128);
        add("armor", "Armor status", 8, 158);
        add("keystrokes", "Keystrokes", 8, 188);
        add("inventory", "Inventory preview", 8, 218);
        add("hotbar", "Hotbar preview", 8, 248);
        add("modules", "Active modules", 8, 278);
        add("friends", "Friend list", 8, 308);
        add("music", "Music player", 8, 338);
        add("notifications", "Notifications", 8, 368);
        add("speed", "Speed / reach", 8, 398);
    }

    private void add(String id, String label, int x, int y) { elements.add(new HudElement(id, label, x, y)); }
    public List<HudElement> elements() { return elementView; }
    public HudElement get(String id) { return elements.stream().filter(e -> e.id().equals(id)).findFirst().orElse(null); }
    public void tick(double dt) { elements.forEach(element -> element.tick(dt)); }
    public void render(DrawContext context, MinecraftClient client) { HudRenderer.render(this, context, client, false); }
    public void renderPreview(DrawContext context, MinecraftClient client) { HudRenderer.render(this, context, client, true); }
}
