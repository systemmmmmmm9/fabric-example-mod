package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class ClickGui extends Screen {
    public static boolean title = true;
    public static boolean coords = true;
    public static boolean bright = false;
    public static boolean sprint = false;

    public ClickGui() {
        super(Component.literal("Shipuchka Client"));
    }

    @Override
    protected void init() {
        add("FPS", 40, title, () -> title = !title);
        add("XYZ", 64, coords, () -> coords = !coords);
        add("Fullbright", 88, bright, () -> {
            bright = !bright;
            if (!bright && minecraft.player != null)
                minecraft.player.removeEffect(MobEffects.NIGHT_VISION);
            return bright;
        });
        add("AutoSprint", 112, sprint, () -> {
            sprint = !sprint;
            if (!sprint) minecraft.options.keySprint.setDown(false);
            return sprint;
        });
    }

    private void add(String name, int y, boolean on,
            java.util.function.BooleanSupplier toggle) {
        addRenderableWidget(Button.builder(label(name, on),
            b -> b.setMessage(label(name, toggle.getAsBoolean())))
            .bounds(width / 2 - 75, y, 150, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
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
