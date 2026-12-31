package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class TriggerBot {
    public static boolean enabled = false;
    public static boolean crits = false;
    public static boolean mobs = false;
    public static float charge = 100, range = 3;

    public static void tick(Minecraft mc) {
        if (!enabled || mc.gameMode == null || mc.screen != null
                || mc.player.isUsingItem()) return;
        if (!(mc.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target)) return;
        if (!target.isAlive() || (!mobs && !(target instanceof Player))) return;
        if (hit.getLocation().distanceTo(mc.player.getEyePosition()) > range)
            return;
        if (crits && (mc.player.onGround() || mc.player.fallDistance <= 0))
            return;
        if (mc.player.getAttackStrengthScale(0.5f) < charge / 100f) return;
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
