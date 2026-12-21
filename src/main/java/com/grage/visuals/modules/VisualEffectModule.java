package com.grage.visuals.modules;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.ClientState;
import com.grage.visuals.core.Module;
import com.grage.visuals.settings.SettingColor;
import com.grage.visuals.settings.SettingEnum;
import com.grage.visuals.settings.SettingSlider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class VisualEffectModule extends Module {
    private final SettingSlider intensity;
    private final SettingColor color;
    private final SettingEnum quality;
    private final SettingEnum fogMode;
    private boolean previousAttack;
    private double eventAge = 10.0;
    private double hurtAge = 10.0;
    private float previousHealth = -1.0f;
    private double cachedPhase;
    private long nextHeavyUpdate;

    public VisualEffectModule(String id, String name, String description, Category category) {
        super(id, name, description, category);
        intensity = add(new SettingSlider("intensity", "Intensity", 0.6, 0.0, 1.0));
        color = add(new SettingColor("color", "Color", 0xFF8A72FF));
        quality = add(new SettingEnum("quality", "Quality", "Medium", "Low", "Medium", "High"));
        fogMode = id.equals("custom_fog")
                ? add(new SettingEnum("fog_mode", "Fog mode", "Custom", "Custom", "Biome"))
                : null;
    }

    @Override public void tick() {
        if (!isEnabled()) return;
        MinecraftClient client = ClientState.client();
        if (client.player == null) return;
        double dt = ClientState.deltaSeconds();
        boolean attack = client.options.attackKey.isPressed();
        if (attack && !previousAttack) eventAge = 0.0;
        previousAttack = attack;
        eventAge += dt;
        hurtAge += dt;
        float health = client.player.getHealth();
        if (previousHealth >= 0.0f && health < previousHealth) hurtAge = 0.0;
        previousHealth = health;
        long now = System.currentTimeMillis();
        long throttle = switch (quality.get()) {
            case "Low" -> 160;
            case "High" -> 55;
            default -> 100;
        };
        if (now >= nextHeavyUpdate) {
            cachedPhase = now / 1000.0;
            nextHeavyUpdate = now + throttle;
        }
    }

    public void renderHud(DrawContext context, MinecraftClient client) {
        if (!isEnabled()) return;
        VisualEffectRenderer.render(id(), color, intensity.get(), cachedPhase, eventAge, hurtAge,
                fogMode == null ? "" : fogMode.get(), context, client);
    }
}
