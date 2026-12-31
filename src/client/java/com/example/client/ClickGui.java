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
    private static final String[][] MODS =
        {{}, {"AutoSprint"}, {"Fullbright"}, {}, {"FPS", "XYZ"}};

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));
    }

    private int w() { return Math.min(90, (width - 30) / 5); }
    private int left(int c) {
        return (width - (w() * 5 + 16)) / 2 + c * (w() + 4);
    }

    private boolean isOn(String m) {
        return switch (m) {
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

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x60000000);

        var info = minecraft.getConnection() == null ? null
            : minecraft.getConnection()
                .getPlayerInfo(minecraft.player.getUUID());
        String bar = minecraft.getUser().getName()
            + " | " + minecraft.getFps() + " FPS | "
            + (info == null ? 0 : info.getLatency()) + " ms | "
            + java.time.LocalTime.now().toString().substring(0, 5);
        int bw = font.width(bar) + 16;
        box(g, (width - bw) / 2, 8, bw, 16, 0xE0141420);
        g.drawCenteredString(font, bar, width / 2, 12, 0xFFB99AFF);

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
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        for (int c = 0; c < CATS.length; c++) {
            for (int i = 0; i < MODS[c].length; i++) {
                int y = 66 + i * 18;
                if (e.x() >= left(c) && e.x() < left(c) + w()
                        && e.y() >= y && e.y() < y + 16) {
                    toggle(MODS[c][i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(e, twice);
    }

    private void toggle(String m) {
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
        if (bright) mc.player.addEffect(new MobEffectInstance(
            MobEffects.NIGHT_VISION, 400, 0, false, false));
        if (sprint) mc.options.keySprint.setDown(true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
