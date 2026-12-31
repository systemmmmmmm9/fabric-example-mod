
package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class ClickGui extends Screen {

    public static boolean title = true;
    public static boolean coords = true;
    public static boolean bright = false;
    public static boolean sprint = false;

    private static final int PURPLE = 0xFF9875FF;
    private static final int BACKGROUND = 0xF011111A;
    private static final int PANEL = 0xFF191923;
    private static final int PANEL_LIGHT = 0xFF222230;
    private static final int WHITE = 0xFFF0EFF8;
    private static final int MUTED = 0xFF858397;

    private static final String[] CATEGORIES = {
        "Combat", "Movement", "Render", "HUD"
    };

    private static final String[][] MODULES = {
        {"AimAssist", "TriggerBot"},
        {"AutoSprint"},
        {"Fullbright"},
        {"FPS", "XYZ"}
    };

    private int category = 0;
    private String selected = "AimAssist";

    private boolean draggingSlider = false;
    private String sliderName = "";

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));
    }

    private int left() {
        return (width - 500) / 2;
    }

    private int top() {
        return (height - 300) / 2;
    }

    private boolean enabled(String name) {
        return switch (name) {
            case "AimAssist" -> AimAssist.enabled;
            case "TriggerBot" -> TriggerBot.enabled;
            case "AutoSprint" -> sprint;
            case "Fullbright" -> bright;
            case "FPS" -> title;
            case "XYZ" -> coords;
            default -> false;
        };
    }

    private void toggle(String name) {
        switch (name) {
            case "AimAssist" ->
                AimAssist.enabled = !AimAssist.enabled;

            case "TriggerBot" ->
                TriggerBot.enabled = !TriggerBot.enabled;

            case "AutoSprint" -> {
                sprint = !sprint;
                if (!sprint && minecraft.player != null) {
                    minecraft.options.keySprint.setDown(false);
                }
            }

            case "Fullbright" -> {
                bright = !bright;
                if (!bright && minecraft.player != null) {
                    minecraft.player.removeEffect(
                        MobEffects.NIGHT_VISION
                    );
                }
            }

            case "FPS" -> title = !title;
            case "XYZ" -> coords = !coords;
        }
    }

    private void drawPanel(
        GuiGraphics g, int x, int y, int w, int h
    ) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 2, PURPLE);
    }

    private void drawText(
        GuiGraphics g, String text, int x, int y, int color
    ) {
        g.drawString(font, text, x, y, color, false);
    }

    private void drawSwitch(
        GuiGraphics g, int x, int y, boolean on
    ) {
        int color = on ? PURPLE : 0xFF41414E;

        g.fill(x, y, x + 27, y + 13, color);

        int circleX = on ? x + 16 : x + 3;
        g.fill(
            circleX, y + 2,
            circleX + 9, y + 11,
            0xFFFFFFFF
        );
    }

    private void drawModule(
        GuiGraphics g, String name, int x, int y, int w
    ) {
        boolean on = enabled(name);
        boolean active = name.equals(selected);

        g.fill(
            x, y, x + w, y + 31,
            active ? 0xFF30283F : PANEL_LIGHT
        );

        if (active) {
            g.fill(x, y, x + 2, y + 31, PURPLE);
        }

        drawText(
            g, name, x + 10, y + 11,
            on ? WHITE : MUTED
        );

        drawSwitch(g, x + w - 39, y + 9, on);
    }

    private void drawSlider(
        GuiGraphics g,
        String name,
        String label,
        float value,
        float min,
        float max,
        int x,
        int y
    ) {
        drawText(g, label, x, y, WHITE);

        String number = String.format("%.1f", value);
        int numberWidth = font.width(number);

        drawText(
            g, number,
            x + 155 - numberWidth, y,
            PURPLE
        );

        int barY = y + 19;
        int barWidth = 155;

        g.fill(
            x, barY,
            x + barWidth, barY + 4,
            0xFF393945
        );

        float progress = (value - min) / (max - min);
        int fillWidth = (int)(barWidth * progress);

        g.fill(
            x, barY,
            x + fillWidth, barY + 4,
            PURPLE
        );

        g.fill(
            x + fillWidth - 3, barY - 3,
            x + fillWidth + 3, barY + 7,
            WHITE
        );
    }

    private void drawSettings(GuiGraphics g, int x, int y) {
        drawPanel(g, x, y, 190, 250);

        drawText(g, "MODULE SETTINGS", x + 13, y + 14, PURPLE);

        g.fill(
            x + 12, y + 34,
            x + 178, y + 35,
            0xFF373743
        );

        if (selected == null) {
            drawText(
                g, "Select a module",
                x + 13, y + 60, MUTED
            );
            return;
        }

        drawText(g, selected, x + 13, y + 49, WHITE);

        if (selected.equals("AimAssist")) {
            drawSlider(
                g, "speed", "Speed",
                AimAssist.speed, 5, 100,
                x + 13, y + 82
            );

            drawSlider(
                g, "range", "Range",
                AimAssist.range, 3, 6,
                x + 13, y + 127
            );

            drawSlider(
                g, "fov", "FOV",
                AimAssist.fov, 30, 360,
                x + 13, y + 172
            );

            drawText(
                g,
                "Target: " + (AimAssist.head ? "Head" : "Body"),
                x + 13, y + 221, WHITE
            );
        }

        if (selected.equals("TriggerBot")) {
            drawSlider(
                g, "charge", "Charge %",
                TriggerBot.charge, 50, 100,
                x + 13, y + 82
            );

            drawSlider(
                g, "range", "Range",
                TriggerBot.range, 1, 3,
                x + 13, y + 127
            );

            drawText(
                g,
                "Critical hits: " +
                    (TriggerBot.crits ? "ON" : "OFF"),
                x + 13, y + 184, WHITE
            );

            drawText(
                g,
                "Targets: " +
                    (TriggerBot.mobs ? "All" : "Players"),
                x + 13, y + 211, WHITE
            );
        }

        if (selected.equals("AutoSprint")) {
            drawText(
                g, "Automatically sprint",
                x + 13, y + 85, MUTED
            );
        }

        if (selected.equals("Fullbright")) {
            drawText(
                g, "Night vision effect",
                x + 13, y + 85, MUTED
            );
        }

        if (selected.equals("FPS")) {
            drawText(
                g, "Show FPS on HUD",
                x + 13, y + 85, MUTED
            );
        }

        if (selected.equals("XYZ")) {
            drawText(
                g, "Show player coordinates",
                x + 13, y + 85, MUTED
            );
        }
    }

    @Override
    public void render(
        GuiGraphics g,
        int mouseX,
        int mouseY,
        float delta
    ) {
        g.fill(0, 0, width, height, 0x99000000);

        int x = left();
        int y = top();

        // Main window
        g.fill(
            x, y, x + 500, y + 300,
            BACKGROUND
        );

        g.fill(
            x, y, x + 500, y + 3,
            PURPLE
        );

        // Header
        drawText(
            g, "SHIPUCHKA",
            x + 17, y + 16, PURPLE
        );

        drawText(
            g, "CLIENT",
            x + 105, y + 16, WHITE
        );

        drawText(
            g, "1.21.11",
            x + 435, y + 16, MUTED
        );

        g.fill(
            x + 12, y + 39,
            x + 488, y + 40,
            0xFF343440
        );

        // Category panel
        drawPanel(g, x + 12, y + 51, 112, 235);

        drawText(
            g, "CATEGORIES",
            x + 22, y + 63, MUTED
        );

        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = y + 87 + i * 42;

            boolean active = category == i;

            if (active) {
                g.fill(
                    x + 17, cy - 5,
                    x + 119, cy + 25,
                    0xFF30283F
                );

                g.fill(
                    x + 17, cy - 5,
                    x + 19, cy + 25,
                    PURPLE
                );
            }

            drawText(
                g, CATEGORIES[i],
                x + 27, cy + 5,
                active ? WHITE : MUTED
            );
        }

        // Module panel
        drawPanel(g, x + 134, y + 51, 160, 235);

        drawText(
            g, "MODULES",
            x + 146, y + 63, PURPLE
        );

        String[] modules = MODULES[category];

        for (int i = 0; i < modules.length; i++) {
            drawModule(
                g,
                modules[i],
                x + 142,
                y + 83 + i * 39,
                144
            );
        }

        // Settings
        drawSettings(g, x + 304, y + 51);

        // Footer
        drawText(
            g, "RIGHT SHIFT  |  CLOSE MENU",
            x + 17, y + 289, MUTED
        );

        drawText(
            g, "SHIPUCHKA CLIENT",
            x + 380, y + 289, PURPLE
        );

        super.render(g, mouseX, mouseY, delta);
    }

    private void updateSlider(double mouseX) {
        int x = left() + 317;
        float p = (float)Math.max(
            0, Math.min(1, (mouseX - x) / 155.0)
        );

        if (selected.equals("AimAssist")) {
            switch (sliderName) {
                case "speed" ->
                    AimAssist.speed = 5 + 95 * p;
                case "range" ->
                    AimAssist.range = 3 + 3 * p;
                case "fov" ->
                    AimAssist.fov = 30 + 330 * p;
            }
        }

        if (selected.equals("TriggerBot")) {
            switch (sliderName) {
                case "charge" ->
                    TriggerBot.charge = 50 + 50 * p;
                case "range" ->
                    TriggerBot.range = 1 + 2 * p;
            }
        }
    }

    @Override
    public boolean mouseClicked(
        MouseButtonEvent event,
        boolean doubleClick
    ) {
        double mx = event.x();
        double my = event.y();

        int x = left();
        int y = top();

        // Category selection
        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = y + 87 + i * 42;

            if (mx >= x + 17 && mx <= x + 119
                && my >= cy - 5 && my <= cy + 25) {
                category = i;
                selected = null;
                return true;
            }
        }

        // Module selection and toggle
        String[] modules = MODULES[category];

        for (int i = 0; i < modules.length; i++) {
            int mx1 = x + 142;
            int my1 = y + 83 + i * 39;

            if (mx >= mx1 && mx <= mx1 + 144
                && my >= my1 && my <= my1 + 31) {

                String name = modules[i];

                if (event.button() == 1) {
                    selected = name;
                } else if (event.button() == 0) {
                    toggle(name);
                    selected = name;
                }

                return true;
            }
        }

        // Settings panel
        if (mx >= x + 304 && mx <= x + 494
            && selected != null && event.button() == 0) {

            int settingsY = y + 51;

            if (selected.equals("AimAssist")) {
                if (my >= settingsY + 96
                    && my <= settingsY + 112) {
                    sliderName = "speed";
                    updateSlider(mx);
                    return true;
                }

                if (my >= settingsY + 141
                    && my <= settingsY + 157) {
                    sliderName = "range";
                    updateSlider(mx);
                    return true;
                }

                if (my >= settingsY + 186
                    && my <= settingsY + 202) {
                    sliderName = "fov";
                    updateSlider(mx);
                    return true;
                }

                if (my >= settingsY + 210
                    && my <= settingsY + 239) {
                    AimAssist.head = !AimAssist.head;
                    return true;
                }
            }

            if (selected.equals("TriggerBot")) {
                if (my >= settingsY + 96
                    && my <= settingsY + 112) {
                    sliderName = "charge";
                    updateSlider(mx);
                    return true;
                }

                if (my >= settingsY + 141
                    && my <= settingsY + 157) {
                    sliderName = "range";
                    updateSlider(mx);
                    return true;
                }

                if (my >= settingsY + 174
                    && my <= settingsY + 202) {
                    TriggerBot.crits = !TriggerBot.crits;
                    return true;
                }

                if (my >= settingsY + 202
                    && my <= settingsY + 232) {
                    TriggerBot.mobs = !TriggerBot.mobs;
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;

        AimAssist.tick(mc);
        TriggerBot.tick(mc);

        if (bright) {
            mc.player.addEffect(
                new MobEffectInstance(
                    MobEffects.NIGHT_VISION,
                    400, 0, false, false
                )
            );
        } else {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }

        if (sprint) {
            mc.options.keySprint.setDown(true);
        }
    }
}
