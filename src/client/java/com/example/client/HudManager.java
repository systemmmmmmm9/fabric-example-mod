
package com.example.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class HudManager {

    private static final int PURPLE = 0xFF9875FF;
    private static final int BACKGROUND = 0xE8171722;
    private static final int WHITE = 0xFFF0EFF8;
    private static final int MUTED = 0xFFAAA7BC;

    public static boolean watermark = true;
    public static boolean fps = true;
    public static boolean coordinates = true;
    public static boolean targetHud = true;

    private HudManager() {
    }

    public static void register() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("modid", "shipuchka_hud"),
            (graphics, delta) -> render(
                graphics,
                Minecraft.getInstance()
            )
        );
    }

    private static void render(
        GuiGraphics g,
        Minecraft mc
    ) {
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        if (watermark) {
            drawWatermark(g, mc, 7, 7);
        }

        if (fps) {
            drawFps(g, mc, 7, 34);
        }

        if (coordinates) {
            drawCoordinates(g, mc, 7, 55);
        }

        if (targetHud) {
            drawTarget(g, mc, 7, 82);
        }
    }

    private static void drawWatermark(
        GuiGraphics g,
        Minecraft mc,
        int x,
        int y
    ) {
        String name = "SHIPUCHKA";
        String version = "1.0";

        int w = mc.font.width(name)
            + mc.font.width(version) + 43;

        g.fill(x, y, x + w, y + 23, BACKGROUND);
        g.fill(x, y, x + 2, y + 23, PURPLE);

        g.fill(
            x + 9, y + 7,
            x + 17, y + 15,
            PURPLE
        );

        g.drawString(
            mc.font, name,
            x + 23, y + 8,
            WHITE, false
        );

        int separator = x + 23 + mc.font.width(name) + 8;

        g.fill(
            separator, y + 5,
            separator + 1, y + 18,
            0xFF514B65
        );

        g.drawString(
            mc.font, version,
            separator + 8, y + 8,
            MUTED, false
        );
    }

    private static void drawFps(
        GuiGraphics g,
        Minecraft mc,
        int x,
        int y
    ) {
        String text = "FPS  " + mc.getFps();

        drawPanel(g, mc, text, x, y, PURPLE);
    }

    private static void drawCoordinates(
        GuiGraphics g,
        Minecraft mc,
        int x,
        int y
    ) {
        String text = "XYZ  "
            + mc.player.getBlockX() + "  "
            + mc.player.getBlockY() + "  "
            + mc.player.getBlockZ();

        drawPanel(g, mc, text, x, y, PURPLE);
    }

    private static void drawTarget(
        GuiGraphics g,
        Minecraft mc,
        int x,
        int y
    ) {
        if (!(mc.hitResult instanceof EntityHitResult hit)) {
            return;
        }

        if (!(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }

        if (!target.isAlive()) {
            return;
        }

        int w = 155;
        int h = 48;

        g.fill(x, y, x + w, y + h, BACKGROUND);
        g.fill(x, y, x + 2, y + h, PURPLE);

        String name = target.getDisplayName().getString();

        if (name.length() > 18) {
            name = name.substring(0, 18);
        }

        g.drawString(
            mc.font, name,
            x + 9, y + 7,
            WHITE, false
        );

        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();

        float progress = maxHealth <= 0
            ? 0
            : Math.max(0, Math.min(1, health / maxHealth));

        String healthText = String.format(
            "%.1f / %.1f",
            health, maxHealth
        );

        g.drawString(
            mc.font, healthText,
            x + 9, y + 20,
            MUTED, false
        );

        int barX = x + 9;
        int barY = y + 35;
        int barW = 137;

        g.fill(
            barX, barY,
            barX + barW, barY + 5,
            0xFF393945
        );

        g.fill(
            barX, barY,
            barX + (int)(barW * progress),
            barY + 5,
            PURPLE
        );
    }

    private static void drawPanel(
        GuiGraphics g,
        Minecraft mc,
        String text,
        int x,
        int y,
        int accent
    ) {
        int w = mc.font.width(text) + 18;

        g.fill(
            x, y,
            x + w, y + 19,
            BACKGROUND
        );

        g.fill(
            x, y,
            x + 2, y + 19,
            accent
        );

        g.drawString(
            mc.font,
            text,
            x + 9,
            y + 6,
            WHITE,
            false
        );
    }
}
