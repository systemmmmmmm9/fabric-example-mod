
package com.example.client.modules.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class CombatModule {

    private final Minecraft mc = Minecraft.getInstance();

    private Player target;

    private boolean enabled;

    private double range = 3.2;
    private float rotationSpeed = 4.0f;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.target = null;
    }

    public void tick() {
        if (!enabled || mc.player == null || mc.level == null) {
            target = null;
            return;
        }

        target = findTarget();

        if (target == null) {
            return;
        }

        rotateToTarget(target);

        if (canCritical() && canAttack(target)) {
            attackTarget(target);
        }
    }

    private Player findTarget() {
        LocalPlayer player = mc.player;

        Player best = null;
        double bestDistance = range;

        for (Player entity : mc.level.players()) {
            if (entity == player) continue;
            if (!entity.isAlive()) continue;
            if (entity.isSpectator()) continue;

            double distance = player.distanceTo(entity);

            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }

        return best;
    }

    private void rotateToTarget(Player target) {
        Vec3 eyes = mc.player.getEyePosition();
        Vec3 targetPos = target.getBoundingBox().getCenter();

        double dx = targetPos.x - eyes.x;
        double dy = targetPos.y - eyes.y;
        double dz = targetPos.z - eyes.z;

        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) Math.toDegrees(
                Math.atan2(dz, dx)
        ) - 90.0f;

        float pitch = (float) -Math.toDegrees(
                Math.atan2(dy, horizontal)
        );

        float yawDiff = wrapDegrees(
                yaw - mc.player.getYRot()
        );

        float pitchDiff = wrapDegrees(
                pitch - mc.player.getXRot()
        );

        mc.player.setYRot(
                mc.player.getYRot()
                        + clamp(yawDiff, -rotationSpeed, rotationSpeed)
        );

        mc.player.setXRot(
                mc.player.getXRot()
                        + clamp(pitchDiff, -rotationSpeed, rotationSpeed)
        );
    }

    private boolean canCritical() {
        LocalPlayer player = mc.player;

        return !player.onGround()
                && player.getDeltaMovement().y < 0
                && !player.isInWater()
                && !player.onClimbable()
                && !player.isPassenger()
                && !player.getAbilities().flying;
    }

    private boolean canAttack(Player target) {
        if (mc.player.distanceTo(target) > range) {
            return false;
        }

        if (mc.player.getAttackStrengthScale(0.0f) < 0.9f) {
            return false;
        }

        return mc.player.hasLineOfSight(target);
    }

    private void attackTarget(Player target) {
        if (mc.gameMode == null) return;

        mc.gameMode.attack(mc.player, target);
        mc.player.swing(
                net.minecraft.world.InteractionHand.MAIN_HAND
        );
    }

    private float wrapDegrees(float value) {
        return (value + 180.0f) % 360.0f < 0
                ? (value + 180.0f) % 360.0f + 360.0f - 180.0f
                : (value + 180.0f) % 360.0f - 180.0f;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public Player getTarget() {
        return target;
    }

    public void setRange(double range) {
        this.range = Math.max(1.0, Math.min(5.0, range));
    }

    public void setRotationSpeed(float speed) {
        this.rotationSpeed = Math.max(0.5f, Math.min(15.0f, speed));
    }

    public boolean isEnabled() {
        return enabled;
    }
}
