package com.grage.visuals;

import com.grage.visuals.animation.AnimationManager;
import com.grage.visuals.config.ConfigManager;
import com.grage.visuals.core.ClientState;
import com.grage.visuals.core.KeybindManager;
import com.grage.visuals.core.ModuleManager;
import com.grage.visuals.hud.HudManager;
import com.grage.visuals.gui.NotificationManager;
import com.grage.visuals.modules.VisualCatalog;
import com.grage.visuals.modules.misc.CustomCrosshairModule;
import com.grage.visuals.modules.interfacemod.KeystrokesModule;
import com.grage.visuals.modules.combatvisual.LowHealthVignetteModule;
import com.grage.visuals.modules.visuals.FirefliesModule;
import com.grage.visuals.modules.VisualEffectModule;
import com.grage.visuals.render.ThemeManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.util.Identifier;

public final class GrageVisualsClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("GrageVisuals");
    private static final ModuleManager MODULES = new ModuleManager();
    private static final HudManager HUD = new HudManager();
    private static final ThemeManager THEMES = new ThemeManager();
    private static final ConfigManager CONFIG = new ConfigManager();
    private static final NotificationManager NOTIFICATIONS = new NotificationManager();
    private static final AnimationManager ANIMATIONS = new AnimationManager();
    private static final KeybindManager KEYBINDS = new KeybindManager();

    @Override public void onInitializeClient() {
        VisualCatalog.registerAll(MODULES);
        CONFIG.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientState.updateDelta();
            KEYBINDS.tick();
            MODULES.tick();
            HUD.tick(ClientState.deltaSeconds());
            ANIMATIONS.tick(ClientState.deltaSeconds());
        });
        HudElementRegistry.addLast(Identifier.of("gragevisuals", "hud"), (context, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            HUD.render(context, client);
            for (var module : MODULES.all()) {
                if (module instanceof VisualEffectModule feature) feature.renderHud(context, client);
            }
            var crosshair = MODULES.get("custom_crosshair");
            if (crosshair instanceof CustomCrosshairModule feature && feature.isEnabled()) feature.renderHud(context, client);
            var vignette = MODULES.get("low_health_vignette");
            if (vignette instanceof LowHealthVignetteModule feature && feature.isEnabled()) feature.renderHud(context, client);
            var keys = MODULES.get("keystrokes");
            if (keys instanceof KeystrokesModule feature && feature.isEnabled()) feature.renderHud(context, client);
            var fireflies = MODULES.get("fireflies");
            if (fireflies instanceof FirefliesModule feature && feature.isEnabled()) feature.renderHud(context, client, System.currentTimeMillis());
            var notifications = MODULES.get("notifications");
            if (notifications != null && notifications.isEnabled()) NOTIFICATIONS.render(context, client.getWindow().getScaledWidth());
        });
        LOGGER.info("GrageVisuals initialized with {} client-only visual modules.", MODULES.all().size());
    }

    public static ModuleManager modules() { return MODULES; }
    public static HudManager hud() { return HUD; }
    public static ThemeManager themes() { return THEMES; }
    public static ConfigManager config() { return CONFIG; }
    public static NotificationManager notifications() { return NOTIFICATIONS; }
    public static AnimationManager animations() { return ANIMATIONS; }
}
