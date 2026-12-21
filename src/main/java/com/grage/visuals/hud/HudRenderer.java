package com.grage.visuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import com.grage.visuals.GrageVisualsClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class HudRenderer {
    private HudRenderer() {}
    public static String content(HudElement element, MinecraftClient client) {
        if (client.player == null || client.world == null) return element.label();
        return switch (element.id()) {
            case "watermark" -> "GrageVisuals  |  FPS " + client.getCurrentFps();
            case "coordinates" -> String.format("XYZ %.1f  %.1f  %.1f  |  BPS %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ(),
                    Math.sqrt(client.player.getVelocity().horizontalLengthSquared()) * 20.0);
            case "target" -> {
                if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                    yield target.getName().getString() + "  " + Math.ceil(target.getHealth()) + " HP";
                }
                yield "Target HUD  |  no target";
            }
            case "potion" -> "Potion effects  |  " + client.player.getStatusEffects().size();
            case "cooldowns" -> String.format("Attack cooldown  |  %.0f%%", client.player.getAttackCooldownProgress(0.0F) * 100.0F);
            case "armor" -> "Armor  |  " + client.player.getArmor();
            case "keystrokes" -> "W A S D  |  SPACE";
            case "inventory" -> {
                int occupied = 0;
                for (int slot = 0; slot < 36; slot++) if (!client.player.getInventory().getStack(slot).isEmpty()) occupied++;
                yield "Inventory  |  " + occupied + "/36 slots";
            }
            case "hotbar" -> client.player.getMainHandStack().getName().getString() + "  x" + client.player.getMainHandStack().getCount();
            case "modules" -> {
                int active = 0;
                for (var module : GrageVisualsClient.modules().all()) if (module.isEnabled()) active++;
                yield "Enabled modules  |  " + active;
            }
            case "friends" -> "Players nearby  |  " + Math.max(0, client.world.getPlayers().size() - 1);
            case "music" -> "Music visualizer  |  local-only";
            case "notifications" -> "Visual notifications  |  " + GrageVisualsClient.notifications().countActive();
            case "speed" -> String.format("Speed %.2f m/s", Math.sqrt(client.player.getVelocity().horizontalLengthSquared()) * 20.0);
            default -> element.label();
        };
    }
    public static void render(HudManager manager, DrawContext context, MinecraftClient client, boolean preview) {
        for (HudElement element : manager.elements()) {
            if (preview || moduleEnabled(element.id())) element.render(context, content(element, client), preview);
        }
    }
    private static boolean moduleEnabled(String elementId) {
        String moduleId = switch (elementId) {
            case "watermark", "coordinates" -> "watermark";
            case "target" -> "target_hud";
            case "potion" -> "potion_hud";
            case "cooldowns" -> "cooldown_hud";
            case "armor" -> "armor_hud";
            case "keystrokes" -> "keystrokes";
            case "inventory" -> "inventory_preview";
            case "hotbar" -> "item_counter";
            case "modules" -> "module_list";
            case "friends" -> "friend_list";
            case "music" -> "music_hud";
            case "notifications" -> "notifications";
            case "speed" -> "item_counter";
            default -> "";
        };
        var module = GrageVisualsClient.modules().get(moduleId);
        return module != null && module.isEnabled();
    }
}
