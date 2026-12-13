/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1844
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_265
 *  net.minecraft.class_2815
 *  net.minecraft.class_2886
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_408
 *  net.minecraft.class_429
 *  net.minecraft.class_433
 *  net.minecraft.class_490
 *  net.minecraft.class_6880
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_265;
import net.minecraft.class_2815;
import net.minecraft.class_2886;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_408;
import net.minecraft.class_429;
import net.minecraft.class_433;
import net.minecraft.class_490;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public class AutoPotModule
extends Module {
    public static final int ROTATION_PRIORITY = 1000;
    public final Setting<Double> delay = this.num("Delay", Double.valueOf(0.3), Double.valueOf(0.0), Double.valueOf(60.0), 0.1);
    public final Setting<Boolean> speed = this.bool("Speed", false);
    public final Setting<Boolean> resistance = this.bool("Resistance", true);
    public final Setting<Boolean> strength = this.bool("Strength", false);
    public final Setting<Boolean> slowFalling = this.bool("SlowFalling", false);
    public final Setting<Double> frontTick = this.num("FrontTick", Double.valueOf(30.0), Double.valueOf(1.0), Double.valueOf(100.0), 1.0);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", false);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", true);
    public final Setting<Double> groundRange = this.num("GroundRange", Double.valueOf(2.5), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> inventorySwap = this.bool("InventorySwap", true);
    public final Setting<Boolean> fuckScreen = this.bool("FuckScreen", true);
    public final Setting<Boolean> delayCast = this.bool("DelayCast", false);
    public final Setting<Double> castDelay = this.num("CastDelay", Double.valueOf(2.0), Double.valueOf(1.0), Double.valueOf(10.0), 1.0);
    public final Setting<Boolean> smartPitch = this.bool("SmartPitch", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    private final Timer delayTimer = new Timer();
    private class_6880<class_1291> pendingPotion;
    private int castTick;
    private boolean throwing;
    private boolean waitingForRotation;

    public AutoPotModule() {
        super("AutoPot", "Automatically throws splash potions.", Module.Category.PLAYER);
        this.groundRange.setParent(this.onlyGround);
        this.castDelay.setParent(this.delayCast);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 1000 : 0;
    }

    @Override
    public void onDisable() {
        this.pendingPotion = null;
        this.castTick = 0;
        this.throwing = false;
        this.waitingForRotation = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoPotModule.nullCheck()) {
            return;
        }
        this.throwing = false;
        if (this.pendingPotion != null) {
            this.throwing = true;
            if (this.waitingForRotation) {
                return;
            }
            if (this.castTick > 0) {
                --this.castTick;
                return;
            }
            if (this.onlyGround.getValue().booleanValue() && !this.isWithinGroundRange()) {
                return;
            }
            this.executeThrow(this.pendingPotion);
            return;
        }
        if (!this.delayTimer.passedMs((long)(this.delay.getValue() * 1000.0))) {
            return;
        }
        if (!this.isInventoryContext()) {
            return;
        }
        if (this.onlyGround.getValue().booleanValue() && !this.isWithinGroundRange()) {
            return;
        }
        if (this.usingPause.getValue().booleanValue() && AutoPotModule.mc.field_1724.method_6115()) {
            return;
        }
        if (this.resistance.getValue().booleanValue() && this.needsEffect((class_6880<class_1291>)class_1294.field_5907, true, 2) && this.tryThrow((class_6880<class_1291>)class_1294.field_5907)) {
            return;
        }
        if (this.speed.getValue().booleanValue() && this.needsEffect((class_6880<class_1291>)class_1294.field_5904, false, 0) && this.tryThrow((class_6880<class_1291>)class_1294.field_5904)) {
            return;
        }
        if (this.strength.getValue().booleanValue() && this.needsEffect((class_6880<class_1291>)class_1294.field_5910, false, 0) && this.tryThrow((class_6880<class_1291>)class_1294.field_5910)) {
            return;
        }
        if (this.slowFalling.getValue().booleanValue() && this.needsEffect((class_6880<class_1291>)class_1294.field_5906, false, 0)) {
            this.tryThrow((class_6880<class_1291>)class_1294.field_5906);
        }
    }

    private boolean needsEffect(class_6880<class_1291> effect, boolean checkAmplifier, int minimumAmplifier) {
        class_1293 instance = AutoPotModule.mc.field_1724.method_6112(effect);
        if (instance == null) {
            return true;
        }
        if (checkAmplifier && instance.method_5578() < minimumAmplifier) {
            return true;
        }
        return instance.method_5584() <= this.frontTick.getValue().intValue() + 2;
    }

    private boolean tryThrow(class_6880<class_1291> effect) {
        if (!(AutoPotModule.findPotion(effect) != -1 || this.inventorySwap.getValue().booleanValue() && AutoPotModule.findPotionInventorySlot(effect) != -1)) {
            return false;
        }
        if (this.delayCast.getValue().booleanValue()) {
            this.pendingPotion = effect;
            this.castTick = this.castDelay.getValue().intValue();
            this.throwing = true;
        } else {
            this.pendingPotion = effect;
            this.executeThrow(effect);
        }
        return true;
    }

    private void executeThrow(class_6880<class_1291> effect) {
        RotateMode mode = this.resolveRotateMode();
        Angles targetAngles = this.calculateTargetAngles();
        Runnable throwPotion = () -> {
            try {
                this.throwPotion(effect, targetAngles);
            }
            finally {
                this.pendingPotion = null;
                this.castTick = 0;
                this.throwing = false;
                this.waitingForRotation = false;
                if (OyVey.rotationManager != null && (mode == RotateMode.SMOOTH || mode == RotateMode.ONTICK)) {
                    OyVey.rotationManager.cancel(this);
                }
            }
        };
        if (mode == RotateMode.NONE) {
            throwPotion.run();
        } else if (mode == RotateMode.C06) {
            OyVey.rotationManager.rotateC06(targetAngles, 1000, throwPotion);
        } else {
            this.waitingForRotation = true;
            OyVey.rotationManager.sync(targetAngles, 1000, throwPotion, mode.toClientMode(), this, () -> this.isEnabled() && this.pendingPotion == effect);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void throwPotion(class_6880<class_1291> effect, Angles angles) {
        if (this.onlyGround.getValue().booleanValue() && !this.isWithinGroundRange()) {
            return;
        }
        boolean used = false;
        if (this.inventorySwap.getValue().booleanValue() && AutoPotModule.findPotionInventorySlot(effect) != -1 && OyVey.switchManager.switchTo(stack -> AutoPotModule.isPotionWithEffect(stack, effect), AntiCheatModule.SwitchMode.INVENTORY)) {
            try {
                this.sendPotionUse(angles);
                used = true;
            }
            finally {
                OyVey.switchManager.revert();
            }
        }
        if (!used && AutoPotModule.findPotion(effect) != -1 && OyVey.switchManager.switchTo(stack -> AutoPotModule.isPotionWithEffect(stack, effect), AntiCheatModule.SwitchMode.SILENT)) {
            try {
                this.sendPotionUse(angles);
            }
            finally {
                OyVey.switchManager.revert();
            }
        }
        this.delayTimer.reset();
    }

    private boolean isWithinGroundRange() {
        class_243 end;
        if (AutoPotModule.mc.field_1724.method_24828()) {
            return true;
        }
        double range = this.groundRange.getValue();
        if (range <= 0.0 || AutoPotModule.mc.field_1687 == null) {
            return false;
        }
        double feetY = AutoPotModule.mc.field_1724.method_5829().field_1322;
        class_243 start = new class_243(AutoPotModule.mc.field_1724.method_23317(), feetY + 1.0E-4, AutoPotModule.mc.field_1724.method_23321());
        class_3965 hit = AutoPotModule.mc.field_1687.method_17742(new class_3959(start, end = new class_243(AutoPotModule.mc.field_1724.method_23317(), feetY - range, AutoPotModule.mc.field_1724.method_23321()), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AutoPotModule.mc.field_1724));
        if (!(hit instanceof class_3965) || hit.method_17783() != class_239.class_240.field_1332) {
            return false;
        }
        double distance = feetY - hit.method_17784().field_1351;
        return distance >= -1.0E-4 && distance <= range + 1.0E-4;
    }

    private void sendPotionUse(Angles angles) {
        if (this.fuckScreen.getValue().booleanValue()) {
            AutoPotModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2815(AutoPotModule.mc.field_1724.field_7512.field_7763));
        }
        AutoPotModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2886(class_1268.field_5808, 0, angles.yRot(), angles.xRot()));
    }

    private Angles calculateTargetAngles() {
        float defaultYaw = AutoPotModule.mc.field_1724.method_36454();
        if (!this.smartPitch.getValue().booleanValue() || AutoPotModule.mc.field_1687 == null) {
            return new Angles(defaultYaw, 90.0f);
        }
        class_243 eyePos = AutoPotModule.mc.field_1724.method_33571();
        double feetY = AutoPotModule.mc.field_1724.method_23318();
        class_238 scanBox = AutoPotModule.mc.field_1724.method_5829().method_1009(1.5, 0.0, 1.5).method_1012(0.0, -2.0, 0.0);
        class_2338 minPos = class_2338.method_49637((double)scanBox.field_1323, (double)scanBox.field_1322, (double)scanBox.field_1321);
        class_2338 maxPos = class_2338.method_49637((double)scanBox.field_1320, (double)scanBox.field_1325, (double)scanBox.field_1324);
        class_243 bestTarget = null;
        double bestScore = Double.MAX_VALUE;
        for (class_2338 pos : class_2338.method_10097((class_2338)minPos, (class_2338)maxPos)) {
            class_265 shape = AutoPotModule.mc.field_1687.method_8320(pos).method_26220((class_1922)AutoPotModule.mc.field_1687, pos);
            if (shape.method_1110()) continue;
            class_238 box = shape.method_1107().method_996(pos);
            for (class_2350 direction : class_2350.values()) {
                double score;
                class_3965 blockHit;
                class_243 faceCenter;
                class_3965 clipResult;
                if (direction == class_2350.field_11033 || ((clipResult = AutoPotModule.mc.field_1687.method_17742(new class_3959(eyePos, faceCenter = AutoPotModule.getFaceCenter(box, direction), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AutoPotModule.mc.field_1724))).method_17783() != class_239.class_240.field_1332 ? clipResult.method_17783() != class_239.class_240.field_1333 : !(blockHit = clipResult).method_17777().equals((Object)pos)) || !((score = this.evaluateTargetScore(direction, faceCenter, feetY)) < bestScore)) continue;
                bestScore = score;
                bestTarget = faceCenter;
            }
        }
        if (bestTarget == null) {
            return new Angles(defaultYaw, 90.0f);
        }
        return Angles.pos(bestTarget);
    }

    private static class_243 getFaceCenter(class_238 box, class_2350 direction) {
        return switch (direction) {
            default -> throw new MatchException(null, null);
            case class_2350.field_11036 -> new class_243((box.field_1323 + box.field_1320) / 2.0, box.field_1325, (box.field_1321 + box.field_1324) / 2.0);
            case class_2350.field_11043 -> new class_243((box.field_1323 + box.field_1320) / 2.0, (box.field_1322 + box.field_1325) / 2.0, box.field_1321);
            case class_2350.field_11035 -> new class_243((box.field_1323 + box.field_1320) / 2.0, (box.field_1322 + box.field_1325) / 2.0, box.field_1324);
            case class_2350.field_11039 -> new class_243(box.field_1323, (box.field_1322 + box.field_1325) / 2.0, (box.field_1321 + box.field_1324) / 2.0);
            case class_2350.field_11034 -> new class_243(box.field_1320, (box.field_1322 + box.field_1325) / 2.0, (box.field_1321 + box.field_1324) / 2.0);
            case class_2350.field_11033 -> new class_243((box.field_1323 + box.field_1320) / 2.0, box.field_1322, (box.field_1321 + box.field_1324) / 2.0);
        };
    }

    private double evaluateTargetScore(class_2350 direction, class_243 faceCenter, double feetY) {
        double distSq = faceCenter.method_1028(AutoPotModule.mc.field_1724.method_23317(), feetY, AutoPotModule.mc.field_1724.method_23321());
        double basePriority = direction == class_2350.field_11036 ? (faceCenter.field_1351 <= feetY + 0.1 && faceCenter.field_1351 >= feetY - 0.6 ? 0.0 : 100.0) : 500.0;
        return basePriority + distSq;
    }

    private RotateMode resolveRotateMode() {
        if (this.rotateMode.getValue() != RotateMode.DEFAULT) {
            return this.rotateMode.getValue();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        if (settings == null) {
            return RotateMode.NONE;
        }
        return switch (settings.rotateMode.getValue()) {
            default -> throw new MatchException(null, null);
            case AntiCheatModule.RotateMode.NONE -> RotateMode.NONE;
            case AntiCheatModule.RotateMode.SMOOTH -> RotateMode.SMOOTH;
            case AntiCheatModule.RotateMode.ONTICK -> RotateMode.ONTICK;
            case AntiCheatModule.RotateMode.C06 -> RotateMode.C06;
        };
    }

    private boolean isInventoryContext() {
        return AutoPotModule.mc.field_1755 == null || AutoPotModule.mc.field_1755 instanceof class_429 || AutoPotModule.mc.field_1755 instanceof class_408 || AutoPotModule.mc.field_1755 instanceof class_490 || AutoPotModule.mc.field_1755 instanceof class_433;
    }

    private static boolean isPotionWithEffect(class_1799 stack, class_6880<class_1291> effect) {
        if (!stack.method_31574(class_1802.field_8436)) {
            return false;
        }
        class_1844 contents = (class_1844)stack.method_58695(class_9334.field_49651, (Object)class_1844.field_49274);
        for (class_1293 potionEffect : contents.method_57397()) {
            if (potionEffect.method_5579() != effect) continue;
            return true;
        }
        return false;
    }

    public static int findPotion(class_6880<class_1291> effect) {
        for (int slot = 0; slot < 9; ++slot) {
            if (!AutoPotModule.isPotionWithEffect(AutoPotModule.mc.field_1724.method_31548().method_5438(slot), effect)) continue;
            return slot;
        }
        return -1;
    }

    public static int findPotionInventorySlot(class_6880<class_1291> effect) {
        for (int slot = 35; slot >= 9; --slot) {
            if (!AutoPotModule.isPotionWithEffect(AutoPotModule.mc.field_1724.method_31548().method_5438(slot), effect)) continue;
            return slot;
        }
        return -1;
    }

    public boolean isActivelyThrowing() {
        return this.throwing || this.pendingPotion != null;
    }

    @Override
    public String getInfo() {
        if (this.pendingPotion != null) {
            return "Throwing";
        }
        return this.throwing ? "Active" : null;
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return this == SMOOTH ? AntiCheatModule.RotateMode.SMOOTH : AntiCheatModule.RotateMode.ONTICK;
        }
    }
}

