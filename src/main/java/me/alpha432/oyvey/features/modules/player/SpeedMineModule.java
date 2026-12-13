/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1511
 *  net.minecraft.class_1531
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_2868
 *  net.minecraft.class_2885
 *  net.minecraft.class_3486
 *  net.minecraft.class_3489
 *  net.minecraft.class_3965
 *  net.minecraft.class_5321
 *  net.minecraft.class_638
 *  net.minecraft.class_7202
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.ducks.network.IPlayerMovePacket;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCevModule;
import me.alpha432.oyvey.features.modules.combat.HoleKickModule;
import me.alpha432.oyvey.features.modules.combat.MaceGodModule;
import me.alpha432.oyvey.features.modules.player.SwitchEatModule;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_2846;
import net.minecraft.class_2868;
import net.minecraft.class_2885;
import net.minecraft.class_3486;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_7202;

public class SpeedMineModule
extends Module {
    public static final int ROTATION_PRIORITY = 900;
    public static SpeedMineModule INSTANCE;
    public static class_2338 secondPos;
    public static double progress;
    public static boolean ghost;
    public static boolean complete;
    public static volatile class_2338 noCollideTarget;
    public final Setting<Page> page = this.mode("Page", Page.PLACE);
    public final Setting<Boolean> noGhostHand = this.bool("1.21", false);
    public final Setting<Boolean> noCollide = this.bool("NoCollide", false);
    public final Setting<Double> range = this.num("Range", Double.valueOf(6.0), Double.valueOf(3.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> stopDelay = this.num("StopDelay", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(500.0), 1.0);
    public final Setting<Double> startDelay = this.num("StartDelay", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(500.0), 1.0);
    public final Setting<Double> damage = this.num("Damage", Double.valueOf(0.64), Double.valueOf(0.0), Double.valueOf(2.0), 0.01);
    public final Setting<Integer> maxBreak = this.num("MaxBreak", 20, 0, 20);
    public final Setting<Timing> timing = this.mode("Timing", Timing.ALL);
    public final Setting<Boolean> grimDisabler = this.bool("GrimDisabler", false);
    public final Setting<Boolean> instant = this.bool("Instant", true);
    public final Setting<Boolean> wait = this.bool("Wait", true);
    public final Setting<Boolean> mineAir = this.bool("MineAir", true);
    public final Setting<Boolean> doubleBreak = this.bool("DoubleBreak", true);
    public final Setting<Boolean> doubleMineSwitcher = this.bool("DoubleMineSwitcher", true);
    public final Setting<Double> keepTime = this.num("KeepTime", Double.valueOf(600.0), Double.valueOf(0.0), Double.valueOf(2000.0), 1.0);
    public final Setting<Double> minHealth = this.num("MinHealth", Double.valueOf(8.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.5);
    public final Setting<Boolean> healthAbsorb = this.bool("HealthAbsorb", true);
    public final Setting<Boolean> enemyCheck = this.bool("EnemyCheck", true);
    public final Setting<Double> enemyRange = this.num("EnemyRange", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(30.0), 0.5);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<Double> doubleBreakDelay = this.num("DoubleDelay", Double.valueOf(50.0), Double.valueOf(0.0), Double.valueOf(500.0), 1.0);
    public final Setting<Double> doubleStart = this.num("Start", Double.valueOf(0.9), Double.valueOf(0.0), Double.valueOf(2.0), 0.01);
    public final Setting<Double> timeOut = this.num("TimeOut", Double.valueOf(1.52), Double.valueOf(0.0), Double.valueOf(2.0), 0.01);
    public final Setting<Boolean> setAir = this.bool("SetAir", false);
    public final Setting<Boolean> swing = this.bool("Swing", false);
    public final Setting<Boolean> endSwing = this.bool("EndSwing", false);
    public final Setting<SwingSide> swingSide = this.mode("SwingSide", SwingSide.SERVER);
    public final Setting<Boolean> unbreakableCancel = this.bool("UnbreakableCancel", false);
    public final Setting<Boolean> switchReset = this.bool("SwitchReset", false);
    public final Setting<Boolean> preferWeb = this.bool("PreferWeb", false);
    public final Setting<Boolean> preferHead = this.bool("PreferHead", true);
    public final Setting<Boolean> farCancel = this.bool("FarCancel", true);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", false);
    public final Setting<Boolean> webBypass = this.bool("WebBypass", false);
    public final Setting<Boolean> noWeb = this.bool("NoWeb", false);
    public final Setting<Boolean> checkWeb = this.bool("CheckWeb", false);
    public final Setting<Boolean> checkGround = this.bool("CheckGround", false);
    public final Setting<Boolean> smart = this.bool("Smart", true);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", true);
    public final Setting<Boolean> macePause = this.bool("MacePause", true);
    public final Setting<Boolean> allowOffhand = this.bool("AllowOffhand", true);
    public final Setting<Boolean> bypassGround = this.bool("BypassGround", true);
    public final Setting<Double> bypassTime = this.num("BypassTime", Double.valueOf(800.0), Double.valueOf(0.0), Double.valueOf(2000.0), 1.0);
    public final Setting<Bind> pause = this.key("Pause", Bind.none());
    public final Setting<Boolean> startRotate = this.bool("StartRotate", true);
    public final Setting<Boolean> endRotate = this.bool("EndRotate", true);
    public final Setting<Boolean> doubleEndRotate = this.bool("DoubleEndRotate", true);
    public final Setting<Boolean> doubleStartRotate = this.bool("DoubleStartRotate", false);
    public final Setting<Double> syncTime = this.num("Sync", Double.valueOf(300.0), Double.valueOf(0.0), Double.valueOf(1000.0), 1.0);
    public final Setting<Boolean> yawStep = this.bool("YawStep", true);
    public final Setting<Boolean> fallFlying = this.bool("FallFlying", true);
    public final Setting<Double> steps = this.num("Steps", Double.valueOf(1.0), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Boolean> onlyLooking = this.bool("OnlyLooking", false);
    public final Setting<Double> fov = this.num("Fov", Double.valueOf(360.0), Double.valueOf(0.0), Double.valueOf(360.0), 0.1);
    public final Setting<Double> priority = this.num("Priority", Double.valueOf(100.0), Double.valueOf(0.0), Double.valueOf(1000000.0), 1.0);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<Boolean> crystal = this.bool("Crystal", true);
    public final Setting<Boolean> onlyCev = this.bool("OnlyCev", false);
    public final Setting<Boolean> waitPlace = this.bool("WaitPlace", true);
    public final Setting<Boolean> spamPlace = this.bool("SpamPlace", false);
    public final Setting<Boolean> afterBreak = this.bool("AfterBreak", true);
    public final Setting<Boolean> detectProgress = this.bool("DetectProgress", true);
    public final Setting<Double> crystalProgress = this.num("Progress", Double.valueOf(0.9), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Bind> obsidian = this.key("Obsidian", Bind.none());
    public final Setting<Bind> enderChest = this.key("EnderChest", Bind.none());
    public final Setting<Boolean> placeRotate = this.bool("PlaceRotate", true);
    public final Setting<Double> placeDelay = this.num("PlaceDelay", Double.valueOf(100.0), Double.valueOf(0.0), Double.valueOf(1000.0), 1.0);
    public final Setting<Boolean> checkDouble = this.bool("CheckDouble", true);
    public final Setting<Animation> animation = this.mode("Animation", Animation.UP);
    public final Setting<MineEasing> ease = this.mode("Ease", MineEasing.CUBIC_OUT);
    public final Setting<MineEasing> fadeEase = this.mode("FadeEase", MineEasing.CUBIC_IN_OUT);
    public final Setting<Double> expandLine = this.num("ExpandLine", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Color> startFill = this.color("StartFill", 98, 207, 216, 21);
    public final Setting<Color> startOutline = this.color("StartOutline", 105, 216, 216, 255);
    public final Setting<Color> endFill = this.color("EndFill", 98, 207, 216, 21);
    public final Setting<Color> endOutline = this.color("EndOutline", 105, 216, 216, 255);
    public final Setting<Color> doubleStartFill = this.color("DoubleStartFill", 98, 207, 216, 21);
    public final Setting<Color> doubleStartOutline = this.color("DoubleStartOutline", 105, 216, 216, 255);
    public final Setting<Color> doubleEndFill = this.color("DoubleEndFill", 98, 207, 216, 21);
    public final Setting<Color> doubleEndOutline = this.color("DoubleEndOutline", 105, 216, 216, 255);
    public final Setting<Boolean> text = this.bool("Text", true);
    public final Setting<Double> textScale = this.num("TextScale", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(5.0), 0.1);
    public final Setting<Boolean> box = this.bool("Box", true);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    private final Timer mineTimer = new Timer();
    private final Timer secondTimer = new Timer();
    private final Timer delayTimer = new Timer();
    private final Timer startTimer = new Timer();
    private final Timer placeTimer = new Timer();
    private final DecimalFormat decimal = new DecimalFormat("0.0");
    private class_2338 breakPos;
    private class_2350 breakSide;
    private class_2350 secondSide;
    private boolean startPacket;
    private boolean secondStartSent;
    private boolean secondBootstrapSent;
    private boolean secondSent;
    public boolean manualTarget = false;
    private boolean pendingMainStop;
    private boolean pendingSecondStop;
    private boolean waitingForCrystal;
    private boolean sendGroundPacket;
    private boolean sendingGrimStop;
    private int breakNumber;
    private double breakFinalTime = Double.MAX_VALUE;
    private double secondFinalTime = Double.MAX_VALUE;
    private long lastEndBreak;
    private long mainGeneration;
    private long secondGeneration;
    private Runnable deferredMainStop;
    private Runnable deferredSecondStop;
    private int revertSlot = -1;
    private long revertTime = -1L;

    public SpeedMineModule() {
        super("SpeedMine", "ForeverHack packet mining and DoubleBreak.", Module.Category.PLAYER);
        INSTANCE = this;
        this.configureVisibility();
        this.configureParents();
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        if (eventType == TickEvent.Pre.class || eventType == TickEvent.Post.class) {
            return 900;
        }
        return eventType == PacketEvent.Send.class ? -200 : 0;
    }

    private void configureVisibility() {
        this.noGhostHand.setVisibility(value -> this.on(Page.GENERAL));
        this.noCollide.setVisibility(value -> this.on(Page.GENERAL));
        this.range.setVisibility(value -> this.on(Page.GENERAL));
        this.stopDelay.setVisibility(value -> this.on(Page.GENERAL));
        this.startDelay.setVisibility(value -> this.on(Page.GENERAL));
        this.damage.setVisibility(value -> this.on(Page.GENERAL));
        this.maxBreak.setVisibility(value -> this.on(Page.GENERAL));
        this.timing.setVisibility(value -> this.on(Page.GENERAL));
        this.grimDisabler.setVisibility(value -> this.on(Page.GENERAL));
        this.instant.setVisibility(value -> this.on(Page.GENERAL));
        this.wait.setVisibility(value -> this.on(Page.GENERAL) && this.instant.getValue() == false);
        this.mineAir.setVisibility(value -> this.on(Page.GENERAL) && this.wait.getValue() != false && this.instant.getValue() == false);
        this.doubleBreak.setVisibility(value -> this.on(Page.GENERAL));
        this.doubleMineSwitcher.setVisibility(value -> this.on(Page.GENERAL));
        this.keepTime.setVisibility(value -> this.on(Page.GENERAL) && this.doubleMineSwitcher.getValue() != false);
        this.minHealth.setVisibility(value -> this.on(Page.GENERAL) && this.doubleMineSwitcher.getValue() != false);
        this.healthAbsorb.setVisibility(value -> this.on(Page.GENERAL) && this.doubleMineSwitcher.getValue() != false);
        this.enemyCheck.setVisibility(value -> this.on(Page.GENERAL) && this.doubleMineSwitcher.getValue() != false);
        this.enemyRange.setVisibility(value -> this.on(Page.GENERAL) && this.doubleMineSwitcher.getValue() != false && this.enemyCheck.getValue() != false);
        this.switchMode.setVisibility(value -> this.on(Page.GENERAL));
        this.doubleBreakDelay.setVisibility(value -> this.on(Page.GENERAL));
        this.doubleStart.setVisibility(value -> this.on(Page.GENERAL));
        this.timeOut.setVisibility(value -> this.on(Page.GENERAL));
        this.setAir.setVisibility(value -> this.on(Page.GENERAL));
        this.swing.setVisibility(value -> this.on(Page.GENERAL));
        this.endSwing.setVisibility(value -> this.on(Page.GENERAL));
        this.swingSide.setVisibility(value -> this.on(Page.GENERAL));
        this.unbreakableCancel.setVisibility(value -> this.on(Page.CHECK));
        this.switchReset.setVisibility(value -> this.on(Page.CHECK));
        this.preferWeb.setVisibility(value -> this.on(Page.CHECK));
        this.preferHead.setVisibility(value -> this.on(Page.CHECK));
        this.farCancel.setVisibility(value -> this.on(Page.CHECK));
        this.onlyGround.setVisibility(value -> this.on(Page.CHECK));
        this.webBypass.setVisibility(value -> this.on(Page.CHECK));
        this.noWeb.setVisibility(value -> this.on(Page.CHECK));
        this.checkWeb.setVisibility(value -> this.on(Page.CHECK));
        this.checkGround.setVisibility(value -> this.on(Page.CHECK));
        this.smart.setVisibility(value -> this.on(Page.CHECK));
        this.usingPause.setVisibility(value -> this.on(Page.CHECK));
        this.allowOffhand.setVisibility(value -> this.on(Page.CHECK));
        this.bypassGround.setVisibility(value -> this.on(Page.CHECK));
        this.bypassTime.setVisibility(value -> this.on(Page.CHECK));
        this.pause.setVisibility(value -> this.on(Page.CHECK));
        this.startRotate.setVisibility(value -> this.on(Page.ROTATION));
        this.endRotate.setVisibility(value -> this.on(Page.ROTATION));
        this.doubleEndRotate.setVisibility(value -> this.on(Page.ROTATION));
        this.doubleStartRotate.setVisibility(value -> this.on(Page.ROTATION));
        this.syncTime.setVisibility(value -> this.on(Page.ROTATION));
        this.yawStep.setVisibility(value -> this.on(Page.ROTATION));
        this.fallFlying.setVisibility(value -> this.on(Page.ROTATION));
        this.steps.setVisibility(value -> this.on(Page.ROTATION));
        this.onlyLooking.setVisibility(value -> this.on(Page.ROTATION));
        this.fov.setVisibility(value -> this.on(Page.ROTATION));
        this.priority.setVisibility(value -> this.on(Page.ROTATION));
        this.rotateMode.setVisibility(value -> this.on(Page.ROTATION));
        this.crystal.setVisibility(value -> this.on(Page.PLACE));
        this.onlyCev.setVisibility(value -> this.on(Page.PLACE));
        this.waitPlace.setVisibility(value -> this.on(Page.PLACE));
        this.spamPlace.setVisibility(value -> this.on(Page.PLACE));
        this.afterBreak.setVisibility(value -> this.on(Page.PLACE));
        this.detectProgress.setVisibility(value -> this.on(Page.PLACE));
        this.crystalProgress.setVisibility(value -> this.on(Page.PLACE));
        this.obsidian.setVisibility(value -> this.on(Page.PLACE));
        this.enderChest.setVisibility(value -> this.on(Page.PLACE));
        this.placeRotate.setVisibility(value -> this.on(Page.PLACE));
        this.placeDelay.setVisibility(value -> this.on(Page.PLACE));
        this.checkDouble.setVisibility(value -> this.on(Page.RENDER));
        this.animation.setVisibility(value -> this.on(Page.RENDER));
        this.ease.setVisibility(value -> this.on(Page.RENDER));
        this.fadeEase.setVisibility(value -> this.on(Page.RENDER));
        this.expandLine.setVisibility(value -> this.on(Page.RENDER));
        this.startFill.setVisibility(value -> this.on(Page.RENDER));
        this.startOutline.setVisibility(value -> this.on(Page.RENDER));
        this.endFill.setVisibility(value -> this.on(Page.RENDER));
        this.endOutline.setVisibility(value -> this.on(Page.RENDER));
        this.doubleStartFill.setVisibility(value -> this.on(Page.RENDER));
        this.doubleStartOutline.setVisibility(value -> this.on(Page.RENDER));
        this.doubleEndFill.setVisibility(value -> this.on(Page.RENDER));
        this.doubleEndOutline.setVisibility(value -> this.on(Page.RENDER));
        this.text.setVisibility(value -> this.on(Page.RENDER));
        this.textScale.setVisibility(value -> this.on(Page.RENDER));
        this.box.setVisibility(value -> this.on(Page.RENDER));
        this.outline.setVisibility(value -> this.on(Page.RENDER));
    }

    private void configureParents() {
        this.doubleMineSwitcher.setParent(this.doubleBreak);
        this.keepTime.setParent(this.doubleMineSwitcher);
        this.minHealth.setParent(this.doubleMineSwitcher);
        this.healthAbsorb.setParent(this.doubleMineSwitcher);
        this.enemyCheck.setParent(this.doubleMineSwitcher);
        this.enemyRange.setParent(this.enemyCheck);
        this.doubleBreakDelay.setParent(this.doubleBreak);
        this.doubleStart.setParent(this.doubleBreak);
        this.timeOut.setParent(this.doubleBreak);
        this.doubleEndRotate.setParent(this.doubleBreak);
        this.doubleStartRotate.setParent(this.doubleBreak);
        this.allowOffhand.setParent(this.usingPause);
        this.bypassTime.setParent(this.bypassGround);
        this.fallFlying.setParent(this.yawStep);
        this.steps.setParent(this.yawStep);
        this.onlyLooking.setParent(this.yawStep);
        this.fov.setParent(this.onlyLooking);
        this.onlyCev.setParent(this.crystal);
        this.waitPlace.setParent(this.crystal);
        this.spamPlace.setParent(this.crystal);
        this.afterBreak.setParent(this.crystal);
        this.detectProgress.setParent(this.crystal);
        this.crystalProgress.setParent(this.detectProgress);
        this.textScale.setParent(this.text);
    }

    private boolean on(Page expected) {
        return this.page.getValue() == expected;
    }

    private boolean isLowHealth() {
        double min = this.minHealth.getValue();
        if (min <= 0.0 || SpeedMineModule.mc.field_1724 == null) {
            return false;
        }
        float hp = SpeedMineModule.mc.field_1724.method_6032();
        if (this.healthAbsorb.getValue().booleanValue()) {
            hp += SpeedMineModule.mc.field_1724.method_6067();
        }
        return (double)hp < min;
    }

    private boolean hasEnemyNearby() {
        if (SpeedMineModule.mc.field_1687 == null || SpeedMineModule.mc.field_1724 == null) {
            return false;
        }
        double rangeSq = this.enemyRange.getValue() * this.enemyRange.getValue();
        for (class_1657 p : SpeedMineModule.mc.field_1687.method_18456()) {
            if (p == SpeedMineModule.mc.field_1724 || !p.method_5805() || p.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !(SpeedMineModule.mc.field_1724.method_5858((class_1297)p) <= rangeSq)) continue;
            return true;
        }
        return false;
    }

    private boolean shouldBlockSwitch() {
        if (!this.isLowHealth()) {
            return false;
        }
        return this.enemyCheck.getValue() == false || this.hasEnemyNearby();
    }

    @Override
    public void onEnable() {
        this.resetAll();
    }

    @Override
    public void onDisable() {
        this.forceRevertSlot();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
        this.resetAll();
    }

    private void resetAll() {
        this.forceRevertSlot();
        this.breakPos = null;
        noCollideTarget = null;
        this.breakSide = null;
        secondPos = null;
        this.secondSide = null;
        this.startPacket = false;
        this.secondStartSent = false;
        this.secondBootstrapSent = false;
        this.secondSent = false;
        this.manualTarget = false;
        this.pendingMainStop = false;
        this.pendingSecondStop = false;
        this.deferredMainStop = null;
        this.deferredSecondStop = null;
        this.waitingForCrystal = false;
        this.sendGroundPacket = false;
        ghost = false;
        complete = false;
        progress = 0.0;
        this.breakNumber = 0;
        this.breakFinalTime = Double.MAX_VALUE;
        this.secondFinalTime = Double.MAX_VALUE;
        ++this.mainGeneration;
        ++this.secondGeneration;
    }

    public static class_2338 getBreakPos() {
        return INSTANCE != null && INSTANCE.isEnabled() ? SpeedMineModule.INSTANCE.breakPos : null;
    }

    public class_2338 getCurrentPos() {
        return this.breakPos;
    }

    public class_2338 getDoublePos() {
        return secondPos;
    }

    public void breakCurrentInstant() {
        if (this.breakPos != null && !this.isAir(this.breakPos)) {
            this.stopMain();
        }
    }

    public static boolean isInstantReady(class_2338 pos) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || pos == null) {
            return false;
        }
        if (pos.equals((Object)SpeedMineModule.INSTANCE.breakPos)) {
            if (ghost) {
                return true;
            }
            if (complete) {
                return true;
            }
            if (progress >= 1.0) {
                return true;
            }
            if (SpeedMineModule.INSTANCE.breakFinalTime != Double.MAX_VALUE && SpeedMineModule.INSTANCE.mineTimer.passedMs((long)SpeedMineModule.INSTANCE.breakFinalTime)) {
                return true;
            }
        }
        if (SpeedMineModule.INSTANCE.doubleBreak.getValue().booleanValue() && pos.equals((Object)secondPos)) {
            if (SpeedMineModule.INSTANCE.secondSent) {
                return true;
            }
            if (SpeedMineModule.INSTANCE.secondFinalTime != Double.MAX_VALUE && SpeedMineModule.INSTANCE.secondTimer.passedMs((long)SpeedMineModule.INSTANCE.secondFinalTime)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMining(class_2338 pos) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || pos == null) {
            return false;
        }
        return pos.equals((Object)SpeedMineModule.INSTANCE.breakPos) || SpeedMineModule.INSTANCE.doubleBreak.getValue() != false && pos.equals((Object)secondPos);
    }

    public static void setSecondPos(class_2338 pos) {
        if (INSTANCE != null) {
            INSTANCE.setSecondary(pos);
        }
    }

    private void setSecondary(class_2338 pos) {
        secondPos = pos == null ? null : pos.method_10062();
        this.secondSide = null;
        this.secondStartSent = false;
        this.secondBootstrapSent = false;
        this.secondSent = false;
        this.pendingSecondStop = false;
        this.deferredSecondStop = null;
        this.secondTimer.reset();
        ++this.secondGeneration;
    }

    public static boolean handleManualAttack(class_2338 pos, class_2350 side) {
        SpeedMineModule module = INSTANCE;
        if (module == null || !module.isEnabled() || SpeedMineModule.nullCheck() || SpeedMineModule.mc.field_1724.method_68878()) {
            return false;
        }
        if (module.isUsingPaused()) {
            return false;
        }
        boolean selected = module.selectTarget(pos, side, true, true);
        if (selected) {
            module.manualTarget = true;
        }
        return selected;
    }

    public void mine(class_2338 pos) {
        if (SpeedMineModule.nullCheck() || pos == null || !this.isEnabled()) {
            return;
        }
        if (SpeedMineModule.mc.field_1724.method_68878()) {
            SpeedMineModule.mc.field_1761.method_2910(pos, this.getClickSide(pos));
            return;
        }
        if (this.manualTarget && this.shouldPauseForManualTarget()) {
            return;
        }
        if (pos.equals((Object)this.breakPos)) {
            return;
        }
        this.selectTarget(pos, null, false, true);
    }

    private boolean selectTarget(class_2338 pos, class_2350 side, boolean manual, boolean startImmediately) {
        class_2350 resolvedSide;
        if (pos == null || pos.equals((Object)this.breakPos) || this.isAir(pos) || SpeedMineModule.unbreakable(pos) || !this.inRange(pos)) {
            return false;
        }
        if (this.noWeb.getValue().booleanValue() && this.isWeb(pos)) {
            return false;
        }
        if (this.preferWeb.getValue().booleanValue() && this.isWeb(this.breakPos)) {
            return false;
        }
        if (this.preferHead.getValue().booleanValue() && this.isHeadTarget(this.breakPos)) {
            return false;
        }
        class_2350 class_23502 = resolvedSide = side == null ? this.getClickSideStrict(pos) : side;
        if (resolvedSide == null) {
            return false;
        }
        this.breakPos = pos.method_10062();
        this.breakSide = resolvedSide;
        this.manualTarget = manual;
        this.startPacket = false;
        this.pendingMainStop = false;
        this.deferredMainStop = null;
        this.waitingForCrystal = false;
        this.breakNumber = 0;
        ghost = false;
        complete = false;
        progress = 0.0;
        noCollideTarget = null;
        this.mineTimer.reset();
        this.startTimer.reset();
        ++this.mainGeneration;
        if (startImmediately && this.startTimer.passedMs(this.startDelay.getValue().longValue())) {
            this.startMain();
        }
        return true;
    }

    public boolean shouldPauseForManualTarget() {
        if (!this.manualTarget) {
            return false;
        }
        if (this.breakPos == null || this.isAir(this.breakPos) || SpeedMineModule.unbreakable(this.breakPos) || !this.inRange(this.breakPos)) {
            this.manualTarget = false;
            return false;
        }
        return true;
    }

    private boolean shouldPauseForMace() {
        return this.macePause.getValue() != false && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (SpeedMineModule.nullCheck() || this.shouldPauseForMace()) {
            return;
        }
        this.handleRevertSlot();
        this.runDeferredStops();
        if (this.timing.getValue() != Timing.POST) {
            this.updateMining();
        }
        this.refreshNoCollideTarget();
    }

    @Subscribe
    public void onPostTick(TickEvent.Post event) {
        if (SpeedMineModule.nullCheck() || this.shouldPauseForMace()) {
            return;
        }
        this.handleRevertSlot();
        if (this.timing.getValue() != Timing.PRE) {
            this.updateMining();
        }
        this.refreshNoCollideTarget();
    }

    private void refreshNoCollideTarget() {
        noCollideTarget = this.noCollide.getValue() != false && progress >= 1.0 && this.breakPos != null ? this.breakPos : null;
    }

    private void runDeferredStops() {
        Runnable action;
        if (this.deferredMainStop != null) {
            action = this.deferredMainStop;
            this.deferredMainStop = null;
            action.run();
        }
        if (this.deferredSecondStop != null) {
            action = this.deferredSecondStop;
            this.deferredSecondStop = null;
            action.run();
        }
    }

    private void handleRevertSlot() {
        if (this.revertSlot != -1 && (this.shouldBlockSwitch() || System.currentTimeMillis() >= this.revertTime)) {
            if (SpeedMineModule.mc.field_1724 != null && SpeedMineModule.mc.field_1724.field_3944 != null) {
                SpeedMineModule.mc.field_1724.method_31548().method_61496(this.revertSlot);
                SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(this.revertSlot));
            }
            this.revertSlot = -1;
            this.revertTime = -1L;
        }
    }

    private void forceRevertSlot() {
        if (this.revertSlot != -1 && SpeedMineModule.mc.field_1724 != null && SpeedMineModule.mc.field_1724.field_3944 != null) {
            SpeedMineModule.mc.field_1724.method_31548().method_61496(this.revertSlot);
            SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(this.revertSlot));
        }
        this.revertSlot = -1;
        this.revertTime = -1L;
    }

    private void updateMining() {
        if (SpeedMineModule.mc.field_1724.method_68878()) {
            this.resetAll();
            return;
        }
        if (this.noWeb.getValue().booleanValue() && this.isWeb(this.breakPos)) {
            this.clearMain();
        }
        if (this.noWeb.getValue().booleanValue() && this.isWeb(secondPos)) {
            this.setSecondary(null);
        }
        this.updateSecondary();
        if (this.breakPos == null) {
            this.breakNumber = 0;
            progress = 0.0;
            return;
        }
        if (SpeedMineModule.unbreakable(this.breakPos)) {
            if (this.unbreakableCancel.getValue().booleanValue()) {
                this.clearMain();
            }
            return;
        }
        if (!this.inRange(this.breakPos)) {
            if (this.farCancel.getValue().booleanValue()) {
                this.clearMain();
            }
            return;
        }
        if (this.isUsingPaused() || this.pause.getValue().isDown()) {
            return;
        }
        boolean air = this.isAir(this.breakPos);
        if (air) {
            complete = true;
            this.breakNumber = 0;
            this.handleAirTarget();
            if (!this.wait.getValue().booleanValue() && !this.instant.getValue().booleanValue()) {
                this.clearMain();
            }
            return;
        }
        complete = false;
        int tool = this.getBestToolSlot(this.breakPos);
        this.breakFinalTime = this.getBreakTime(this.breakPos, tool, this.damage.getValue());
        double d = progress = this.breakFinalTime == Double.MAX_VALUE ? 0.0 : Math.min(1.0, (double)this.mineTimer.getPassedTimeMs() / this.breakFinalTime);
        if (!this.startPacket) {
            if (this.maxBreak.getValue() > 0 && this.breakNumber >= this.maxBreak.getValue()) {
                return;
            }
            if (this.startTimer.passedMs(this.startDelay.getValue().longValue())) {
                this.startMain();
            }
            return;
        }
        if (this.waitingForCrystal && this.waitPlace.getValue().booleanValue()) {
            if (this.hasCrystalAbove(this.breakPos)) {
                this.waitingForCrystal = false;
            } else {
                if (!this.placeTimer.passedMs(this.placeDelay.getValue().longValue())) {
                    return;
                }
                this.waitingForCrystal = false;
            }
        }
        if (this.crystal.getValue().booleanValue() && this.canPlaceCrystal(this.breakPos.method_10084()) && this.placeTimer.passedMs(this.placeDelay.getValue().longValue())) {
            boolean ready;
            boolean bl = ready = this.detectProgress.getValue() == false || progress >= this.crystalProgress.getValue();
            if (ready && this.tryPlaceCrystal()) {
                return;
            }
        }
        if (this.onlyGround.getValue().booleanValue() && !SpeedMineModule.mc.field_1724.method_24828()) {
            return;
        }
        if (AutoCevModule.INSTANCE != null && AutoCevModule.INSTANCE.isEnabled() && AutoCevModule.INSTANCE.isCevTarget(this.breakPos)) {
            return;
        }
        if (HoleKickModule.INSTANCE != null && HoleKickModule.INSTANCE.isHoleKickTarget(this.breakPos)) {
            return;
        }
        if (!this.delayTimer.passedMs(this.stopDelay.getValue().longValue()) || !this.mineTimer.passedMs((long)this.breakFinalTime) || (double)(System.currentTimeMillis() - this.lastEndBreak) < this.doubleBreakDelay.getValue()) {
            return;
        }
        this.stopMain();
    }

    private void handleAirTarget() {
        if (this.breakPos == null || !this.placeTimer.passedMs(this.placeDelay.getValue().longValue())) {
            return;
        }
        if (this.enderChest.getValue().isDown()) {
            this.placeBoundBlock(class_2246.field_10443);
        } else if (this.obsidian.getValue().isDown()) {
            this.placeBoundBlock(class_2246.field_10540);
        }
    }

    private void updateSecondary() {
        if (!this.doubleBreak.getValue().booleanValue()) {
            if (secondPos != null) {
                this.setSecondary(null);
            }
            return;
        }
        if (secondPos == null) {
            return;
        }
        if (this.isAir(secondPos) || SpeedMineModule.unbreakable(secondPos) || !this.inRange(secondPos)) {
            this.setSecondary(null);
            return;
        }
        int secondaryTool = this.getBestHotbarToolSlot(secondPos);
        this.secondFinalTime = this.getBreakTime(secondPos, secondaryTool, 1.0);
        if (!SwitchEatModule.isEating() && this.secondTimer.passedMs((long)(this.secondFinalTime * this.timeOut.getValue()))) {
            this.setSecondary(null);
            return;
        }
        if (this.breakPos != null && !this.startPacket && !this.pendingMainStop) {
            return;
        }
        if (!this.secondStartSent) {
            class_2338 target = secondPos;
            class_2350 side = this.getSecondSide();
            long generation = this.secondGeneration;
            if (side == null) {
                this.setSecondary(null);
                return;
            }
            this.queueRotation(target, side, this.doubleStartRotate.getValue(), RotationStage.SECOND_START, generation, () -> {
                if (!this.isCurrentSecondary(target, generation) || this.secondStartSent) {
                    return;
                }
                this.secondTimer.reset();
                if (!this.secondBootstrapSent) {
                    this.sendAction(class_2846.class_2847.field_12968, target, side);
                    this.sendAction(class_2846.class_2847.field_12973, target, side);
                    this.sendAction(class_2846.class_2847.field_12968, target, side);
                    this.secondBootstrapSent = true;
                } else if (!target.equals((Object)this.breakPos)) {
                    this.sendAction(class_2846.class_2847.field_12968, target, side);
                }
                this.secondStartSent = true;
            });
            return;
        }
        if (this.breakPos != null && !this.startPacket && !this.pendingMainStop) {
            return;
        }
        if (secondPos.equals((Object)this.breakPos) || this.secondSent || this.pendingSecondStop) {
            return;
        }
        if (SpeedMineModule.mc.field_1724.method_6115() || SwitchEatModule.isEating()) {
            return;
        }
        if (!this.secondTimer.passedMs((long)(this.secondFinalTime * this.doubleStart.getValue())) || (double)(System.currentTimeMillis() - this.lastEndBreak) < this.doubleBreakDelay.getValue()) {
            return;
        }
        class_2338 target = secondPos;
        class_2350 side = this.getSecondSide();
        long generation = this.secondGeneration;
        if (side == null) {
            this.setSecondary(null);
            return;
        }
        this.pendingSecondStop = true;
        Runnable stop = () -> {
            try {
                if (!this.isCurrentSecondary(target, generation) || this.secondSent) {
                    return;
                }
                this.withDoubleMineTool(target, () -> {
                    if (!this.isCurrentSecondary(target, generation) || this.secondSent) {
                        return;
                    }
                    this.sendAction(class_2846.class_2847.field_12973, target, side);
                    if (this.endSwing.getValue().booleanValue()) {
                        this.swing();
                    }
                    this.secondSent = true;
                    this.lastEndBreak = System.currentTimeMillis();
                });
            }
            finally {
                this.pendingSecondStop = false;
            }
        };
        this.queueRotation(target, side, this.doubleEndRotate.getValue(), RotationStage.SECOND_STOP, generation, () -> this.deferOrRunSecondary(stop));
    }

    private void startMain() {
        class_2338 target = this.breakPos;
        class_2350 side = this.getMainSide();
        long generation = this.mainGeneration;
        if (target == null || side == null || this.startPacket) {
            return;
        }
        this.queueRotation(target, side, this.startRotate.getValue(), RotationStage.MAIN_START, generation, () -> {
            if (!this.isCurrentMain(target, generation) || this.startPacket || this.isAir(target)) {
                return;
            }
            this.mineTimer.reset();
            this.delayTimer.reset();
            this.waitingForCrystal = false;
            if (this.swing.getValue().booleanValue()) {
                this.swing();
            }
            if (this.doubleBreak.getValue().booleanValue()) {
                if (secondPos == null || this.isAir(secondPos)) {
                    this.setSecondary(target);
                    this.secondFinalTime = this.getBreakTime(target, this.getBestToolSlot(target), 1.0);
                }
                if (target.equals((Object)secondPos) && !this.secondBootstrapSent) {
                    this.sendAction(class_2846.class_2847.field_12968, target, side);
                    this.sendAction(class_2846.class_2847.field_12973, target, side);
                    this.secondBootstrapSent = true;
                    this.secondStartSent = true;
                    this.secondTimer.reset();
                } else if (!target.equals((Object)secondPos)) {
                    this.sendAction(class_2846.class_2847.field_12968, target, side);
                    this.sendAction(class_2846.class_2847.field_12973, target, side);
                }
            }
            this.sendAction(class_2846.class_2847.field_12968, target, side);
            this.startPacket = true;
            this.startTimer.reset();
        });
    }

    private void stopMain() {
        if (this.pendingMainStop) {
            return;
        }
        class_2338 target = this.breakPos;
        class_2350 side = this.getMainSide();
        long generation = this.mainGeneration;
        if (target == null || side == null) {
            return;
        }
        this.pendingMainStop = true;
        Runnable stop = () -> {
            try {
                if (!this.isCurrentMain(target, generation) || !this.startPacket || this.isAir(target)) {
                    return;
                }
                this.withMainTool(target, () -> {
                    if (!this.isCurrentMain(target, generation) || !this.startPacket || this.isAir(target)) {
                        return;
                    }
                    this.sendAction(class_2846.class_2847.field_12973, target, side);
                    if (this.endSwing.getValue().booleanValue()) {
                        this.swing();
                    }
                    this.lastEndBreak = System.currentTimeMillis();
                    ++this.breakNumber;
                    this.delayTimer.reset();
                    this.startTimer.reset();
                    if (this.setAir.getValue().booleanValue()) {
                        SpeedMineModule.mc.field_1687.method_8652(target, class_2246.field_10124.method_9564(), 3);
                    }
                    if (this.afterBreak.getValue().booleanValue() && this.crystal.getValue().booleanValue()) {
                        this.attackCrystalsAround(target);
                    }
                    ghost = true;
                });
            }
            finally {
                this.pendingMainStop = false;
            }
        };
        this.queueRotation(target, side, this.endRotate.getValue(), RotationStage.MAIN_STOP, generation, () -> this.deferOrRunMain(stop));
    }

    private void deferOrRunMain(Runnable action) {
        if (this.noGhostHand.getValue().booleanValue()) {
            this.deferredMainStop = action;
        } else {
            action.run();
        }
    }

    private void deferOrRunSecondary(Runnable action) {
        if (this.noGhostHand.getValue().booleanValue()) {
            this.deferredSecondStop = action;
        } else {
            action.run();
        }
    }

    private void queueRotation(class_2338 pos, class_2350 side, boolean shouldRotate, RotationStage stage, long generation, Runnable action) {
        if (!shouldRotate || OyVey.rotationManager == null || this.resolveRotateMode() == RotateMode.NONE) {
            action.run();
            return;
        }
        class_243 target = SpeedMineModule.faceCenter(pos, side);
        RotateMode mode = this.resolveRotateMode();
        int priorityValue = this.miningPriority(stage);
        if (mode == RotateMode.C06) {
            OyVey.rotationManager.rotateC06(Angles.pos(target), priorityValue, action);
            return;
        }
        OyVey.rotationManager.sync(Angles.pos(target), priorityValue, action, mode.toClientMode(), this, () -> this.isEnabled() && this.isRotationStillValid(pos, stage, generation));
    }

    private int miningPriority(RotationStage stage) {
        return switch (stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> 900;
            case 3 -> 899;
            case 0 -> 898;
            case 2 -> 897;
        };
    }

    private boolean isRotationStillValid(class_2338 pos, RotationStage stage, long generation) {
        return switch (stage.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0, 1 -> this.isCurrentMain(pos, generation);
            case 2, 3 -> this.isCurrentSecondary(pos, generation);
        };
    }

    private boolean isCurrentMain(class_2338 pos, long generation) {
        return this.breakPos != null && this.breakPos.equals((Object)pos) && this.mainGeneration == generation;
    }

    private boolean isCurrentSecondary(class_2338 pos, long generation) {
        return secondPos != null && secondPos.equals((Object)pos) && this.secondGeneration == generation;
    }

    private RotateMode resolveRotateMode() {
        if (this.rotateMode.getValue() != RotateMode.DEFAULT) {
            return this.rotateMode.getValue();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        if (settings == null || settings.rotateMode.getValue() == AntiCheatModule.RotateMode.NONE) {
            return RotateMode.ONTICK;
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
        if (this.switchMode.getValue() != SwitchMode.DEFAULT) {
            return this.switchMode.getValue().toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void withMainTool(class_2338 pos, Runnable action) {
        AntiCheatModule.SwitchMode mode;
        if (OyVey.switchManager == null) {
            action.run();
            return;
        }
        Predicate<class_1799> predicate = this.buildToolPredicate(pos);
        if (!OyVey.switchManager.switchTo(predicate, mode = this.resolveSwitchMode())) {
            action.run();
            return;
        }
        try {
            action.run();
        }
        finally {
            OyVey.switchManager.revert();
        }
    }

    private void withDoubleMineTool(class_2338 pos, Runnable action) {
        if (!this.doubleMineSwitcher.getValue().booleanValue() || SpeedMineModule.mc.field_1724 == null || SpeedMineModule.mc.field_1724.field_3944 == null) {
            action.run();
            return;
        }
        if (this.shouldBlockSwitch()) {
            action.run();
            return;
        }
        int originalSlot = SpeedMineModule.mc.field_1724.method_31548().method_67532();
        int bestToolSlot = this.getBestHotbarToolSlot(pos);
        if (bestToolSlot != originalSlot) {
            SpeedMineModule.mc.field_1724.method_31548().method_61496(bestToolSlot);
            SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(bestToolSlot));
            this.revertSlot = originalSlot;
            this.revertTime = System.currentTimeMillis() + this.keepTime.getValue().longValue();
        }
        action.run();
        if (this.keepTime.getValue() <= 0.0 && this.revertSlot != -1) {
            SpeedMineModule.mc.field_1724.method_31548().method_61496(this.revertSlot);
            SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(this.revertSlot));
            this.revertSlot = -1;
            this.revertTime = -1L;
        }
    }

    private Predicate<class_1799> buildToolPredicate(class_2338 pos) {
        boolean isWebTarget = this.isWeb(pos);
        class_2680 state = SpeedMineModule.mc.field_1687.method_8320(pos);
        return stack -> {
            if (stack == null || stack.method_7960()) {
                return false;
            }
            if (isWebTarget) {
                return stack.method_31573(class_3489.field_42611);
            }
            return stack.method_7924(state) > 1.0f;
        };
    }

    private void sendAction(class_2846.class_2847 action, class_2338 pos, class_2350 side) {
        if (SpeedMineModule.mc.field_1724 == null || SpeedMineModule.mc.field_1724.field_3944 == null || pos == null || side == null) {
            return;
        }
        class_638 class_6382 = SpeedMineModule.mc.field_1687;
        if (class_6382 instanceof class_638) {
            class_638 clientLevel = class_6382;
            class_7202 prediction = ((AccessorClientLevel)clientLevel).lalahack$getBlockStatePredictionHandler();
            try (class_7202 ignored = prediction.method_41937();){
                SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2846(action, pos, side, prediction.method_41942()));
            }
            return;
        }
        SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2846(action, pos, side));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        if (SpeedMineModule.nullCheck() || this.shouldPauseForMace()) {
            return;
        }
        if (event.getPacket() instanceof class_2868 && this.switchReset.getValue().booleanValue()) {
            this.startPacket = false;
            ghost = false;
            complete = false;
            this.mineTimer.reset();
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2828) {
            class_2828 packet = (class_2828)class_25962;
            this.sendGroundPacket = this.shouldSpoofGround();
            if (this.sendGroundPacket && packet instanceof IPlayerMovePacket) {
                IPlayerMovePacket mutablePacket = (IPlayerMovePacket)packet;
                mutablePacket.lalahack$setOnGround(true);
            }
            return;
        }
        class_25962 = event.getPacket();
        if (!(class_25962 instanceof class_2846)) {
            return;
        }
        class_2846 packet = (class_2846)class_25962;
        if (packet.method_12363() == class_2846.class_2847.field_12968) {
            if (packet.method_12362().equals((Object)this.breakPos)) {
                this.startPacket = true;
                if (this.grimDisabler.getValue().booleanValue() && !this.sendingGrimStop) {
                    this.sendingGrimStop = true;
                    try {
                        this.sendAction(class_2846.class_2847.field_12973, packet.method_12362(), packet.method_12360());
                    }
                    finally {
                        this.sendingGrimStop = false;
                    }
                    this.startPacket = true;
                }
            }
            if (packet.method_12362().equals((Object)secondPos) && !packet.method_12362().equals((Object)this.breakPos)) {
                this.secondStartSent = true;
            }
        } else if (packet.method_12363() == class_2846.class_2847.field_12973 && packet.method_12362().equals((Object)this.breakPos) && !this.instant.getValue().booleanValue() && !this.sendingGrimStop) {
            this.startPacket = false;
            ghost = false;
            complete = false;
        }
    }

    private boolean shouldSpoofGround() {
        int slot;
        if (!this.bypassGround.getValue().booleanValue() && !this.webBypass.getValue().booleanValue()) {
            return false;
        }
        if (this.webBypass.getValue().booleanValue() && this.isPlayerInWeb() && (this.hasMineTarget(this.breakPos) || this.hasMineTarget(secondPos))) {
            return true;
        }
        if (!this.bypassGround.getValue().booleanValue()) {
            return false;
        }
        if (this.hasMineTarget(this.breakPos) && this.mineTimer.passedMs((long)Math.max(0.0, this.getBreakTime(this.breakPos, slot = this.getBestToolSlot(this.breakPos), this.damage.getValue()) - this.bypassTime.getValue()))) {
            return true;
        }
        if (this.hasMineTarget(secondPos)) {
            slot = this.getBestHotbarToolSlot(secondPos);
            return this.secondTimer.passedMs((long)Math.max(0.0, this.getBreakTime(secondPos, slot, 1.0) - this.bypassTime.getValue()));
        }
        return false;
    }

    private boolean hasMineTarget(class_2338 pos) {
        return pos != null && !this.isAir(pos);
    }

    private boolean isUsingPaused() {
        return this.usingPause.getValue() != false && SpeedMineModule.mc.field_1724.method_6115() && (this.allowOffhand.getValue() == false || SpeedMineModule.mc.field_1724.method_6058() == class_1268.field_5808);
    }

    private void clearMain() {
        boolean clearSecond = this.breakPos != null && this.breakPos.equals((Object)secondPos);
        this.breakPos = null;
        noCollideTarget = null;
        this.breakSide = null;
        this.startPacket = false;
        this.pendingMainStop = false;
        this.deferredMainStop = null;
        this.manualTarget = false;
        ghost = false;
        complete = false;
        progress = 0.0;
        ++this.mainGeneration;
        if (clearSecond) {
            this.setSecondary(null);
        }
    }

    private class_2350 getMainSide() {
        if (this.breakPos == null) {
            return null;
        }
        if (this.breakSide == null) {
            this.breakSide = this.getClickSide(this.breakPos);
        }
        return this.breakSide;
    }

    private class_2350 getSecondSide() {
        if (secondPos == null) {
            return null;
        }
        if (this.secondSide == null) {
            this.secondSide = this.getClickSide(secondPos);
        }
        return this.secondSide;
    }

    public class_2350 getClickSideStrict(class_2338 pos) {
        return this.inRange(pos) ? this.getClickSide(pos) : null;
    }

    private class_2350 getClickSide(class_2338 pos) {
        if (pos == null) {
            return null;
        }
        class_2350 closest = class_2350.field_11036;
        double distance = Double.MAX_VALUE;
        for (class_2350 side : class_2350.values()) {
            class_243 face = class_243.method_24953((class_2382)pos).method_1031((double)side.method_10148() * 0.5, (double)side.method_10164() * 0.5, (double)side.method_10165() * 0.5);
            double candidate = SpeedMineModule.mc.field_1724.method_33571().method_1025(face);
            if (!(candidate <= distance)) continue;
            closest = side;
            distance = candidate;
        }
        return closest;
    }

    private static class_243 faceCenter(class_2338 pos, class_2350 side) {
        return class_243.method_24953((class_2382)pos).method_1031((double)side.method_10148() * 0.5, (double)side.method_10164() * 0.5, (double)side.method_10165() * 0.5);
    }

    private int getBestToolSlot(class_2338 pos) {
        if (pos == null) {
            return SpeedMineModule.mc.field_1724.method_31548().method_67532();
        }
        class_2680 state = SpeedMineModule.mc.field_1687.method_8320(pos);
        boolean web = this.isWeb(pos);
        int bestSlot = SpeedMineModule.mc.field_1724.method_31548().method_67532();
        float bestScore = 1.0f;
        for (int slot = 0; slot < 36; ++slot) {
            float score;
            class_1799 stack = SpeedMineModule.mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960() || !((score = web && stack.method_31573(class_3489.field_42611) ? stack.method_7924(class_2246.field_10343.method_9564()) + (float)EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9131, stack) : stack.method_7924(state) + (float)EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9131, stack)) > bestScore)) continue;
            bestScore = score;
            bestSlot = slot;
        }
        return bestSlot;
    }

    private int getBestHotbarToolSlot(class_2338 pos) {
        if (pos == null) {
            return SpeedMineModule.mc.field_1724.method_31548().method_67532();
        }
        boolean web = this.isWeb(pos);
        int bestSlot = SpeedMineModule.mc.field_1724.method_31548().method_67532();
        float bestScore = 1.0f;
        for (int slot = 0; slot < 9; ++slot) {
            float score;
            class_1799 stack = SpeedMineModule.mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960()) continue;
            if (web && stack.method_31573(class_3489.field_42611)) {
                score = stack.method_7924(class_2246.field_10343.method_9564()) + (float)EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9131, stack);
            } else {
                float f = score = stack.method_31573(class_3489.field_42614) ? 100.0f : 1.0f;
            }
            if (!(score > bestScore)) continue;
            bestScore = score;
            bestSlot = slot;
        }
        return bestSlot;
    }

    private double getBreakTime(class_2338 pos, int slot, double multiplier) {
        int safeSlot = Math.max(0, Math.min(35, slot));
        float strength = this.getBlockStrength(pos, SpeedMineModule.mc.field_1724.method_31548().method_5438(safeSlot));
        return strength <= 0.0f ? Double.MAX_VALUE : 1.0 / (double)strength / 20.0 * 1000.0 * multiplier;
    }

    private float getBlockStrength(class_2338 pos, class_1799 stack) {
        class_2680 state = SpeedMineModule.mc.field_1687.method_8320(pos);
        float hardness = state.method_26214((class_1922)SpeedMineModule.mc.field_1687, pos);
        if (hardness < 0.0f) {
            return 0.0f;
        }
        float divisor = state.method_29291() && !stack.method_7951(state) ? 100.0f : 30.0f;
        return this.getDigSpeed(pos, state, stack) / hardness / divisor;
    }

    private float getDigSpeed(class_2338 pos, class_2680 state, class_1799 stack) {
        boolean inWeb;
        int efficiency;
        float speed;
        float f = speed = stack.method_7960() ? 1.0f : stack.method_7924(state);
        if (speed > 1.0f && !stack.method_7960() && (efficiency = EnchantmentUtil.getLevel((class_5321<class_1887>)class_1893.field_9131, stack)) > 0) {
            speed += (float)(efficiency * efficiency) + 1.0f;
        }
        if (SpeedMineModule.mc.field_1724.method_6059(class_1294.field_5917)) {
            speed *= 1.0f + (float)(SpeedMineModule.mc.field_1724.method_6112(class_1294.field_5917).method_5578() + 1) * 0.2f;
        }
        if (SpeedMineModule.mc.field_1724.method_6059(class_1294.field_5901)) {
            speed *= (switch (SpeedMineModule.mc.field_1724.method_6112(class_1294.field_5901).method_5578()) {
                case 0 -> 0.3f;
                case 1 -> 0.09f;
                case 2 -> 0.0027f;
                default -> 8.1E-4f;
            });
        }
        if (SpeedMineModule.mc.field_1724.method_5777(class_3486.field_15517) && !EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9105, class_1304.field_6169)) {
            speed /= 5.0f;
        }
        boolean bypass = this.sendGroundPacket || this.webBypass.getValue() != false && this.isPlayerInWeb();
        boolean bl = inWeb = this.checkWeb.getValue() != false && !bypass && this.isPlayerInWeb() && this.isWeb(pos);
        if (this.checkGround.getValue().booleanValue() && (!SpeedMineModule.mc.field_1724.method_24828() || inWeb) && (!this.smart.getValue().booleanValue() || inWeb || SpeedMineModule.mc.field_1724.method_6128())) {
            speed /= 5.0f;
        }
        return Math.max(0.0f, speed);
    }

    public static boolean unbreakable(class_2338 pos) {
        if (INSTANCE == null || SpeedMineModule.nullCheck() || pos == null) {
            return false;
        }
        float hardness = SpeedMineModule.mc.field_1687.method_8320(pos).method_26214((class_1922)SpeedMineModule.mc.field_1687, pos);
        return hardness < 0.0f || hardness == 100.0f;
    }

    private boolean inRange(class_2338 pos) {
        return pos != null && SpeedMineModule.mc.field_1724.method_33571().method_1022(class_243.method_24953((class_2382)pos)) <= this.range.getValue();
    }

    private boolean isAir(class_2338 pos) {
        if (pos == null) {
            return true;
        }
        class_2680 state = SpeedMineModule.mc.field_1687.method_8320(pos);
        return state.method_26215() || state.method_27852(class_2246.field_10036) && this.hasCrystalAbove(pos);
    }

    private boolean isWeb(class_2338 pos) {
        return pos != null && SpeedMineModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343);
    }

    private boolean isHeadTarget(class_2338 pos) {
        return pos != null && SpeedMineModule.mc.field_1724.method_18276() && pos.equals((Object)SpeedMineModule.mc.field_1724.method_24515().method_10084());
    }

    private boolean isPlayerInWeb() {
        class_238 box = SpeedMineModule.mc.field_1724.method_5829();
        class_2338 min = class_2338.method_49637((double)box.field_1323, (double)box.field_1322, (double)box.field_1321);
        class_2338 max = class_2338.method_49637((double)box.field_1320, (double)box.field_1325, (double)box.field_1324);
        for (class_2338 pos : class_2338.method_10097((class_2338)min, (class_2338)max)) {
            if (!SpeedMineModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343)) continue;
            return true;
        }
        return false;
    }

    private boolean canPlaceCrystal(class_2338 pos) {
        if (!this.crystal.getValue().booleanValue() || this.onlyCev.getValue().booleanValue() && !this.obsidian.getValue().isDown()) {
            return false;
        }
        class_2338 support = pos.method_10074();
        class_2248 block = SpeedMineModule.mc.field_1687.method_8320(support).method_26204();
        return (block == class_2246.field_10540 || block == class_2246.field_9987) && SpeedMineModule.mc.field_1687.method_8320(pos).method_26215() && SpeedMineModule.mc.field_1687.method_8320(pos.method_10084()).method_26215() && this.noBlockingEntity(pos) && this.noBlockingEntity(pos.method_10084());
    }

    private boolean noBlockingEntity(class_2338 pos) {
        for (class_1297 entity : SpeedMineModule.mc.field_1687.method_8390(class_1297.class, new class_238(pos), class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1531) continue;
            return false;
        }
        return true;
    }

    private boolean tryPlaceCrystal() {
        if (this.breakPos == null || !this.canPlaceCrystal(this.breakPos.method_10084())) {
            return false;
        }
        Predicate<class_1799> predicate = stack -> stack != null && stack.method_31574(class_1802.field_8301);
        boolean placed = this.withTemporaryItem(predicate, () -> {
            class_2338 support = this.breakPos;
            class_3965 hit = new class_3965(SpeedMineModule.faceCenter(support, class_2350.field_11036), class_2350.field_11036, support, false);
            class_638 patt0$temp = SpeedMineModule.mc.field_1687;
            if (patt0$temp instanceof class_638) {
                class_638 clientLevel = patt0$temp;
                class_7202 prediction = ((AccessorClientLevel)clientLevel).lalahack$getBlockStatePredictionHandler();
                try (class_7202 ignored = prediction.method_41937();){
                    SpeedMineModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2885(class_1268.field_5808, hit, prediction.method_41942()));
                }
            } else {
                SpeedMineModule.mc.field_1761.method_2896(SpeedMineModule.mc.field_1724, class_1268.field_5808, hit);
            }
            this.swing();
        });
        if (placed) {
            this.waitingForCrystal = true;
            this.placeTimer.reset();
        }
        return placed && this.waitPlace.getValue() != false;
    }

    private void placeBoundBlock(class_2248 block) {
        if (this.breakPos == null || !SpeedMineModule.mc.field_1687.method_8320(this.breakPos).method_45474()) {
            return;
        }
        Predicate<class_1799> predicate = stack -> {
            class_1747 item;
            if (stack == null || stack.method_7960()) {
                return false;
            }
            class_1792 patt0$temp = stack.method_7909();
            return patt0$temp instanceof class_1747 && (item = (class_1747)patt0$temp).method_7711() == block;
        };
        if (this.withTemporaryItem(predicate, () -> InteractionUtil.place(this.breakPos, false, class_1268.field_5808, true))) {
            this.placeTimer.reset();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean withTemporaryItem(Predicate<class_1799> predicate, Runnable action) {
        if (OyVey.switchManager == null) {
            return false;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (!OyVey.switchManager.switchTo(predicate, mode)) {
            return false;
        }
        try {
            action.run();
            boolean bl = true;
            return bl;
        }
        finally {
            OyVey.switchManager.revert();
        }
    }

    private boolean hasCrystalAbove(class_2338 pos) {
        return this.hasCrystal(new class_238(pos.method_10084()));
    }

    private boolean hasCrystal(class_238 box) {
        return !SpeedMineModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805).isEmpty();
    }

    private void attackCrystalsAround(class_2338 pos) {
        for (class_2350 direction : class_2350.values()) {
            class_238 box = new class_238(pos.method_10093(direction));
            for (class_1511 crystalEntity : SpeedMineModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805)) {
                if (!(SpeedMineModule.mc.field_1724.method_5858((class_1297)crystalEntity) <= 36.0)) continue;
                SpeedMineModule.mc.field_1761.method_2918((class_1657)SpeedMineModule.mc.field_1724, (class_1297)crystalEntity);
                this.swing();
            }
        }
    }

    private void swing() {
        if (this.swingSide.getValue() != SwingSide.CLIENT) {
            SpeedMineModule.mc.field_1724.method_6104(class_1268.field_5808);
        }
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        double amount;
        if (SpeedMineModule.nullCheck() || SpeedMineModule.mc.field_1724.method_68878() || this.shouldPauseForMace()) {
            return;
        }
        if (this.breakPos != null) {
            progress = amount = this.breakFinalTime == Double.MAX_VALUE ? 0.0 : Math.min(1.0, (double)this.mineTimer.getPassedTimeMs() / this.breakFinalTime);
            this.drawTarget(event, this.breakPos, amount, this.startFill.getValue(), this.startOutline.getValue(), this.endFill.getValue(), this.endOutline.getValue());
        }
        if (!(secondPos == null || this.checkDouble.getValue().booleanValue() && secondPos.equals((Object)this.breakPos))) {
            amount = this.secondFinalTime == Double.MAX_VALUE ? 0.0 : Math.min(1.0, (double)this.secondTimer.getPassedTimeMs() / this.secondFinalTime);
            this.drawTarget(event, secondPos, amount, this.doubleStartFill.getValue(), this.doubleStartOutline.getValue(), this.doubleEndFill.getValue(), this.doubleEndOutline.getValue());
        }
    }

    private void drawTarget(Render3DEvent event, class_2338 pos, double amount, Color fromFill, Color fromOutline, Color toFill, Color toOutline) {
        double shapeProgress = this.ease.getValue().apply(amount);
        double colorProgress = this.fadeEase.getValue().apply(amount);
        class_238 fillBounds = this.animationBounds(pos, shapeProgress, false);
        class_238 outlineBounds = this.animationBounds(pos, Math.min(1.0, shapeProgress + this.expandLine.getValue()), true);
        if (this.box.getValue().booleanValue()) {
            RenderUtil.drawBoxFilled(event.getMatrix(), fillBounds, SpeedMineModule.lerp(fromFill, toFill, colorProgress));
        }
        if (this.outline.getValue().booleanValue()) {
            RenderUtil.drawBox(event.getMatrix(), outlineBounds, SpeedMineModule.lerp(fromOutline, toOutline, colorProgress), 1.0f);
        }
    }

    private class_238 animationBounds(class_2338 pos, double value, boolean outlinePass) {
        double x = pos.method_10263();
        double y = pos.method_10264();
        double z = pos.method_10260();
        return switch (this.animation.getValue().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                double inset = (1.0 - value) * 0.5;
                yield new class_238(x + inset, y + inset, z + inset, x + 1.0 - inset, y + 1.0 - inset, z + 1.0 - inset);
            }
            case 1 -> {
                double inset = (1.0 - value) * 0.5;
                yield new class_238(x + inset, y, z + inset, x + 1.0 - inset, y + 1.0, z + 1.0 - inset);
            }
            case 2 -> new class_238(x, y, z, x + 1.0, y + value, z + 1.0);
            case 3 -> new class_238(x, y + 1.0 - value, z, x + 1.0, y + 1.0, z + 1.0);
            case 4 -> {
                double inset = Math.abs(0.5 - value);
                yield new class_238(x + inset, y + inset, z + inset, x + 1.0 - inset, y + 1.0 - inset, z + 1.0 - inset);
            }
            case 5 -> new class_238(pos);
        };
    }

    private static Color lerp(Color start, Color end, double amount) {
        return new Color((int)Math.round((double)start.getRed() + (double)(end.getRed() - start.getRed()) * amount), (int)Math.round((double)start.getGreen() + (double)(end.getGreen() - start.getGreen()) * amount), (int)Math.round((double)start.getBlue() + (double)(end.getBlue() - start.getBlue()) * amount), (int)Math.round((double)start.getAlpha() + (double)(end.getAlpha() - start.getAlpha()) * amount));
    }

    @Override
    public String getInfo() {
        return this.breakPos == null ? null : (progress >= 1.0 ? "Done" : this.decimal.format(progress * 100.0) + "%");
    }

    public static enum Page {
        GENERAL,
        CHECK,
        PLACE,
        ROTATION,
        RENDER;

    }

    public static enum Timing {
        ALL,
        PRE,
        POST;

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

    public static enum SwingSide {
        CLIENT,
        SERVER;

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

    public static enum Animation {
        CENTER,
        GROW,
        UP,
        DOWN,
        OSCILLATION,
        NONE;

    }

    public static enum MineEasing {
        LINEAR{

            @Override
            double apply(double value) {
                return value;
            }
        }
        ,
        CUBIC_IN_OUT{

            @Override
            double apply(double value) {
                return value < 0.5 ? 4.0 * value * value * value : 1.0 - Math.pow(-2.0 * value + 2.0, 3.0) / 2.0;
            }
        }
        ,
        CUBIC_OUT{

            @Override
            double apply(double value) {
                return 1.0 - Math.pow(1.0 - value, 3.0);
            }
        }
        ,
        EXPO_OUT{

            @Override
            double apply(double value) {
                return value >= 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * value);
            }
        };


        abstract double apply(double var1);
    }

    private static enum RotationStage {
        MAIN_START,
        MAIN_STOP,
        SECOND_START,
        SECOND_STOP;

    }
}

