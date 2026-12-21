package com.grage.visuals.core;

import com.grage.visuals.GrageVisualsClient;
import com.grage.visuals.gui.ClickGuiScreen;
import com.grage.visuals.gui.HudEditorScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.HashSet;
import java.util.Set;

public final class KeybindManager {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("gragevisuals", "main"));
    private final KeyBinding clickGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.gragevisuals.click_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
    private final KeyBinding hudEditor = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.gragevisuals.hud_editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
    private final Set<String> heldModules = new HashSet<>();

    public void tick() {
        var client = ClientState.client();
        // wasPressed() consumes queued presses; checking isPressed() would reopen screens every tick while held.
        while (clickGui.wasPressed()) client.setScreen(new ClickGuiScreen());
        while (hudEditor.wasPressed()) client.setScreen(new HudEditorScreen());
        if (client.currentScreen != null) return;
        long window = client.getWindow().getHandle();
        for (Module module : GrageVisualsClient.modules().all()) {
            int code = module.keybind();
            if (code < 0 || code > GLFW.GLFW_KEY_LAST) continue;
            boolean pressed = GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
            if (pressed && heldModules.add(module.id())) {
                module.toggle();
                GrageVisualsClient.notifications().add(module.name(), module.isEnabled() ? "Enabled" : "Disabled");
                GrageVisualsClient.config().save();
            } else if (!pressed) {
                heldModules.remove(module.id());
            }
        }
    }
}
