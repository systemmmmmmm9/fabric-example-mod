package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    public static boolean title = true;
    public static boolean coords = true;

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 75;
        addRenderableWidget(Button.builder(label("FPS", title), b -> {
            title = !title;
            b.setMessage(label("FPS", title));
        }).bounds(x, 60, 150, 20).build());
        addRenderableWidget(Button.builder(label("XYZ", coords), b -> {
            coords = !coords;
            b.setMessage(label("XYZ", coords));
        }).bounds(x, 84, 150, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Shipuchka Client",
            width / 2, 40, 0xFF35D0FF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
