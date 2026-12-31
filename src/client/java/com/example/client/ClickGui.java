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

    private static final String[] CATS =
        {"Combat", "Movement", "Render", "Player", "Misc"};
    private static final String[][] MODS = {{"AimAssist", "TriggerBot"},
        {"AutoSprint"}, {"Fullbright"}, {}, {"FPS", "XYZ"}};

    private String open = null;

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));
    }

    private int w() { return Math.min(90, (width - 30) / 5); }
    private int left(int c) {
        return (width - (w() * 5 + 16)) / 2 + c * (w() + 4);
    }

    private boolean isOn(String m) {
        return switch (m) {
            case "AimAssist" -> AimAssist.enabled;
            case "TriggerBot" -> TriggerBot.enabled;
            case "AutoSprint" -> sprint;
            case "Fullbright" -> bright;
            case "FPS" -> title;
            default -> coords;
        };
    }

    private void box(GuiGraphics g, int x, int y, int bw, int h, int col) {
        g.fill(x + 2, y, x + bw - 2, y + 1, col);
        g.fill(x + 1, y + 1, x + bw - 1, y + 2, col);
        g.fill(x, y + 2, x + bw, y + h - 2, col);
        g.fill(x + 1, y + h - 2, x + bw - 1, y + h - 1, col);
        g.fill(x + 2, y + h - 1, x + bw - 2, y + h, col);
    }

    private void slider(GuiGraphics g, int y, String name,
            float val, float min, float max) {
        int x = width / 2 - 74;
        String num = String.format("%.1f", val);
        g.drawString(font, name + ": " + num, x, y, 0xFFFFFFFF);
        g.fill(x, y + 12, x + 148, y + 15, 0xFF33333F);
        g.fill(x, y + 12, x + (int) (148 * (val - min) / (max - min)),
            y + 15, 0xFF7F5CFF);
    }

    private void line(GuiGraphics g, int y, String text) {
        g.drawCenteredString(font, text, width / 2, y, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
        String bar = minecraft.getUser().getName()
            + " | " + minecraft.getFps() + " FPS";
        int bw = font.width(bar) + 16;
        box(g, (width - bw) / 2, 8, bw, 16, 0xE0141420);
        g.drawCenteredString(font, bar, width / 2, 12, 0xFFB99AFF);

        if (open != null) {
            box(g, width / 2 - 80, 40, 160, 130, 0xF0141420);
            line(g, 47, open);
            if (open.equals("AimAssist")) {
                slider(g, 62, "Speed", AimAssist.speed, 5, 100);
                slider(g, 84, "Range", AimAssist.range, 3, 6);
                slider(g, 106, "FOV", AimAssist.fov, 30, 360);
                line(g, 132, "Target: " + (AimAssist.head ? "Head" : "Body"));
            } else {
                slider(g, 62, "Charge %", TriggerBot.charge, 50, 100);
                slider(g, 84, "Range", TriggerBot.range, 1, 3);
                line(g, 112, "Crits only: "
                    + (TriggerBot.crits ? "ON" : "OFF"));
                line(g, 132, "Targets: "
                    + (TriggerBot.mobs ? "All" : "Players"));
            }
            line(g, 154, "< Back");
            return;
        }

        for (int c = 0; c < CATS.length; c++) {
            int x = left(c);
            box(g, x, 40, w(), 130, 0xE0141420);
            g.drawString(font, CATS[c], x + 6, 47, 0xFFFFFFFF);
            g.fill(x + 6, 59, x + w() - 6, 60, 0xFF7F5CFF);

            for (int i = 0; i < MODS[c].length; i++) {
                int y = 66 + i * 18;
                boolean on = isOn(MODS[c][i]);
                if (on) box(g, x + 3, y, w() - 6, 16, 0x807F5CFF);
                g.drawString(font, MODS[c][i], x + 7, y + 4,
                    on ? 0xFFFFFFFF : 0xFF80808F);
                if (c == 0) g.drawString(font, "+",
                    x + w() - 11, y + 4, 0xFFB99AFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        double mx = e.x(), my = e.y();
        if (open != null) {
            float p = (float) Math.max(0, Math.min(1,
                (mx - (width / 2 - 74)) / 148));
            if (e.button() == 1 || my >= 150) open = null;
            else if (open.equals("AimAssist")) {
                if (my >= 62 && my < 80) AimAssist.speed = 5 + 95 * p;
                else if (my >= 84 && my < 102) AimAssist.range = 3 + 3 * p;
                else if (my >= 106 && my < 124) AimAssist.fov = 30 + 330 * p;
                else if (my >= 128 && my < 144)
                    AimAssist.head = !AimAssist.head;
            } else {
                if (my >= 62 && my < 80) TriggerBot.charge = 50 + 50 * p;
                else if (my >= 84 && my < 102) TriggerBot.range = 1 + 2 * p;
                else if (my >= 108 && my < 124)
                    TriggerBot.crits = !TriggerBot.crits;
                else if (my >= 128 && my < 144)
                    TriggerBot.mobs = !TriggerBot.mobs;
            }
            return true;
        }
        for (int c = 0; c < CATS.length; c++) {
            for (int i = 0; i < MODS[c].length; i++) {
                int y = 66 + i * 18;
                if (mx >= left(c) && mx < left(c) + w()
                        && my >= y && my < y + 16) {
                    if (c == 0 && (e.button() == 1
                            || mx >= left(c) + w() - 16)) open = MODS[c][i];
                    else if (e.button() == 0) toggle(MODS[c][i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(e, twice);
    }

    private void toggle(String m) {
        if (m.equals("AimAssist")) AimAssist.enabled = !AimAssist.enabled;
        if (m.equals("TriggerBot")) TriggerBot.enabled = !TriggerBot.enabled;
        if (m.equals("FPS")) title = !title;
        if (m.equals("XYZ")) coords = !coords;
        if (m.equals("Fullbright")) {
            bright = !bright;
            if (!bright) minecraft.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        if (m.equals("AutoSprint")) {
            sprint = !sprint;
            if (!sprint) minecraft.options.keySprint.setDown(false);
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;
        AimAssist.tick(mc);
        TriggerBot.tick(mc);
        if (bright) mc.player.addEffect(new MobEffectInstance(
            MobEffects.NIGHT_VISION, 400, 0, false, false));
        if (sprint) mc.options.keySprint.setDown(true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
