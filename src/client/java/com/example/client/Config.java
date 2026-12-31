package com.example.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path FILE = FabricLoader.getInstance()
        .getConfigDir().resolve("shipuchka.txt");
    private static final Class<?>[] CLASSES = {ClickGui.class,
        AimAssist.class, TriggerBot.class, Visuals.class};
    private static List<String> saved = new ArrayList<>();
    private static int time;

    public static void init() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++time % 40 == 0) save();
        });
    }

    private static List<Field> fields() {
        List<Field> list = new ArrayList<>();
        for (Class<?> c : CLASSES) {
            for (Field f : c.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isPublic(m) && Modifier.isStatic(m)
                        && !Modifier.isFinal(m)) list.add(f);
            }
        }
        return list;
    }

    private static String name(Field f) {
        return f.getDeclaringClass().getSimpleName() + "." + f.getName();
    }

    private static void save() {
        try {
            List<String> now = new ArrayList<>();
            for (Field f : fields()) now.add(name(f) + "=" + f.get(null));
            if (now.equals(saved)) return;
            Files.write(FILE, now);
            saved = now;
        } catch (Exception e) {
            System.out.println("Config save error: " + e);
        }
    }

    private static void load() {
        try {
            for (String line : Files.readAllLines(FILE)) {
                for (Field f : fields()) {
                    if (!line.startsWith(name(f) + "=")) continue;
                    String v = line.substring(line.indexOf('=') + 1);
                    if (f.getType() == boolean.class)
                        f.setBoolean(null, Boolean.parseBoolean(v));
                    else if (f.getType() == float.class)
                        f.setFloat(null, Float.parseFloat(v));
                }
            }
        } catch (Exception e) {
            System.out.println("Config not loaded: " + e);
        }
    }
}
