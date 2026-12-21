package com.grage.visuals.gui;

import com.grage.visuals.GrageVisualsClient;
import com.grage.visuals.animation.Animation;
import com.grage.visuals.animation.Animator;
import com.grage.visuals.core.Category;
import com.grage.visuals.core.Module;
import com.grage.visuals.render.FontRenderer;
import com.grage.visuals.render.Render2D;
import com.grage.visuals.render.Theme;
import com.grage.visuals.settings.Setting;
import com.grage.visuals.settings.SettingSlider;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 700;
    private static final int PANEL_HEIGHT = 440;
    private static final int CONTENT_X = 174;
    private static final List<String> PRESETS = List.of("Performance", "Balanced", "Cinematic", "Default", "PvP-Visual");

    private Category selected = Category.COMBAT;
    private String query = "";
    private String expandedId = "";
    private String cachedQuery = "";
    private Category cachedCategory;
    private List<Module> cachedModules = List.of();
    private final Map<String, Animator> hoverAnimations = new HashMap<>();
    private final Map<String, Animator> toggleAnimations = new HashMap<>();
    private final Map<String, Animator> settingAnimations = new HashMap<>();
    private double scroll;
    private double scrollTarget;
    private double open;
    private boolean closing;
    private final Animator categoryPill = new Animator(0);
    private boolean searchFocused;
    private Module capturingModule;
    private SettingSlider draggedSlider;
    private long lastFrame = System.nanoTime();

    public ClickGuiScreen() { super(Text.literal("GrageVisuals")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, Math.max(0.0, (now - lastFrame) / 1_000_000_000.0));
        lastFrame = now;
        open = Animation.expLerp(open, closing ? 0.0 : 1.0, 15.0, dt);
        if (closing && open < 0.02) {
            client.setScreen(null);
            return;
        }
        scroll = Animation.expLerp(scroll, scrollTarget, 14.0, dt);
        Theme theme = GrageVisualsClient.themes().current();
        int px = (width - PANEL_WIDTH) / 2;
        int py = (height - PANEL_HEIGHT) / 2;
        int bg = ((int) (0xE8 * open) << 24) | 0x0010141D;
        Render2D.rounded(context, px, py, PANEL_WIDTH, PANEL_HEIGHT, 17, bg);
        Render2D.border(context, px, py, PANEL_WIDTH, PANEL_HEIGHT, 0x667E8292);
        categoryPill.target(selected.ordinal() * 31.0);
        CategorySidebar.render(context, px, py, selected, theme, categoryPill.update(dt, 18));
        context.fill(px + 154, py + 12, px + 155, py + PANEL_HEIGHT - 12, 0x337F8294);

        int contentX = px + CONTENT_X;
        SearchBar.render(context, contentX, py + 17, 260, query, searchFocused, theme);
        Render2D.rounded(context, px + 449, py + 17, 231, 24, 7, 0xCC202430);
        FontRenderer.draw(context, "Preset  •  " + GrageVisualsClient.config().preset(), px + 459, py + 25, theme.text());
        FontRenderer.draw(context, selected.title(), contentX, py + 57, theme.text());
        FontRenderer.draw(context, "Client-side visual tools", contentX, py + 74, theme.muted());

        List<Module> visible = filteredModules();
        context.enableScissor(contentX, py + 101, px + PANEL_WIDTH - 15, py + PANEL_HEIGHT - 15);
        int rowY = py + 108 - (int) scroll;
        for (Module module : visible) {
            Animator hover = hoverAnimations.computeIfAbsent(module.id(), ignored -> new Animator(0));
            Animator toggle = toggleAnimations.computeIfAbsent(module.id(), ignored -> new Animator(module.isEnabled() ? 1 : 0));
            boolean underPointer = mouseX >= contentX && mouseX <= px + PANEL_WIDTH - 15
                    && mouseY >= rowY && mouseY <= rowY + 54;
            hover.target(underPointer ? 1 : 0);
            toggle.target(module.isEnabled() ? 1 : 0);
            ModuleCard.render(context, module, contentX, rowY, PANEL_WIDTH - 194, theme,
                    hover.update(dt, 16), toggle.update(dt, 18));
            rowY += 61;
            if (module.id().equals(expandedId)) {
                for (Setting<?> setting : module.settings()) {
                    String key = module.id() + "." + setting.id();
                    Animator settingHover = settingAnimations.computeIfAbsent(key, ignored -> new Animator(0));
                    settingHover.target(mouseX >= contentX + 4 && mouseX <= px + PANEL_WIDTH - 15
                            && mouseY >= rowY && mouseY <= rowY + 20 ? 1 : 0);
                    SettingWidgets.render(context, setting, contentX + 4, rowY, PANEL_WIDTH - 202,
                            theme, settingHover.update(dt, 18));
                    rowY += 23;
                }
                rowY += 3;
            }
        }
        context.disableScissor();
        String footnote = capturingModule == null
                ? "RightShift closes  •  R opens HUD editor  •  right-click a module for settings"
                : "Press a key to bind " + capturingModule.name() + "  •  Escape clears";
        FontRenderer.draw(context, footnote, contentX, py + PANEL_HEIGHT - 27, theme.muted());
        super.render(context, mouseX, mouseY, delta);
    }

    private List<Module> filteredModules() {
        if (cachedCategory == selected && cachedQuery.equals(query)) return cachedModules;
        ArrayList<Module> result = new ArrayList<>();
        String needle = query.toLowerCase();
        for (Module module : GrageVisualsClient.modules().all()) {
            if (module.category() == selected && (needle.isBlank()
                    || module.name().toLowerCase().contains(needle)
                    || module.description().toLowerCase().contains(needle))) result.add(module);
        }
        cachedCategory = selected;
        cachedQuery = query;
        cachedModules = List.copyOf(result);
        return cachedModules;
    }

    @Override
    public boolean mouseClicked(Click click, boolean isDoubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int px = (width - PANEL_WIDTH) / 2;
        int py = (height - PANEL_HEIGHT) / 2;
        int categoryY = py + 71;
        for (Category category : Category.values()) {
            if (mouseX >= px + 9 && mouseX <= px + 145 && mouseY >= categoryY && mouseY < categoryY + 28) {
                selected = category;
                scrollTarget = 0;
                return true;
            }
            categoryY += 31;
        }

        searchFocused = mouseX >= px + CONTENT_X && mouseX <= px + CONTENT_X + 260
                && mouseY >= py + 17 && mouseY <= py + 41;
        if (mouseX >= px + 449 && mouseX <= px + 680 && mouseY >= py + 17 && mouseY <= py + 41) {
            int current = PRESETS.indexOf(GrageVisualsClient.config().preset());
            GrageVisualsClient.config().applyPreset(PRESETS.get((current + 1 + PRESETS.size()) % PRESETS.size()));
            GrageVisualsClient.notifications().add("Preset", GrageVisualsClient.config().preset());
            return true;
        }

        int rowY = py + 108 - (int) scroll;
        if (button == 0 || button == 1) {
            for (Module module : filteredModules()) {
                if (mouseX >= px + CONTENT_X && mouseX <= px + PANEL_WIDTH - 15 && mouseY >= rowY && mouseY <= rowY + 54) {
                    if (button == 1) {
                        expandedId = expandedId.equals(module.id()) ? "" : module.id();
                    } else if (mouseX >= px + CONTENT_X + 394 && mouseX <= px + CONTENT_X + 455) {
                        capturingModule = module;
                        searchFocused = false;
                    } else {
                        module.toggle();
                        GrageVisualsClient.notifications().add(module.name(), module.isEnabled() ? "Enabled" : "Disabled");
                        GrageVisualsClient.config().save();
                    }
                    return true;
                }
                rowY += 61;
                if (module.id().equals(expandedId)) {
                    for (Setting<?> setting : module.settings()) {
                        if (button == 0 && mouseX >= px + CONTENT_X + 4 && mouseX <= px + PANEL_WIDTH - 15
                                && mouseY >= rowY && mouseY < rowY + 20) {
                            if (setting instanceof SettingSlider slider) {
                                draggedSlider = slider;
                                SettingWidgets.setSliderPosition(slider, mouseX, px + CONTENT_X + 386, 72);
                            } else {
                                SettingWidgets.activate(setting);
                            }
                            GrageVisualsClient.config().save();
                            return true;
                        }
                        rowY += 23;
                    }
                    rowY += 3;
                }
            }
        }
        return super.mouseClicked(click, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        int button = click.button();
        if (button == 0 && draggedSlider != null) {
            int px = (width - PANEL_WIDTH) / 2;
            SettingWidgets.setSliderPosition(draggedSlider, mouseX, px + CONTENT_X + 386, 72);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        int button = click.button();
        if (button == 0 && draggedSlider != null) {
            draggedSlider = null;
            GrageVisualsClient.config().save();
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget = Math.max(0, Math.min(Math.max(0, filteredModules().size() * 61 - 290),
                scrollTarget - verticalAmount * 34));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        char chr = (char) input.codepoint();
        if (capturingModule != null) return true;
        if (searchFocused && !Character.isISOControl(chr) && query.length() < 48) {
            query += chr;
            scrollTarget = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (capturingModule != null) {
            capturingModule.keybind(keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode);
            capturingModule = null;
            GrageVisualsClient.config().save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public void close() {
        if (closing) return;
        closing = true;
        GrageVisualsClient.config().save();
    }
    @Override public boolean shouldPause() { return false; }
}
