package com.grage.visuals.modules;

import com.grage.visuals.render.Render2D;
import com.grage.visuals.settings.SettingColor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class VisualEffectRenderer {
    private VisualEffectRenderer() {}

    public static void render(String id, SettingColor colorSetting, double intensity, double phase,
                              double eventAge, double hurtAge, String mode, DrawContext context, MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        if (client.currentScreen != null
                && !(id.equals("chat_animations") && client.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen)) return;
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();
        int color = colorSetting.get();
        int cx = w / 2, cy = h / 2;
        int alpha = (int) (Math.max(0.0, Math.min(1.0, intensity)) * 150.0);

        switch (id) {
            case "target_outline" -> {
                if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                    outline(context, cx - 28, cy - 25, 56, 50, color);
                    text(context, client, target.getName().getString(), cx - 24, cy + 30, color);
                }
            }
            case "hit_particles", "ambient_particles", "dust_motes", "svetoch", "wildlife" -> {
                if (!id.equals("hit_particles") || eventAge < 0.7) {
                    int count = id.equals("hit_particles") ? 16 : id.equals("wildlife") ? 8 : 20;
                    double age = id.equals("hit_particles") ? eventAge : phase;
                    for (int i = 0; i < count; i++) {
                        double angle = i * 2.399963229728653 + age * 5.0;
                        double radius = id.equals("hit_particles") ? age * 64.0 : 28.0 + Math.sin(age + i) * 24.0;
                        int x = (int) (cx + Math.cos(angle) * radius);
                        int y = (int) (cy + Math.sin(angle) * radius);
                        context.fill(x, y, x + 2, y + 2, withAlpha(color, id.equals("hit_particles") ? 230 : 130));
                    }
                }
            }
            case "hit_markers", "crosshair_hit_color" -> {
                boolean active = eventAge < 0.45 || client.crosshairTarget instanceof EntityHitResult;
                int useColor = active ? color : 0xFFF2F3F8;
                crosshair(context, cx, cy, 7, useColor);
            }
            case "kill_effects" -> {
                if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target
                        && target.getHealth() <= 0.0F) {
                    ring(context, cx, cy, 18 + (int) ((phase * 28) % 38), color);
                }
            }
            case "totem_pop" -> {
                if (client.player.getAbsorptionAmount() > 0) panel(context, client, "TOTEM", color, 8, h / 2 - 12);
            }
            case "damage_tilt" -> {
                if (hurtAge < 0.8) edgeTint(context, w, h, withAlpha(0xFFFF354B, (int) ((0.8 - hurtAge) * 90)));
            }
            case "sky_panorama", "sky_gradient", "world_ambience", "custom_fog", "fog_blur",
                    "biome_fog", "weather_tweaks", "color_grade" -> {
                int overlayAlpha = id.equals("sky_panorama") ? alpha / 3 : alpha / 5;
                if (id.equals("sky_gradient") || id.equals("custom_fog") || id.equals("biome_fog")) {
                    int fogAlpha = mode.equals("Biome") ? overlayAlpha / 2 : overlayAlpha;
                    context.fillGradient(0, 0, w, h, withAlpha(color, fogAlpha), withAlpha(color, 0));
                } else if (id.equals("color_grade") || id.equals("world_ambience")) {
                    context.fill(0, 0, w, h, withAlpha(color, Math.min(36, overlayAlpha)));
                } else if (id.equals("weather_tweaks")) {
                    for (int i = 0; i < 18; i++) {
                        int x = (int) ((i * 97L + (long) (phase * 70)) % Math.max(1, w));
                        int y = (int) ((i * 53L + (long) (phase * 180)) % Math.max(1, h));
                        context.fill(x, y, x + 1, y + 8, withAlpha(color, 100));
                    }
                } else {
                    context.fillGradient(0, 0, w, h / 3, withAlpha(color, overlayAlpha), withAlpha(color, 0));
                }
            }
            case "rainbow" -> {
                int hue = java.awt.Color.HSBtoRGB((float) ((phase * 0.08) % 1.0), 0.82f, 1.0f);
                context.fillGradient(0, 0, w, 3, withAlpha(hue, 220), withAlpha(color, 180));
            }
            case "aurora" -> {
                for (int row = 0; row < 7; row++) {
                    int y = 16 + row * 9 + (int) (Math.sin(phase + row * 0.7) * 5);
                    context.fill(0, y, w, y + 4, withAlpha(color, 18 + alpha / 8));
                }
            }
            case "dynamic_clouds" -> {
                for (int i = 0; i < 6; i++) {
                    int x = (int) ((i * 153L + (long) (phase * (8 + i))) % (w + 90)) - 45;
                    int y = 18 + i % 3 * 17;
                    Render2D.rounded(context, x, y, 65, 12, 6, withAlpha(color, 28));
                }
            }
            case "volumetric_fog", "god_rays", "bloom", "depth_of_field", "motion_blur" -> {
                if (FabricLoader.getInstance().isModLoaded("iris")) {
                    panel(context, client, id + " limited with Iris", 0xFFFFC969, 8, h - 24);
                    return;
                }
                // Render-pipeline post effects are approximated as throttled screen overlays to avoid framebuffer conflicts.
                if (id.equals("volumetric_fog")) edgeTint(context, w, h, withAlpha(color, Math.min(alpha / 5, 28)));
                else if (id.equals("god_rays") || id.equals("bloom")) {
                    int band = Math.max(2, w / 80);
                    for (int i = -4; i <= 4; i++) {
                        int x = cx + i * band + (int) (Math.sin(phase) * 3);
                        context.fill(x, 0, x + band, h, withAlpha(color, 8));
                    }
                } else if (id.equals("depth_of_field")) {
                    edgeTint(context, w, h, withAlpha(color, 12));
                } else {
                    int offset = (int) (Math.sin(phase * 2) * 2);
                    context.fill(cx - 36 + offset, cy - 1, cx + 36 + offset, cy + 1, withAlpha(color, 30));
                }
            }
            case "fullbright" -> context.fill(0, 0, w, h, withAlpha(0xFFFFFFFF, 12));
            case "floating_crystals" -> {
                for (int i = 0; i < 5; i++) {
                    int x = (int) (w * (0.18 + i * 0.16));
                    int y = (int) (h * 0.25 + Math.sin(phase + i) * 12);
                    diamond(context, x, y, 7 + i % 3, withAlpha(color, 100));
                }
            }
            case "hotbar_animations" -> {
                int selected = client.player.getInventory().getSelectedSlot();
                int x = cx - 91 + selected * 20;
                context.fill(x, h - 23, x + 20, h - 21, withAlpha(color, 210));
            }
            case "chat_animations" -> {
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen) {
                    context.fill(0, h - 42, w / 2, h - 40, withAlpha(color, 180));
                }
                case "music_hud" -> {
                    int baseY = h - 54;
                    for (int i = 0; i < 24; i++) {
                        int height = 3 + (int) (Math.abs(Math.sin(phase * 2.0 + i * 0.55)) * 18);
                        context.fill(14 + i * 4, baseY - height, 17 + i * 4, baseY, withAlpha(color, 150));
                    }
                }
            }
            case "tab_animations" -> {
                if (client.options.playerListKey.isPressed()) {
                    Render2D.rounded(context, cx - 36, 8, 72, 3, 2, withAlpha(color, 190));
                }
            }
            case "scoreboard_animations" -> context.fill(w - 3, 0, w, h / 3, withAlpha(color, 70));
            case "trails", "jump_rings" -> {
                if (id.equals("trails") && client.player.isSprinting() || id.equals("jump_rings") && !client.player.isOnGround()) {
                    ring(context, cx, h - 54, 18 + (int) ((phase * 24) % 35), withAlpha(color, 130));
                }
            }
            case "halo_wings" -> {
                if (client.player != null && !client.player.isInvisible()) {
                    Render2D.rounded(context, cx - 28, cy + 48, 56, 3, 2, withAlpha(color, 130));
                }
            }
            case "glass_hands" -> {
                context.fillGradient(0, h - 90, 34, h, withAlpha(color, 28), 0x00000000);
                context.fillGradient(w - 34, h - 90, w, h, withAlpha(color, 28), 0x00000000);
            }
            case "smooth_camera" -> {
                if (client.player != null) context.fill(cx - 1, cy - 1, cx + 1, cy + 1, withAlpha(color, 120));
            }
            case "block_particles", "footstep_dust" -> {
                if (id.equals("footstep_dust") && client.player.isOnGround() && client.player.getVelocity().horizontalLengthSquared() > 0.01
                        || id.equals("block_particles") && client.options.attackKey.isPressed()) {
                    for (int i = 0; i < 10; i++) {
                        int x = cx - 18 + (int) ((phase * 31 + i * 11) % 36);
                        int y = h - 45 - (int) ((phase * 27 + i * 7) % 24);
                        context.fill(x, y, x + 2, y + 2, withAlpha(color, 120));
                    }
                }
            }
            case "dropped_item_glow" -> {
                if (client.crosshairTarget instanceof EntityHitResult hit
                        && hit.getEntity() instanceof net.minecraft.entity.ItemEntity) outline(context, cx - 16, cy - 16, 32, 32, color);
            }
            default -> { }
        }
    }

    private static void crosshair(DrawContext ctx, int x, int y, int size, int color) {
        ctx.fill(x - size, y, x - 2, y + 1, color);
        ctx.fill(x + 2, y, x + size, y + 1, color);
        ctx.fill(x, y - size, x + 1, y - 2, color);
        ctx.fill(x, y + 2, x + 1, y + size, color);
    }

    private static void ring(DrawContext ctx, int x, int y, int radius, int color) {
        for (int i = 0; i < 40; i++) {
            double angle = i * Math.PI / 20.0;
            int px = x + (int) (Math.cos(angle) * radius);
            int py = y + (int) (Math.sin(angle) * radius);
            ctx.fill(px, py, px + 2, py + 2, color);
        }
    }

    private static void outline(DrawContext ctx, int x, int y, int width, int height, int color) {
        int c = color;
        ctx.fill(x, y, x + 12, y + 2, c);
        ctx.fill(x, y, x + 2, y + 12, c);
        ctx.fill(x + width - 12, y, x + width, y + 2, c);
        ctx.fill(x + width - 2, y, x + width, y + 12, c);
        ctx.fill(x, y + height - 2, x + 12, y + height, c);
        ctx.fill(x, y + height - 12, x + 2, y + height, c);
        ctx.fill(x + width - 12, y + height - 2, x + width, y + height, c);
        ctx.fill(x + width - 2, y + height - 12, x + width, y + height, c);
    }

    private static void edgeTint(DrawContext ctx, int width, int height, int color) {
        ctx.fill(0, 0, width, 8, color);
        ctx.fill(0, height - 8, width, height, color);
        ctx.fill(0, 8, 8, height - 8, color);
        ctx.fill(width - 8, 8, width, height - 8, color);
    }

    private static void diamond(DrawContext ctx, int x, int y, int size, int color) {
        for (int row = 0; row < size * 2; row++) {
            int span = row < size ? row + 1 : size * 2 - row - 1;
            ctx.fill(x - span, y - size + row, x + span + 1, y - size + row + 1, color);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static void text(DrawContext context, MinecraftClient client, String text, int x, int y, int color) {
        context.drawText(client.textRenderer, text, x, y, color, false);
    }

    private static void panel(DrawContext context, MinecraftClient client, String label, int color, int x, int y) {
        int width = client.textRenderer.getWidth(label) + 10;
        Render2D.rounded(context, x, y, width, 18, 5, 0xCC111722);
        text(context, client, label, x + 5, y + 5, color);
    }
}
