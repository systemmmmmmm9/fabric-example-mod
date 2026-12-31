package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;

public class Binds {
    private static final List<String> MODS = List.of("aimassist",
        "triggerbot", "autosprint", "fullbright", "targetesp",
        "jumpcircle", "chinahat", "fps", "xyz");
    private static final Map<String, String> binds = new HashMap<>();
    private static final Set<String> held = new HashSet<>();
    private static final Path FILE = FabricLoader.getInstance()
        .getConfigDir().resolve("shipuchka-binds.txt");

    public static void init() {
        load();
        ClientSendMessageEvents.ALLOW_CHAT.register(msg -> {
            if (!msg.startsWith(".bind")) return true;
            command(msg.toLowerCase().trim().split("\\s+"));
            return false;
        });
        ClientTickEvents.END_CLIENT_TICK.register(Binds::tick);
    }

    private static void command(String[] a) {
        if (a.length >= 4 && a[1].equals("add")) {
            String mod = String.join("",
                Arrays.copyOfRange(a, 2, a.length - 1));
            String key = a[a.length - 1];
            if (!MODS.contains(mod)) say("Нет такой функции: " + mod);
            else if (code(key) < 0) say("Нет такой кнопки: " + key);
            else {
                binds.put(mod, key);
                save();
                say(mod + " -> " + key);
            }
        } else if (a.length >= 3 && a[1].equals("remove")) {
            String mod = String.join("", Arrays.copyOfRange(a, 2, a.length));
            binds.remove(mod);
            save();
            say("Бинд убран: " + mod);
        } else if (a.length == 2 && a[1].equals("list")) {
            say("Бинды: " + binds);
        } else {
            say(".bind add aimassist r | .bind remove aimassist | .bind list");
        }
    }

    private static int code(String key) {
        try {
            return InputConstants.getKey("key.keyboard." + key).getValue();
        } catch (IllegalArgumentException e) {
            return -1;
        }
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null) return;
        binds.forEach((mod, key) -> {
            int c = code(key);
            boolean down = c >= 0
                && InputConstants.isKeyDown(mc.getWindow(), c);
            if (!down) held.remove(mod);
            else if (held.add(mod) && mc.screen == null) toggle(mc, mod);
        });
    }

    private static void toggle(Minecraft mc, String m) {
        boolean on = switch (m) {
            case "aimassist" -> AimAssist.enabled = !AimAssist.enabled;
            case "triggerbot" -> TriggerBot.enabled = !TriggerBot.enabled;
            case "autosprint" -> ClickGui.sprint = !ClickGui.sprint;
            case "fullbright" -> ClickGui.bright = !ClickGui.bright;
            case "targetesp" -> Visuals.esp = !Visuals.esp;
            case "jumpcircle" -> Visuals.jump = !Visuals.jump;
            case "chinahat" -> Visuals.hat = !Visuals.hat;
            case "fps" -> ClickGui.title = !ClickGui.title;
            default -> ClickGui.coords = !ClickGui.coords;
        };
        if (!on && m.equals("autosprint"))
            mc.options.keySprint.setDown(false);
        if (!on && m.equals("fullbright"))
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        say(m + (on ? " ON" : " OFF"));
    }

    private static void say(String text) {
        var p = Minecraft.getInstance().player;
        if (p != null) p.displayClientMessage(Component.literal(text), false);
    }

    private static void save() {
        try {
            Files.write(FILE, binds.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue()).toList());
        } catch (java.io.IOException e) {
            say("Не удалось сохранить бинды");
        }
    }

    private static void load() {
        try {
            for (String s : Files.readAllLines(FILE)) {
                String[] p = s.split("=");
                if (p.length == 2) binds.put(p[0], p[1]);
            }
        } catch (java.io.IOException ignored) {
        }
    }
}
