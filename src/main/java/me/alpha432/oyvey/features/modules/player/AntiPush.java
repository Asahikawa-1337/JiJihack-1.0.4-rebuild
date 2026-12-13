/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2586
 *  net.minecraft.class_2596
 *  net.minecraft.class_2665
 *  net.minecraft.class_2669
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_4623
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2596;
import net.minecraft.class_2665;
import net.minecraft.class_2669;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2828;
import net.minecraft.class_4623;

public class AntiPush
extends Module {
    public static AntiPush INSTANCE;
    private final Setting<Double> skipHeight = this.num("SkipHeight", Double.valueOf(0.02), Double.valueOf(0.001), Double.valueOf(1.5), 0.001);
    private final Setting<Integer> maxPackets = this.num("MaxPackets", Integer.valueOf(3), Integer.valueOf(1), Integer.valueOf(10), 1);
    private final Setting<Boolean> gradualReturn = this.bool("GradualReturn", true);
    private final Setting<Double> stepSize = this.num("StepSize", Double.valueOf(0.0624), Double.valueOf(0.01), Double.valueOf(1.5), 0.01);
    private final Setting<Boolean> movePause = this.bool("MovePause", true);
    private boolean spoofing = false;
    private double accumulatedOffset = 0.0;
    private class_2350.class_2351 spoofAxis = null;
    private int spoofSign = 1;

    public AntiPush() {
        super("AntiPush", "Evades piston pushes with minimal vertical position spoofing.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.spoofing = false;
        this.accumulatedOffset = 0.0;
    }

    @Override
    public void onDisable() {
        this.spoofing = false;
        this.accumulatedOffset = 0.0;
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AntiPush.nullCheck()) {
            return;
        }
        if (this.movePause.getValue().booleanValue() && this.isMoving()) {
            this.resetSpoof();
            return;
        }
        if (!this.isInsideBlock()) {
            this.resetSpoof();
            return;
        }
        PistonThreat threat = this.findNearestActivePiston();
        if (threat == null) {
            if (this.spoofing) {
                if (this.gradualReturn.getValue().booleanValue()) {
                    this.graduallyCancelOffset();
                } else {
                    this.resetSpoof();
                }
            }
            return;
        }
        EscapeVector escape = this.computeMinimalEscape(threat);
        if (escape == null) {
            return;
        }
        this.applyGradualOffset(escape);
    }

    private EscapeVector computeMinimalEscape(PistonThreat threat) {
        class_238 pistonSweep;
        class_238 playerBox = AntiPush.mc.field_1724.method_5829();
        if (!playerBox.method_994(pistonSweep = this.computePistonSweepArea(threat))) {
            return null;
        }
        double margin = this.skipHeight.getValue();
        return this.computeVerticalEscape(playerBox, pistonSweep, margin);
    }

    private EscapeVector computeVerticalEscape(class_238 player, class_238 sweep, double margin) {
        double up = this.computeAxisEscape(player, sweep, class_2350.class_2351.field_11052, 1, margin);
        double down = this.computeAxisEscape(player, sweep, class_2350.class_2351.field_11052, -1, margin);
        if (up > 0.0 && (down <= 0.0 || up < down)) {
            return new EscapeVector(class_2350.class_2351.field_11052, 1, up);
        }
        if (down > 0.0) {
            return new EscapeVector(class_2350.class_2351.field_11052, -1, down);
        }
        return null;
    }

    private double computeAxisEscape(class_238 player, class_238 sweep, class_2350.class_2351 axis, int sign, double margin) {
        double sweepMax;
        double sweepMin;
        double playerMax;
        double playerMin;
        switch (axis) {
            case field_11048: {
                playerMin = player.field_1323;
                playerMax = player.field_1320;
                sweepMin = sweep.field_1323;
                sweepMax = sweep.field_1320;
                break;
            }
            case field_11052: {
                playerMin = player.field_1322;
                playerMax = player.field_1325;
                sweepMin = sweep.field_1322;
                sweepMax = sweep.field_1325;
                break;
            }
            case field_11051: {
                playerMin = player.field_1321;
                playerMax = player.field_1324;
                sweepMin = sweep.field_1321;
                sweepMax = sweep.field_1324;
                break;
            }
            default: {
                return -1.0;
            }
        }
        if (playerMax <= sweepMin || playerMin >= sweepMax) {
            return -1.0;
        }
        if (sign > 0) {
            return sweepMax - playerMin + margin;
        }
        return playerMax - sweepMin + margin;
    }

    private void applyGradualOffset(EscapeVector escape) {
        double targetOffset = escape.distance;
        double step = this.stepSize.getValue();
        if (this.spoofAxis != null && this.spoofAxis != escape.axis) {
            this.resetSpoof();
        }
        this.spoofAxis = escape.axis;
        this.spoofSign = escape.sign;
        if (this.accumulatedOffset < targetOffset) {
            this.accumulatedOffset = Math.min(this.accumulatedOffset + step, targetOffset);
        }
        this.sendOffsetPacket();
        this.spoofing = true;
    }

    private void graduallyCancelOffset() {
        double step = this.stepSize.getValue();
        this.accumulatedOffset -= step;
        if (this.accumulatedOffset <= 0.001) {
            this.resetSpoof();
            return;
        }
        this.sendOffsetPacket();
    }

    private void sendOffsetPacket() {
        if (AntiPush.mc.field_1724 == null || AntiPush.mc.field_1724.field_3944 == null) {
            return;
        }
        double ox = 0.0;
        double oy = 0.0;
        double oz = 0.0;
        double delta = this.accumulatedOffset * (double)this.spoofSign;
        switch (this.spoofAxis) {
            case field_11048: {
                ox = delta;
                break;
            }
            case field_11052: {
                oy = delta;
                break;
            }
            case field_11051: {
                oz = delta;
            }
        }
        int packets = Math.min(this.maxPackets.getValue(), (int)Math.ceil(Math.abs(delta) / 0.0624));
        packets = Math.max(packets, 1);
        if (packets == 1) {
            AntiPush.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(AntiPush.mc.field_1724.method_23317() + ox, AntiPush.mc.field_1724.method_23318() + oy, AntiPush.mc.field_1724.method_23321() + oz, AntiPush.mc.field_1724.method_24828(), AntiPush.mc.field_1724.field_5976));
        } else {
            for (int i = 1; i <= packets; ++i) {
                double frac = (double)i / (double)packets;
                AntiPush.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(AntiPush.mc.field_1724.method_23317() + ox * frac, AntiPush.mc.field_1724.method_23318() + oy * frac, AntiPush.mc.field_1724.method_23321() + oz * frac, AntiPush.mc.field_1724.method_24828(), AntiPush.mc.field_1724.field_5976));
            }
        }
    }

    private PistonThreat findNearestActivePiston() {
        if (AntiPush.mc.field_1687 == null || AntiPush.mc.field_1724 == null) {
            return null;
        }
        class_243 playerPos = AntiPush.mc.field_1724.method_73189();
        int range = 6;
        class_2338 base = AntiPush.mc.field_1724.method_24515();
        PistonThreat nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (int x = -range; x <= range; ++x) {
            for (int y = -range; y <= range; ++y) {
                for (int z = -range; z <= range; ++z) {
                    double dist;
                    class_2669 pmbe;
                    class_2586 be;
                    class_2338 pos = base.method_10069(x, y, z);
                    class_2680 state = AntiPush.mc.field_1687.method_8320(pos);
                    class_2248 block = state.method_26204();
                    if (block == class_2246.field_10008 && (be = AntiPush.mc.field_1687.method_8321(pos)) instanceof class_2669 && (pmbe = (class_2669)be).method_11501() && pmbe.method_11499(0.0f) < 1.0f) {
                        class_2350 dir = pmbe.method_11506();
                        double dist2 = class_243.method_24953((class_2382)pos).method_1025(playerPos);
                        if (dist2 < nearestDist) {
                            nearestDist = dist2;
                            nearest = new PistonThreat(pos, dir, pmbe);
                        }
                    }
                    if (!(block instanceof class_2665) || ((Boolean)state.method_11654((class_2769)class_2665.field_12191)).booleanValue()) continue;
                    class_2350 facing = (class_2350)state.method_11654((class_2769)class_2665.field_10927);
                    if (!this.isPistonAboutToFire(pos, state) || !((dist = class_243.method_24953((class_2382)pos).method_1025(playerPos)) < nearestDist)) continue;
                    nearestDist = dist;
                    nearest = new PistonThreat(pos, facing, null);
                }
            }
        }
        return nearest;
    }

    private boolean isPistonAboutToFire(class_2338 pistonPos, class_2680 pistonState) {
        class_2350 facing = (class_2350)pistonState.method_11654((class_2769)class_2665.field_10927);
        for (class_2350 dir : class_2350.values()) {
            if (dir == facing) continue;
            class_2338 neighbor = pistonPos.method_10093(dir);
            class_2680 neighborState = AntiPush.mc.field_1687.method_8320(neighbor);
            if (neighborState.method_27852(class_2246.field_10002)) {
                return true;
            }
            if (neighborState.method_27852(class_2246.field_10523)) {
                return true;
            }
            if (!neighborState.method_27852(class_2246.field_10301)) continue;
            return true;
        }
        return false;
    }

    private class_238 computePistonSweepArea(PistonThreat threat) {
        class_2350 dir = threat.pushDirection;
        class_2338 targetPos = threat.position.method_10093(dir);
        class_238 blockBox = new class_238(targetPos);
        return class_4623.method_23362((class_238)blockBox, (class_2350)dir, (double)0.5).method_991(blockBox);
    }

    private void resetSpoof() {
        this.spoofing = false;
        this.accumulatedOffset = 0.0;
        this.spoofAxis = null;
    }

    private boolean isMoving() {
        if (AntiPush.mc.field_1724 == null) {
            return false;
        }
        return AntiPush.mc.field_1724.field_6250 != 0.0f || AntiPush.mc.field_1724.field_6212 != 0.0f || AntiPush.mc.field_1690 != null && (AntiPush.mc.field_1690.field_1894.method_1434() || AntiPush.mc.field_1690.field_1881.method_1434() || AntiPush.mc.field_1690.field_1913.method_1434() || AntiPush.mc.field_1690.field_1849.method_1434());
    }

    private boolean isInsideBlock() {
        return AntiPush.mc.field_1687 != null && AntiPush.mc.field_1687.method_20812((class_1297)AntiPush.mc.field_1724, AntiPush.mc.field_1724.method_5829().method_1011(1.0E-7)).iterator().hasNext();
    }

    @Override
    public String getInfo() {
        if (!this.spoofing) {
            return null;
        }
        return String.format("%.3f %s", this.accumulatedOffset, this.spoofAxis != null ? this.spoofAxis.name() : "");
    }

    private static class PistonThreat {
        final class_2338 position;
        final class_2350 pushDirection;
        final class_2669 blockEntity;

        PistonThreat(class_2338 pos, class_2350 dir, class_2669 be) {
            this.position = pos;
            this.pushDirection = dir;
            this.blockEntity = be;
        }
    }

    private static class EscapeVector {
        final class_2350.class_2351 axis;
        final int sign;
        final double distance;

        EscapeVector(class_2350.class_2351 axis, int sign, double distance) {
            this.axis = axis;
            this.sign = sign;
            this.distance = distance;
        }
    }
}

