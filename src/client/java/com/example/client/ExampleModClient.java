
package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public class ExampleModClient implements ClientModInitializer {

    private static final int PURPLE = 0xFF9875FF;
    private static final int BACKGROUND = 0xE8171722;
    private static final int WHITE = 0xFFF0EFF8;
    private static final int MUTED = 0xFFAAA7BC;

    @Override
    public void onInitializeClient() {

        // Initialize existing systems
        Binds.init();
        Config.init();

        // Right Shift opens ClickGui
        KeyMapping menuKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.modid.menu",
                344,
                KeyMapping.Category.MISC
            )
        );

        // Client tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.setScreen(new ClickGui());
            }

            ClickGui.tick(client);
        });

        // HUD registration
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("modid", "hud"),
            (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();

                if (mc.player == null || mc.options.hideGui) {
                    return;
                }

                if (ClickGui.title) {
                    drawWatermark(graphics, mc);
                }

                if (ClickGui.coords) {
                    drawCoordinates(graphics, mc);
                }
            }
        );
    }

    private static void drawWatermark(
        GuiGraphics g,
        Minecraft mc
    ) {
        String name = "SHIPUCHKA";
        String fps = mc.getFps() + " FPS";

        int x = 7;
        int y = 7;

        int nameWidth = mc.font.width(name);
        int fpsWidth = mc.font.width(fps);
        int width = nameWidth + fpsWidth + 39;

        // Background
        g.fill(
            x, y,
            x + width, y + 23,
            BACKGROUND
        );

        // Purple accent
        g.fill(
            x, y,
            x + 2, y + 23,
            PURPLE
        );

        // Logo mark
        g.fill(
            x + 9, y + 7,
            x + 17, y + 15,
            PURPLE
        );

        // Client name
        g.drawString(
            mc.font,
            name,
            x + 23,
            y + 8,
            WHITE,
            false
        );

        // Separator
        int separatorX = x + 23 + nameWidth + 8;

        g.fill(
            separatorX,
            y + 5,
            separatorX + 1,
            y + 18,
            0xFF514B65
        );

        // FPS
        g.drawString(
            mc.font,
            fps,
            separatorX + 8,
            y + 8,
            MUTED,
            false
        );

        // Bottom accent
        g.fill(
            x + 2,
            y + 22,
            x + width,
            y + 23,
            0xFF514078
        );
    }

    private static void drawCoordinates(
        GuiGraphics g,
        Minecraft mc
    ) {
        String text =
            "XYZ  " +
            mc.player.getBlockX() + "  " +
            mc.player.getBlockY() + "  " +
            mc.player.getBlockZ();

        int x = 7;
        int y = 35;
        int width = mc.font.width(text) + 18;

        g.fill(
            x, y,
            x + width, y + 20,
            BACKGROUND
        );

        g.fill(
            x, y,
            x + 2, y + 20,
            PURPLE
        );

        g.drawString(
            mc.font,
            text,
            x + 9,
            y + 7,
            WHITE,
            false
        );
    }
}
