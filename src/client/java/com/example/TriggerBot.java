package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;

public class TriggerBot {
    public static boolean enabled = false;
    public static boolean crits = false;
    public static boolean mobs = false;
    public static float charge = 100, range = 4;

    public static void tick(Minecraft mc) {
        if (!enabled || mc.gameMode == null || mc.screen != null
                || mc.player.isUsingItem()) return;
        Vec3 start = mc.player.getEyePosition();
        Vec3 look = mc.player.getViewVector(1).scale(range);
        var hit = ProjectileUtil.getEntityHitResult(mc.player, start,
            start.add(look),
            mc.player.getBoundingBox().expandTowards(look).inflate(1),
            e -> e instanceof LivingEntity && e.isAlive()
                && !e.isSpectator() && (mobs || e instanceof Player),
            range * range);
        if (hit == null) return;
        var target = hit.getEntity();
        if (!mc.player.hasLineOfSight(target)) return;
        if (crits && (mc.player.onGround() || mc.player.fallDistance <= 0))
            return;
        if (mc.player.getAttackStrengthScale(0.5f) < charge / 100f) return;
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
