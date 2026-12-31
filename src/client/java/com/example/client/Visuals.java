package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public class Visuals {
    public static boolean esp = false, jump = false, hat = false;
    private static LivingEntity target;
    private static int time, targetTime;
    private static boolean wasGround = true;

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.isPaused()) return;
        time++;
        var p = mc.player;

        if (mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity e) {
            target = e;
            targetTime = 60;
        }
        if (esp && targetTime-- > 0 && target.isAlive()
                && target.level() == mc.level) {
            double h = (Math.sin(time * 0.15) + 1) / 2
                * target.getBbHeight();
            for (int i = 0; i < 3; i++) {
                double a = time * 0.3 + i * Math.PI * 2 / 3;
                dot(mc, 0x7F5CFF, target.getX() + Math.cos(a) * 0.7,
                    target.getY() + h, target.getZ() + Math.sin(a) * 0.7);
            }
        }

        if (jump && wasGround && !p.onGround()
                && p.getDeltaMovement().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI * 2 / 40;
                dot(mc, 0x35D0FF, p.getX() + Math.cos(a),
                    p.yo + 0.05, p.getZ() + Math.sin(a));
            }
        }
        wasGround = p.onGround();

        if (hat && !mc.options.getCameraType().isFirstPerson()
                && time % 3 == 0) {
            for (int ring = 0; ring < 4; ring++) {
                double r = 0.6 - ring * 0.17;
                int n = 20 - ring * 5;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + time * 0.05;
                    dot(mc, 0xB99AFF, p.getX() + Math.cos(a) * r,
                        p.getY() + p.getBbHeight() + 0.05 + ring * 0.1,
                        p.getZ() + Math.sin(a) * r);
                }
            }
        }
    }

    private static void dot(Minecraft mc, int color,
            double x, double y, double z) {
        mc.level.addParticle(new DustParticleOptions(color, 0.5f),
            x, y, z, 0, 0, 0);
    }
}
