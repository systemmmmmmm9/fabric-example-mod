
package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashMap;
import java.util.Map;

public class ClickGui extends Screen {

    public static boolean title = true;
    public static boolean coords = true;
    public static boolean bright = false;
    public static boolean sprint = false;

    private static final String[][] MODULES = {
        {"Space Time", "Target Preview", "Rotation"},
        {"Air Strafe", "Auto Dodge", "Elytra Target",
         "Fast Break", "Fly", "Free Camera", "No Jump Delay"},
        {"Fullbright", "ESP", "Tracers", "Name Tags",
         "China Hat", "HUD"},
        {"Auto Eat", "Auto Respawn", "Auto Accept",
         "Auto Fish", "Crystal Timer"},
        {"Auto Buy", "Auto Duel", "Auto Walk",
         "Base Checker", "Chat Helper"}
    };

    private static final String[] CATEGORIES = {
        "Combat", "Movement", "Render", "Player", "Misc"
    };

    private final Map<String, Boolean> states = new HashMap<>();

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));

        for (String[] category : MODULES) {
            for (String module : category) {
                states.put(module, false);
            }
        }

        states.put("Fullbright", bright);
        states.put("Auto Walk", sprint);
        states.put("HUD", title);
    }

    private int panelWidth() {
        return Math.min(180, (width - 50) / 5);
    }

    private int panelLeft(int index) {
        int w = panelWidth();
        int gap = 8;
        int total = w * 5 + gap * 4;
        return (width - total) / 2 + index * (w + gap);
    }

    @Override
    public void render(
            GuiGraphics g, int mouseX,
            int mouseY, float delta) {

        g.fill(0, 0, width, height, 0x66000000);

        g.drawCenteredString(
            font, "SHIPUCHKA CLIENT",
            width / 2, 20, 0xFFB99AFF
        );

        int top = 48;
        int bottom = height - 35;

        for (int i = 0; i < CATEGORIES.length; i++) {
            int x = panelLeft(i);
            int w = panelWidth();

            g.fill(x, top, x + w, bottom, 0xD9121824);
            g.fill(x, top, x + w, top + 2, 0xFF9875FF);

            g.drawString(
                font, CATEGORIES[i],
                x + 10, top + 12, 0xFFFFFFFF
            );

            String[] modules = MODULES[i];

            for (int j = 0; j < modules.length; j++) {
                int y = top + 38 + j * 25;
                String name = modules[j];

                boolean enabled =
                    states.getOrDefault(name, false);

                int color = enabled
                    ? 0xFFB99AFF
                    : 0xFFD0D5DF;

                if (mouseX >= x && mouseX <= x + w
                        && mouseY >= y - 5
                        && mouseY <= y + 15) {
                    g.fill(
                        x + 5, y - 6, x + w - 5,
                        y + 15, 0x553F4960
                    );
                }

                g.drawString(font, name, x + 10, y, color);

                String mark = enabled ? "ON" : "OFF";

                int markColor = enabled
                    ? 0xFFB99AFF
                    : 0xFF777F90;

                g.drawString(
                    font, mark,
                    x + w - font.width(mark) - 10,
                    y, markColor
                );
            }
        }

        g.drawCenteredString(
            font, "ShipuchkaClient | Fabric 1.21.11",
            width / 2, height - 20, 0xFF999EAE
        );

        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event,
            boolean doubleClick) {

        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (button != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        int top = 48;

        for (int i = 0; i < MODULES.length; i++) {
            int x = panelLeft(i);
            int w = panelWidth();

            for (int j = 0; j < MODULES[i].length; j++) {
                int y = top + 38 + j * 25;

                if (mouseX >= x && mouseX <= x + w
                        && mouseY >= y - 6
                        && mouseY <= y + 15) {

                    String name = MODULES[i][j];

                    boolean value =
                        !states.getOrDefault(name, false);

                    states.put(name, value);

                    if (name.equals("Fullbright")) {
                        bright = value;
                    }

                    if (name.equals("Auto Walk")) {
                        sprint = value;
                    }

                    if (name.equals("HUD")) {
                        title = value;
                    }

                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;

        if (bright) {
            mc.player.addEffect(new MobEffectInstance(
                MobEffects.NIGHT_VISION,
                400, 0, false, false
            ));
        } else {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }

        if (sprint) {
            mc.options.keySprint.setDown(true);
        } else {
            mc.options.keySprint.setDown(false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
