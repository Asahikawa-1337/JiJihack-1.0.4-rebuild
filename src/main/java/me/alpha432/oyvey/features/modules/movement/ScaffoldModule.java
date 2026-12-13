/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1747
 *  net.minecraft.class_1799
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;

public class ScaffoldModule
extends Module {
    private static ScaffoldModule INSTANCE;
    public final Setting<Boolean> tower = this.bool("Tower", true);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", false);
    public final Setting<Boolean> safeWalk = this.bool("SafeWalk", false);
    public final Setting<Boolean> rotate = this.bool("Rotate", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<Boolean> yawStep = this.bool("YawStep", false);
    public final Setting<Boolean> onlyLooking = this.bool("OnlyLooking", true);
    public final Setting<Double> fov = this.num("Fov", Double.valueOf(20.0), Double.valueOf(5.0), Double.valueOf(360.0), 1.0);
    public final Setting<Integer> priority = this.num("Priority", 10, 0, 100);
    private class_2338 placePos;

    public ScaffoldModule() {
        super("Scaffold", "Places blocks below you with fast motion tower.", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.rotateMode.setVisibility(value -> this.rotate.getValue());
        this.yawStep.setVisibility(value -> this.rotate.getValue());
        this.onlyLooking.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.fov.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false && this.onlyLooking.getValue() != false);
        this.priority.setVisibility(value -> this.rotate.getValue());
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MoveEvent.class ? -100 : 0;
    }

    @Override
    public void onEnable() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        this.placePos = null;
    }

    @Override
    public void onDisable() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        this.placePos = null;
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        class_2350 side;
        if (ScaffoldModule.nullCheck() || ScaffoldModule.mc.field_1761 == null) {
            return;
        }
        this.updateMotionTower();
        int blockSlot = this.findBlockSlot();
        if (blockSlot < 0) {
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
            return;
        }
        class_2338 below = ScaffoldModule.mc.field_1724.method_24515().method_10074();
        class_2350 movementDirection = null;
        class_2338 candidate = below;
        if (!InteractionUtil.isPlaceable(candidate, false)) {
            movementDirection = this.getMovementDirection();
            if (movementDirection == null) {
                return;
            }
            candidate = below.method_10093(movementDirection);
            if (!InteractionUtil.isPlaceable(candidate, false)) {
                return;
            }
        }
        class_2350 class_23502 = side = movementDirection == null || candidate.equals((Object)below) ? InteractionUtil.calcSide(candidate) : InteractionUtil.getPlaceSide(candidate, movementDirection.method_10153(), 6.0);
        if (side != null && ScaffoldModule.mc.field_1687.method_8320(candidate.method_10093(side)).method_45474()) {
            side = null;
        }
        if (side == null) {
            return;
        }
        class_243 hit = candidate.method_10093(side).method_46558().method_1031((double)(-side.method_10148()) * 0.5, (double)(-side.method_10164()) * 0.5, (double)(-side.method_10165()) * 0.5);
        this.placePos = candidate;
        if (this.yawStep.getValue().booleanValue() && this.onlyLooking.getValue().booleanValue() && OyVey.rotationManager != null && !OyVey.rotationManager.inFov(Angles.pos(hit), this.fov.getValue().floatValue())) {
            return;
        }
        class_2338 finalCandidate = candidate;
        class_2350 finalSide = side;
        Runnable placeAction = () -> this.place(finalCandidate, finalSide);
        if (!this.rotate.getValue().booleanValue()) {
            placeAction.run();
            return;
        }
        RotateMode resolved = this.resolveRotateMode();
        if (resolved == RotateMode.C06) {
            OyVey.rotationManager.rotateC06(Angles.pos(hit), this.priority.getValue(), placeAction);
        } else if (resolved == RotateMode.SMOOTH || resolved == RotateMode.ONTICK) {
            OyVey.rotationManager.sync(Angles.pos(hit), this.priority.getValue(), placeAction, resolved.toClientMode(), this, () -> this.isCurrentTarget(finalCandidate));
        } else {
            placeAction.run();
        }
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        if (!this.safeWalk.getValue().booleanValue() || ScaffoldModule.nullCheck() || !ScaffoldModule.mc.field_1724.method_24828() || ScaffoldModule.mc.field_1690.field_1903.method_1434() || event.getVec() == null) {
            return;
        }
        event.setVec(this.backOffFromEdge(event.getVec()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void place(class_2338 candidate, class_2350 supportSide) {
        if (ScaffoldModule.nullCheck() || ScaffoldModule.mc.field_1761 == null || !InteractionUtil.isPlaceable(candidate, false)) {
            return;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null || !OyVey.switchManager.switchTo(this::isBlockStack, mode)) {
            return;
        }
        try {
            InteractionUtil.place(candidate, false, class_1268.field_5808, this.packetPlace.getValue(), supportSide);
        }
        finally {
            OyVey.switchManager.revert();
        }
    }

    private void updateMotionTower() {
        if (!this.isTowering()) {
            return;
        }
        if (ScaffoldModule.mc.field_1724.method_24828()) {
            ScaffoldModule.mc.field_1724.method_18800(ScaffoldModule.mc.field_1724.method_18798().field_1352, 0.42, ScaffoldModule.mc.field_1724.method_18798().field_1350);
        } else if (ScaffoldModule.mc.field_1724.method_18798().field_1351 < 0.1) {
            ScaffoldModule.mc.field_1724.method_18800(ScaffoldModule.mc.field_1724.method_18798().field_1352, -0.3, ScaffoldModule.mc.field_1724.method_18798().field_1350);
        }
    }

    private boolean isTowering() {
        return this.tower.getValue() != false && ScaffoldModule.mc.field_1690.field_1903.method_1434() && !this.isMoving();
    }

    public static boolean shouldDelayTowerJump() {
        ScaffoldModule module = INSTANCE;
        return module != null && module.isEnabled() && !ScaffoldModule.nullCheck() && module.isTowering();
    }

    private boolean isCurrentTarget(class_2338 candidate) {
        return candidate != null && candidate.equals((Object)this.placePos) && InteractionUtil.isPlaceable(candidate, false);
    }

    private int findBlockSlot() {
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = ScaffoldModule.mc.field_1724.method_31548().method_5438(slot);
            if (!this.isBlockStack(stack)) continue;
            return slot;
        }
        return -1;
    }

    private boolean isBlockStack(class_1799 stack) {
        return stack != null && stack.method_7909() instanceof class_1747;
    }

    private boolean isMoving() {
        class_241 input = ScaffoldModule.mc.field_1724.field_3913.method_3128();
        return input.field_1343 != 0.0f || input.field_1342 != 0.0f;
    }

    private class_2350 getMovementDirection() {
        class_241 input = ScaffoldModule.mc.field_1724.field_3913.method_3128();
        if (input.field_1343 == 0.0f && input.field_1342 == 0.0f) {
            return null;
        }
        double yaw = Math.toRadians(ScaffoldModule.mc.field_1724.method_36454());
        double x = (double)input.field_1342 * -Math.sin(yaw) + (double)input.field_1343 * Math.cos(yaw);
        double z = (double)input.field_1342 * Math.cos(yaw) + (double)input.field_1343 * Math.sin(yaw);
        if (Math.abs(x) >= Math.abs(z)) {
            return x >= 0.0 ? class_2350.field_11034 : class_2350.field_11039;
        }
        return z >= 0.0 ? class_2350.field_11035 : class_2350.field_11043;
    }

    private class_243 backOffFromEdge(class_243 movement) {
        double next;
        double x = movement.field_1352;
        double z = movement.field_1350;
        double step = 0.05;
        while (x != 0.0 && !this.hasGroundAfter(x, 0.0) && (next = Math.copySign(Math.max(0.0, Math.abs(x) - step), x)) != x) {
            x = next;
        }
        while (z != 0.0 && !this.hasGroundAfter(0.0, z) && (next = Math.copySign(Math.max(0.0, Math.abs(z) - step), z)) != z) {
            z = next;
        }
        while (x != 0.0 && z != 0.0 && !this.hasGroundAfter(x, z)) {
            double nextX = Math.copySign(Math.max(0.0, Math.abs(x) - step), x);
            double nextZ = Math.copySign(Math.max(0.0, Math.abs(z) - step), z);
            if (nextX == x && nextZ == z) break;
            x = nextX;
            z = nextZ;
        }
        return new class_243(x, movement.field_1351, z);
    }

    private boolean hasGroundAfter(double x, double z) {
        class_238 box = ScaffoldModule.mc.field_1724.method_5829().method_989(x, 0.0, z).method_989(0.0, -0.08, 0.0);
        return ScaffoldModule.mc.field_1687.method_20812((class_1297)ScaffoldModule.mc.field_1724, box).iterator().hasNext();
    }

    private RotateMode resolveRotateMode() {
        RotateMode mode = this.rotateMode.getValue();
        if (mode != RotateMode.DEFAULT) {
            return mode;
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        if (settings == null) {
            return RotateMode.NONE;
        }
        return switch (settings.rotateMode.getValue()) {
            default -> throw new MatchException(null, null);
            case AntiCheatModule.RotateMode.SMOOTH -> RotateMode.SMOOTH;
            case AntiCheatModule.RotateMode.ONTICK -> RotateMode.ONTICK;
            case AntiCheatModule.RotateMode.C06 -> RotateMode.C06;
            case AntiCheatModule.RotateMode.NONE -> RotateMode.NONE;
        };
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode mode = this.switchMode.getValue();
        if (mode != SwitchMode.DEFAULT) {
            return mode.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        public AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.RotateMode.SMOOTH;
                case 3 -> AntiCheatModule.RotateMode.ONTICK;
                case 4 -> AntiCheatModule.RotateMode.C06;
                case 0, 1 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }

    public static enum SwitchMode {
        DEFAULT,
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;


        private AntiCheatModule.SwitchMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.SwitchMode.NORMAL;
                case 3 -> AntiCheatModule.SwitchMode.SILENT;
                case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
                case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
            };
        }
    }
}

