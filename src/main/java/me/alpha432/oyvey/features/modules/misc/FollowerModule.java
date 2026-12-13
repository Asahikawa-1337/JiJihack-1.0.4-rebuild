/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10185
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1324
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_5134
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import java.util.Comparator;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.movement.AccelerationModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_10185;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1324;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_5134;

public class FollowerModule
extends Module {
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(15.0), 0.5);
    public final Setting<StepMode> mode = this.mode("Mode", StepMode.SMOOTH);
    public final Setting<Boolean> useAccBoost = this.bool("UseAccBoost", true);
    public final Setting<Boolean> step = this.bool("Step", true);
    public final Setting<Float> stepHeight = this.num("StepHeight", Float.valueOf(2.0f), Float.valueOf(0.6f), Float.valueOf(3.0f));
    public final Setting<Boolean> jumpSync = this.bool("JumpSync", true);
    public final Setting<Boolean> fallFlyingPause = this.bool("PauseElytra", true);
    public final Setting<Boolean> friends = this.bool("FollowFriends", false);
    private class_1657 targetPlayer;
    private float prevStepHeight = 0.6f;
    private boolean stepModified = false;

    public FollowerModule() {
        super("Follower", "Tightly follows and overlaps with target when idle.", Module.Category.MISC);
        this.stepHeight.setVisibility(v -> this.step.getValue());
        this.useAccBoost.setVisibility(v -> this.mode.getValue() == StepMode.SMOOTH);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MoveEvent.class ? 1000 : 0;
    }

    @Override
    public void onEnable() {
        this.targetPlayer = null;
        if (FollowerModule.nullCheck()) {
            this.prevStepHeight = 0.6f;
            return;
        }
        this.prevStepHeight = FollowerModule.mc.field_1724.method_49476();
        this.stepModified = false;
    }

    @Override
    public void onDisable() {
        this.targetPlayer = null;
        this.restoreStep();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (FollowerModule.nullCheck() || FollowerModule.mc.field_1724.method_7325()) {
            this.targetPlayer = null;
            this.restoreStep();
            return;
        }
        if (this.fallFlyingPause.getValue().booleanValue() && FollowerModule.mc.field_1724.method_6128()) {
            this.targetPlayer = null;
            this.restoreStep();
            return;
        }
        this.targetPlayer = this.findClosestEnemy();
        if (this.targetPlayer == null || this.isMovementInputActive()) {
            this.restoreStep();
            return;
        }
        double dy = this.targetPlayer.method_23318() - FollowerModule.mc.field_1724.method_23318();
        if (this.step.getValue().booleanValue()) {
            if (dy > 0.1 && FollowerModule.mc.field_1724.method_24828()) {
                FollowerModule.mc.field_1724.method_5996(class_5134.field_47761).method_6192((double)this.stepHeight.getValue().floatValue());
                this.stepModified = true;
            } else if (this.stepModified) {
                this.restoreStep();
            }
        }
        if (this.jumpSync.getValue().booleanValue() && FollowerModule.mc.field_1724.method_24828()) {
            boolean enemyAbove;
            boolean enemyJumping = !this.targetPlayer.method_24828() && dy > 0.15;
            boolean bl = enemyAbove = dy > 0.5;
            if (enemyJumping || enemyAbove) {
                FollowerModule.mc.field_1724.method_6043();
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        double effectiveSpeed;
        double dz;
        if (FollowerModule.nullCheck() || this.targetPlayer == null || event.isStop()) {
            return;
        }
        if (this.isMovementInputActive()) {
            return;
        }
        double dx = this.targetPlayer.method_23317() - FollowerModule.mc.field_1724.method_23317();
        double horizontalDist = Math.hypot(dx, dz = this.targetPlayer.method_23321() - FollowerModule.mc.field_1724.method_23321());
        if (horizontalDist <= 1.0E-4) {
            event.setX(0.0);
            event.setZ(0.0);
            FollowerModule.mc.field_1724.method_18800(0.0, FollowerModule.mc.field_1724.method_18798().field_1351, 0.0);
            return;
        }
        double moveX = dx;
        double moveZ = dz;
        if (this.mode.getValue() == StepMode.SMOOTH && horizontalDist > (effectiveSpeed = this.resolveDynamicSpeed())) {
            moveX = dx / horizontalDist * effectiveSpeed;
            moveZ = dz / horizontalDist * effectiveSpeed;
        }
        event.setX(moveX);
        event.setZ(moveZ);
        class_243 currentDelta = FollowerModule.mc.field_1724.method_18798();
        FollowerModule.mc.field_1724.method_18800(moveX, currentDelta.field_1351, moveZ);
    }

    private double resolveDynamicSpeed() {
        AccelerationModule acc = AccelerationModule.getInstance();
        if (acc != null && acc.isEnabled() && this.useAccBoost.getValue().booleanValue()) {
            return acc.getCurrentSpeed();
        }
        double base = 0.287;
        if (FollowerModule.mc.field_1724 != null) {
            class_1293 slownessEffect;
            class_1293 speedEffect = FollowerModule.mc.field_1724.method_6112(class_1294.field_5904);
            if (speedEffect != null) {
                base *= 1.0 + 0.2 * ((double)speedEffect.method_5578() + 1.0);
            }
            if ((slownessEffect = FollowerModule.mc.field_1724.method_6112(class_1294.field_5909)) != null) {
                base /= 1.0 + 0.2 * ((double)slownessEffect.method_5578() + 1.0);
            }
        }
        return base;
    }

    private void restoreStep() {
        if (!this.stepModified || FollowerModule.mc.field_1724 == null) {
            return;
        }
        class_1324 attr = FollowerModule.mc.field_1724.method_5996(class_5134.field_47761);
        if (attr != null) {
            attr.method_6192((double)this.prevStepHeight);
        }
        this.stepModified = false;
    }

    private boolean isMovementInputActive() {
        if (FollowerModule.mc.field_1724 == null || FollowerModule.mc.field_1724.field_3913 == null) {
            return false;
        }
        class_10185 keys = FollowerModule.mc.field_1724.field_3913.field_54155;
        return keys.comp_3159() || keys.comp_3160() || keys.comp_3161() || keys.comp_3162();
    }

    private class_1657 findClosestEnemy() {
        if (FollowerModule.mc.field_1687 == null) {
            return null;
        }
        double maxDistSq = this.targetRange.getValue() * this.targetRange.getValue();
        return FollowerModule.mc.field_1687.method_18456().stream().filter(p -> p != FollowerModule.mc.field_1724 && p.method_5805() && !p.method_7325()).filter(p -> this.friends.getValue() != false || OyVey.friendManager == null || !OyVey.friendManager.isFriend((class_1657)p)).filter(p -> FollowerModule.mc.field_1724.method_5858((class_1297)p) <= maxDistSq).min(Comparator.comparingDouble(p -> FollowerModule.mc.field_1724.method_5858((class_1297)p))).orElse(null);
    }

    public static enum StepMode {
        SNAP,
        SMOOTH;

    }
}

