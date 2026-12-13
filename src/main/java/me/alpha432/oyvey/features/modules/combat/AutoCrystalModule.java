/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1421
 *  net.minecraft.class_1429
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_1665
 *  net.minecraft.class_1684
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2480
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2824
 *  net.minecraft.class_2824$class_5907
 *  net.minecraft.class_2879
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3489
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4050
 *  net.minecraft.class_465
 *  net.minecraft.class_5354
 *  net.minecraft.class_6025
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.EntitySpawnedEvent;
import me.alpha432.oyvey.event.impl.entity.RemoveEntityEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.AutoCrystalDamage;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.modules.combat.HoleKickModule;
import me.alpha432.oyvey.features.modules.combat.MaceGodModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.ServerboundInteractPacketFactory;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1421;
import net.minecraft.class_1429;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1684;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2480;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2824;
import net.minecraft.class_2879;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4050;
import net.minecraft.class_465;
import net.minecraft.class_5354;
import net.minecraft.class_6025;

public final class AutoCrystalModule
extends Module {
    public static final int ROTATION_PRIORITY = 600;
    public static AutoCrystalModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.MAIN);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.DEFAULT);
    public final Setting<Boolean> relaxedRotation = this.bool("RelaxedRotation", false);
    public final Setting<Boolean> feetLevelPriority = this.bool("FeetLevelPriority", true);
    public final Setting<Boolean> ignoreY = this.bool("IgnoreY", false);
    public final Setting<Double> ignoreYValue = this.num("IgnoreYY", Double.valueOf(61.0), Double.valueOf(-64.0), Double.valueOf(330.0), 1.0);
    public final Setting<Boolean> terrain = this.bool("Terrain", false);
    public final Setting<CalculationMode> calculation = this.mode("Calculation", CalculationMode.DAMAGE);
    public final Setting<EvaluationMode> evaluation = this.mode("Evaluation", EvaluationMode.DAMAGE);
    public final Setting<Double> minDamage = this.num("MinDamage", Double.valueOf(6.0), Double.valueOf(0.1), Double.valueOf(36.0), 0.1);
    public final Setting<Double> maxSelfDamage = this.num("MaxSelfDamage", Double.valueOf(12.0), Double.valueOf(0.1), Double.valueOf(36.0), 0.1);
    public final Setting<Float> balance = this.num("Balance", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(10.0f), Float.valueOf(0.1f));
    public final Setting<Float> factor = this.num("Factor", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(10.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> suicide = this.bool("Suicide", false);
    public final Setting<Integer> placeAttempts = this.num("PlaceAttempts", 1, 1, 20);
    public final Setting<RangeType> placeType = this.mode("PlaceType", RangeType.STANDING);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(4.2), Double.valueOf(0.0), Double.valueOf(6.0), 0.01);
    public final Setting<Double> placeWallRange = this.num("PlaceWallRange", Double.valueOf(4.2), Double.valueOf(0.0), Double.valueOf(6.0), 0.01);
    public final Setting<Long> placeDelay = this.num("PlaceDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<Integer> placeMultipoint = this.num("PlaceMultipoint", 0, 0, 16);
    public final Setting<SwingMode> placeSwing = this.mode("PlaceSwing", SwingMode.AUTO);
    public final Setting<Integer> breakAttempts = this.num("BreakAttempts", 1, 1, 20);
    public final Setting<RangeType> breakType = this.mode("BreakType", RangeType.STANDING);
    public final Setting<Double> breakRange = this.num("BreakRange", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.01);
    public final Setting<Double> breakWallRange = this.num("BreakWallRange", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.01);
    public final Setting<Long> breakDelay = this.num("BreakDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<Integer> breakMultipoint = this.num("BreakMultipoint", 0, 0, 16);
    public final Setting<SwingMode> breakSwing = this.mode("BreakSwing", SwingMode.AUTO);
    public final Setting<Boolean> setDead = this.bool("SetDead", false);
    public final Setting<Long> setDeadTime = this.num("SetDeadTime", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(1000L), 1L);
    public final Setting<SetDeadMode> setDeadType = this.mode("SetDeadType", SetDeadMode.VISIBILITY);
    public final Setting<Long> attackDelay = this.num("Attack", Long.valueOf(100L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<Long> stuck = this.num("Stuck", Long.valueOf(1500L), Long.valueOf(0L), Long.valueOf(5000L), 1L);
    public final Setting<Long> replace = this.num("Replace", Long.valueOf(25L), Long.valueOf(-1L), Long.valueOf(250L), 1L);
    public final Setting<Boolean> friendProtect = this.bool("FriendProtect", false);
    public final Setting<Float> friendProtectDamage = this.num("FriendProtectDamage", Float.valueOf(10.0f), Float.valueOf(0.1f), Float.valueOf(36.0f), Float.valueOf(0.1f));
    public final Setting<WeaknessMode> antiWeaknessMode = this.mode("AntiWeaknessMode", WeaknessMode.OFF);
    public final Setting<Integer> ticksExisted = this.num("Ticks", 0, 0, 10);
    public final Setting<Boolean> inhibit = this.bool("Inhibit", false);
    public final Setting<AddonMode> addons = this.mode("Addons", AddonMode.NONE);
    public final Setting<Boolean> outplace = this.bool("Outplace", false);
    public final Setting<Float> outplaceDamage = this.num("OutplaceDamage", Float.valueOf(6.0f), Float.valueOf(1.0f), Float.valueOf(12.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> outplaceFriends = this.bool("OutplaceFriends", false);
    public final Setting<Boolean> items = this.bool("Items", false);
    public final Setting<Integer> itemsQuantity = this.num("ItemsQuantity", 8, 1, 64);
    public final Setting<Double> itemsRange = this.num("ItemsRange", Double.valueOf(4.0), Double.valueOf(0.1), Double.valueOf(6.0), 0.01);
    public final Setting<Boolean> deflector = this.bool("Deflector", false);
    public final Setting<Float> deflectorDamage = this.num("DeflectorDamage", Float.valueOf(8.0f), Float.valueOf(0.1f), Float.valueOf(16.0f), Float.valueOf(0.1f));
    public final Setting<Float> deflectorReduction = this.num("DeflectorReduction", Float.valueOf(2.0f), Float.valueOf(1.0f), Float.valueOf(10.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> multiTask = this.bool("MultiTask", false);
    public final Setting<Boolean> macePause = this.bool("MacePause", false, "Pauses AutoCrystal while MaceGod is enabled.");
    public final Setting<Boolean> pushPause = this.bool("PushPause", true, "Pauses AutoCrystal while HoleKick is pushing.");
    public final Setting<Double> pushPauseHealth = this.num("PushPauseHealth", Double.valueOf(-1.0), Double.valueOf(-1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Boolean> regearPause = this.bool("RegearPause", true, "Pauses AutoCrystal while AutoRegear is enabled.");
    public final Setting<Boolean> basePlace = this.bool("BasePlace", true);
    public final Setting<Double> basePlaceRange = this.num("BasePlaceRange", Double.valueOf(5.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.01);
    public final Setting<Long> baseDelay = this.num("BaseDelay", Long.valueOf(500L), Long.valueOf(0L), Long.valueOf(5000L), 10L);
    public final Setting<Double> baseMin = this.num("BaseMin", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.1);
    public final Setting<Double> baseMax = this.num("BaseMax", Double.valueOf(12.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.1);
    public final Setting<Double> overrideMax = this.num("OverrideMax", Double.valueOf(8.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.1);
    public final Setting<Boolean> baseBalance = this.bool("BaseBalance", true);
    public final Setting<Boolean> onlyBelow = this.bool("OnlyBelow", true);
    public final Setting<Boolean> detectMining = this.bool("DetectMining", true);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.DEFAULT);
    public final Setting<ItemSpoof> itemSpoof = this.mode("ItemSpoof", ItemSpoof.OFF);
    public final Setting<Boolean> spoofOnlyWorking = this.bool("SpoofOnlyWorking", true);
    public final Setting<Boolean> simulate = this.bool("Simulate", false);
    public final Setting<Integer> simulateTicks = this.num("SimulateTicks", 0, 0, 100);
    public final Setting<Integer> steps = this.num("Steps", 0, 0, 100);
    public final Setting<Boolean> sound = this.bool("Sound", false);
    public final Setting<Boolean> faceplace = this.bool("Faceplace", true);
    public final Setting<Double> faceplaceHealth = this.num("FaceplaceHealth", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(36.0), 0.1);
    public final Setting<Double> armor = this.num("Armor", Double.valueOf(7.5), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Boolean> idle = this.bool("Idle", false);
    public final Setting<Boolean> collide = this.bool("Collide", false);
    public final Setting<Boolean> prediction = this.bool("Prediction", false);
    public final Setting<Integer> placeTicks = this.num("PredictionPlace", 2, 0, 7);
    public final Setting<Integer> breakTicks = this.num("PredictionBreak", 0, 0, 7);
    public final Setting<Boolean> self = this.bool("PredictionSelf", false);
    public final Setting<Boolean> extend = this.bool("Extend", false);
    public final Setting<Boolean> dynamic = this.bool("Dynamic", false);
    public final Setting<Long> max = this.num("Max", Long.valueOf(500L), Long.valueOf(50L), Long.valueOf(3000L), 1L);
    public final Setting<Integer> packets = this.num("Packets", 1, 1, 40);
    public final Setting<Integer> offset = this.num("Offset", 0, 0, 20);
    public final Setting<Boolean> targetInvisibles = this.bool("Invisibles", true);
    public final Setting<Boolean> targetPlayers = this.bool("Players", true);
    public final Setting<Boolean> targetHostiles = this.bool("Hostiles", false);
    public final Setting<Boolean> targetAnimals = this.bool("Animals", false);
    public final Setting<Boolean> targetNeutral = this.bool("Neutral", false);
    public final Setting<Double> mineProgress = this.num("MineProgress", Double.valueOf(90.0), Double.valueOf(0.0), Double.valueOf(100.0), 1.0);
    public final Setting<Boolean> ignoreDrops = this.bool("IgnoreDrops", true);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> boxColor = this.color("RenderBox", 255, 255, 255, 100);
    public final Setting<Color> lineColor = this.color("RenderLine", 255, 255, 255, 255);
    public final Setting<Float> width = this.num("RenderWidth", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(2.0f), Float.valueOf(0.01f));
    public final Setting<Boolean> fade = this.bool("Fade", false);
    public final Setting<Boolean> fadeAll = this.bool("FadeAll", false);
    public final Setting<Long> fadeTime = this.num("FadeTime", Long.valueOf(250L), Long.valueOf(0L), Long.valueOf(1000L), 1L);
    public final Setting<Boolean> damage = this.bool("Damage", true);
    public final Setting<Color> damageColor = this.color("DamageColor", Color.WHITE);
    public final Setting<Boolean> font = this.bool("Font", false);
    public final Setting<Float> scale = this.num("Scale", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(3.0f), Float.valueOf(0.1f));
    private final Timer placeTimer = new Timer();
    private final Timer breakTimer = new Timer();
    private final Timer replaceTimer = new Timer();
    private final Timer baseTimer = new Timer();
    private final Timer calculationTimer = new Timer();
    private final Timer renderTimer = new Timer();
    private final DecimalFormat decimal = new DecimalFormat("0.0");
    private final Set<Integer> hiddenCrystals = new HashSet<Integer>();
    private final Set<Integer> attackedCrystals = new HashSet<Integer>();
    private final Map<Integer, Long> attackedAt = new HashMap<Integer, Long>();
    private final Map<Integer, Long> setDeadAt = new HashMap<Integer, Long>();
    private final Map<Integer, Long> entityAttackAt = new HashMap<Integer, Long>();
    private int highestEntityId;
    private final List<SimulatedCrystal> simulatedCrystals = new ArrayList<SimulatedCrystal>();
    private static final List<class_2338> EARTH_OFFSETS;
    private boolean firstTick = true;
    private Candidate bestPosition;
    private Candidate bestFaceplace;
    private Candidate blockedPosition;
    private Candidate blockedFaceplace;
    private class_1511 breakCrystal;
    private class_1309 currentTarget;
    private float currentDamage;
    private float currentSelfDamage;
    private class_2338 basePosition;
    private boolean firstBase = true;
    private class_243 renderPosition;
    private class_243 renderPositionCurrent;
    private double renderAlpha;
    private boolean rotationPending;
    private boolean attackedThisTick;

    public AutoCrystalModule() {
        super("AutoCrystal", "Forever & EarthHack hybrid high-performance AutoCrystal.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    private void configureVisibility() {
        Setting[] main;
        for (Setting setting : main = new Setting[]{this.rotateMode, this.relaxedRotation, this.feetLevelPriority, this.ignoreY, this.ignoreYValue, this.terrain, this.calculation, this.evaluation, this.minDamage, this.maxSelfDamage, this.balance, this.factor, this.suicide, this.placeAttempts, this.placeType, this.placeRange, this.placeWallRange, this.placeDelay, this.placeMultipoint, this.placeSwing, this.breakAttempts, this.breakType, this.breakRange, this.breakWallRange, this.breakDelay, this.breakMultipoint, this.breakSwing, this.setDead, this.setDeadTime, this.setDeadType, this.attackDelay, this.stuck, this.replace, this.friendProtect, this.friendProtectDamage, this.antiWeaknessMode, this.ticksExisted, this.inhibit, this.addons, this.outplace, this.outplaceDamage, this.outplaceFriends, this.items, this.itemsQuantity, this.itemsRange, this.deflector, this.deflectorDamage, this.deflectorReduction, this.multiTask, this.macePause, this.pushPause, this.pushPauseHealth, this.regearPause, this.switchMode, this.itemSpoof, this.spoofOnlyWorking, this.simulate, this.simulateTicks, this.steps, this.sound, this.faceplace, this.faceplaceHealth, this.armor, this.idle, this.collide, this.basePlace, this.basePlaceRange, this.baseDelay, this.baseMin, this.baseMax, this.overrideMax, this.baseBalance, this.onlyBelow, this.detectMining, this.prediction, this.placeTicks, this.breakTicks, this.self, this.extend, this.dynamic, this.max, this.packets, this.offset, this.targetInvisibles, this.targetPlayers, this.targetHostiles, this.targetAnimals, this.targetNeutral, this.mineProgress, this.ignoreDrops}) {
            setting.setVisibility(v -> this.page.getValue() != Page.RENDER);
        }
        this.rotateMode.setVisibility(v -> this.page.getValue() == Page.INTERACTION);
        this.relaxedRotation.setVisibility(v -> this.page.getValue() == Page.INTERACTION);
        this.feetLevelPriority.setVisibility(v -> this.page.getValue() == Page.INTERACTION);
        this.ignoreY.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.ignoreYValue.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS && this.ignoreY.getValue() != false);
        this.terrain.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.calculation.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.evaluation.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.minDamage.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.maxSelfDamage.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        this.balance.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS && this.calculation.getValue() == CalculationMode.BALANCE);
        this.factor.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS && this.calculation.getValue() == CalculationMode.BALANCE);
        this.suicide.setVisibility(v -> this.page.getValue() == Page.CALCULATIONS);
        for (Setting setting : new Setting[]{this.placeAttempts, this.placeType, this.placeRange, this.placeWallRange, this.placeDelay, this.placeMultipoint, this.placeSwing, this.breakAttempts, this.breakType, this.breakRange, this.breakWallRange, this.breakDelay, this.breakMultipoint, this.breakSwing}) {
            setting.setVisibility(v -> this.page.getValue() == Page.MAIN);
        }
        for (Setting setting : new Setting[]{this.setDead, this.setDeadTime, this.setDeadType, this.attackDelay, this.stuck, this.replace, this.friendProtect, this.friendProtectDamage, this.antiWeaknessMode, this.ticksExisted, this.inhibit, this.addons, this.outplace, this.outplaceDamage, this.outplaceFriends, this.items, this.itemsQuantity, this.itemsRange, this.deflector, this.deflectorDamage, this.deflectorReduction, this.multiTask, this.macePause, this.pushPause, this.pushPauseHealth, this.regearPause, this.switchMode, this.itemSpoof, this.spoofOnlyWorking, this.simulate, this.simulateTicks, this.steps, this.sound, this.targetInvisibles, this.targetPlayers, this.targetHostiles, this.targetAnimals, this.targetNeutral, this.mineProgress, this.ignoreDrops}) {
            setting.setVisibility(v -> this.page.getValue() == Page.MAIN);
        }
        this.itemSpoof.setVisibility(v -> this.page.getValue() == Page.MAIN);
        this.spoofOnlyWorking.setVisibility(v -> this.page.getValue() == Page.MAIN && this.itemSpoof.getValue() != ItemSpoof.OFF);
        for (Setting setting : new Setting[]{this.faceplace, this.faceplaceHealth, this.armor, this.idle, this.collide, this.basePlace, this.basePlaceRange, this.baseDelay, this.baseMin, this.baseMax, this.overrideMax, this.baseBalance, this.onlyBelow, this.detectMining}) {
            setting.setVisibility(v -> this.page.getValue() == Page.BASE);
        }
        for (Setting setting : new Setting[]{this.prediction, this.placeTicks, this.breakTicks, this.self, this.extend, this.dynamic, this.max, this.packets, this.offset}) {
            setting.setVisibility(v -> this.page.getValue() == Page.PREDICTION);
        }
        this.render.setVisibility(v -> this.page.getValue() == Page.RENDER);
        for (Setting setting : new Setting[]{this.boxColor, this.lineColor, this.width, this.fade, this.fadeAll, this.fadeTime, this.damage, this.damageColor, this.font, this.scale}) {
            setting.setVisibility(v -> this.page.getValue() == Page.RENDER);
        }
        this.basePlaceRange.setParent(this.basePlace);
        this.baseDelay.setParent(this.basePlace);
        this.baseMin.setParent(this.basePlace);
        this.baseMax.setParent(this.basePlace);
        this.overrideMax.setParent(this.basePlace);
        this.baseBalance.setParent(this.basePlace);
        this.onlyBelow.setParent(this.basePlace);
        this.detectMining.setParent(this.basePlace);
        this.pushPauseHealth.setParent(this.pushPause);
        this.placeWallRange.setParent(this.placeRange);
        this.breakWallRange.setParent(this.breakRange);
        this.ignoreYValue.setParent(this.ignoreY);
        this.factor.setParent(this.calculation);
        this.balance.setParent(this.calculation);
        this.setDeadTime.setParent(this.setDead);
        this.setDeadType.setParent(this.setDead);
        this.friendProtectDamage.setParent(this.friendProtect);
        this.outplaceDamage.setParent(this.outplace);
        this.outplaceFriends.setParent(this.outplace);
        this.itemsQuantity.setParent(this.items);
        this.itemsRange.setParent(this.items);
        this.deflectorDamage.setParent(this.deflector);
        this.deflectorReduction.setParent(this.deflector);
        this.simulateTicks.setParent(this.simulate);
        this.steps.setParent(this.simulate);
        this.sound.setParent(this.simulate);
        this.faceplaceHealth.setParent(this.faceplace);
        this.armor.setParent(this.faceplace);
        this.idle.setParent(this.faceplace);
        this.collide.setParent(this.faceplace);
        this.placeTicks.setParent(this.prediction);
        this.breakTicks.setParent(this.prediction);
        this.self.setParent(this.prediction);
        this.max.setParent(this.dynamic);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 600 : 0;
    }

    @Override
    public void onEnable() {
        this.resetState();
    }

    @Override
    public void onDisable() {
        this.resetState();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    public static class_1799 getSpoofItemStack() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return null;
        }
        ItemSpoof mode = AutoCrystalModule.INSTANCE.itemSpoof.getValue();
        if (mode == ItemSpoof.OFF) {
            return null;
        }
        if (AutoCrystalModule.mc.field_1724 != null && AutoCrystalModule.mc.field_1724.method_6115()) {
            return null;
        }
        if (AutoCrystalModule.INSTANCE.spoofOnlyWorking.getValue().booleanValue() && !INSTANCE.hasSpoofTarget()) {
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

    private boolean hasSpoofTarget() {
        return this.currentTarget != null && (this.bestPosition != null || this.bestFaceplace != null || this.blockedPosition != null || this.blockedFaceplace != null || this.basePosition != null || this.breakCrystal != null);
    }

    private void resetState() {
        this.bestPosition = null;
        this.firstTick = true;
        this.bestFaceplace = null;
        this.blockedPosition = null;
        this.blockedFaceplace = null;
        this.breakCrystal = null;
        this.currentTarget = null;
        this.currentDamage = 0.0f;
        this.currentSelfDamage = 0.0f;
        this.basePosition = null;
        this.firstBase = true;
        this.renderPosition = null;
        this.renderPositionCurrent = null;
        this.renderAlpha = 0.0;
        this.rotationPending = false;
        this.attackedThisTick = false;
        this.hiddenCrystals.clear();
        this.attackedCrystals.clear();
        this.attackedAt.clear();
        this.setDeadAt.clear();
        this.entityAttackAt.clear();
        this.highestEntityId = 0;
        this.simulatedCrystals.clear();
        this.placeTimer.reset();
        this.breakTimer.reset();
        this.replaceTimer.setMs(0L);
        this.baseTimer.reset();
        this.calculationTimer.reset();
        this.renderTimer.reset();
    }

    private void addSimulatedCrystal(class_2338 basePos) {
        if (basePos == null || !this.simulate.getValue().booleanValue() || this.simulateTicks.getValue() <= 0) {
            return;
        }
        this.simulatedCrystals.removeIf(crystal -> crystal.base().equals((Object)basePos));
        this.simulatedCrystals.add(new SimulatedCrystal(basePos.method_10062(), 0));
    }

    private void tickSimulatedCrystals() {
        if (!this.simulate.getValue().booleanValue()) {
            this.simulatedCrystals.clear();
            return;
        }
        for (int i = this.simulatedCrystals.size() - 1; i >= 0; --i) {
            SimulatedCrystal crystal = this.simulatedCrystals.get(i);
            if (this.sound.getValue().booleanValue() && AutoCrystalModule.mc.field_1687 != null) {
                class_243 position = AutoCrystalModule.explosion(crystal.base());
                AutoCrystalModule.mc.field_1687.method_8486(position.field_1352, position.field_1351, position.field_1350, AutoCrystalModule.mc.field_1724 != null && AutoCrystalModule.mc.field_1724.field_6012 % 15 == 0 ? class_3417.field_14840 : class_3417.field_14625, class_3419.field_15248, 1.0f, (AutoCrystalModule.mc.field_1687.field_9229.method_43057() - AutoCrystalModule.mc.field_1687.field_9229.method_43057()) * 0.2f + 1.0f, false);
                AutoCrystalModule.mc.field_1687.method_8486(position.field_1352, position.field_1351, position.field_1350, (class_3414)class_3417.field_15152.comp_349(), class_3419.field_15245, 4.0f, (1.0f + (AutoCrystalModule.mc.field_1687.field_9229.method_43057() - AutoCrystalModule.mc.field_1687.field_9229.method_43057()) * 0.2f) * 0.7f, false);
            }
            if (crystal.age() + 1 >= this.simulateTicks.getValue()) {
                this.simulatedCrystals.remove(i);
                continue;
            }
            this.simulatedCrystals.set(i, new SimulatedCrystal(crystal.base(), crystal.age() + 1));
        }
    }

    @Override
    public String getDisplayInfo() {
        return this.currentTarget == null || this.currentDamage <= 0.0f ? null : this.decimal.format(this.currentDamage);
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        long interval;
        if (AutoCrystalModule.nullCheck()) {
            return;
        }
        if (this.shouldPause()) {
            this.clearCombatState();
            return;
        }
        this.attackedThisTick = false;
        this.updateHighestEntityId();
        this.tickSimulatedCrystals();
        this.processSetDead();
        this.expireAttackedCrystals();
        this.attackedCrystals.removeIf(id -> AutoCrystalModule.mc.field_1687.method_8469(id.intValue()) == null);
        long l = interval = this.placeTimer.passedMs(100L) && this.breakTimer.passedMs(100L) ? 50L : 100L;
        if (this.firstTick || this.calculationTimer.passedMs(interval)) {
            this.calculationTimer.reset();
            this.calculate();
            this.firstTick = false;
        }
        this.interact();
    }

    @Subscribe
    public void onEntitySpawn(EntitySpawnedEvent event) {
        class_1297 class_12972;
        if (event.getEntity() != null) {
            this.entityAttackAt.putIfAbsent(event.getEntity().method_5628(), 0L);
            this.highestEntityId = Math.max(this.highestEntityId, event.getEntity().method_5628());
        }
        if (AutoCrystalModule.nullCheck() || this.shouldPause() || !((class_12972 = event.getEntity()) instanceof class_1511)) {
            return;
        }
        class_1511 crystal = (class_1511)class_12972;
        if (this.breakTimer.passedMs(this.breakDelay.getValue()) && this.crystalAgeAllowed(crystal) && this.canBreak(crystal) && this.worthBreaking(crystal)) {
            this.executeWithRotation(this.breakAim(crystal, null), () -> this.breakCrystal(crystal));
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        class_2824 packet;
        block8: {
            block7: {
                class_2596<?> class_25962;
                if (AutoCrystalModule.nullCheck() || !((class_25962 = event.getPacket()) instanceof class_2824)) break block7;
                packet = (class_2824)class_25962;
                if (packet.field_12871.method_34211() == class_2824.class_5907.field_29172) break block8;
            }
            return;
        }
        int entityId = packet.field_12870;
        class_1297 entity = AutoCrystalModule.mc.field_1687.method_8469(entityId);
        if (!(entity instanceof class_1511)) {
            return;
        }
        if (this.ticksExisted.getValue() > 0 && entity.field_6012 < this.ticksExisted.getValue()) {
            event.cancel();
            return;
        }
        if (!this.inhibit.getValue().booleanValue()) {
            return;
        }
        if (!this.attackedCrystals.add(entityId)) {
            this.attackedCrystals.remove(entityId);
            event.cancel();
        }
    }

    @Subscribe
    public void onEntityRemove(RemoveEntityEvent event) {
        class_1297 entity = event.getEntity();
        if (entity == null) {
            return;
        }
        int id = entity.method_5628();
        this.attackedCrystals.remove(id);
        this.attackedAt.remove(id);
        this.setDeadAt.remove(id);
        this.hiddenCrystals.remove(id);
        this.entityAttackAt.remove(id);
    }

    private boolean worthBreaking(class_1511 crystal) {
        return this.evaluateBreakCrystal(crystal, this.targets()).accepted();
    }

    private BreakDecision evaluateBreakCrystal(class_1511 crystal, List<class_1309> targets) {
        return this.evaluateBreakCrystal(crystal, targets, 0.0f, false);
    }

    private BreakDecision evaluateBreakCrystal(class_1511 crystal, List<class_1309> targets, float currentBest, boolean currentBestKills) {
        if (crystal == null || this.entityAgeMs((class_1297)crystal) < this.attackDelay.getValue()) {
            return BreakDecision.REJECTED;
        }
        Prediction selfPrediction = this.predict((class_1309)AutoCrystalModule.mc.field_1724, this.prediction.getValue() != false && this.self.getValue() != false ? this.breakTicks.getValue() : 0);
        float selfDamage = this.damage(selfPrediction, crystal.method_73189(), null);
        if (!this.suicide.getValue().booleanValue() && selfDamage >= this.health((class_1309)AutoCrystalModule.mc.field_1724)) {
            return BreakDecision.REJECTED;
        }
        float best = currentBest;
        class_1309 bestTarget = null;
        boolean killing = currentBestKills;
        boolean accepted = false;
        for (class_1309 target : targets) {
            boolean kill;
            if (this.isFriend(target) || target.method_5707(crystal.method_73189()) > 144.0) continue;
            float dealt = this.damage(this.predict(target, this.prediction.getValue() != false ? this.breakTicks.getValue() : 0), crystal.method_73189(), null);
            boolean bl = kill = dealt >= this.health(target);
            if (dealt <= best || !kill && dealt < 0.5f || killing && !kill) continue;
            best = dealt;
            bestTarget = target;
            killing = kill;
            accepted = true;
        }
        Auxiliary auxiliary = this.bestAuxiliary(crystal.method_73189(), targets);
        if (auxiliary != null && auxiliary.damage() > best) {
            best = auxiliary.damage();
            bestTarget = auxiliary.owner();
            killing = true;
            accepted = true;
        }
        return accepted ? new BreakDecision(true, bestTarget, best, selfDamage, killing) : BreakDecision.REJECTED;
    }

    private void calculate() {
        this.calculate(true);
    }

    private void calculate(boolean allowBreakSelection) {
        Candidate selected;
        this.bestPosition = null;
        this.bestFaceplace = null;
        this.blockedPosition = null;
        this.blockedFaceplace = null;
        this.breakCrystal = null;
        this.currentTarget = null;
        this.currentDamage = 0.0f;
        this.currentSelfDamage = 0.0f;
        this.basePosition = null;
        List<class_1309> targets = this.targets();
        Prediction selfPrediction = this.predict((class_1309)AutoCrystalModule.mc.field_1724, this.prediction.getValue() != false && this.self.getValue() != false ? this.placeTicks.getValue() : 0);
        if (targets.isEmpty()) {
            return;
        }
        if (allowBreakSelection && !this.attackedThisTick) {
            this.selectBreak(targets, selfPrediction);
        }
        if (this.breakCrystal != null && !this.attackedThisTick) {
            return;
        }
        if (!this.placeTimer.passedMs(this.placeDelay.getValue())) {
            return;
        }
        ArrayList<Candidate> candidates = new ArrayList<Candidate>(EARTH_OFFSETS.size());
        class_2338 origin = class_2338.method_49637((double)AutoCrystalModule.mc.field_1724.method_23317(), (double)AutoCrystalModule.mc.field_1724.method_23320(), (double)AutoCrystalModule.mc.field_1724.method_23321());
        double maxY = targets.stream().mapToDouble(player -> player.method_23318() + 1.0).max().orElse(0.0);
        for (class_2338 offset : EARTH_OFFSETS) {
            Candidate candidate2;
            class_2338 basePos = origin.method_10081((class_2382)offset);
            if ((double)offset.method_10264() + AutoCrystalModule.mc.field_1724.method_23320() > maxY || (candidate2 = this.evaluate(basePos, targets, selfPrediction, false)) == null) continue;
            candidates.add(candidate2);
        }
        double highestSelf = candidates.stream().mapToDouble(Candidate::selfDamage).max().orElse(0.0);
        double highestFriend = this.outplaceFriends.getValue() != false ? candidates.stream().mapToDouble(candidate -> this.friendDamage(candidate.base())).max().orElse(0.0) : 0.0;
        boolean outplacing = this.outplace.getValue() != false && (highestSelf > (double)this.outplaceDamage.getValue().floatValue() || this.outplaceFriends.getValue() != false && highestFriend > (double)this.friendProtectDamage.getValue().floatValue());
        Candidate best = null;
        Candidate face = null;
        Candidate blocked = null;
        Candidate blockedFace = null;
        for (Candidate candidate3 : candidates) {
            if (candidate3.blockedByCrystal() != null && !this.attackedThisTick) {
                if (candidate3.killing() || (double)candidate3.damage() >= this.minDamage.getValue()) {
                    if (!this.better(candidate3, blocked)) continue;
                    blocked = candidate3;
                    continue;
                }
                if (!this.faceplace.getValue().booleanValue() || !this.better(candidate3, blockedFace)) continue;
                blockedFace = candidate3;
                continue;
            }
            if (candidate3.killing() || (double)candidate3.damage() >= this.minDamage.getValue()) {
                if (!this.better(candidate3, best)) continue;
                best = candidate3;
                continue;
            }
            if (!this.faceplace.getValue().booleanValue() || !this.better(candidate3, face)) continue;
            face = candidate3;
        }
        if (face != null && !this.shouldFaceplace(face, outplacing)) {
            face = null;
        }
        if (blockedFace != null && !this.shouldFaceplace(blockedFace, outplacing)) {
            blockedFace = null;
        }
        this.bestPosition = best;
        this.bestFaceplace = face;
        this.blockedPosition = blocked;
        this.blockedFaceplace = blockedFace;
        Candidate candidate4 = selected = best != null ? best : face;
        if (selected == null && blocked != null && !this.attackedThisTick) {
            selected = blocked;
        }
        if (selected == null && blockedFace != null && !this.attackedThisTick) {
            selected = blockedFace;
        }
        if (selected != null) {
            this.currentTarget = selected.target();
            this.currentDamage = selected.damage();
            this.currentSelfDamage = selected.selfDamage();
            this.renderPosition = AutoCrystalModule.renderOrigin(selected.base());
            this.renderTimer.reset();
        }
        if (this.basePlace.getValue().booleanValue() && this.hasObsidian() && (selected == null || (double)this.currentDamage <= this.overrideMax.getValue()) && (this.firstBase || this.baseTimer.passedMs(this.baseDelay.getValue()))) {
            float bestBaseDamage = this.currentDamage;
            class_2338 bestBasePos = null;
            class_1309 bestBaseTarget = null;
            float bestBaseSelfDamage = 0.0f;
            for (class_2338 pos : this.sphere(this.basePlaceRange.getValue())) {
                class_243 explosionPos;
                float selfDmg;
                class_243 aim;
                class_2338 supportPos = pos.method_10074();
                if (!this.canPlaceBase(supportPos) || !this.canTouch(supportPos, this.basePlaceRange.getValue()) || this.detectMining.getValue().booleanValue() && this.isMiningTarget(supportPos) || (aim = this.placementAim(supportPos)) == null || this.blockedByWall(aim, this.placeWallRange.getValue()) || (double)(selfDmg = this.damage(selfPrediction, explosionPos = AutoCrystalModule.explosion(supportPos), supportPos)) > this.baseMax.getValue() || !this.suicide.getValue().booleanValue() && selfDmg >= this.health((class_1309)AutoCrystalModule.mc.field_1724)) continue;
                for (class_1309 target : targets) {
                    if (this.isFriend(target) || this.onlyBelow.getValue().booleanValue() && (double)pos.method_10264() - 0.5 > target.method_23318() || target.method_5707(explosionPos) > 144.0) continue;
                    int n = this.prediction.getValue() != false ? this.placeTicks.getValue() : 0;
                    Prediction predicted = this.predict(target, n);
                    float dealt = this.damage(predicted, explosionPos, supportPos);
                    if (!(dealt > bestBaseDamage) || !((double)dealt >= this.baseMin.getValue()) || this.baseBalance.getValue().booleanValue() && !(dealt >= selfDmg) || !(dealt >= this.health(target)) && !((double)dealt >= this.baseMin.getValue())) continue;
                    bestBaseDamage = dealt;
                    bestBasePos = supportPos;
                    bestBaseTarget = target;
                    bestBaseSelfDamage = selfDmg;
                }
            }
            if (bestBasePos != null && bestBaseDamage > this.currentDamage) {
                this.basePosition = bestBasePos;
                this.bestPosition = null;
                this.bestFaceplace = null;
                this.currentTarget = bestBaseTarget;
                this.currentDamage = bestBaseDamage;
                this.currentSelfDamage = bestBaseSelfDamage;
                this.renderPosition = AutoCrystalModule.renderOrigin(bestBasePos);
                this.renderTimer.reset();
            }
        }
    }

    private Candidate evaluate(class_2338 basePos, List<class_1309> targets, Prediction selfPrediction, boolean allowSupport) {
        EarthValidity validity = this.validatePosition(basePos, allowSupport);
        if (validity == null) {
            return null;
        }
        class_1511 blockingCrystal = validity.blockedCrystal();
        class_243 explosion = AutoCrystalModule.explosion(basePos);
        float selfDamage = this.damage(selfPrediction, explosion, (class_2338)(validity.supportNeeded() ? basePos : null), validity.virtualBlocks());
        if (!this.suicide.getValue().booleanValue() && selfDamage >= this.health((class_1309)AutoCrystalModule.mc.field_1724)) {
            return null;
        }
        if (this.friendProtect.getValue().booleanValue()) {
            Set<class_2338> set = validity.supportNeeded() ? validity.virtualBlocks() : Set.of();
            if (this.friendDamage(basePos, set) > this.friendProtectDamage.getValue().floatValue()) {
                return null;
            }
        }
        class_1309 target = null;
        float targetDamage = 0.0f;
        boolean killing = false;
        boolean reason = false;
        boolean collides = false;
        boolean enemyReaches = false;
        for (class_1309 player : targets) {
            if (this.isFriend(player) || player.method_5707(explosion) > 144.0) continue;
            Prediction predicted = this.predict(player, this.prediction.getValue() != false ? this.placeTicks.getValue() : 0);
            float dealt = this.damage(predicted, explosion, (class_2338)(validity.supportNeeded() ? basePos : null), validity.virtualBlocks());
            if (this.ignoreY.getValue().booleanValue() && player.method_23318() >= this.ignoreYValue.getValue() || !(dealt > targetDamage)) continue;
            targetDamage = dealt;
            target = player;
            boolean bl = killing = dealt >= this.health(player);
            if (player instanceof class_1657) {
                reason = (double)this.health(player) <= this.faceplaceHealth.getValue() || this.lowArmor(player);
                collides = this.collide.getValue() != false && this.collidesNext((class_1657)player, basePos);
                enemyReaches = player.method_33571().method_1022(class_243.method_24953((class_2382)basePos)) < this.placeRange.getValue();
                continue;
            }
            reason = false;
            collides = false;
            enemyReaches = false;
        }
        Auxiliary auxiliary = this.bestAuxiliary(AutoCrystalModule.explosion(basePos), targets);
        if (auxiliary != null && auxiliary.damage() > targetDamage) {
            targetDamage = auxiliary.damage();
            target = auxiliary.owner();
            killing = true;
            reason = false;
        }
        if (target == null || targetDamage < 1.0f) {
            return null;
        }
        if (!this.passesCalculation(targetDamage, selfDamage)) {
            return null;
        }
        boolean faceplaceSpam = this.collide.getValue() != false && (collides || AutoCrystalModule.crystalBox(basePos).method_994(target.method_5829()));
        return new Candidate(basePos.method_10062(), target, targetDamage, selfDamage, killing, reason, collides, faceplaceSpam, enemyReaches, blockingCrystal, validity.supportNeeded());
    }

    private boolean shouldFaceplace(Candidate candidate, boolean outplacing) {
        boolean outplaceReason = outplacing && candidate.enemyReaches();
        boolean collisionReason = candidate.faceplaceSpam();
        if (!(this.placeTimer.passedMs(500L) || collisionReason || outplaceReason)) {
            return false;
        }
        if (candidate.faceplaceReason()) {
            return true;
        }
        if (!outplaceReason) {
            return candidate.damage() > 1.0f && (this.idle.getValue() != false || collisionReason);
        }
        return candidate.selfDamage() <= 1.0f;
    }

    private void selectBreak(List<class_1309> targets, Prediction selfPrediction) {
        if (!this.breakTimer.passedMs(this.breakDelay.getValue())) {
            return;
        }
        class_1511 selectedCrystal = null;
        BreakDecision selected = BreakDecision.REJECTED;
        class_238 area = AutoCrystalModule.mc.field_1724.method_5829().method_1014(6.0);
        float bestDamage = 0.0f;
        boolean bestKills = false;
        for (class_1511 crystal : AutoCrystalModule.mc.field_1687.method_8390(class_1511.class, area, class_1297::method_5805)) {
            BreakDecision decision;
            if (!this.canBreak(crystal) || !this.crystalAgeAllowed(crystal) || !(decision = this.evaluateBreakCrystal(crystal, targets, bestDamage, bestKills)).accepted()) continue;
            selectedCrystal = crystal;
            selected = decision;
            bestDamage = decision.damage();
            bestKills = decision.killing();
        }
        this.breakCrystal = selectedCrystal;
        if (selectedCrystal != null) {
            this.currentTarget = selected.target();
            this.currentDamage = selected.damage();
            this.currentSelfDamage = selected.selfDamage();
        }
    }

    private boolean crystalAgeAllowed(class_1511 crystal) {
        return crystal != null && (this.ticksExisted.getValue() <= 0 || crystal.field_6012 >= this.ticksExisted.getValue());
    }

    private boolean better(Candidate candidate, Candidate current) {
        boolean currentAtFeet;
        boolean candidateAtFeet;
        if (current == null) {
            return true;
        }
        if (!candidate.supportNeeded() && current.supportNeeded()) {
            return true;
        }
        if (candidate.supportNeeded() && !current.supportNeeded()) {
            return false;
        }
        if (candidate.supportNeeded() == current.supportNeeded() && candidate.blockedByCrystal() == null != (current.blockedByCrystal() == null)) {
            return candidate.blockedByCrystal() == null;
        }
        if (this.feetLevelPriority.getValue().booleanValue() && (candidateAtFeet = this.sameFeetLevel(candidate)) != (currentAtFeet = this.sameFeetLevel(current))) {
            return candidateAtFeet;
        }
        if (this.evaluation.getValue() == EvaluationMode.RATIO) {
            return this.ratio(candidate.damage(), candidate.selfDamage()) > this.ratio(current.damage(), current.selfDamage());
        }
        return candidate.damage() > current.damage();
    }

    private boolean sameFeetLevel(Candidate candidate) {
        return candidate != null && candidate.target() != null && candidate.base() != null && candidate.base().method_10264() + 1 == (int)Math.floor(candidate.target().method_23318());
    }

    private boolean passesCalculation(float dealt, float selfDamage) {
        if (this.calculation.getValue() == CalculationMode.BALANCE) {
            return this.ratio(dealt, selfDamage) > this.factor.getValue().floatValue();
        }
        return (double)selfDamage <= this.maxSelfDamage.getValue();
    }

    private float ratio(float dealt, float selfDamage) {
        float safeSelf = Math.max(selfDamage, 0.1f);
        float b = this.balance.getValue().floatValue();
        return dealt * b / (safeSelf * (1.0f / b));
    }

    private void interact() {
        if (this.rotationPending) {
            return;
        }
        if (this.basePosition != null && (this.firstBase || this.baseTimer.passedMs(this.baseDelay.getValue()))) {
            class_243 aim;
            class_2338 base = this.basePosition.method_10062();
            class_2350 side = InteractionUtil.getPlaceSide(base, this.basePlaceRange.getValue());
            class_243 class_2432 = aim = side == null ? null : InteractionUtil.getPlaceHitVec(base, side);
            if (aim != null) {
                this.executeWithRotation(aim, () -> this.placeBase(base));
                return;
            }
        }
        if (this.breakCrystal != null && this.breakCrystal.method_5805() && this.breakTimer.passedMs(this.breakDelay.getValue())) {
            class_1511 crystal = this.breakCrystal;
            this.executeWithRotation(this.breakAim(crystal, null), () -> {
                this.breakCrystal(crystal);
                if (!this.attackedThisTick) {
                    return;
                }
                if (!this.replacePassed()) {
                    return;
                }
                this.calculate(false);
                this.interactPlacement();
            });
            return;
        }
        this.interactPlacement();
    }

    private void interactPlacement() {
        Candidate selected;
        if (!this.placeTimer.passedMs(this.placeDelay.getValue()) || !this.replacePassed()) {
            return;
        }
        Candidate candidate = selected = this.bestPosition != null ? this.bestPosition : this.bestFaceplace;
        if (selected == null) {
            return;
        }
        class_2338 basePos = selected.base().method_10062();
        class_243 aim = this.placementAim(basePos);
        if (aim != null) {
            this.executeWithRotation(aim, () -> this.placeCrystal(basePos));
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

    private void placeCrystal(class_2338 basePos) {
        if (!this.isCrystalBase(AutoCrystalModule.mc.field_1687.method_8320(basePos)) || !this.isAirLike(basePos.method_10084()) || this.oldVersion() && !this.isAirLike(basePos.method_10086(2))) {
            return;
        }
        class_1511 existing = this.findBlockingCrystal(basePos);
        if (existing != null && existing.method_5805() && !this.isRecentlyAttacked(existing)) {
            return;
        }
        class_3965 hit = new class_3965(new class_243((double)basePos.method_10263() + 0.5, (double)basePos.method_10264(), (double)basePos.method_10260() + 0.5), class_2350.field_11033, basePos, false);
        this.withItem(class_1802.field_8301, hand -> {
            for (int i = 0; i < this.placeAttempts.getValue(); ++i) {
                class_1269 result = AutoCrystalModule.mc.field_1761.method_2896(AutoCrystalModule.mc.field_1724, hand, hit);
                this.swing((class_1268)hand, this.placeSwing.getValue(), result);
            }
            if (this.simulate.getValue().booleanValue()) {
                this.addSimulatedCrystal(basePos);
            }
            this.runExtendPrediction();
            this.placeTimer.reset();
            this.renderPosition = AutoCrystalModule.renderOrigin(basePos);
            this.renderTimer.reset();
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void placeBase(class_2338 pos) {
        if (!this.canPlaceBase(pos)) {
            return;
        }
        if (this.detectMining.getValue().booleanValue() && this.isMiningTarget(pos)) {
            return;
        }
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.basePlaceRange.getValue());
        if (side == null || OyVey.switchManager == null) {
            return;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8281) || stack.method_31574(class_1802.field_22421), this.resolveSwitchMode(), this);
        if (!lease.isUsable()) {
            return;
        }
        try {
            if (InteractionUtil.place(pos, false, class_1268.field_5808, true, side)) {
                this.firstBase = false;
                this.baseTimer.reset();
                this.basePosition = null;
            }
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private boolean canPlaceBase(class_2338 pos) {
        if (pos == null || !AutoCrystalModule.mc.field_1687.method_8320(pos).method_45474()) {
            return false;
        }
        if (InteractionUtil.getPlaceSide(pos, this.basePlaceRange.getValue()) == null) {
            return false;
        }
        for (class_1297 entity : AutoCrystalModule.mc.field_1687.method_8390(class_1297.class, new class_238(pos), class_1297::method_5805)) {
            if (entity instanceof class_1542) continue;
            return false;
        }
        return true;
    }

    private boolean isMiningTarget(class_2338 pos) {
        return SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled() && pos.equals((Object)SpeedMineModule.getBreakPos());
    }

    private boolean hasObsidian() {
        if (AutoCrystalModule.mc.field_1724.method_6079().method_31574(class_1802.field_8281) || AutoCrystalModule.mc.field_1724.method_6047().method_31574(class_1802.field_8281)) {
            return true;
        }
        int limit = this.resolveSwitchMode() == AntiCheatModule.SwitchMode.INVENTORY ? 36 : 9;
        for (int slot = 0; slot < limit; ++slot) {
            if (!AutoCrystalModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8281)) continue;
            return true;
        }
        return false;
    }

    private List<class_2338> sphere(double range) {
        class_243 eye = AutoCrystalModule.mc.field_1724.method_33571();
        int radius = (int)Math.ceil(range);
        class_2338 center = class_2338.method_49638((class_2374)eye);
        ArrayList<class_2338> positions = new ArrayList<class_2338>();
        double rangeSqr = range * range;
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    class_2338 pos = center.method_10069(x, y, z);
                    if (!(class_243.method_24953((class_2382)pos).method_1025(eye) <= rangeSqr)) continue;
                    positions.add(pos);
                }
            }
        }
        return positions;
    }

    private void breakCrystal(class_1511 crystal) {
        if (crystal == null || !crystal.method_5805() || !this.canBreak(crystal)) {
            return;
        }
        boolean[] performed = new boolean[]{false};
        Runnable attack = () -> {
            class_1268 crystalHand = AutoCrystalModule.mc.field_1724.method_6079().method_31574(class_1802.field_8301) ? class_1268.field_5810 : class_1268.field_5808;
            for (int i = 0; i < this.breakAttempts.getValue(); ++i) {
                AutoCrystalModule.mc.field_1761.method_2918((class_1657)AutoCrystalModule.mc.field_1724, (class_1297)crystal);
                this.swing(crystalHand, this.breakSwing.getValue(), null);
                performed[0] = true;
            }
        };
        if (AutoCrystalModule.mc.field_1724.method_6059(class_1294.field_5911) && this.antiWeaknessMode.getValue() != WeaknessMode.OFF) {
            this.withItems(stack -> stack.method_31573(class_3489.field_42611) || stack.method_31573(class_3489.field_42612), this.weaknessSwitchMode(), hand -> attack.run());
        } else {
            attack.run();
        }
        if (!performed[0]) {
            return;
        }
        this.breakTimer.reset();
        this.attackedThisTick = true;
        long attackTime = System.nanoTime() / 1000000L;
        this.attackedAt.put(crystal.method_5628(), attackTime);
        this.entityAttackAt.put(crystal.method_5628(), attackTime);
        this.replaceTimer.reset();
        if (this.setDead.getValue().booleanValue()) {
            this.setDeadAt.put(crystal.method_5628(), System.currentTimeMillis() + Math.max(0L, this.setDeadTime.getValue()));
        }
        this.breakCrystal = null;
    }

    private void runExtendPrediction() {
        if (!this.extend.getValue().booleanValue() || AutoCrystalModule.mc.field_1724 == null || AutoCrystalModule.mc.field_1687 == null || !this.isSafeForExtend()) {
            return;
        }
        if (this.dynamic.getValue().booleanValue()) {
            long elapsed;
            class_1309 class_13092;
            if (this.currentTarget == null || !((class_13092 = this.currentTarget) instanceof class_1657)) {
                return;
            }
            class_1657 player = (class_1657)class_13092;
            long pop = OyVey.popManager == null ? 0L : OyVey.popManager.getLastPopMillis(player);
            long l = elapsed = pop == 0L ? Long.MAX_VALUE : System.nanoTime() / 1000000L - pop;
            if (elapsed <= 50L || elapsed > 50L + this.max.getValue()) {
                return;
            }
        }
        class_1268 crystalHand = AutoCrystalModule.mc.field_1724.method_6079().method_31574(class_1802.field_8301) ? class_1268.field_5810 : class_1268.field_5808;
        for (int i = 0; i < this.packets.getValue(); ++i) {
            int entityId = this.highestEntityId + this.offset.getValue() + i;
            class_1297 entity = AutoCrystalModule.mc.field_1687.method_8469(entityId);
            if (entity != null && !(entity instanceof class_1511)) continue;
            AutoCrystalModule.mc.field_1724.field_3944.method_52787((class_2596)ServerboundInteractPacketFactory.createAttack(entityId, AutoCrystalModule.mc.field_1724.method_5715()));
            this.swing(crystalHand, this.breakSwing.getValue(), null);
        }
    }

    private boolean isSafeForExtend() {
        for (class_1657 player : AutoCrystalModule.mc.field_1687.method_18456()) {
            if (player == AutoCrystalModule.mc.field_1724 || !player.method_5805() || !this.isDangerous(player)) continue;
            return false;
        }
        return true;
    }

    private boolean isDangerous(class_1657 player) {
        class_1799 main = player.method_6047();
        return main.method_31574(class_1802.field_8102) || main.method_31574(class_1802.field_8287) || main.method_31573(class_3489.field_42614) || main.method_31573(class_3489.field_42615);
    }

    private void updateHighestEntityId() {
        if (AutoCrystalModule.mc.field_1687 == null) {
            return;
        }
        for (class_1297 entity : AutoCrystalModule.mc.field_1687.method_18112()) {
            this.highestEntityId = Math.max(this.highestEntityId, entity.method_5628());
        }
    }

    private void withItem(class_1792 item, Consumer<class_1268> action) {
        this.withItems(stack -> stack.method_31574(item), action);
    }

    private void withItems(Predicate<class_1799> matcher, Consumer<class_1268> action) {
        this.withItems(matcher, this.resolveSwitchMode(), action);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void withItems(Predicate<class_1799> matcher, AntiCheatModule.SwitchMode switchMode, Consumer<class_1268> action) {
        if (AutoCrystalModule.mc.field_1724 == null || matcher == null || action == null) {
            return;
        }
        if (matcher.test(AutoCrystalModule.mc.field_1724.method_6047())) {
            action.accept(class_1268.field_5808);
            return;
        }
        if (matcher.test(AutoCrystalModule.mc.field_1724.method_6079())) {
            action.accept(class_1268.field_5810);
            return;
        }
        if (OyVey.switchManager == null) {
            return;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(matcher, switchMode, this);
        if (!lease.isUsable()) {
            return;
        }
        try {
            action.accept(class_1268.field_5808);
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private AntiCheatModule.SwitchMode weaknessSwitchMode() {
        if (this.antiWeaknessMode.getValue() == WeaknessMode.NORMAL) {
            AntiCheatModule.SwitchMode configured = this.resolveSwitchMode();
            return configured == AntiCheatModule.SwitchMode.NONE ? AntiCheatModule.SwitchMode.NORMAL : configured;
        }
        AntiCheatModule.SwitchMode configured = this.resolveSwitchMode();
        return configured == AntiCheatModule.SwitchMode.NONE ? AntiCheatModule.SwitchMode.SILENT : configured;
    }

    private void swing(class_1268 hand, SwingMode mode, class_1269 result) {
        switch (mode.ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoCrystalModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoCrystalModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                AutoCrystalModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoCrystalModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private float damage(Prediction prediction, class_243 explosion, class_2338 assumedBase) {
        return this.damage(prediction, explosion, assumedBase, assumedBase == null ? Set.of() : Set.of(assumedBase));
    }

    private float damage(Prediction prediction, class_243 explosion, class_2338 assumedBase, Set<class_2338> virtualBlocks) {
        if (prediction == null || prediction.entity() == null) {
            return 0.0f;
        }
        if (this.ignoreY.getValue().booleanValue() && prediction.entity().method_23318() >= this.ignoreYValue.getValue()) {
            return 0.0f;
        }
        return AutoCrystalDamage.calculate((class_1937)AutoCrystalModule.mc.field_1687, prediction.entity(), prediction.box(), explosion, assumedBase, false, true, this.minedPositions(), this.terrain.getValue(), virtualBlocks == null ? Set.of() : virtualBlocks);
    }

    private Prediction predict(class_1309 player, int ticks) {
        if (player == null || !this.prediction.getValue().booleanValue() || ticks <= 0) {
            return new Prediction(player, player.method_5829());
        }
        if (!(player instanceof class_1657)) {
            return new Prediction(player, player.method_5829());
        }
        class_1657 predictedPlayer = (class_1657)player;
        int clamped = ticks >= 7 ? 7 : Math.max(0, ticks);
        class_238 box = CrystalPrediction.predict((class_1937)AutoCrystalModule.mc.field_1687, predictedPlayer, clamped, new CrystalPrediction.Settings(true, 1.0, 1.0, 1.0));
        return new Prediction(player, box);
    }

    private Set<class_2338> minedPositions() {
        if (this.addons.getValue() != AddonMode.MINING || SpeedMineModule.INSTANCE == null || !SpeedMineModule.INSTANCE.isEnabled() || SpeedMineModule.progress < this.mineProgress.getValue() / 100.0) {
            return Set.of();
        }
        HashSet<class_2338> positions = new HashSet<class_2338>();
        class_2338 breakPos = SpeedMineModule.INSTANCE.getCurrentPos();
        class_2338 doublePos = SpeedMineModule.INSTANCE.getDoublePos();
        if (breakPos != null) {
            positions.add(breakPos.method_10062());
        }
        if (doublePos != null) {
            positions.add(doublePos.method_10062());
        }
        return positions;
    }

    private Auxiliary bestAuxiliary(class_243 explosion, List<class_1309> targets) {
        class_1309 owner;
        List<class_1309> targetPool;
        Auxiliary best = null;
        List<class_1309> list = targetPool = targets == null || targets.isEmpty() ? this.targets() : targets;
        if (this.items.getValue().booleanValue()) {
            for (class_1542 item : AutoCrystalModule.mc.field_1687.method_8390(class_1542.class, new class_238(explosion, explosion).method_1014(this.itemsRange.getValue() + 1.0), class_1297::method_5805)) {
                float dealt2;
                class_1799 stack = item.method_6983();
                if (stack.method_7960() || !this.isExcludedItem(stack) && stack.method_7947() < this.itemsQuantity.getValue() || (owner = this.firstTarget(item.method_73189(), targetPool, this.itemsRange.getValue())) == null || !((dealt2 = this.auxiliaryDamage((class_1297)item, explosion)) > 5.0f) || best != null && !(dealt2 > best.damage())) continue;
                best = new Auxiliary(owner, dealt2);
            }
        }
        if (this.deflector.getValue().booleanValue()) {
            for (class_1297 entity : AutoCrystalModule.mc.field_1687.method_8390(class_1297.class, new class_238(explosion, explosion).method_1014(12.0), class_1297::method_5805)) {
                float dealt;
                class_6025 ownable;
                class_1309 dealt2;
                class_1665 arrow;
                if (!(entity instanceof class_1684) && !(entity instanceof class_1665) || entity instanceof class_1665 && (arrow = (class_1665)entity).method_65059() || !(entity instanceof class_6025) || !((dealt2 = (ownable = (class_6025)entity).method_35057()) instanceof class_1309) || (owner = dealt2) == AutoCrystalModule.mc.field_1724 || this.isFriend(owner) || !targetPool.contains(owner) || !((dealt = this.auxiliaryDamage(entity, explosion) / Math.max(1.0f, this.deflectorReduction.getValue().floatValue())) >= this.deflectorDamage.getValue().floatValue()) || best != null && !(dealt > best.damage())) continue;
                best = new Auxiliary(owner, dealt);
            }
        }
        return best;
    }

    private boolean isExcludedItem(class_1799 stack) {
        class_1747 blockItem;
        class_1792 class_17922;
        return stack.method_31574(class_1802.field_8288) || stack.method_7914() == 1 || (class_17922 = stack.method_7909()) instanceof class_1747 && (blockItem = (class_1747)class_17922).method_7711() instanceof class_2480;
    }

    private class_1309 firstTarget(class_243 position, List<class_1309> targets, double range) {
        double maxDistance = range * range;
        for (class_1309 player : targets) {
            if (this.isFriend(player) || !(player.method_33571().method_1025(position) <= maxDistance)) continue;
            return player;
        }
        return null;
    }

    private float auxiliaryDamage(class_1297 entity, class_243 explosion) {
        if (entity == null || explosion == null) {
            return 0.0f;
        }
        return AutoCrystalDamage.calculateEntity((class_1937)AutoCrystalModule.mc.field_1687, entity, explosion, this.minedPositions(), this.terrain.getValue());
    }

    private float friendDamage(class_2338 basePos) {
        return this.friendDamage(basePos, Set.of());
    }

    private float friendDamage(class_2338 basePos, Set<class_2338> virtualBlocks) {
        if (OyVey.friendManager == null) {
            return 0.0f;
        }
        float total = 0.0f;
        for (class_1657 player : AutoCrystalModule.mc.field_1687.method_18456()) {
            if (player == AutoCrystalModule.mc.field_1724 || !player.method_5805() || !this.isFriend((class_1309)player)) continue;
            Prediction predicted = this.predict((class_1309)player, this.prediction.getValue() != false ? this.placeTicks.getValue() : 0);
            total += this.damage(predicted, AutoCrystalModule.explosion(basePos), virtualBlocks.isEmpty() ? null : basePos, virtualBlocks);
        }
        return total;
    }

    private boolean lowArmor(class_1309 player) {
        if (this.armor.getValue() <= 0.0) {
            return false;
        }
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            double durability;
            class_1799 stack = player.method_6118(slot);
            if (stack.method_7960() || stack.method_7936() <= 0 || !((durability = (double)(stack.method_7936() - stack.method_7919()) * 100.0 / (double)stack.method_7936()) < this.armor.getValue())) continue;
            return true;
        }
        return false;
    }

    private boolean collidesNext(class_1657 player, class_2338 basePos) {
        if (!AntiCheatModule.predictionEnabled() || player == null || basePos == null) {
            return false;
        }
        class_238 baseBox = new class_238(basePos);
        class_243 current = player.method_73189();
        for (int ticks = 1; ticks <= 2; ++ticks) {
            class_243 predictedPosition;
            class_238 predicted = CrystalPrediction.predict((class_1937)AutoCrystalModule.mc.field_1687, player, ticks, new CrystalPrediction.Settings(true, 1.0, 1.0, 1.0));
            if (predicted == null || current.method_1025(predictedPosition = new class_243((predicted.field_1323 + predicted.field_1320) * 0.5, predicted.field_1322, (predicted.field_1321 + predicted.field_1324) * 0.5)) <= 3.4899284E-4 || !predicted.method_1009(0.03409882741414, 0.0, 0.03409882741414).method_994(baseBox)) continue;
            return true;
        }
        return false;
    }

    private static class_238 crystalBox(class_2338 basePos) {
        return new class_238((double)basePos.method_10263(), (double)basePos.method_10264() + 1.0, (double)basePos.method_10260(), (double)basePos.method_10263() + 1.0, (double)basePos.method_10264() + 3.0, (double)basePos.method_10260() + 1.0);
    }

    private boolean canTouch(class_2338 basePos, double range) {
        if (basePos == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724 == null) {
            return false;
        }
        class_2350 side = InteractionUtil.getPlaceSide(basePos, range);
        return side != null && AutoCrystalModule.mc.field_1724.method_33571().method_1022(InteractionUtil.getPlaceHitVec(basePos, side)) <= range;
    }

    private class_243 placementAim(class_2338 basePos) {
        if (basePos == null) {
            return null;
        }
        return new class_243((double)basePos.method_10263() + 0.5, (double)basePos.method_10264(), (double)basePos.method_10260() + 0.5);
    }

    private boolean blockedByWall(class_243 point, double allowedRange) {
        return point != null && !this.visible(point) && AutoCrystalModule.mc.field_1724.method_33571().method_1022(point) > allowedRange;
    }

    private class_1511 findBlockingCrystal(class_2338 basePos) {
        if (basePos == null || AutoCrystalModule.mc.field_1687 == null) {
            return null;
        }
        return AutoCrystalModule.mc.field_1687.method_8390(class_1511.class, AutoCrystalModule.crystalBox(basePos), class_1297::method_5805).stream().filter(crystal -> this.entityAgeMs((class_1297)crystal) >= this.stuck.getValue()).min(Comparator.comparingDouble(crystal -> {
            float selfDamage = this.damage(this.predict((class_1309)AutoCrystalModule.mc.field_1724, this.prediction.getValue() != false && this.self.getValue() != false ? this.breakTicks.getValue() : 0), crystal.method_73189(), null);
            return (double)selfDamage + AutoCrystalModule.mc.field_1724.method_33571().method_1025(this.attackPoint((class_1511)crystal)) * 0.001;
        })).orElse(null);
    }

    private EarthValidity validatePosition(class_2338 basePos, boolean allowSupport) {
        if (basePos == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724 == null || !AutoCrystalModule.mc.field_1687.method_8621().method_11952(basePos)) {
            return null;
        }
        class_2680 state = AutoCrystalModule.mc.field_1687.method_8320(basePos);
        if (!this.isCrystalBase(state)) {
            return null;
        }
        class_243 baseCenter = class_243.method_24953((class_2382)basePos);
        double placeDistance = this.visiblePlacementBlock(basePos) ? this.placeRange.getValue() : this.placeWallRange.getValue();
        if (!this.withinRange(this.placeType.getValue(), baseCenter, placeDistance)) {
            return null;
        }
        class_2338 crystalPos = basePos.method_10084();
        if (!this.isAirLike(crystalPos) || this.oldVersion() && !this.isAirLike(crystalPos.method_10084())) {
            return null;
        }
        class_238 rangeBox = new class_238((double)basePos.method_10263() + 0.5, (double)basePos.method_10264() + 1.5, (double)basePos.method_10260() + 0.5, (double)basePos.method_10263() + 0.5, (double)basePos.method_10264() + 1.5, (double)basePos.method_10260() + 0.5).method_1014(1.0);
        double breakDistance = this.visible(rangeBox, AntiCheatModule.splitter()) ? this.breakRange.getValue() : this.breakWallRange.getValue();
        if (!this.withinRange(this.breakType.getValue(), rangeBox, breakDistance)) {
            return null;
        }
        ArrayList<class_1511> crystals = new ArrayList<class_1511>(4);
        class_238 occupancy = AutoCrystalModule.crystalBox(basePos);
        for (class_1297 entity : AutoCrystalModule.mc.field_1687.method_8390(class_1297.class, occupancy, class_1297::method_5805)) {
            class_1542 item;
            if (!entity.method_5829().method_994(occupancy)) continue;
            if (entity instanceof class_1511) {
                class_1511 crystal2 = (class_1511)entity;
                if (this.entityAgeMs((class_1297)crystal2) < this.stuck.getValue() || crystals.size() >= 4) continue;
                crystals.add(crystal2);
                continue;
            }
            if (entity instanceof class_1542 && this.ignoredDrop(item = (class_1542)entity)) continue;
            return null;
        }
        class_1511 blocked = crystals.stream().min(Comparator.comparingDouble(crystal -> this.damage(this.predict((class_1309)AutoCrystalModule.mc.field_1724, this.prediction.getValue() != false && this.self.getValue() != false ? this.breakTicks.getValue() : 0), crystal.method_73189(), null))).orElse(null);
        return new EarthValidity(false, blocked, Set.of());
    }

    private boolean ignoredDrop(class_1542 item) {
        class_1799 stack = item.method_6983();
        boolean obsidianDrop = stack.method_31574(class_1802.field_8281);
        return this.ignoreDrops.getValue() != false && obsidianDrop || !AntiCheatModule.accurate() && this.entityAgeMs((class_1297)item) < this.stuck.getValue();
    }

    private boolean visible(class_243 point) {
        if (point == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724 == null) {
            return false;
        }
        class_3965 result = AutoCrystalModule.mc.field_1687.method_17742(new class_3959(AutoCrystalModule.mc.field_1724.method_33571(), point, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AutoCrystalModule.mc.field_1724));
        return result.method_17783() == class_239.class_240.field_1333;
    }

    private boolean visible(class_238 box, boolean split) {
        class_243[] points;
        if (box == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724 == null) {
            return false;
        }
        class_243 eye = AutoCrystalModule.mc.field_1724.method_33571();
        if (!split) {
            class_3965 result = AutoCrystalModule.mc.field_1687.method_17742(new class_3959(eye, box.method_1005(), class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)AutoCrystalModule.mc.field_1724));
            return result.method_17783() != class_239.class_240.field_1332;
        }
        for (class_243 point : points = new class_243[]{new class_243(box.field_1323, box.field_1322, box.field_1321), new class_243(box.field_1320, box.field_1322, box.field_1321), new class_243(box.field_1323, box.field_1322, box.field_1324), new class_243(box.field_1320, box.field_1322, box.field_1324), new class_243(box.field_1323, box.field_1325, box.field_1321), new class_243(box.field_1320, box.field_1325, box.field_1321), new class_243(box.field_1323, box.field_1325, box.field_1324), new class_243(box.field_1320, box.field_1325, box.field_1324), box.method_1005()}) {
            class_3965 result = AutoCrystalModule.mc.field_1687.method_17742(new class_3959(eye, point, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)AutoCrystalModule.mc.field_1724));
            if (result.method_17783() == class_239.class_240.field_1332) continue;
            return true;
        }
        return false;
    }

    private boolean visiblePlacementBlock(class_2338 pos) {
        class_3965 hit;
        if (pos == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724 == null) {
            return false;
        }
        class_3965 result = AutoCrystalModule.mc.field_1687.method_17742(new class_3959(AutoCrystalModule.mc.field_1724.method_33571(), class_243.method_24953((class_2382)pos), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AutoCrystalModule.mc.field_1724));
        return result instanceof class_3965 && (hit = result).method_17777().equals((Object)pos);
    }

    private boolean withinRange(RangeType type, class_243 point, double range) {
        if (point == null || range < 0.0) {
            return false;
        }
        for (RangeType origin : RangeType.values()) {
            if (!origin.isOrigin() || !type.includes(origin) || !(this.rangeOrigin(origin).method_1025(point) <= range * range)) continue;
            return true;
        }
        return false;
    }

    private boolean withinRange(RangeType type, class_238 box, double range) {
        if (box == null || range < 0.0) {
            return false;
        }
        for (RangeType originType : RangeType.values()) {
            double dz;
            double dy;
            if (!originType.isOrigin() || !type.includes(originType)) continue;
            class_243 origin = this.rangeOrigin(originType);
            double dx = Math.max(box.field_1323 - origin.field_1352, Math.max(0.0, origin.field_1352 - box.field_1320));
            if (!(dx * dx + (dy = Math.max(box.field_1322 - origin.field_1351, Math.max(0.0, origin.field_1351 - box.field_1325))) * dy + (dz = Math.max(box.field_1321 - origin.field_1350, Math.max(0.0, origin.field_1350 - box.field_1324))) * dz <= range * range)) continue;
            return true;
        }
        return false;
    }

    private boolean canBreak(class_1511 crystal) {
        if (crystal == null || !crystal.method_5805()) {
            return false;
        }
        if (!AutoCrystalModule.mc.field_1687.method_8621().method_11952(crystal.method_24515())) {
            return false;
        }
        class_238 box = crystal.method_5829();
        class_243 aim = this.attackPoint(crystal);
        if (aim == null) {
            return false;
        }
        double range = this.visibleCrystal(crystal) ? this.breakRange.getValue() : this.breakWallRange.getValue();
        return this.withinRange(this.breakType.getValue(), box, range);
    }

    private boolean visibleCrystal(class_1511 crystal) {
        class_243 center;
        if (crystal == null || AutoCrystalModule.mc.field_1724 == null || AutoCrystalModule.mc.field_1687 == null) {
            return false;
        }
        class_243 eye = AutoCrystalModule.mc.field_1724.method_33571();
        class_3965 block = AutoCrystalModule.mc.field_1687.method_17742(new class_3959(eye, center = crystal.method_5829().method_1005(), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AutoCrystalModule.mc.field_1724));
        return block.method_17783() == class_239.class_240.field_1333;
    }

    private class_243 rangeOrigin(RangeType type) {
        if (type == RangeType.BASE) {
            return AutoCrystalModule.mc.field_1724.method_73189();
        }
        if (type == RangeType.SNEAKING) {
            return AutoCrystalModule.mc.field_1724.method_73189().method_1031(0.0, (double)AutoCrystalModule.mc.field_1724.method_18381(class_4050.field_18081), 0.0);
        }
        return AutoCrystalModule.mc.field_1724.method_33571();
    }

    private boolean isRecentlyAttacked(class_1511 crystal) {
        Long time = this.attackedAt.get(crystal.method_5628());
        return time != null && this.stuck.getValue() > 0L && System.nanoTime() / 1000000L - time < this.stuck.getValue();
    }

    private boolean replacePassed() {
        long delay = this.replace.getValue();
        return delay < 0L || this.replaceTimer.passedMs(delay);
    }

    private long entityAgeMs(class_1297 entity) {
        if (entity == null) {
            return Long.MAX_VALUE;
        }
        long attackTime = this.entityAttackAt.getOrDefault(entity.method_5628(), 0L);
        return Math.max(0L, System.nanoTime() / 1000000L - attackTime);
    }

    private class_243 attackPoint(class_1511 crystal) {
        class_238 box = crystal.method_5829();
        class_243 point = this.multipointPoint(box, this.breakMultipoint.getValue());
        if (point != null) {
            return point;
        }
        return new class_243(crystal.method_23317(), crystal.method_23318() + (double)crystal.method_18381(crystal.method_18376()) * 0.5, crystal.method_23321());
    }

    private class_243 breakAim(class_1511 crystal, class_2338 knownBase) {
        if (crystal == null) {
            return null;
        }
        if (!this.relaxedRotation.getValue().booleanValue()) {
            return this.attackPoint(crystal);
        }
        class_2338 base = knownBase == null ? crystal.method_24515().method_10074() : knownBase;
        return this.placementAim(base);
    }

    private class_243 multipointPoint(class_238 box, int points) {
        if (box == null || points <= 0 || AutoCrystalModule.mc.field_1724 == null || AutoCrystalModule.mc.field_1687 == null) {
            return null;
        }
        class_243 eye = AutoCrystalModule.mc.field_1724.method_33571();
        class_243 best = null;
        double bestDistance = Double.MAX_VALUE;
        int samples = Math.max(1, Math.min(16, points));
        for (int x = 0; x <= samples; ++x) {
            for (int y = 0; y <= samples; ++y) {
                for (int z = 0; z <= samples; ++z) {
                    class_243 point = new class_243(box.field_1323 + (box.field_1320 - box.field_1323) * (double)x / (double)samples, box.field_1322 + (box.field_1325 - box.field_1322) * (double)y / (double)samples, box.field_1321 + (box.field_1324 - box.field_1321) * (double)z / (double)samples);
                    double distance = eye.method_1025(point);
                    if (!(distance < bestDistance)) continue;
                    bestDistance = distance;
                    best = point;
                }
            }
        }
        return best;
    }

    private boolean isCrystalBase(class_2680 state) {
        return state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
    }

    private boolean isReplaceable(class_2338 pos) {
        return AutoCrystalModule.mc.field_1687.method_8320(pos).method_45474();
    }

    private boolean isAirLike(class_2338 pos) {
        return AutoCrystalModule.mc.field_1687.method_8320(pos).method_26215() || this.minedPositions().contains(pos);
    }

    private boolean hasBase(class_2338 pos) {
        return this.isCrystalBase(AutoCrystalModule.mc.field_1687.method_8320(pos));
    }

    private boolean oldVersion() {
        return AntiCheatModule.oldVersion();
    }

    private List<class_1309> targets() {
        ArrayList<class_1309> result = new ArrayList<class_1309>();
        double rangeSqr = 324.0;
        for (class_1309 entity : AutoCrystalModule.mc.field_1687.method_8390(class_1309.class, AutoCrystalModule.mc.field_1724.method_5829().method_1014(18.0), class_1297::method_5805)) {
            if (!this.isValidTarget(entity, null) || AutoCrystalModule.mc.field_1724.method_5858((class_1297)entity) > rangeSqr) continue;
            result.add(entity);
        }
        return result;
    }

    private boolean isValidTarget(class_1309 entity, class_243 explosion) {
        boolean selected;
        class_1657 player;
        if (entity == null || entity == AutoCrystalModule.mc.field_1724 || !entity.method_5805()) {
            return false;
        }
        if (entity instanceof class_1657 && ((player = (class_1657)entity).method_68878() || player.method_7325())) {
            return false;
        }
        if (!this.targetInvisibles.getValue().booleanValue() && entity.method_5767()) {
            return false;
        }
        if (entity instanceof class_1657) {
            class_1657 player2 = (class_1657)entity;
            selected = this.targetPlayers.getValue();
        } else {
            selected = entity instanceof class_1588 ? this.targetHostiles.getValue() : (entity instanceof class_1429 || entity instanceof class_1421 || entity.method_5864() == class_1299.field_6114 || entity.method_5864() == class_1299.field_28402 ? this.targetAnimals.getValue() : (entity instanceof class_5354 ? this.targetNeutral.getValue() != false && !((class_5354)entity).method_29511() : false));
        }
        if (!selected) {
            return false;
        }
        return explosion == null || entity.method_5707(explosion) <= 144.0;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean isFriend(class_1309 entity) {
        if (!(entity instanceof class_1657)) return false;
        class_1657 player = (class_1657)entity;
        if (OyVey.friendManager == null) return false;
        if (!OyVey.friendManager.isFriend(player)) return false;
        return true;
    }

    private boolean shouldPause() {
        if (!this.multiTask.getValue().booleanValue() && AutoCrystalModule.mc.field_1724.method_6115()) {
            return true;
        }
        if (this.macePause.getValue().booleanValue() && MaceGodModule.INSTANCE != null && MaceGodModule.INSTANCE.isEnabled()) {
            return true;
        }
        if (this.pushPause.getValue().booleanValue() && HoleKickModule.INSTANCE != null && HoleKickModule.INSTANCE.isActive()) {
            List<class_1309> list;
            double threshold = this.pushPauseHealth.getValue();
            if (threshold <= -1.0) {
                return true;
            }
            class_1309 target = this.currentTarget;
            if (target == null && !(list = this.targets()).isEmpty()) {
                target = list.get(0);
            }
            if (target == null || !((double)this.health(target) < threshold)) {
                return true;
            }
        }
        if (this.regearPause.getValue().booleanValue() && AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled()) {
            return true;
        }
        return AutoCrystalModule.mc.field_1755 instanceof class_465;
    }

    private void clearCombatState() {
        this.bestPosition = null;
        this.bestFaceplace = null;
        this.blockedPosition = null;
        this.blockedFaceplace = null;
        this.breakCrystal = null;
        this.basePosition = null;
        this.currentTarget = null;
        this.currentDamage = 0.0f;
        this.currentSelfDamage = 0.0f;
        this.rotationPending = false;
        this.attackedThisTick = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    private void expireAttackedCrystals() {
        long now = System.nanoTime() / 1000000L;
        long timeout = Math.max(0L, this.stuck.getValue());
        this.attackedAt.entrySet().removeIf(entry -> {
            boolean expired;
            int id = (Integer)entry.getKey();
            class_1297 entity = AutoCrystalModule.mc.field_1687.method_8469(id);
            boolean bl = expired = timeout == 0L || now - (Long)entry.getValue() >= timeout;
            if (entity == null || expired) {
                this.attackedCrystals.remove(id);
                if (entity == null) {
                    this.hiddenCrystals.remove(id);
                }
                return true;
            }
            return false;
        });
    }

    private void processSetDead() {
        if (this.setDeadAt.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        ArrayList<Integer> expired = new ArrayList<Integer>();
        for (Map.Entry<Integer, Long> entry : this.setDeadAt.entrySet()) {
            if (now < entry.getValue()) continue;
            expired.add(entry.getKey());
        }
        Iterator<Integer> iterator = expired.iterator();
        while (iterator.hasNext()) {
            int id = (Integer)((Object)iterator.next());
            this.setDeadAt.remove(id);
            class_1297 entity = AutoCrystalModule.mc.field_1687.method_8469(id);
            if (entity == null) continue;
            if (this.setDeadType.getValue() == SetDeadMode.KILL || this.setDeadType.getValue() == SetDeadMode.FULL) {
                AutoCrystalModule.mc.field_1687.method_2945(id, class_1297.class_5529.field_26998);
            }
            if (this.setDeadType.getValue() != SetDeadMode.VISIBILITY && this.setDeadType.getValue() != SetDeadMode.FULL) continue;
            this.hiddenCrystals.add(id);
        }
    }

    private float health(class_1309 player) {
        return player.method_6032() + player.method_6067();
    }

    private AntiCheatModule.RotateMode resolveRotateMode() {
        RotateMode configured = this.rotateMode.getValue();
        if (configured != RotateMode.DEFAULT) {
            return configured.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.RotateMode.NONE : settings.rotateMode.getValue();
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode configured = this.switchMode.getValue();
        if (configured != SwitchMode.DEFAULT) {
            return configured.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        boolean visible;
        if (AutoCrystalModule.nullCheck()) {
            return;
        }
        if (this.renderPosition == null) {
            return;
        }
        boolean bl = visible = !this.renderTimer.passedMs(this.fadeTime.getValue());
        double d = this.fade.getValue() != false ? AutoCrystalModule.interpolate(this.renderAlpha, visible ? 1.0 : 0.0, 0.2) : (this.renderAlpha = visible ? 1.0 : 0.0);
        if (this.renderAlpha <= 0.001) {
            this.renderPositionCurrent = null;
            return;
        }
        class_243 class_2432 = this.renderPositionCurrent = this.renderPositionCurrent == null ? this.renderPosition : new class_243(AutoCrystalModule.interpolate(this.renderPositionCurrent.field_1352, this.renderPosition.field_1352, 0.35), AutoCrystalModule.interpolate(this.renderPositionCurrent.field_1351, this.renderPosition.field_1351, 0.35), AutoCrystalModule.interpolate(this.renderPositionCurrent.field_1350, this.renderPosition.field_1350, 0.35));
        if (!this.render.getValue().booleanValue()) {
            return;
        }
        class_238 box = new class_238(this.renderPositionCurrent.field_1352 - 0.5, this.renderPositionCurrent.field_1351, this.renderPositionCurrent.field_1350 - 0.5, this.renderPositionCurrent.field_1352 + 0.5, this.renderPositionCurrent.field_1351 + 1.0, this.renderPositionCurrent.field_1350 + 0.5);
        Color fill = AutoCrystalModule.withAlpha(this.boxColor.getValue(), this.renderAlpha);
        Color line = AutoCrystalModule.withAlpha(this.lineColor.getValue(), this.renderAlpha);
        if (fill.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(event.getMatrix(), box, fill);
        }
        if (line.getAlpha() > 0) {
            RenderUtil.drawBox(event.getMatrix(), box, line, this.width.getValue().floatValue());
        }
        if (this.damage.getValue().booleanValue() && this.currentDamage > 0.0f) {
            this.drawDamageText(this.renderPositionCurrent, this.decimal.format(this.currentDamage));
        }
    }

    private void drawDamageText(class_243 position, String text) {
        RenderUtil.drawText3D(position.method_1031(0.0, 1.2, 0.0), text, this.scale.getValue().floatValue(), 7.0f, this.damageColor.getValue().getRGB(), true);
    }

    public class_2338 getPlacePos() {
        Candidate selected = this.bestPosition != null ? this.bestPosition : this.bestFaceplace;
        return selected == null ? null : selected.base();
    }

    public float getCurrentDamage() {
        return this.currentDamage;
    }

    public static AutoCrystalModule getInstance() {
        return INSTANCE;
    }

    public Setting<Float> maxFriendDamage() {
        return this.friendProtectDamage;
    }

    public void attack(class_1511 crystal) {
        if (crystal == null || AutoCrystalModule.nullCheck() || !this.isEnabled() || !this.canBreak(crystal)) {
            return;
        }
        this.executeWithRotation(this.breakAim(crystal, null), () -> this.breakCrystal(crystal));
    }

    public void resetBreakTimer() {
        this.breakTimer.reset();
    }

    public static boolean isHiddenCrystal(int entityId) {
        return INSTANCE != null && INSTANCE.isEnabled() && AutoCrystalModule.INSTANCE.hiddenCrystals.contains(entityId);
    }

    public static class_2338 getRenderPos() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || AutoCrystalModule.INSTANCE.renderPosition == null) {
            return null;
        }
        return class_2338.method_49638((class_2374)AutoCrystalModule.INSTANCE.renderPosition);
    }

    private static List<class_2338> createEarthOffsets() {
        ArrayList<class_2338> offsets = new ArrayList<class_2338>();
        for (int x = -7; x <= 7; ++x) {
            for (int y = -7; y <= 7; ++y) {
                for (int z = -7; z <= 7; ++z) {
                    if (x * x + y * y + z * z >= 49) continue;
                    offsets.add(new class_2338(x, y, z));
                }
            }
        }
        return List.copyOf(offsets);
    }

    private static class_243 explosion(class_2338 base) {
        return new class_243((double)base.method_10263() + 0.5, (double)base.method_10264() + 1.0, (double)base.method_10260() + 0.5);
    }

    private static class_243 renderOrigin(class_2338 base) {
        return new class_243((double)base.method_10263() + 0.5, (double)base.method_10264(), (double)base.method_10260() + 0.5);
    }

    private static double interpolate(double from, double to, double factor) {
        return from + (to - from) * Math.max(0.0, Math.min(1.0, factor));
    }

    private static Color withAlpha(Color color, double multiplier) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, (int)Math.round((double)color.getAlpha() * multiplier))));
    }

    static {
        EARTH_OFFSETS = AutoCrystalModule.createEarthOffsets();
    }

    public static enum Page {
        MAIN,
        INTERACTION,
        CALCULATIONS,
        BASE,
        PREDICTION,
        RENDER;

    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.RotateMode.SMOOTH;
                case 3 -> AntiCheatModule.RotateMode.ONTICK;
                case 4 -> AntiCheatModule.RotateMode.C06;
                case 0, 1 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }

    public static enum CalculationMode {
        DAMAGE,
        BALANCE;

    }

    public static enum EvaluationMode {
        DAMAGE,
        RATIO;

    }

    public static enum RangeType {
        STANDING(1),
        BASE(2),
        SNEAKING(4),
        STANDING_BASE(3),
        STANDING_SNEAKING(5),
        BASE_SNEAKING(6),
        ALL(7);

        private final int mask;

        private RangeType(int mask) {
            this.mask = mask;
        }

        private boolean isOrigin() {
            return this == STANDING || this == BASE || this == SNEAKING;
        }

        private boolean includes(RangeType origin) {
            return (this.mask & origin.mask) != 0;
        }
    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }

    public static enum SetDeadMode {
        KILL,
        VISIBILITY,
        FULL;

    }

    public static enum WeaknessMode {
        OFF,
        NORMAL,
        SILENT;

    }

    public static enum AddonMode {
        NONE,
        MINING;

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

    public static enum ItemSpoof {
        OFF,
        EMPTY,
        CRYSTAL,
        TOTEM;

    }

    private record Candidate(class_2338 base, class_1309 target, float damage, float selfDamage, boolean killing, boolean faceplaceReason, boolean collides, boolean faceplaceSpam, boolean enemyReaches, class_1511 blockedByCrystal, boolean supportNeeded) {
    }

    private record SimulatedCrystal(class_2338 base, int age) {
    }

    private record BreakDecision(boolean accepted, class_1309 target, float damage, float selfDamage, boolean killing) {
        private static final BreakDecision REJECTED = new BreakDecision(false, null, 0.0f, 0.0f, false);
    }

    private record Prediction(class_1309 entity, class_238 box) {
    }

    private record Auxiliary(class_1309 owner, float damage) {
    }

    private record EarthValidity(boolean supportNeeded, class_1511 blockedCrystal, Set<class_2338> virtualBlocks) {
    }
}

