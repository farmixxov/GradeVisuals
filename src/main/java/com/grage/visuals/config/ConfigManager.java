package com.grage.visuals.config;

import com.google.gson.*;
import com.grage.visuals.GrageVisualsClient;
import com.grage.visuals.core.Module;
import com.grage.visuals.hud.HudElement;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final int SCHEMA_VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("gragevisuals/config.json");
    private String preset = "Balanced";

    public String preset() { return preset; }

    public void load() {
        if (!Files.exists(file)) {
            Presets.apply(preset, GrageVisualsClient.modules());
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            int version = root.has("version") ? root.get("version").getAsInt() : 0;
            preset = root.has("preset") ? root.get("preset").getAsString() : "Balanced";
            if (version > SCHEMA_VERSION) {
                GrageVisualsClient.LOGGER.warn("Config schema {} is newer than supported schema {}", version, SCHEMA_VERSION);
                return;
            }
            if (version == 0) Presets.apply(preset, GrageVisualsClient.modules());
            JsonObject moduleData = root.has("modules") && root.get("modules").isJsonObject()
                    ? root.getAsJsonObject("modules") : new JsonObject();
            for (Module module : GrageVisualsClient.modules().all()) {
                JsonElement item = moduleData.get(module.id());
                if (item == null || !item.isJsonObject()) continue;
                JsonObject data = item.getAsJsonObject();
                if (data.has("enabled")) module.setEnabled(data.get("enabled").getAsBoolean());
                if (data.has("keybind")) module.keybind(data.get("keybind").getAsInt());
                JsonObject settings = data.has("settings") && data.get("settings").isJsonObject()
                        ? data.getAsJsonObject("settings") : new JsonObject();
                module.settings().forEach(setting -> {
                    if (!settings.has(setting.id())) return;
                    JsonElement value = settings.get(setting.id());
                    try {
                        if (setting instanceof com.grage.visuals.settings.SettingBoolean s) s.set(value.getAsBoolean());
                        else if (setting instanceof com.grage.visuals.settings.SettingSlider s) s.set(value.getAsDouble());
                        else if (setting instanceof com.grage.visuals.settings.SettingEnum s) s.set(value.getAsString());
                        else if (setting instanceof com.grage.visuals.settings.SettingColor s) s.set(value.getAsInt());
                        else if (setting instanceof com.grage.visuals.settings.SettingKeybind s) s.set(value.getAsInt());
                        else if (setting instanceof com.grage.visuals.settings.SettingString s) s.set(value.getAsString());
                    } catch (RuntimeException invalid) {
                        GrageVisualsClient.LOGGER.warn("Ignoring invalid setting {}.{}", module.id(), setting.id());
                    }
                });
            }
            if (root.has("hud") && root.get("hud").isJsonObject()) {
                JsonObject hud = root.getAsJsonObject("hud");
                for (HudElement element : GrageVisualsClient.hud().elements()) {
                    JsonElement value = hud.get(element.id());
                    if (value == null || !value.isJsonObject()) continue;
                    JsonObject data = value.getAsJsonObject();
                    if (data.has("x") && data.has("y")) element.setPosition(data.get("x").getAsDouble(), data.get("y").getAsDouble());
                    if (data.has("scale")) element.setScale(data.get("scale").getAsDouble());
                    if (data.has("opacity")) element.setOpacity(data.get("opacity").getAsDouble());
                    if (data.has("visible")) element.setVisible(data.get("visible").getAsBoolean());
                    if (data.has("locked")) element.setLocked(data.get("locked").getAsBoolean());
                }
            }
            if (root.has("theme")) GrageVisualsClient.themes().set(root.get("theme").getAsString());
            if (version < SCHEMA_VERSION) save();
        } catch (IOException | JsonParseException | IllegalStateException ex) {
            GrageVisualsClient.LOGGER.error("Could not load GrageVisuals config at {}", file, ex);
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("version", SCHEMA_VERSION);
            root.addProperty("preset", preset);
            root.addProperty("theme", GrageVisualsClient.themes().current().name());
            JsonObject gui = new JsonObject();
            gui.addProperty("scale", 1.0);
            gui.addProperty("blur", true);
            gui.addProperty("animations", true);
            gui.addProperty("search", true);
            root.add("gui", gui);
            JsonObject modules = new JsonObject();
            for (Module module : GrageVisualsClient.modules().all()) {
                JsonObject data = new JsonObject();
                data.addProperty("enabled", module.isEnabled());
                data.addProperty("keybind", module.keybind());
                JsonObject settings = new JsonObject();
                module.settings().forEach(setting -> {
                    Object value = setting.get();
                    if (value instanceof Boolean b) settings.addProperty(setting.id(), b);
                    else if (value instanceof Number n) settings.addProperty(setting.id(), n);
                    else if (value instanceof String s) settings.addProperty(setting.id(), s);
                });
                data.add("settings", settings);
                modules.add(module.id(), data);
            }
            root.add("modules", modules);
            JsonObject hud = new JsonObject();
            for (HudElement element : GrageVisualsClient.hud().elements()) {
                JsonObject data = new JsonObject();
                data.addProperty("x", element.x());
                data.addProperty("y", element.y());
                data.addProperty("scale", element.scale());
                data.addProperty("opacity", element.opacity());
                data.addProperty("visible", element.visible());
                data.addProperty("locked", element.locked());
                hud.add(element.id(), data);
            }
            root.add("hud", hud);
            try (Writer writer = Files.newBufferedWriter(file)) { GSON.toJson(root, writer); }
        } catch (IOException ex) {
            GrageVisualsClient.LOGGER.error("Could not save GrageVisuals config at {}", file, ex);
        }
    }

    public void applyPreset(String name) {
        if (!Presets.NAMES.contains(name)) throw new IllegalArgumentException("Unknown preset: " + name);
        preset = name;
        Presets.apply(name, GrageVisualsClient.modules());
        save();
    }
}
