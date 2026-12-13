/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.IntListIterator
 *  net.minecraft.class_124
 *  net.minecraft.class_1268
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1299
 *  net.minecraft.class_1303
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2604
 *  net.minecraft.class_2680
 *  net.minecraft.class_2716
 *  net.minecraft.class_2767
 *  net.minecraft.class_2879
 *  net.minecraft.class_3417
 *  net.minecraft.class_3489
 *  net.minecraft.class_3965
 *  net.minecraft.class_465
 *  net.minecraft.class_7923
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.RunGameLoopEvent;
import me.alpha432.oyvey.event.impl.entity.EntitySpawnedEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.AutoCrystalDamage;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionTracker;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.modules.combat.CrystalAura.CrystalCalcManager;
import me.alpha432.oyvey.features.modules.combat.CrystalAura.CrystalOptimizer;
import me.alpha432.oyvey.features.modules.combat.HoleKickModule;
import me.alpha432.oyvey.features.modules.combat.MaceGodModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.EventManager;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.ServerboundInteractPacketFactory;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.PerSecond;
import me.alpha432.oyvey.util.models.QueueAverage;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2604;
import net.minecraft.class_2680;
import net.minecraft.class_2716;
import net.minecraft.class_2767;
import net.minecraft.class_2879;
import net.minecraft.class_3417;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_465;
import net.minecraft.class_7923;

public class CrystalAuraModule
extends Module {
    public static CrystalAuraModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.PAUSE);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(15.0), Double.valueOf(1.0), Double.valueOf(15.0), 0.5);
    public final Setting<Boolean> prediction = this.bool("Prediction", true);
    public final Setting<Integer> placeTicks = this.num("PredictionPlace", 3, 0, 7);
    public final Setting<Integer> breakTicks = this.num("PredictionBreak", 2, 0, 7);
    public final Setting<Boolean> self = this.bool("PredictionSelf", true);
    public final Setting<Boolean> multitaskConfig = this.bool("Multitask", false);
    public final Setting<Double> minDamage = this.num("MinDamage", Double.valueOf(4.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Double> maxSelfDamage = this.num("MaxSelfDamage", Double.valueOf(36.0), Double.valueOf(2.0), Double.valueOf(36.0), 0.5);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<Boolean> relaxedRotation = this.bool("RelaxedRotation", false);
    public final Setting<ExplodeMode> explodeMode = this.mode("ExplodeMode", ExplodeMode.PACKET);
    public final Setting<Double> breakRange = this.num("BreakRange", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Long> breakDelay = this.num("BreakDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(1000L), 5L);
    public final Setting<Integer> attackAttempts = this.num("AttackPackets", 1, 1, 3);
    public final Setting<Boolean> setDead = this.bool("SetDead", true);
    public final Setting<Long> setDeadTime = this.num("SetDeadDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(500L), 5L);
    public final Setting<SetDeadMode> setDeadType = this.mode("SetDeadType", SetDeadMode.BOTH);
    public final Setting<Boolean> tpsSync = this.bool("TpsSync", false);
    public final Setting<SequentialMode> sequentialMode = this.mode("Sequential", SequentialMode.STRICT);
    public final Setting<PosMode> posMode = this.mode("PosMode", PosMode.SINGLE);
    public final Setting<Integer> smartMinCps = this.num("SmartMinCPS", 15, 1, 40);
    public final Setting<Integer> smartMaxCps = this.num("SmartMaxCPS", 25, 5, 60);
    public final Setting<Long> smartDelay = this.num("SmartDelay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(2000L), 10L);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Integer> placeLimit = this.num("PlaceLimit", 10, 1, 10);
    public final Setting<Boolean> protocolPlace = this.bool("Protocol", false);
    public final Setting<Boolean> idPredict = this.bool("IDPredict", true);
    public final Setting<Integer> predictPackets = this.num("PredictPackets", 3, 1, 10);
    public final Setting<Integer> predictOffset = this.num("PredictOffset", 0, 0, 10);
    public final Setting<Boolean> breakBlockingCrystal = this.bool("BreakBlockingCrystal", true);
    public final Setting<Boolean> itemBlocking = this.bool("ItemBlocking", true);
    public final Setting<CalcMode> calcMode = this.mode("CalcMode", CalcMode.FRAME);
    public final Setting<Boolean> facePlace = this.bool("FacePlace", true);
    public final Setting<Double> minFaceDamage = this.num("MinFaceDamage", Double.valueOf(0.5), Double.valueOf(0.5), Double.valueOf(10.0), 0.1);
    public final Setting<Double> faceHealth = this.num("Health", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Long> normalFaceDelay = this.num("NormalFaceDelay", Long.valueOf(150L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Long> lowHealthDelay = this.num("LowHealthDelay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Boolean> faceDebug = this.bool("FaceDebug", false);
    public final Setting<ItemSpoof> itemSpoof = this.mode("ItemSpoof", ItemSpoof.TOTEM);
    public final Setting<Boolean> spoofOnlyWorking = this.bool("SpoofOnlyWorking", false);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.PACKET);
    public final Setting<Boolean> antiWeakness = this.bool("AntiWeakness", false);
    public final Setting<Boolean> macePause = this.bool("MacePause", true);
    public final Setting<Boolean> pushPause = this.bool("PushPause", true);
    public final Setting<Double> pushPauseHealth = this.num("PushPauseHealth", Double.valueOf(-1.0), Double.valueOf(-1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Boolean> regearPause = this.bool("RegearPause", true);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> fill = this.color("Fill", 98, 207, 216, 21);
    public final Setting<Color> box = this.color("Box", 105, 216, 216, 255);
    public final Setting<Long> fadeTime = this.num("FadeTime", Long.valueOf(500L), Long.valueOf(0L), Long.valueOf(2000L), 50L);
    public final Setting<Boolean> text = this.bool("DamageText", true);
    public final Setting<Color> textColor = this.color("TextColor", 255, 255, 255, 255);
    public final Setting<Double> textScale = this.num("TextScale", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(5.0), 0.1);
    private final ExecutorService calculationExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "CrystalAura-Calc-Thread");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicBoolean isCalculating = new AtomicBoolean(false);
    public final CrystalOptimizer optimizer = new CrystalOptimizer();
    public final CrystalCalcManager crystalCalc = new CrystalCalcManager(this);
    private final Timer attackTimer = new Timer();
    private final Timer facePlaceTimer = new Timer();
    private volatile boolean isCurrentActionFacePlace = false;
    private volatile boolean isTargetLowHealth = false;
    private volatile class_1511 currentAttack;
    private volatile class_2338 currentPlace;
    private volatile double currentPlaceDamage;
    private volatile class_2338 currentPlace2;
    private volatile double currentPlaceDamage2;
    private int crystalsPlacedThisTick = 0;
    private boolean smartUseDouble = false;
    private final Timer cpsLowTimer = new Timer();
    private final Timer cpsHighTimer = new Timer();
    private final Map<Integer, Long> attackPackets = new ConcurrentHashMap<Integer, Long>();
    private final Map<Integer, Long> setDeadAt = new ConcurrentHashMap<Integer, Long>();
    private final Set<Integer> hiddenCrystals = ConcurrentHashMap.newKeySet();
    private final Map<class_2338, FadeAnimation> fadeAnimations = new ConcurrentHashMap<class_2338, FadeAnimation>();
    private final QueueAverage breakTimeStat = new QueueAverage(20);
    private final PerSecond cpsStat = new PerSecond();
    private static final DecimalFormat DECIMAL;
    private int highestId = 0;
    private final Set<Integer> deadCrystals = ConcurrentHashMap.newKeySet();
    private long lastFrameCalcTime = 0L;
    private static final long FRAME_CALC_MIN_INTERVAL_MS = 10L;
    private long lastFaceDebugLog = 0L;
    private static final long FACE_DEBUG_INTERVAL_MS = 500L;
    private static final int FACE_DEBUG_SIG = 6073835;
    private int dbgScanned;
    private int dbgNoBase;
    private int dbgEntBlocked;
    private int dbgSelfSkip;
    private int dbgTrackA;
    private int dbgTrackB;
    private int dbgWeak;
    private int dbgZero;
    private int dbgBreakCands;
    private int dbgBreakSelfSkip;
    private int dbgAttacked;
    private double dbgMaxDmg;
    private double dbgMaxNormalDmg;
    private double dbgMaxFaceDmg;
    private double dbgBestBreakDmg;
    private class_2338 dbgBestPos;
    private class_243 dbgBestExplosion;
    private class_2338 dbgFirstPos;
    private class_243 dbgFirstExplosion;
    private int dbgPlaceCalls;
    private int dbgPlaceBlocked;
    private int dbgPlaceNoSide;
    private int dbgPlaceSwitchFail;
    private int dbgPlaceSent;
    private static final CrystalPrediction.Settings PREDICTION_SETTINGS;

    public CrystalAuraModule() {
        super("CrystalAura", "Adaptive Crystal Aura with Burst ID Prediction.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    private void configureVisibility() {
        this.targetRange.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.prediction.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.placeTicks.setVisibility(v -> this.page.getValue() == Page.MAIN && this.prediction.getValue() != false);
        this.breakTicks.setVisibility(v -> this.page.getValue() == Page.MAIN && this.prediction.getValue() != false);
        this.self.setVisibility(v -> this.page.getValue() == Page.MAIN && this.prediction.getValue() != false);
        this.multitaskConfig.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.minDamage.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.maxSelfDamage.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.rotateMode.setVisibility(v -> this.page.getValue() == Page.ROTATION);
        this.relaxedRotation.setVisibility(v -> this.page.getValue() == Page.ROTATION && this.rotateMode.getValue() != RotateMode.NONE);
        this.explodeMode.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.breakRange.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.breakDelay.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.attackAttempts.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.setDead.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.setDeadTime.setVisibility(v -> this.page.getValue() == Page.BREAK && this.setDead.getValue() != false);
        this.setDeadType.setVisibility(v -> this.page.getValue() == Page.BREAK && this.setDead.getValue() != false);
        this.tpsSync.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.sequentialMode.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.posMode.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.smartMinCps.setVisibility(v -> this.page.getValue() == Page.PLACE && this.posMode.getValue() == PosMode.SMART);
        this.smartMaxCps.setVisibility(v -> this.page.getValue() == Page.PLACE && this.posMode.getValue() == PosMode.SMART);
        this.smartDelay.setVisibility(v -> this.page.getValue() == Page.PLACE && this.posMode.getValue() == PosMode.SMART);
        this.placeRange.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.placeLimit.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.protocolPlace.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.idPredict.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.predictPackets.setVisibility(v -> this.page.getValue() == Page.PLACE && this.idPredict.getValue() != false);
        this.predictOffset.setVisibility(v -> this.page.getValue() == Page.PLACE && this.idPredict.getValue() != false);
        this.breakBlockingCrystal.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.itemBlocking.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.calcMode.setVisibility(v -> this.page.getValue() == Page.PLACE);
        this.facePlace.setVisibility(v -> this.page.getValue() == Page.FACEPLACE);
        this.minFaceDamage.setVisibility(v -> this.page.getValue() == Page.FACEPLACE && this.facePlace.getValue() != false);
        this.faceHealth.setVisibility(v -> this.page.getValue() == Page.FACEPLACE && this.facePlace.getValue() != false);
        this.normalFaceDelay.setVisibility(v -> this.page.getValue() == Page.FACEPLACE && this.facePlace.getValue() != false);
        this.lowHealthDelay.setVisibility(v -> this.page.getValue() == Page.FACEPLACE && this.facePlace.getValue() != false);
        this.faceDebug.setVisibility(v -> this.page.getValue() == Page.FACEPLACE);
        this.itemSpoof.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.spoofOnlyWorking.setVisibility(v -> this.page.getValue() == Page.PAUSE && this.itemSpoof.getValue() != ItemSpoof.OFF);
        this.switchMode.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.swingMode.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.antiWeakness.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.macePause.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.pushPause.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.pushPauseHealth.setVisibility(v -> this.page.getValue() == Page.PAUSE && this.pushPause.getValue() != false);
        this.regearPause.setVisibility(v -> this.page.getValue() == Page.PAUSE);
        this.render.setVisibility(v -> this.page.getValue() == Page.RENDER);
        this.fill.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.box.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.fadeTime.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.text.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.textColor.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false && this.text.getValue() != false);
        this.textScale.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false && this.text.getValue() != false);
    }

    public static class_1799 getSpoofItemStack() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return null;
        }
        ItemSpoof mode = CrystalAuraModule.INSTANCE.itemSpoof.getValue();
        if (mode == ItemSpoof.OFF) {
            return null;
        }
        if (CrystalAuraModule.mc.field_1724 != null && CrystalAuraModule.mc.field_1724.method_6115()) {
            return null;
        }
        if (CrystalAuraModule.INSTANCE.spoofOnlyWorking.getValue().booleanValue() && CrystalAuraModule.INSTANCE.currentPlace == null && CrystalAuraModule.INSTANCE.currentPlace2 == null) {
            return null;
        }
        return switch (mode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> class_1799.field_8037;
            case 2 -> new class_1799((class_1935)class_1802.field_8301);
            case 3 -> new class_1799((class_1935)class_1802.field_8288);
            case 0 -> null;
        };
    }

    private boolean shouldPause() {
        if (!this.multitaskConfig.getValue().booleanValue() && CrystalAuraModule.mc.field_1724.method_6115()) {
            return true;
        }
        if (this.macePause.getValue().booleanValue() && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled()) {
            return true;
        }
        if (this.pushPause.getValue().booleanValue() && HoleKickModule.INSTANCE != null && HoleKickModule.INSTANCE.isActive()) {
            double threshold = this.pushPauseHealth.getValue();
            if (threshold <= -1.0) {
                return true;
            }
            class_1657 target = null;
            List<class_1657> targetList = this.getTargets();
            if (!targetList.isEmpty()) {
                target = targetList.get(0);
            }
            if (target == null || (double)this.health((class_1309)target) >= threshold) {
                return true;
            }
        }
        if (this.regearPause.getValue().booleanValue() && AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled()) {
            return true;
        }
        return CrystalAuraModule.mc.field_1755 instanceof class_465;
    }

    private long getSyncedDelay(long baseDelay) {
        if (!this.tpsSync.getValue().booleanValue()) {
            return baseDelay;
        }
        float tps = Math.max(1.0f, Math.min(20.0f, EventManager.tickRate));
        return (long)((float)baseDelay * (20.0f / tps));
    }

    @Override
    public void onEnable() {
        this.isCalculating.set(false);
        this.currentAttack = null;
        this.currentPlace = null;
        this.currentPlace2 = null;
        this.currentPlaceDamage = 0.0;
        this.currentPlaceDamage2 = 0.0;
        this.isCurrentActionFacePlace = false;
        this.smartUseDouble = false;
        this.cpsLowTimer.reset();
        this.cpsHighTimer.reset();
        this.attackPackets.clear();
        this.setDeadAt.clear();
        this.hiddenCrystals.clear();
        this.fadeAnimations.clear();
        this.deadCrystals.clear();
        this.attackTimer.reset();
        this.facePlaceTimer.reset();
        this.breakTimeStat.clear();
        this.highestId = 0;
        this.lastFrameCalcTime = 0L;
        this.updateHighestId();
    }

    @Override
    public void onDisable() {
        this.onEnable();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getDisplayInfo() {
        if (!this.isEnabled()) {
            return null;
        }
        return DECIMAL.format(this.breakTimeStat.average()) + "ms, " + this.cpsStat.getPerSecond() + "cps";
    }

    private void updateHighestId() {
        if (CrystalAuraModule.mc.field_1687 != null) {
            for (class_1297 entity : CrystalAuraModule.mc.field_1687.method_18112()) {
                if (entity.method_5628() <= this.highestId) continue;
                this.highestId = entity.method_5628();
            }
        }
    }

    private boolean isDoubleModeActive() {
        PosMode mode = this.posMode.getValue();
        if (mode == PosMode.DOUBLE) {
            return true;
        }
        if (mode == PosMode.SINGLE) {
            return false;
        }
        return this.smartUseDouble;
    }

    private void updateSmartPosMode() {
        if (this.posMode.getValue() != PosMode.SMART) {
            return;
        }
        int currentCps = this.cpsStat.getPerSecond();
        long reqDelay = Math.max(0L, this.smartDelay.getValue());
        if (!this.smartUseDouble) {
            if (this.currentAttack != null || this.currentPlace != null) {
                if (currentCps < this.smartMinCps.getValue()) {
                    if (reqDelay == 0L || this.cpsLowTimer.passedMs(reqDelay)) {
                        this.smartUseDouble = true;
                        this.cpsHighTimer.reset();
                    }
                } else {
                    this.cpsLowTimer.reset();
                }
            } else {
                this.cpsLowTimer.reset();
            }
        } else if (currentCps >= this.smartMaxCps.getValue()) {
            if (reqDelay == 0L || this.cpsHighTimer.passedMs(reqDelay)) {
                this.smartUseDouble = false;
                this.cpsLowTimer.reset();
            }
        } else {
            this.cpsHighTimer.reset();
        }
    }

    private void requestAsyncCalculation() {
        if (this.isCalculating.compareAndSet(false, true)) {
            this.calculationExecutor.execute(() -> {
                try {
                    this.calculateBestAction();
                }
                catch (Throwable throwable) {
                }
                finally {
                    this.isCalculating.set(false);
                }
            });
        }
    }

    @Subscribe
    public void onRunGameLoop(RunGameLoopEvent.Pre event) {
        if (this.calcMode.getValue() != CalcMode.FRAME) {
            return;
        }
        if (CrystalAuraModule.nullCheck() || CrystalAuraModule.mc.field_1724.method_7325() || this.shouldPause()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastFrameCalcTime < 10L) {
            return;
        }
        this.lastFrameCalcTime = now;
        this.updateSmartPosMode();
        this.requestAsyncCalculation();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (CrystalAuraModule.nullCheck() || CrystalAuraModule.mc.field_1724.method_7325() || this.shouldPause()) {
            this.currentAttack = null;
            this.currentPlace = null;
            this.currentPlace2 = null;
            return;
        }
        if (this.setDead.getValue().booleanValue()) {
            this.processSetDead();
        }
        this.crystalsPlacedThisTick = 0;
        this.updateSmartPosMode();
        if (this.calcMode.getValue() == CalcMode.TICK) {
            this.requestAsyncCalculation();
        }
        long adjustedBreakDelay = this.getSyncedDelay(this.breakDelay.getValue());
        if (this.currentAttack != null && (adjustedBreakDelay == 0L || this.attackTimer.passedMs(adjustedBreakDelay))) {
            class_1511 crystal = this.currentAttack;
            this.attackCrystal(crystal.method_5628(), this.breakAim(crystal), () -> {
                if (this.sequentialMode.getValue() == SequentialMode.STRONG) {
                    this.triggerSequentialPlace();
                }
            });
            this.attackTimer.reset();
        }
        this.triggerSequentialPlace();
    }

    private void triggerSequentialPlace() {
        if (this.currentPlace != null && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
            if (this.isCurrentActionFacePlace) {
                long requiredDelay = this.isTargetLowHealth ? this.lowHealthDelay.getValue() : this.normalFaceDelay.getValue();
                if (this.facePlaceTimer.passedMs(requiredDelay)) {
                    this.placeCrystal(this.currentPlace);
                    if (this.isDoubleModeActive() && this.currentPlace2 != null && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
                        this.placeCrystal(this.currentPlace2);
                    }
                    this.facePlaceTimer.reset();
                }
            } else {
                this.placeCrystal(this.currentPlace);
                if (this.isDoubleModeActive() && this.currentPlace2 != null && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
                    this.placeCrystal(this.currentPlace2);
                }
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        IntListIterator intListIterator;
        class_2604 packet;
        class_2338 target1;
        class_2767 soundPkt;
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2767 && (soundPkt = (class_2767)class_25962).method_11894().comp_349() == class_3417.field_15152.comp_349()) {
            double d2;
            double d1;
            target1 = this.currentPlace;
            class_2338 target2 = this.isDoubleModeActive() ? this.currentPlace2 : null;
            boolean matched = false;
            if (target1 != null && (d1 = ((double)target1.method_10263() + 0.5 - soundPkt.method_11890()) * ((double)target1.method_10263() + 0.5 - soundPkt.method_11890()) + ((double)target1.method_10264() + 1.0 - soundPkt.method_11889()) * ((double)target1.method_10264() + 1.0 - soundPkt.method_11889()) + ((double)target1.method_10260() + 0.5 - soundPkt.method_11893()) * ((double)target1.method_10260() + 0.5 - soundPkt.method_11893())) <= 144.0) {
                matched = true;
            }
            if (!matched && target2 != null && (d2 = ((double)target2.method_10263() + 0.5 - soundPkt.method_11890()) * ((double)target2.method_10263() + 0.5 - soundPkt.method_11890()) + ((double)target2.method_10264() + 1.0 - soundPkt.method_11889()) * ((double)target2.method_10264() + 1.0 - soundPkt.method_11889()) + ((double)target2.method_10260() + 0.5 - soundPkt.method_11893()) * ((double)target2.method_10260() + 0.5 - soundPkt.method_11893())) <= 144.0) {
                matched = true;
            }
            if (matched && CrystalAuraModule.mc.field_1724 != null) {
                mc.execute(() -> {
                    if (this.isEnabled() && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
                        this.triggerSequentialPlace();
                    }
                });
                this.attackPackets.clear();
            }
        }
        if (event.getPacket() instanceof class_2604 spawnPacket) {
            packet = spawnPacket;
            int entityId = packet.method_11167();
            if (entityId > this.highestId) {
                this.highestId = entityId;
            }
            if (this.explodeMode.getValue() == ExplodeMode.PACKET && packet.method_11169() == class_1299.field_6110) {
                class_243 crystalVec = new class_243(packet.method_11175(), packet.method_11174(), packet.method_11176());
                if (CrystalAuraModule.mc.field_1724 != null && CrystalAuraModule.mc.field_1724.method_5707(crystalVec) <= this.breakRange.getValue() * this.breakRange.getValue()) {
                    class_243 expectedPos2;
                    class_243 expectedPos1;
                    boolean validPos = false;
                    if (this.currentPlace != null && crystalVec.method_1025(expectedPos1 = new class_243((double)this.currentPlace.method_10263() + 0.5, (double)this.currentPlace.method_10264() + 1.0, (double)this.currentPlace.method_10260() + 0.5)) <= 1.44) {
                        validPos = true;
                    }
                    if (!validPos && this.isDoubleModeActive() && this.currentPlace2 != null && crystalVec.method_1025(expectedPos2 = new class_243((double)this.currentPlace2.method_10263() + 0.5, (double)this.currentPlace2.method_10264() + 1.0, (double)this.currentPlace2.method_10260() + 0.5)) <= 1.44) {
                        validPos = true;
                    }
                    if (this.currentPlace != null && !validPos) {
                        return;
                    }
                    class_243 aimTarget = this.relaxedRotation.getValue() != false ? new class_243(Math.floor(packet.method_11175()) + 0.5, Math.floor(packet.method_11174()) - 1.0 + 1.0, Math.floor(packet.method_11176()) + 0.5) : crystalVec;
                    this.attackCrystal(entityId, aimTarget, () -> {
                        if (this.sequentialMode.getValue() == SequentialMode.STRONG) {
                            mc.execute(() -> {
                                if (this.isEnabled() && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
                                    this.triggerSequentialPlace();
                                }
                            });
                        }
                    });
                    if (this.setDead.getValue().booleanValue()) {
                        this.setDeadAt.put(entityId, System.currentTimeMillis() + Math.max(0L, this.setDeadTime.getValue()));
                    }
                }
            }
        }
        if (event.getPacket() instanceof class_2716 removePacket) {
            intListIterator = removePacket.method_36548().iterator();
            while (intListIterator.hasNext()) {
                int id = (Integer)intListIterator.next();
                Long time = this.attackPackets.remove(id);
                if (time != null) {
                    this.cpsStat.count();
                    this.breakTimeStat.add(System.currentTimeMillis() - time);
                }
                this.deadCrystals.remove(id);
                this.hiddenCrystals.remove(id);
                this.setDeadAt.remove(id);
            }
        }
    }

    @Subscribe
    public void onEntitySpawn(EntitySpawnedEvent event) {
        boolean match2;
        class_1297 class_12972;
        if (CrystalAuraModule.nullCheck() || !((class_12972 = event.getEntity()) instanceof class_1511)) {
            return;
        }
        class_1511 crystal = (class_1511)class_12972;
        boolean match1 = this.currentPlace != null && (crystal.method_24515().method_10074().equals((Object)this.currentPlace) || crystal.method_5829().method_994(new class_238(this.currentPlace.method_10084())));
        boolean bl = match2 = this.isDoubleModeActive() && this.currentPlace2 != null && (crystal.method_24515().method_10074().equals((Object)this.currentPlace2) || crystal.method_5829().method_994(new class_238(this.currentPlace2.method_10084())));
        if (match1 || match2) {
            this.attackCrystal(crystal.method_5628(), this.breakAim(crystal), () -> {
                if (this.sequentialMode.getValue() == SequentialMode.STRONG) {
                    mc.execute(() -> {
                        if (this.isEnabled() && this.crystalsPlacedThisTick < this.placeLimit.getValue()) {
                            this.triggerSequentialPlace();
                        }
                    });
                }
            });
            this.attackTimer.reset();
        }
    }

    private void processSetDead() {
        if (this.setDeadAt.isEmpty() || CrystalAuraModule.mc.field_1687 == null) {
            return;
        }
        long now = System.currentTimeMillis();
        ArrayList<Integer> toRemove = new ArrayList<Integer>();
        for (Map.Entry<Integer, Long> entry : this.setDeadAt.entrySet()) {
            if (now < entry.getValue()) continue;
            int id = entry.getKey();
            toRemove.add(id);
            class_1297 entity = CrystalAuraModule.mc.field_1687.method_8469(id);
            if (entity == null) continue;
            if (this.setDeadType.getValue() == SetDeadMode.KILL || this.setDeadType.getValue() == SetDeadMode.BOTH) {
                CrystalAuraModule.mc.field_1687.method_2945(id, class_1297.class_5529.field_26998);
            }
            if (this.setDeadType.getValue() != SetDeadMode.VISIBILITY && this.setDeadType.getValue() != SetDeadMode.BOTH) continue;
            this.hiddenCrystals.add(id);
        }
        toRemove.forEach(this.setDeadAt::remove);
    }

    private void calculateBestAction() {
        boolean lowHp;
        if (CrystalAuraModule.mc.field_1687 == null || CrystalAuraModule.mc.field_1724 == null) {
            return;
        }
        List<class_1657> targets = this.getTargets();
        if (targets.isEmpty()) {
            this.currentAttack = null;
            this.currentPlace = null;
            this.currentPlace2 = null;
            this.currentPlaceDamage = 0.0;
            this.currentPlaceDamage2 = 0.0;
            this.isCurrentActionFacePlace = false;
            return;
        }
        class_1657 primaryTarget = targets.get(0);
        float targetHp = this.health((class_1309)primaryTarget);
        this.isTargetLowHealth = lowHp = (double)targetHp <= this.faceHealth.getValue();
        boolean dbg = this.faceDebug.getValue();
        if (dbg) {
            this.dbgScanned = 0;
            this.dbgNoBase = 0;
            this.dbgEntBlocked = 0;
            this.dbgSelfSkip = 0;
            this.dbgTrackA = 0;
            this.dbgTrackB = 0;
            this.dbgWeak = 0;
            this.dbgZero = 0;
            this.dbgBreakCands = 0;
            this.dbgBreakSelfSkip = 0;
            this.dbgAttacked = 0;
            this.dbgMaxDmg = 0.0;
            this.dbgMaxNormalDmg = 0.0;
            this.dbgMaxFaceDmg = 0.0;
            this.dbgBestBreakDmg = 0.0;
            this.dbgBestPos = null;
            this.dbgBestExplosion = null;
            this.dbgFirstPos = null;
            this.dbgFirstExplosion = null;
        }
        class_1511 bestAttack = null;
        double bestBreakDmg = 0.0;
        try {
            for (class_1297 entity : CrystalAuraModule.mc.field_1687.method_8390(class_1511.class, CrystalAuraModule.mc.field_1724.method_5829().method_1014(this.breakRange.getValue().doubleValue()), class_1297::method_5805)) {
                if (this.deadCrystals.contains(entity.method_5628()) || this.hiddenCrystals.contains(entity.method_5628()) || CrystalAuraModule.mc.field_1724.method_5858(entity) > this.breakRange.getValue() * this.breakRange.getValue()) continue;
                class_238 selfBox = this.predictedBox((class_1657)CrystalAuraModule.mc.field_1724, this.selfTicks(this.breakTicks.getValue()));
                float selfDamage = AutoCrystalDamage.calculate((class_1937)CrystalAuraModule.mc.field_1687, (class_1309)CrystalAuraModule.mc.field_1724, selfBox, entity.method_73189(), null, false);
                if ((double)selfDamage > this.maxSelfDamage.getValue()) {
                    if (!dbg) continue;
                    ++this.dbgBreakSelfSkip;
                    continue;
                }
                if (dbg) {
                    ++this.dbgBreakCands;
                }
                for (class_1657 target : targets) {
                    class_238 targetBox = this.predictedBox(target, this.breakTicks.getValue());
                    float damage = AutoCrystalDamage.calculate((class_1937)CrystalAuraModule.mc.field_1687, (class_1309)target, targetBox, entity.method_73189(), null, false);
                    if (dbg && (double)damage > this.dbgBestBreakDmg) {
                        this.dbgBestBreakDmg = damage;
                    }
                    double requiredDmg = this.minDamage.getValue();
                    if (this.facePlace.getValue().booleanValue()) {
                        requiredDmg = this.minFaceDamage.getValue();
                    }
                    if (!((double)damage >= requiredDmg) || !((double)damage > bestBreakDmg)) continue;
                    bestBreakDmg = damage;
                    bestAttack = (class_1511)entity;
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        class_2338 bestNormalPlace1 = null;
        double maxNormalScore1 = -9999.0;
        double bestNormalDmg1 = 0.0;
        class_2338 bestNormalPlace2 = null;
        double maxNormalScore2 = -9999.0;
        double bestNormalDmg2 = 0.0;
        class_2338 bestFacePlace1 = null;
        double maxFaceDmg1 = 0.0;
        class_2338 bestFacePlace2 = null;
        double maxFaceDmg2 = 0.0;
        try {
            class_2338 playerPos = CrystalAuraModule.mc.field_1724.method_24515();
            int radius = (int)Math.ceil(this.placeRange.getValue());
            double placeRangeSqr = this.placeRange.getValue() * this.placeRange.getValue();
            class_243 eyePos = CrystalAuraModule.mc.field_1724.method_33571();
            for (int x = -radius; x <= radius; ++x) {
                for (int y = -radius; y <= radius; ++y) {
                    for (int z = -radius; z <= radius; ++z) {
                        class_2338 pos = playerPos.method_10069(x, y, z);
                        if (eyePos.method_1025(class_243.method_24953((class_2382)pos)) > placeRangeSqr) continue;
                        if (dbg) {
                            ++this.dbgScanned;
                        }
                        if (!this.canUseOnBlock(pos)) {
                            if (!dbg) continue;
                            class_2680 dbgState = CrystalAuraModule.mc.field_1687.method_8320(pos);
                            if (dbgState.method_27852(class_2246.field_10540) || dbgState.method_27852(class_2246.field_9987)) {
                                ++this.dbgEntBlocked;
                                continue;
                            }
                            ++this.dbgNoBase;
                            continue;
                        }
                        class_243 crystalVec = new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5);
                        class_238 selfBox = this.predictedBox((class_1657)CrystalAuraModule.mc.field_1724, this.selfTicks(this.placeTicks.getValue()));
                        float selfDamage = AutoCrystalDamage.calculate((class_1937)CrystalAuraModule.mc.field_1687, (class_1309)CrystalAuraModule.mc.field_1724, selfBox, crystalVec, null, false);
                        if ((double)selfDamage > this.maxSelfDamage.getValue()) {
                            if (!dbg) continue;
                            ++this.dbgSelfSkip;
                            continue;
                        }
                        for (class_1657 target : targets) {
                            class_238 targetBox = this.predictedBox(target, this.placeTicks.getValue());
                            float damage = AutoCrystalDamage.calculate((class_1937)CrystalAuraModule.mc.field_1687, (class_1309)target, targetBox, crystalVec, null, false);
                            if (dbg) {
                                if (this.dbgFirstPos == null) {
                                    this.dbgFirstPos = pos;
                                    this.dbgFirstExplosion = crystalVec;
                                }
                                if ((double)damage > this.dbgMaxDmg) {
                                    this.dbgMaxDmg = damage;
                                    this.dbgBestPos = pos;
                                    this.dbgBestExplosion = crystalVec;
                                }
                                if ((double)damage >= this.minDamage.getValue()) {
                                    ++this.dbgTrackA;
                                    if ((double)damage > this.dbgMaxNormalDmg) {
                                        this.dbgMaxNormalDmg = damage;
                                    }
                                } else if (this.facePlace.getValue().booleanValue() && (double)damage >= this.minFaceDamage.getValue()) {
                                    ++this.dbgTrackB;
                                    if ((double)damage > this.dbgMaxFaceDmg) {
                                        this.dbgMaxFaceDmg = damage;
                                    }
                                } else if (damage > 0.0f) {
                                    ++this.dbgWeak;
                                } else {
                                    ++this.dbgZero;
                                }
                            }
                            if ((double)damage >= this.minDamage.getValue()) {
                                double score = damage;
                                if (score > maxNormalScore1) {
                                    if (bestNormalPlace1 != null && this.isValidDoublePos(pos, bestNormalPlace1)) {
                                        maxNormalScore2 = maxNormalScore1;
                                        bestNormalPlace2 = bestNormalPlace1;
                                        bestNormalDmg2 = bestNormalDmg1;
                                    }
                                    maxNormalScore1 = score;
                                    bestNormalPlace1 = pos;
                                    bestNormalDmg1 = damage;
                                } else if (score > maxNormalScore2 && (bestNormalPlace1 == null || this.isValidDoublePos(bestNormalPlace1, pos))) {
                                    maxNormalScore2 = score;
                                    bestNormalPlace2 = pos;
                                    bestNormalDmg2 = damage;
                                }
                            }
                            if (!this.facePlace.getValue().booleanValue() || !((double)damage >= this.minFaceDamage.getValue()) || !((double)damage < this.minDamage.getValue())) continue;
                            if ((double)damage > maxFaceDmg1) {
                                if (bestFacePlace1 != null && this.isValidDoublePos(pos, bestFacePlace1)) {
                                    maxFaceDmg2 = maxFaceDmg1;
                                    bestFacePlace2 = bestFacePlace1;
                                }
                                maxFaceDmg1 = damage;
                                bestFacePlace1 = pos;
                                continue;
                            }
                            if (!((double)damage > maxFaceDmg2) || bestFacePlace1 != null && !this.isValidDoublePos(bestFacePlace1, pos)) continue;
                            maxFaceDmg2 = damage;
                            bestFacePlace2 = pos;
                        }
                    }
                }
            }
        }
        catch (Exception playerPos) {
            // empty catch block
        }
        boolean doubleActive = this.isDoubleModeActive();
        if (bestNormalPlace1 != null) {
            this.currentPlace = bestNormalPlace1;
            this.currentPlaceDamage = bestNormalDmg1;
            if (doubleActive && bestNormalPlace2 != null) {
                this.currentPlace2 = bestNormalPlace2;
                this.currentPlaceDamage2 = bestNormalDmg2;
            } else {
                this.currentPlace2 = null;
                this.currentPlaceDamage2 = 0.0;
            }
            this.isCurrentActionFacePlace = false;
        } else if (this.facePlace.getValue().booleanValue() && bestFacePlace1 != null) {
            this.currentPlace = bestFacePlace1;
            this.currentPlaceDamage = maxFaceDmg1;
            if (doubleActive && bestFacePlace2 != null) {
                this.currentPlace2 = bestFacePlace2;
                this.currentPlaceDamage2 = maxFaceDmg2;
            } else {
                this.currentPlace2 = null;
                this.currentPlaceDamage2 = 0.0;
            }
            this.isCurrentActionFacePlace = true;
        } else {
            this.currentPlace = null;
            this.currentPlaceDamage = 0.0;
            this.currentPlace2 = null;
            this.currentPlaceDamage2 = 0.0;
            this.isCurrentActionFacePlace = false;
        }
        this.currentAttack = bestAttack;
        if (dbg) {
            this.sendFaceDebug(primaryTarget, bestNormalPlace1, bestNormalDmg1, bestFacePlace1, maxFaceDmg1);
        }
    }

    private void sendFaceDebug(class_1657 primary, class_2338 normalPos, double normalDmg, class_2338 facePos, double faceDmg) {
        class_243 cmpExplosion;
        String extra;
        String verdict;
        long now = System.currentTimeMillis();
        if (now - this.lastFaceDebugLog < 500L) {
            return;
        }
        this.lastFaceDebugLog = now;
        if (normalPos != null) {
            verdict = "NORMAL";
            extra = normalPos.method_23854() + " dmg=" + DECIMAL.format(normalDmg);
        } else if (facePos != null) {
            verdict = "FACEPLACE";
            extra = facePos.method_23854() + " dmg=" + DECIMAL.format(faceDmg);
        } else {
            verdict = "NONE";
            Object hint = this.dbgScanned == 0 ? "no pos in range" : (this.dbgNoBase + this.dbgEntBlocked >= this.dbgScanned ? "all pos unusable (noBase/entBlk)" : (this.dbgSelfSkip > 0 && this.dbgNoBase + this.dbgEntBlocked + this.dbgSelfSkip >= this.dbgScanned ? "usable pos all self-blocked" : (this.dbgMaxDmg <= 0.0 ? "all dmg=0 (exposure/wrong box)" : (this.facePlace.getValue() == false ? "facePlace off" : (this.dbgMaxDmg < this.minFaceDamage.getValue() ? "max dmg < minFace (" + DECIMAL.format(this.dbgMaxDmg) + ")" : "no pos passed gates")))));
            extra = "(" + (String)hint + ")";
        }
        String predState = this.prediction.getValue() != false ? "on(p" + String.valueOf(this.placeTicks.getValue()) + "/b" + String.valueOf(this.breakTicks.getValue()) + ",snap=" + (CrystalPrediction.hasTrackedSnapshot(primary, this.placeTicks.getValue()) ? "Y" : "N") + ")" : "off";
        Object snapInfo = "";
        if (this.prediction.getValue().booleanValue()) {
            class_238 rawSnap = RemotePredictionTracker.box(primary, this.placeTicks.getValue());
            if (rawSnap == null) {
                snapInfo = " snapBox=none";
            } else {
                double snapX = (rawSnap.field_1323 + rawSnap.field_1320) * 0.5;
                double snapZ = (rawSnap.field_1321 + rawSnap.field_1324) * 0.5;
                double offX = snapX - primary.method_23317();
                double offY = rawSnap.field_1322 - primary.method_23318();
                double offZ = snapZ - primary.method_23321();
                boolean embedded = CrystalAuraModule.mc.field_1687 != null && CrystalAuraModule.mc.field_1687.method_8320(class_2338.method_49637((double)snapX, (double)(rawSnap.field_1322 + 0.1), (double)snapZ)).method_51366();
                snapInfo = " snapBox off=(" + DECIMAL.format(offX) + "," + DECIMAL.format(offY) + "," + DECIMAL.format(offZ) + ") inBlock=" + (embedded ? 1 : 0);
            }
        }
        Object compareInfo = "";
        class_2338 cmpPos = this.dbgBestPos != null ? this.dbgBestPos : this.dbgFirstPos;
        class_243 class_2432 = cmpExplosion = this.dbgBestExplosion != null ? this.dbgBestExplosion : this.dbgFirstExplosion;
        if (cmpPos != null && cmpExplosion != null) {
            class_238 snapBox = this.prediction.getValue() != false ? RemotePredictionTracker.box(primary, this.placeTicks.getValue()) : null;
            float realDmg = AutoCrystalDamage.calculate((class_1937)CrystalAuraModule.mc.field_1687, (class_1309)primary, primary.method_5829(), cmpExplosion, null, false);
            compareInfo = " | cmp pos=" + cmpPos.method_23854() + " snapDmg=" + DECIMAL.format(this.dbgMaxDmg) + " realDmg=" + DECIMAL.format(realDmg) + (String)(snapBox != null ? " snapBB=" + CrystalAuraModule.fmtBox(snapBox) : "") + " realBB=" + CrystalAuraModule.fmtBox(primary.method_5829());
        }
        Object feetInfo = "";
        if (CrystalAuraModule.mc.field_1687 != null) {
            feetInfo = " feet=" + CrystalAuraModule.blockKey(CrystalAuraModule.mc.field_1687.method_8320(primary.method_24515())) + " floor=" + CrystalAuraModule.blockKey(CrystalAuraModule.mc.field_1687.method_8320(primary.method_24515().method_10074()));
        }
        class_1293 resistance = primary.method_6112(class_1294.field_5907);
        String globalInfo = " diff=" + (CrystalAuraModule.mc.field_1687 == null ? "?" : CrystalAuraModule.mc.field_1687.method_8407().name()) + " res=" + (resistance == null ? -1 : resistance.method_5578());
        long faceReq = this.isTargetLowHealth ? this.lowHealthDelay.getValue() : this.normalFaceDelay.getValue();
        long faceIn = Math.max(0L, faceReq - this.facePlaceTimer.getPassedTimeMs());
        String line = "[CA-face] tgt=" + primary.method_5477().getString() + " hp=" + DECIMAL.format(this.health((class_1309)primary)) + "/" + DECIMAL.format(this.faceHealth.getValue()) + " lowHp=" + (this.isTargetLowHealth ? 1 : 0) + " | face=" + (this.facePlace.getValue() != false ? 1 : 0) + " minD=" + String.valueOf(this.minDamage.getValue()) + " minF=" + String.valueOf(this.minFaceDamage.getValue()) + " | pred=" + predState + (String)snapInfo + (String)feetInfo + globalInfo + (String)compareInfo + " | brk cand=" + this.dbgBreakCands + " selfSkip=" + this.dbgBreakSelfSkip + " best=" + DECIMAL.format(this.dbgBestBreakDmg) + " need=" + (this.facePlace.getValue() != false ? this.minFaceDamage.getValue() : this.minDamage.getValue()) + " atk=" + this.dbgAttacked + " | place scan=" + this.dbgScanned + " noBase=" + this.dbgNoBase + " entBlk=" + this.dbgEntBlocked + " selfSkip=" + this.dbgSelfSkip + " A=" + this.dbgTrackA + "(" + DECIMAL.format(this.dbgMaxNormalDmg) + ") B=" + this.dbgTrackB + "(" + DECIMAL.format(this.dbgMaxFaceDmg) + ") weak=" + this.dbgWeak + " zero=" + this.dbgZero + " maxSeen=" + DECIMAL.format(this.dbgMaxDmg) + " | exe calls=" + this.dbgPlaceCalls + " blk=" + this.dbgPlaceBlocked + " noSide=" + this.dbgPlaceNoSide + " swFail=" + this.dbgPlaceSwitchFail + " sent=" + this.dbgPlaceSent + " faceIn=" + faceIn + "/" + faceReq + "ms => " + verdict + " " + extra;
        ChatUtil.sendClientSideMessage((class_2561)class_2561.method_43470((String)line).method_27692(class_124.field_1080), SimpleSignature.fromInt(6073835));
        this.dbgPlaceCalls = 0;
        this.dbgPlaceBlocked = 0;
        this.dbgPlaceNoSide = 0;
        this.dbgPlaceSwitchFail = 0;
        this.dbgPlaceSent = 0;
    }

    private static String fmtBox(class_238 box) {
        return DECIMAL.format(box.field_1323) + "/" + DECIMAL.format(box.field_1322) + "/" + DECIMAL.format(box.field_1321) + ">" + DECIMAL.format(box.field_1320) + "/" + DECIMAL.format(box.field_1325) + "/" + DECIMAL.format(box.field_1324);
    }

    private static Color withAlpha(Color color, float factor) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * factor))));
    }

    private static String blockKey(class_2680 state) {
        return class_7923.field_41175.method_10221(state.method_26204()).toString();
    }

    private boolean isValidDoublePos(class_2338 pos1, class_2338 pos2) {
        if (pos1 == null || pos2 == null) {
            return false;
        }
        if (pos1.equals((Object)pos2)) {
            return false;
        }
        int dx = Math.abs(pos1.method_10263() - pos2.method_10263());
        int dz = Math.abs(pos1.method_10260() - pos2.method_10260());
        int dy = Math.abs(pos1.method_10264() - pos2.method_10264());
        if (dx == 0 && dz == 0 && dy < 3) {
            return false;
        }
        return Math.max(dx, dz) >= 2;
    }

    private void attackCrystal(int crystalId, class_243 crystalCenter) {
        this.attackCrystal(crystalId, crystalCenter, null);
    }

    private void attackCrystal(int crystalId, class_243 crystalCenter, Runnable postAction) {
        Runnable action = () -> {
            boolean requireSword;
            boolean bl = requireSword = this.antiWeakness.getValue() != false && CrystalAuraModule.mc.field_1724.method_6059(class_1294.field_5911);
            if (requireSword) {
                SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31573(class_3489.field_42611), this.resolveSwitchMode(), this);
                if (lease.isUsable()) {
                    try {
                        this.sendAttack(crystalId);
                    }
                    finally {
                        OyVey.switchManager.revert(lease);
                    }
                }
            } else {
                this.sendAttack(crystalId);
            }
            if (this.faceDebug.getValue().booleanValue()) {
                ++this.dbgAttacked;
            }
            if (postAction != null) {
                postAction.run();
            }
        };
        this.executeWithRotation(crystalCenter, action);
    }

    private void sendAttack(int crystalId) {
        for (int i = 0; i < this.attackAttempts.getValue(); ++i) {
            CrystalAuraModule.mc.field_1724.field_3944.method_52787((class_2596)ServerboundInteractPacketFactory.createAttack(crystalId, false));
            this.swing(class_1268.field_5808);
        }
        this.deadCrystals.add(crystalId);
        this.attackPackets.put(crystalId, System.currentTimeMillis());
        if (this.setDead.getValue().booleanValue()) {
            this.setDeadAt.put(crystalId, System.currentTimeMillis() + Math.max(0L, this.setDeadTime.getValue()));
        }
    }

    private void placeCrystal(class_2338 pos) {
        List blockingCrystals;
        if (pos == null || OyVey.switchManager == null || CrystalAuraModule.mc.field_1687 == null) {
            return;
        }
        if (!mc.method_18854()) {
            mc.execute(() -> this.placeCrystal(pos));
            return;
        }
        boolean dbg = this.faceDebug.getValue();
        if (dbg) {
            ++this.dbgPlaceCalls;
        }
        if (!(blockingCrystals = CrystalAuraModule.mc.field_1687.method_8390(class_1511.class, new class_238(pos.method_10084()), class_1297::method_5805)).isEmpty()) {
            if (dbg) {
                ++this.dbgPlaceBlocked;
            }
            if (!this.breakBlockingCrystal.getValue().booleanValue()) {
                return;
            }
            class_1511 blocking = (class_1511)blockingCrystals.get(0);
            if (!this.hiddenCrystals.contains(blocking.method_5628()) && !this.deadCrystals.contains(blocking.method_5628())) {
                this.attackCrystal(blocking.method_5628(), this.breakAim(blocking));
                this.attackTimer.reset();
                this.hiddenCrystals.add(blocking.method_5628());
            }
            return;
        }
        class_3965 hit = new class_3965(new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5), class_2350.field_11036, pos, false);
        Runnable action = () -> {
            SwitchManager.Lease crystalLease = OyVey.switchManager.switchToOwned(s -> s.method_31574(class_1802.field_8301), this.resolveSwitchMode(), this);
            if (crystalLease.isUsable()) {
                try {
                    CrystalAuraModule.mc.field_1761.method_2896(CrystalAuraModule.mc.field_1724, class_1268.field_5808, hit);
                    this.swing(class_1268.field_5808);
                    ++this.crystalsPlacedThisTick;
                    if (this.faceDebug.getValue().booleanValue()) {
                        ++this.dbgPlaceSent;
                    }
                    double recordedDmg = pos.equals((Object)this.currentPlace) ? this.currentPlaceDamage : this.currentPlaceDamage2;
                    this.fadeAnimations.put(pos, new FadeAnimation(System.currentTimeMillis(), recordedDmg));
                    this.runExtendPrediction();
                }
                finally {
                    OyVey.switchManager.revert(crystalLease);
                }
            } else if (this.faceDebug.getValue().booleanValue()) {
                ++this.dbgPlaceSwitchFail;
            }
        };
        class_243 aim = new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5);
        this.executeWithRotation(aim, action);
    }

    private void runExtendPrediction() {
        if (!this.idPredict.getValue().booleanValue() || CrystalAuraModule.mc.field_1724 == null || CrystalAuraModule.mc.field_1724.field_3944 == null || this.highestId <= 0) {
            return;
        }
        int packetCount = this.predictPackets.getValue();
        int offsetVal = this.predictOffset.getValue();
        for (int i = 0; i < packetCount; ++i) {
            class_1297 entity;
            int predictedId = this.highestId + offsetVal + i + 1;
            class_1297 class_12972 = entity = CrystalAuraModule.mc.field_1687 != null ? CrystalAuraModule.mc.field_1687.method_8469(predictedId) : null;
            if (entity != null && !(entity instanceof class_1511)) continue;
            CrystalAuraModule.mc.field_1724.field_3944.method_52787((class_2596)ServerboundInteractPacketFactory.createAttack(predictedId, false));
            this.swing(class_1268.field_5808);
            this.deadCrystals.add(predictedId);
            this.attackPackets.put(predictedId, System.currentTimeMillis());
        }
    }

    private void executeWithRotation(class_243 aim, Runnable action) {
        if (action == null) {
            return;
        }
        AntiCheatModule.RotateMode mode = this.resolveRotateMode();
        if (aim == null || mode == AntiCheatModule.RotateMode.NONE || OyVey.rotationManager == null) {
            action.run();
            return;
        }
        if (mode == AntiCheatModule.RotateMode.C06) {
            OyVey.rotationManager.rotateC06(Angles.pos(aim), 600, action);
            return;
        }
        OyVey.rotationManager.silent(Angles.pos(aim), action, mode);
    }

    private class_243 breakAim(class_1511 crystal) {
        if (crystal == null) {
            return null;
        }
        if (!this.relaxedRotation.getValue().booleanValue()) {
            return crystal.method_5829().method_1005();
        }
        class_2338 base = crystal.method_24515().method_10074();
        return new class_243((double)base.method_10263() + 0.5, (double)base.method_10264() + 1.0, (double)base.method_10260() + 0.5);
    }

    public boolean canUseOnBlock(class_2338 pos) {
        return this.canPlaceCrystal(pos, this.protocolPlace.getValue());
    }

    private boolean canPlaceCrystal(class_2338 pos, boolean protocol) {
        class_2680 baseState = CrystalAuraModule.mc.field_1687.method_8320(pos);
        if (!baseState.method_27852(class_2246.field_10540) && !baseState.method_27852(class_2246.field_9987)) {
            return false;
        }
        class_2338 crystalSpace = pos.method_10084();
        class_2680 spaceState = CrystalAuraModule.mc.field_1687.method_8320(crystalSpace);
        if (!spaceState.method_26215() && !spaceState.method_27852(class_2246.field_10036)) {
            return false;
        }
        if (protocol && !CrystalAuraModule.mc.field_1687.method_8320(pos.method_10086(2)).method_26215()) {
            return false;
        }
        double minX = pos.method_10263();
        double minY = (double)pos.method_10264() + 1.0;
        double minZ = pos.method_10260();
        double maxX = (double)pos.method_10263() + 1.0;
        double maxY = (double)pos.method_10264() + (protocol ? 3.0 : 2.0);
        double maxZ = (double)pos.method_10260() + 1.0;
        class_238 crystalBox = new class_238(minX, minY, minZ, maxX, maxY, maxZ);
        for (class_1297 entity : CrystalAuraModule.mc.field_1687.method_8390(class_1297.class, crystalBox, class_1297::method_5805)) {
            if (this.hiddenCrystals.contains(entity.method_5628()) || entity instanceof class_1303) continue;
            if (entity instanceof class_1511) {
                if (this.breakBlockingCrystal.getValue().booleanValue()) continue;
                return false;
            }
            if (!(entity instanceof class_1542 ? this.itemBlocking.getValue() != false : entity.method_5829().method_994(crystalBox))) continue;
            return false;
        }
        return true;
    }

    private class_238 predictedBox(class_1657 player, int ticks) {
        if (player == null || !this.prediction.getValue().booleanValue() || ticks <= 0) {
            return player == null ? null : player.method_5829();
        }
        int clamped = ticks >= 7 ? 7 : Math.max(0, ticks);
        class_238 box = CrystalPrediction.predict((class_1937)CrystalAuraModule.mc.field_1687, player, clamped, PREDICTION_SETTINGS);
        return box == null ? player.method_5829() : box;
    }

    private int selfTicks(int ticks) {
        return this.self.getValue() != false ? ticks : 0;
    }

    private float health(class_1309 player) {
        return player.method_6032() + player.method_6067();
    }

    private void swing(class_1268 hand) {
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                CrystalAuraModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                CrystalAuraModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                CrystalAuraModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                CrystalAuraModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private List<class_1657> getTargets() {
        ArrayList<class_1657> list = new ArrayList<class_1657>();
        double rangeSqr = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 p : CrystalAuraModule.mc.field_1687.method_18456()) {
            if (p == CrystalAuraModule.mc.field_1724 || !p.method_5805() || p.method_7325() || p.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !(CrystalAuraModule.mc.field_1724.method_5858((class_1297)p) <= rangeSqr)) continue;
            list.add(p);
        }
        return list;
    }

    private AntiCheatModule.RotateMode resolveRotateMode() {
        RotateMode c = this.rotateMode.getValue();
        if (c == RotateMode.DEFAULT) {
            return AntiCheatModule.RotateMode.NONE;
        }
        return switch (c.ordinal()) {
            default -> throw new MatchException(null, null);
            case 2 -> AntiCheatModule.RotateMode.SMOOTH;
            case 3 -> AntiCheatModule.RotateMode.ONTICK;
            case 4 -> AntiCheatModule.RotateMode.C06;
            case 0, 1 -> AntiCheatModule.RotateMode.NONE;
        };
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode c = this.switchMode.getValue();
        if (c == SwitchMode.DEFAULT) {
            return AntiCheatModule.SwitchMode.NONE;
        }
        return switch (c.ordinal()) {
            default -> throw new MatchException(null, null);
            case 2 -> AntiCheatModule.SwitchMode.NORMAL;
            case 3 -> AntiCheatModule.SwitchMode.SILENT;
            case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
            case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
        };
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue() || CrystalAuraModule.mc.field_1687 == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long fadeDur = this.fadeTime.getValue();
        if (fadeDur <= 0L) {
            if (this.currentPlace != null) {
                this.drawPlace(event, this.currentPlace, this.currentPlaceDamage, 1.0f);
            }
            if (this.isDoubleModeActive() && this.currentPlace2 != null) {
                this.drawPlace(event, this.currentPlace2, this.currentPlaceDamage2, 1.0f);
            }
            return;
        }
        if (this.currentPlace != null) {
            this.fadeAnimations.put(this.currentPlace, new FadeAnimation(now, this.currentPlaceDamage));
        }
        if (this.isDoubleModeActive() && this.currentPlace2 != null) {
            this.fadeAnimations.put(this.currentPlace2, new FadeAnimation(now, this.currentPlaceDamage2));
        }
        this.fadeAnimations.entrySet().removeIf(entry -> {
            class_2338 pos = (class_2338)entry.getKey();
            FadeAnimation anim = (FadeAnimation)entry.getValue();
            long elapsed = now - anim.startTime;
            if (elapsed >= fadeDur) {
                return true;
            }
            float percent = 1.0f - (float)elapsed / (float)fadeDur;
            float alphaFactor = (float)Math.sin((double)percent * Math.PI / 2.0);
            this.drawPlace(event, pos, anim.damage, alphaFactor);
            return false;
        });
    }

    private void drawPlace(Render3DEvent event, class_2338 pos, double damage, float alphaFactor) {
        RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(pos), CrystalAuraModule.withAlpha(this.fill.getValue(), alphaFactor));
        RenderUtil.drawBox(event.getMatrix(), new class_238(pos), CrystalAuraModule.withAlpha(this.box.getValue(), alphaFactor), 1.0f);
        if (this.text.getValue().booleanValue() && damage > 0.0) {
            Color c = this.textColor.getValue();
            int alpha = Math.max(0, Math.min(255, Math.round((float)c.getAlpha() * alphaFactor)));
            RenderUtil.drawText3D(new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5), DECIMAL.format(damage), this.textScale.getValue().floatValue(), 7.0f, alpha << 24 | c.getRGB() & 0xFFFFFF, true);
        }
    }

    static {
        DECIMAL = new DecimalFormat("0.00");
        PREDICTION_SETTINGS = new CrystalPrediction.Settings(true, 1.0, 1.0, 1.0);
    }

    public static enum Page {
        MAIN,
        ROTATION,
        BREAK,
        PLACE,
        FACEPLACE,
        PAUSE,
        RENDER;

    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;

    }

    public static enum ExplodeMode {
        NORMAL,
        PACKET;

    }

    public static enum SetDeadMode {
        KILL,
        VISIBILITY,
        BOTH;

    }

    public static enum SequentialMode {
        STRICT,
        STRONG;

    }

    public static enum PosMode {
        SINGLE,
        DOUBLE,
        SMART;

    }

    public static enum CalcMode {
        TICK,
        FRAME;

    }

    public static enum ItemSpoof {
        OFF,
        EMPTY,
        CRYSTAL,
        TOTEM;

    }

    public static enum SwitchMode {
        DEFAULT,
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;

    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }

    private static class FadeAnimation {
        final long startTime;
        final double damage;

        FadeAnimation(long startTime, double damage) {
            this.startTime = startTime;
            this.damage = damage;
        }
    }
}

