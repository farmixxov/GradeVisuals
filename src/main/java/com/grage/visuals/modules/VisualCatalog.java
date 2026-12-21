package com.grage.visuals.modules;

import com.grage.visuals.core.Category;
import com.grage.visuals.core.ModuleManager;
import com.grage.visuals.modules.combatvisual.CombatVisualModule;
import com.grage.visuals.modules.combatvisual.LowHealthVignetteModule;
import com.grage.visuals.modules.cosmetics.CosmeticVisualModule;
import com.grage.visuals.modules.interfacemod.InterfaceVisualModule;
import com.grage.visuals.modules.interfacemod.KeystrokesModule;
import com.grage.visuals.modules.misc.CustomCrosshairModule;
import com.grage.visuals.modules.misc.MiscVisualModule;
import com.grage.visuals.modules.VisualEffectModule;
import com.grage.visuals.modules.visuals.AtmosphereVisualModule;
import com.grage.visuals.modules.visuals.FirefliesModule;
import com.grage.visuals.core.Module;

public final class VisualCatalog {
    private VisualCatalog() {}
    private static final String[][] DEFINITIONS = {
            {"target_outline","Target Outline","Entity highlight color and thickness","COMBAT"},
            {"hit_particles","Hit Particles","Local hit feedback particles","COMBAT"},
            {"hit_markers","Hit Markers","Crosshair hit indicator","COMBAT"},
            {"kill_effects","Kill Effect Visuals","Local elimination effect","COMBAT"},
            {"totem_pop","Totem Pop Visuals","Totem activation overlay","COMBAT"},
            {"damage_tilt","Damage Tilt","Visual camera damage response","COMBAT"},
            {"low_health_vignette","Low Health Vignette","Screen-edge health warning","COMBAT"},
            {"crosshair_hit_color","Crosshair Hit Color","Hit-reactive reticle color","COMBAT"},
            {"sky_panorama","Custom Sky Panorama","Client-side sky presentation","VISUALS"},
            {"sky_gradient","Shader Sky Gradient","Gradient sky tint overlay","VISUALS"},
            {"rainbow","Rainbow","Animated color palette","VISUALS"},
            {"aurora","Northern Lights","Decorative sky atmosphere","VISUALS"},
            {"dynamic_clouds","Dynamic Clouds","Cloud appearance controls","VISUALS"},
            {"weather_tweaks","Weather Tweaks","Client weather presentation","VISUALS"},
            {"custom_fog","Custom / Biome Fog","Fog color and biome mode controls","VISUALS"},
            {"volumetric_fog","Volumetric Fog","Experimental fog intensity controls","VISUALS"},
            {"fog_blur","Fog Blur","Soft atmospheric overlay","VISUALS"},
            {"god_rays","God Rays","Client light-ray intensity controls","VISUALS"},
            {"fullbright","FullBright","Raise client gamma while enabled","VISUALS"},
            {"fireflies","Fireflies","Decorative ambient particles","VISUALS"},
            {"ambient_particles","Ambient Particles","Atmospheric particle density","VISUALS"},
            {"dust_motes","Dust Motes","Ambient dust styling","VISUALS"},
            {"wildlife","Ambient Wildlife","Decorative wildlife density","VISUALS"},
            {"svetoch","Svetoch","Glowing-particle palette","VISUALS"},
            {"floating_crystals","Floating Crystals","Decorative crystal styling","VISUALS"},
            {"color_grade","Color Grade","Brightness, contrast and saturation controls","VISUALS"},
            {"bloom","Bloom","Post-effect quality and intensity","VISUALS"},
            {"depth_of_field","Depth of Field","Post-effect quality and intensity","VISUALS"},
            {"motion_blur","Motion Blur","Post-effect quality and intensity","VISUALS"},
            {"world_ambience","World Ambience Tint","Client ambience color controls","VISUALS"},
            {"watermark","Watermark / Session HUD","Compact client status display","INTERFACE"},
            {"target_hud","Target HUD","Target and health display","INTERFACE"},
            {"potion_hud","Potion HUD","Active effect timers","INTERFACE"},
            {"cooldown_hud","Cooldown HUD","Item cooldown display","INTERFACE"},
            {"armor_hud","Armor HUD","Armor durability display","INTERFACE"},
            {"keystrokes","Keystrokes","Local key and mouse state display","INTERFACE"},
            {"inventory_preview","Inventory Preview","Client inventory display","INTERFACE"},
            {"item_counter","Item Counter","Resource count display","INTERFACE"},
            {"module_list","Keybind List","Enabled module list","INTERFACE"},
            {"friend_list","Friend List","Locally managed player names","INTERFACE"},
            {"music_hud","Music Player HUD","Visual music widget","INTERFACE"},
            {"notifications","Notifications","Animated local toast stack","INTERFACE"},
            {"chat_animations","Chat Animations","Chat presentation option","INTERFACE"},
            {"tab_animations","Tab List Animations","Player list presentation option","INTERFACE"},
            {"scoreboard_animations","Scoreboard / Bossbar Animations","HUD presentation option","INTERFACE"},
            {"hotbar_animations","Hotbar Animations","Selected-slot presentation option","INTERFACE"},
            {"trails","Trails","Decorative movement trail controls","COSMETICS"},
            {"jump_rings","Jump Circles / Rings","Decorative jump ring controls","COSMETICS"},
            {"halo_wings","Cosmetics: Halo / Wings","Cosmetic overlay controls","COSMETICS"},
            {"glass_hands","Glass Hands","First-person hand appearance controls","COSMETICS"},
            {"custom_crosshair","Custom Crosshair","Reticle style and size","MISC"},
            {"smooth_camera","Smooth Camera","Client camera interpolation","MISC"},
            {"block_particles","Block Break / Place Particles","Local block particle appearance","MISC"},
            {"footstep_dust","Sprint / Footstep Dust","Decorative footstep particles","MISC"},
            {"dropped_item_glow","Dropped Item Glow","Dropped item outline appearance","MISC"}
    };

    public static void registerAll(ModuleManager manager) {
        for (String[] row : DEFINITIONS) {
            Category category = Category.valueOf(row[3]);
            Module module = switch (row[0]) {
                case "custom_crosshair" -> new CustomCrosshairModule();
                case "low_health_vignette" -> new LowHealthVignetteModule();
                case "fireflies" -> new FirefliesModule();
                case "keystrokes" -> new KeystrokesModule();
                default -> switch (category) {
                    case COMBAT -> new CombatVisualModule(row[0], row[1], row[2]);
                    case VISUALS -> new AtmosphereVisualModule(row[0], row[1], row[2]);
                    case INTERFACE -> new InterfaceVisualModule(row[0], row[1], row[2]);
                    case COSMETICS -> new CosmeticVisualModule(row[0], row[1], row[2]);
                    case MISC -> new MiscVisualModule(row[0], row[1], row[2]);
                    default -> throw new IllegalStateException("Unsupported module category " + category);
                };
            };
            manager.register(module);
        }
    }
}
