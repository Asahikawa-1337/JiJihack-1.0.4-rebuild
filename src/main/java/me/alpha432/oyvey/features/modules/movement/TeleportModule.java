/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_3532
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_3532;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class TeleportModule
extends Module {
    public static TeleportModule INSTANCE;
    public final Setting<Double> throwDelay = this.num("ThrowDelay", Double.valueOf(100.0), Double.valueOf(0.0), Double.valueOf(2000.0), 10.0);
    public final Setting<Double> distance = this.num("Distance", Double.valueOf(20.0), Double.valueOf(1.0), Double.valueOf(30.0), 1.0);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<Boolean> chaseMode = this.bool("ChaseMode", true);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(25.0), Double.valueOf(1.0), Double.valueOf(50.0), 1.0);
    public final Setting<Double> minTDistance = this.num("MinTDistance", Double.valueOf(1.5), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> maxTDistance = this.num("MaxTDistance", Double.valueOf(3.2), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> maceOnly = this.bool("MaceOnly", true);
    private long boostStartTime;
    private boolean hasThrown;
    private class_1657 chaseTarget;

    public TeleportModule() {
        super("Teleport", "Wind charge smart teleport.", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.targetRange.setVisibility(v -> this.chaseMode.getValue());
        this.minTDistance.setVisibility(v -> this.chaseMode.getValue());
        this.maxTDistance.setVisibility(v -> this.chaseMode.getValue());
        this.maceOnly.setVisibility(v -> this.chaseMode.getValue());
    }

    @Override
    public void onEnable() {
        if (TeleportModule.nullCheck()) {
            this.disable();
            return;
        }
        this.hasThrown = false;
        this.boostStartTime = 0L;
        this.chaseTarget = null;
        if (this.chaseMode.getValue().booleanValue() && (!this.maceOnly.getValue().booleanValue() || this.isHoldingMace())) {
            this.chaseTarget = this.findTarget();
        }
        if (!this.throwWindChargeDown()) {
            this.disable();
        } else {
            this.hasThrown = true;
            this.boostStartTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onDisable() {
        this.hasThrown = false;
        this.boostStartTime = 0L;
        this.chaseTarget = null;
    }

    @Subscribe
    public void onTick(TickEvent.Post event) {
        if (TeleportModule.nullCheck() || !this.hasThrown || this.boostStartTime == 0L) {
            return;
        }
        if (System.currentTimeMillis() - this.boostStartTime >= this.throwDelay.getValue().longValue()) {
            if (this.chaseTarget != null) {
                this.teleportNearTarget(this.chaseTarget);
            } else {
                this.teleportForward();
            }
            this.disable();
        }
    }

    private void teleportForward() {
        double dist = this.distance.getValue();
        float yaw = TeleportModule.mc.field_1724.method_36454();
        double rad = Math.toRadians(yaw);
        double targetX = TeleportModule.mc.field_1724.method_23317() - Math.sin(rad) * dist;
        double targetZ = TeleportModule.mc.field_1724.method_23321() + Math.cos(rad) * dist;
        int baseY = TeleportModule.mc.field_1724.method_31478();
        class_2338 centerTarget = class_2338.method_49637((double)targetX, (double)baseY, (double)targetZ);
        class_2338 best = null;
        double bestDistSq = Double.MAX_VALUE;
        int searchRadiusXZ = 3;
        int searchRadiusY = 4;
        for (int dx = -searchRadiusXZ; dx <= searchRadiusXZ; ++dx) {
            for (int dz = -searchRadiusXZ; dz <= searchRadiusXZ; ++dz) {
                for (int dy = searchRadiusY; dy >= -searchRadiusY; --dy) {
                    double distSq;
                    class_2338 candidate = centerTarget.method_10069(dx, dy, dz);
                    if (!this.isValidStandable(candidate) || !((distSq = candidate.method_46558().method_1028(targetX, (double)baseY, targetZ)) < bestDistSq)) continue;
                    bestDistSq = distSq;
                    best = candidate;
                }
            }
        }
        if (best != null) {
            this.teleportToBlockTop(best);
        } else {
            class_2338 fallback = this.findStandable(class_3532.method_15357((double)targetX), class_3532.method_15357((double)targetZ), baseY + 3);
            if (fallback != null) {
                this.teleportToBlockTop(fallback);
            }
        }
    }

    private void teleportNearTarget(class_1657 target) {
        
        if (target == null) {
            this.teleportForward();
            return;
        }
        class_2338 tPos = target.method_24515();
        int playerY = TeleportModule.mc.field_1724.method_31478();
        int targetY = tPos.method_10264();
        double minDistSq = this.minTDistance.getValue() * this.minTDistance.getValue();
        double maxDistSq = this.maxTDistance.getValue() * this.maxTDistance.getValue();
        class_2338 bestHole = null;
        class_2338 bestDiffY = null;
        class_2338 bestSameY = null;
        int searchRadius = class_3532.method_15384((double)this.distance.getValue());
        for (int dx = -searchRadius; dx <= searchRadius; ++dx) {
            block1: for (int dz = -searchRadius; dz <= searchRadius; ++dz) {
                int x = tPos.method_10263() + dx;
                int z = tPos.method_10260() + dz;
                double distSq = dx * dx + dz * dz;
                if (distSq < minDistSq || distSq > maxDistSq) continue;
                for (int y = targetY + 3; y >= targetY - 4 && y >= TeleportModule.mc.field_1687.method_31607(); --y) {
                    class_2338 pos = new class_2338(x, y, z);
                    if (!this.isValidStandable(pos)) continue;
                    if (y != playerY && OyVey.holeManager != null && OyVey.holeManager.isHole(pos)) {
                        if (bestHole != null) continue block1;
                        bestHole = pos;
                        continue block1;
                    }
                    if (y != playerY) {
                        if (bestDiffY != null) continue block1;
                        bestDiffY = pos;
                        continue block1;
                    }
                    if (bestSameY != null) continue block1;
                    bestSameY = pos;
                    continue block1;
                }
            }
        }
        class_2338 chosen = bestHole != null ? bestHole : (bestDiffY != null ? bestDiffY : bestSameY);
        if (chosen != null) {
            this.teleportToBlockTop(chosen);
        } else {
            this.teleportForward();
        }
    }

    private boolean isValidStandable(class_2338 pos) {
        if (TeleportModule.mc.field_1687 == null) {
            return false;
        }
        class_2680 feet = TeleportModule.mc.field_1687.method_8320(pos);
        class_2680 head = TeleportModule.mc.field_1687.method_8320(pos.method_10084());
        class_2680 floor = TeleportModule.mc.field_1687.method_8320(pos.method_10074());
        if (floor.method_26220((class_1922)TeleportModule.mc.field_1687, pos.method_10074()).method_1110()) {
            return false;
        }
        if (!feet.method_26220((class_1922)TeleportModule.mc.field_1687, pos).method_1110() || !head.method_26220((class_1922)TeleportModule.mc.field_1687, pos.method_10084()).method_1110()) {
            return false;
        }
        return !feet.method_27852(class_2246.field_10164) && !feet.method_27852(class_2246.field_10036) && !floor.method_27852(class_2246.field_10164) && !floor.method_27852(class_2246.field_10092);
    }

    private class_2338 findStandable(int x, int z, int fromY) {
        for (int y = fromY; y >= TeleportModule.mc.field_1687.method_31607(); --y) {
            class_2338 block = new class_2338(x, y, z);
            if (!this.isValidStandable(block)) continue;
            return block;
        }
        return null;
    }

    private void teleportToBlockTop(class_2338 block) {
        class_243 dest = new class_243((double)block.method_10263() + 0.5, (double)block.method_10264(), (double)block.method_10260() + 0.5);
        TeleportModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(dest.field_1352, dest.field_1351, dest.field_1350, false, TeleportModule.mc.field_1724.field_5976));
        TeleportModule.mc.field_1724.method_5814(dest.field_1352, dest.field_1351, dest.field_1350);
        TeleportModule.mc.field_1724.method_18800(0.0, 0.0, 0.0);
    }

    private boolean isHoldingMace() {
        return TeleportModule.mc.field_1724.method_6047().method_31574(class_1802.field_49814) || TeleportModule.mc.field_1724.method_6079().method_31574(class_1802.field_49814);
    }

    private boolean throwWindChargeDown() {
        boolean offhand;
        int windSlot = -1;
        if (TeleportModule.mc.field_1724.method_6079().method_31574(class_1802.field_49098)) {
            windSlot = 40;
        } else {
            int i;
            for (i = 0; i < 9; ++i) {
                if (!TeleportModule.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_49098)) continue;
                windSlot = i;
                break;
            }
            if (windSlot == -1) {
                for (i = 9; i < 36; ++i) {
                    if (!TeleportModule.mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_49098)) continue;
                    windSlot = i;
                    break;
                }
            }
        }
        if (windSlot == -1) {
            return false;
        }
        boolean bl = offhand = windSlot == 40;
        if (this.rotateMode.getValue() == RotateMode.NONE || OyVey.rotationManager == null) {
            this.doThrow(offhand);
        } else {
            OyVey.rotationManager.sync(new Angles(TeleportModule.mc.field_1724.method_36454(), 90.0f), 0, () -> this.doThrow(offhand), this.resolveRotateMode(), this);
        }
        return true;
    }

    private void doThrow(boolean offhand) {
        SwitchManager.Lease lease;
        if (offhand) {
            TeleportModule.mc.field_1761.method_2919((class_1657)TeleportModule.mc.field_1724, class_1268.field_5810);
            TeleportModule.mc.field_1724.method_6104(class_1268.field_5810);
        } else if (this.switchMode.getValue() == SwitchMode.NONE) {
            TeleportModule.mc.field_1761.method_2919((class_1657)TeleportModule.mc.field_1724, class_1268.field_5808);
            TeleportModule.mc.field_1724.method_6104(class_1268.field_5808);
        } else if (OyVey.switchManager != null && (lease = OyVey.switchManager.switchToOwned(s -> s.method_31574(class_1802.field_49098), this.resolveSwitchMode(), this)).isUsable()) {
            try {
                TeleportModule.mc.field_1761.method_2919((class_1657)TeleportModule.mc.field_1724, class_1268.field_5808);
                TeleportModule.mc.field_1724.method_6104(class_1268.field_5808);
            }
            finally {
                OyVey.switchManager.revert(lease);
            }
        }
    }

    private AntiCheatModule.RotateMode resolveRotateMode() {
        return switch (this.rotateMode.getValue().ordinal()) {
            case 1 -> AntiCheatModule.RotateMode.SMOOTH;
            case 2 -> AntiCheatModule.RotateMode.ONTICK;
            case 3 -> AntiCheatModule.RotateMode.C06;
            default -> AntiCheatModule.RotateMode.NONE;
        };
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        return switch (this.switchMode.getValue().ordinal()) {
            case 1 -> AntiCheatModule.SwitchMode.NORMAL;
            case 2 -> AntiCheatModule.SwitchMode.SILENT;
            case 3 -> AntiCheatModule.SwitchMode.INVENTORY;
            default -> AntiCheatModule.SwitchMode.NONE;
        };
    }

    private class_1657 findTarget() {
        class_1657 closest = null;
        double closestDist = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 player : TeleportModule.mc.field_1687.method_18456()) {
            double d;
            if (player == TeleportModule.mc.field_1724 || !player.method_5805() || player.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !((d = TeleportModule.mc.field_1724.method_5858((class_1297)player)) <= closestDist)) continue;
            closest = player;
            closestDist = d;
        }
        return closest;
    }

    public static enum SwitchMode {
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;

    }

    public static enum RotateMode {
        NONE,
        SMOOTH,
        ONTICK,
        C06;

    }
}

