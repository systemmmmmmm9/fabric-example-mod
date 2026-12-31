package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("modid", "hud"),
            (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui) return;
                panel(graphics, mc, "Aurora | " + mc.getFps() + " FPS", 5);
                panel(graphics, mc, "XYZ " + mc.player.getBlockX()
                    + " " + mc.player.getBlockY()
                    + " " + mc.player.getBlockZ(), 24);
            });
    }

    private static void panel(GuiGraphics g, Minecraft mc, String text, int y) {
        int w = mc.font.width(text) + 14;
        g.fill(5, y, 5 + w, y + 16, 0xC0101018);
        g.fillGradient(5, y, 7, y + 16, 0xFF7F5CFF, 0xFF35D0FF);
        g.drawString(mc.font, text, 13, y + 4, 0xFFFFFFFF);
    }
}
