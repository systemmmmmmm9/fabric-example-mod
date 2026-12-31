package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class AimAssist {
    public static boolean enabled = false;
    public static boolean head = false;
    public static float speed = 25, range = 4, fov = 90;

    public static void tick(Minecraft mc) {
        if (!enabled || mc.level == null || mc.screen != null) return;
        Player target = null;
        double best = range;
        float bestYaw = 0;
        for (Player p : mc.level.players()) {
            double d = mc.player.distanceTo(p);
            if (p == mc.player || !p.isAlive() || p.isSpectator()
                    || d > best || !mc.player.hasLineOfSight(p)) continue;
            Vec3 v = p.getEyePosition().subtract(mc.player.getEyePosition());
            float yaw = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90f;
            float dy = Mth.wrapDegrees(yaw - mc.player.getYRot());
            if (Math.abs(dy) > fov / 2) continue;
            target = p;
            best = d;
            bestYaw = dy;
        }
        if (target == null) return;

        Vec3 v = target.getEyePosition().add(0, head ? 0 : -0.5, 0)
            .subtract(mc.player.getEyePosition());
        float pitch = (float) -Math.toDegrees(Math.atan2(v.y,
            Math.sqrt(v.x * v.x + v.z * v.z)));
        float k = speed / 100f;
        mc.player.setYRot(mc.player.getYRot() + bestYaw * k);
        mc.player.setXRot(mc.player.getXRot()
            + (pitch - mc.player.getXRot()) * k);
    }
}
