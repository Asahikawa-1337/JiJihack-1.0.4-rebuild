/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2665
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2824
 *  net.minecraft.class_2879
 *  net.minecraft.class_3965
 *  net.minecraft.class_465
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Comparator;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2665;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2824;
import net.minecraft.class_2879;
import net.minecraft.class_3965;
import net.minecraft.class_465;

public final class PistonCrystalModule
extends Module {
    public static final int ROTATION_PRIORITY = 860;
    public static PistonCrystalModule INSTANCE;
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(10.0), Double.valueOf(2.0), Double.valueOf(10.0), 0.5);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(6.0), Double.valueOf(2.0), Double.valueOf(6.0), 0.1);
    public final Setting<Long> placeDelay = this.num("PlaceDelay", Long.valueOf(50L), Long.valueOf(0L), Long.valueOf(300L), 5L);
    public final Setting<Long> posUpdateDelay = this.num("PosUpdateDelay", Long.valueOf(250L), Long.valueOf(50L), Long.valueOf(1000L), 25L);
    public final Setting<Long> confirmTimeout = this.num("ConfirmTimeout", Long.valueOf(300L), Long.valueOf(100L), Long.valueOf(1000L), 50L);
    public final Setting<Boolean> strict = this.bool("Strict", false);
    public final Setting<Boolean> onlyHole = this.bool("OnlyHole", false);
    public final Setting<Boolean> autoMine = this.bool("AutoMine", true);
    public final Setting<Long> mineDelay = this.num("MineDelay", Long.valueOf(150L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Boolean> fire = this.bool("Fire", true);
    public final Setting<Boolean> pauseOnUse = this.bool("PauseOnUse", true);
    public final Setting<Boolean> containerPause = this.bool("ContainerPause", true);
    public final Setting<Boolean> rotate = this.bool("Rotate", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.PACKET);
    public final Setting<Long> pushStuckTimeout = this.num("PushStuckTimeout", Long.valueOf(800L), Long.valueOf(200L), Long.valueOf(5000L), 50L);
    public final Setting<Boolean> render = this.bool("Render", false);
    public final Setting<Color> pistonColor = this.color("PistonColor", 0, 150, 255, 80);
    public final Setting<Color> crystalColor = this.color("CrystalBaseColor", 150, 0, 255, 80);
    public final Setting<Color> redstoneColor = this.color("RedstoneColor", 255, 50, 50, 80);
    private final Timer placeTimer = new Timer();
    private final Timer scanTimer = new Timer();
    private final Timer pistonAttemptTimer = new Timer();
    private final Timer crystalAttemptTimer = new Timer();
    private final Timer redstoneAttemptTimer = new Timer();
    private final Timer mineDelayTimer = new Timer();
    private final Timer pistonStuckTimer = new Timer();
    private boolean pistonWasExtended = false;
    private class_1657 target;
    private class_1657 lastTarget;
    private class_2338 bestPistonPos;
    private class_2338 bestCrystalBase;
    private class_2338 bestHolePos;
    private class_2338 bestRedstonePos;
    private class_2350 bestFacing;
    private class_2350 lockedSide;
    private double bestDistance = Double.MAX_VALUE;
    private CleanupStage cleanupStage = CleanupStage.NONE;
    private class_2338 cleanupRedstonePos;

    public PistonCrystalModule() {
        super("PistonCrystal", "Stable locked piston crystal engine.", Module.Category.COMBAT);
        INSTANCE = this;
        this.rotateMode.setVisibility(v -> this.rotate.getValue());
        this.confirmTimeout.setVisibility(v -> this.strict.getValue());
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

    private void resetState() {
        this.target = null;
        this.lastTarget = null;
        this.bestPistonPos = null;
        this.bestCrystalBase = null;
        this.bestHolePos = null;
        this.bestRedstonePos = null;
        this.bestFacing = null;
        this.lockedSide = null;
        this.bestDistance = Double.MAX_VALUE;
        this.placeTimer.reset();
        this.scanTimer.reset();
        this.pistonAttemptTimer.reset();
        this.crystalAttemptTimer.reset();
        this.redstoneAttemptTimer.reset();
        this.pistonWasExtended = false;
        this.pistonStuckTimer.reset();
        this.clearCleanup();
    }

    private void clearActivePlan() {
        this.bestPistonPos = null;
        this.bestCrystalBase = null;
        this.bestHolePos = null;
        this.bestRedstonePos = null;
        this.bestFacing = null;
        this.bestDistance = Double.MAX_VALUE;
        this.pistonWasExtended = false;
        this.pistonStuckTimer.reset();
    }

    private void clearCleanup() {
        this.cleanupStage = CleanupStage.NONE;
        this.cleanupRedstonePos = null;
        this.mineDelayTimer.reset();
    }

    private boolean isConfirmReady(Timer attemptTimer) {
        if (!this.strict.getValue().booleanValue()) {
            return true;
        }
        return attemptTimer.passedMs(this.confirmTimeout.getValue());
    }

    private boolean isInBedrockHole(class_1657 player) {
        class_2338 feetPos = player.method_24515();
        if (this.isBedrockHole1x1(feetPos)) {
            return true;
        }
        return this.isBedrockHole1x2(feetPos);
    }

    private boolean isBedrockHole1x1(class_2338 feetPos) {
        if (!PistonCrystalModule.mc.field_1687.method_8320(feetPos.method_10074()).method_27852(class_2246.field_9987)) {
            return false;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            if (PistonCrystalModule.mc.field_1687.method_8320(feetPos.method_10093(dir)).method_27852(class_2246.field_9987)) continue;
            return false;
        }
        return true;
    }

    private boolean isBedrockHole1x2(class_2338 feetPos) {
        class_2338 upperPos = feetPos.method_10084();
        if (!PistonCrystalModule.mc.field_1687.method_8320(feetPos.method_10074()).method_27852(class_2246.field_9987)) {
            return false;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            if (PistonCrystalModule.mc.field_1687.method_8320(feetPos.method_10093(dir)).method_27852(class_2246.field_9987)) continue;
            return false;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            if (PistonCrystalModule.mc.field_1687.method_8320(upperPos.method_10093(dir)).method_27852(class_2246.field_9987)) continue;
            return false;
        }
        return true;
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        class_2338 targetPos;
        boolean crystalInHole;
        if (PistonCrystalModule.nullCheck()) {
            return;
        }
        if (this.pauseOnUse.getValue().booleanValue() && PistonCrystalModule.mc.field_1724.method_6115()) {
            return;
        }
        if (this.containerPause.getValue().booleanValue() && PistonCrystalModule.mc.field_1755 instanceof class_465) {
            return;
        }
        if (!this.autoMine.getValue().booleanValue()) {
            this.clearCleanup();
        }
        this.target = this.findTarget();
        if (this.target == null) {
            if (this.cleanupStage != CleanupStage.NONE && this.autoMine.getValue().booleanValue()) {
                this.updatePostPushCleanup();
                return;
            }
            this.resetState();
            return;
        }
        if (this.onlyHole.getValue().booleanValue() && !this.isInBedrockHole(this.target)) {
            if (this.cleanupStage != CleanupStage.NONE && this.autoMine.getValue().booleanValue()) {
                this.updatePostPushCleanup();
            }
            this.clearActivePlan();
            return;
        }
        if (this.target != this.lastTarget) {
            this.lastTarget = this.target;
            this.lockedSide = null;
            this.clearActivePlan();
            this.scanTimer.reset();
        }
        if ((crystalInHole = this.checkAndAttackPushedCrystal(targetPos = this.target.method_24515())) && this.autoMine.getValue().booleanValue()) {
            this.beginPostPushCleanup();
        }
        if (this.cleanupStage != CleanupStage.NONE && this.autoMine.getValue().booleanValue()) {
            this.updatePostPushCleanup();
            return;
        }
        if (crystalInHole) {
            return;
        }
        if (!(this.hasItem(this::isPistonItem) && this.hasItem(stack -> stack.method_31574(class_1802.field_8793)) && this.hasItem(stack -> stack.method_31574(class_1802.field_8301)))) {
            return;
        }
        if (this.scanTimer.passedMs(this.posUpdateDelay.getValue()) || this.bestPistonPos == null) {
            this.scanTimer.reset();
            this.searchBestSetup(targetPos);
        }
        if (this.bestPistonPos != null && this.placeTimer.passedMs(this.placeDelay.getValue())) {
            this.placeTimer.reset();
            this.doPistonPipeline();
        }
    }

    private void searchBestSetup(class_2338 targetPos) {
        if (this.isCurrentSetupStillValid(targetPos)) {
            return;
        }
        this.clearActivePlan();
        if (this.lockedSide != null) {
            this.searchHoleLevel(targetPos.method_10084(), this.lockedSide);
            if (this.bestPistonPos == null) {
                this.searchHoleLevel(targetPos.method_10086(2), this.lockedSide);
            }
        }
        if (this.bestPistonPos == null) {
            this.searchHoleLevel(targetPos.method_10084(), null);
            if (this.bestPistonPos == null) {
                this.searchHoleLevel(targetPos.method_10086(2), null);
            }
        }
        if (this.bestFacing != null) {
            this.lockedSide = this.bestFacing.method_10153();
        }
    }

    private boolean isCurrentSetupStillValid(class_2338 targetPos) {
        if (this.bestPistonPos == null || this.bestCrystalBase == null || this.bestHolePos == null || this.bestRedstonePos == null || this.bestFacing == null) {
            return false;
        }
        if (!this.bestHolePos.equals((Object)targetPos.method_10084()) && !this.bestHolePos.equals((Object)targetPos.method_10086(2))) {
            return false;
        }
        return this.isWithinPlaceRange(class_243.method_24953((class_2382)this.bestPistonPos)) && this.isWithinPlaceRange(new class_243((double)this.bestCrystalBase.method_10263() + 0.5, (double)this.bestCrystalBase.method_10264() + 1.0, (double)this.bestCrystalBase.method_10260() + 0.5)) && this.isWithinPlaceRange(class_243.method_24953((class_2382)this.bestRedstonePos));
    }

    private void searchHoleLevel(class_2338 holePos, class_2350 onlyDir) {
        if (!PistonCrystalModule.mc.field_1687.method_8320(holePos).method_45474()) {
            return;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            class_2338 crystalPos;
            class_2338 crystalBase;
            if (onlyDir != null && dir != onlyDir || !this.canPlanCrystal(crystalBase = (crystalPos = holePos.method_10093(dir)).method_10074())) continue;
            class_2350 pushDir = dir.method_10153();
            this.checkPistonCandidate(crystalPos.method_10093(dir), pushDir, crystalBase, holePos);
            this.checkPistonCandidate(crystalPos.method_10093(dir).method_10084(), pushDir, crystalBase, holePos);
            int offsetX = dir.method_10165();
            int offsetZ = dir.method_10148();
            this.checkPistonCandidate(crystalPos.method_10093(dir).method_10069(offsetX, 0, offsetZ), pushDir, crystalBase, holePos);
            this.checkPistonCandidate(crystalPos.method_10093(dir).method_10069(-offsetX, 0, -offsetZ), pushDir, crystalBase, holePos);
        }
    }

    private void checkPistonCandidate(class_2338 pistonPos, class_2350 pushDir, class_2338 crystalBase, class_2338 holePos) {
        boolean correctPiston;
        class_2338 crystalPos = crystalBase.method_10084();
        if (!this.isWithinPlaceRange(class_243.method_24953((class_2382)pistonPos))) {
            return;
        }
        if (!this.canPlanCrystal(crystalBase)) {
            return;
        }
        class_2680 pistonState = PistonCrystalModule.mc.field_1687.method_8320(pistonPos);
        boolean bl = correctPiston = pistonState.method_26204() instanceof class_2665 && pistonState.method_11654((class_2769)class_2741.field_12525) == pushDir;
        if (correctPiston && ((Boolean)pistonState.method_11654((class_2769)class_2741.field_12552)).booleanValue()) {
            return;
        }
        if (!correctPiston) {
            if (!this.canPlace(pistonPos)) {
                return;
            }
            if (this.hasBlockingEntity1x1(pistonPos)) {
                return;
            }
        }
        if (!this.isPistonPushPlanValid(pistonPos, pushDir, crystalPos)) {
            return;
        }
        class_2338 plannedRedstone = this.findPlannedRedstonePosition(pistonPos, crystalPos, holePos, pushDir);
        if (plannedRedstone == null) {
            return;
        }
        double distance = PistonCrystalModule.mc.field_1724.method_5707(class_243.method_24953((class_2382)pistonPos));
        if (distance < this.bestDistance) {
            this.bestDistance = distance;
            this.bestPistonPos = pistonPos.method_10062();
            this.bestCrystalBase = crystalBase.method_10062();
            this.bestHolePos = holePos.method_10062();
            this.bestRedstonePos = plannedRedstone.method_10062();
            this.bestFacing = pushDir;
        }
    }

    private boolean canPlanCrystal(class_2338 crystalBase) {
        class_2338 crystalPos = crystalBase.method_10084();
        class_2338 crystalTopPos = crystalPos.method_10084();
        if (!this.isCrystalBase(PistonCrystalModule.mc.field_1687.method_8320(crystalBase))) {
            return false;
        }
        if (!PistonCrystalModule.mc.field_1687.method_8320(crystalPos).method_45474()) {
            return false;
        }
        if (!PistonCrystalModule.mc.field_1687.method_8320(crystalTopPos).method_45474()) {
            return false;
        }
        if (this.hasBlockingEntity1x1(crystalPos)) {
            return false;
        }
        if (this.hasBlockingEntity1x1(crystalTopPos)) {
            return false;
        }
        return this.isWithinPlaceRange(new class_243((double)crystalBase.method_10263() + 0.5, (double)crystalBase.method_10264() + 1.0, (double)crystalBase.method_10260() + 0.5));
    }

    private class_238 getPlannedCrystalBox(class_2338 crystalPos) {
        return new class_238(crystalPos).method_1009(0.5, 0.0, 0.5).method_1012(0.0, 1.0, 0.0);
    }

    private boolean isPistonPushPlanValid(class_2338 pistonPos, class_2350 facing, class_2338 crystalPos) {
        class_2338 pistonHeadPos = pistonPos.method_10093(facing);
        if (!PistonCrystalModule.mc.field_1687.method_8320(pistonHeadPos).method_45474()) {
            return false;
        }
        class_238 pistonHeadBox = new class_238(pistonHeadPos);
        class_238 crystalBox = this.getPlannedCrystalBox(crystalPos);
        return pistonHeadBox.method_994(crystalBox);
    }

    private class_2338 findPlannedRedstonePosition(class_2338 pistonPos, class_2338 crystalPos, class_2338 holePos, class_2350 facing) {
        class_2338 back = pistonPos.method_10093(facing.method_10153());
        if (this.isValidPlannedRedstoneSpot(back, crystalPos, holePos)) {
            return back.method_10062();
        }
        for (class_2350 direction : class_2350.values()) {
            class_2338 candidate;
            if (direction == facing || direction == facing.method_10153() || !this.isValidPlannedRedstoneSpot(candidate = pistonPos.method_10093(direction), crystalPos, holePos)) continue;
            return candidate.method_10062();
        }
        return null;
    }

    private boolean isValidPlannedRedstoneSpot(class_2338 pos, class_2338 crystalPos, class_2338 holePos) {
        if (pos.equals((Object)crystalPos) || pos.equals((Object)holePos) || pos.equals((Object)holePos.method_10084())) {
            return false;
        }
        if (!this.isWithinPlaceRange(class_243.method_24953((class_2382)pos))) {
            return false;
        }
        class_2680 state = PistonCrystalModule.mc.field_1687.method_8320(pos);
        if (state.method_27852(class_2246.field_10002)) {
            return false;
        }
        if (!this.canPlace(pos)) {
            return false;
        }
        if (this.hasBlockingEntity1x1(pos)) {
            return false;
        }
        return !new class_238(pos).method_994(this.getPlannedCrystalBox(crystalPos));
    }

    private void doPistonPipeline() {
        if (this.cleanupStage != CleanupStage.NONE) {
            return;
        }
        if (this.bestPistonPos == null || this.bestCrystalBase == null || this.bestHolePos == null || this.bestRedstonePos == null || this.bestFacing == null) {
            return;
        }
        class_2338 crystalPos = this.bestCrystalBase.method_10084();
        class_2680 pistonState = PistonCrystalModule.mc.field_1687.method_8320(this.bestPistonPos);
        if (!this.isPistonReady(this.bestPistonPos, this.bestFacing)) {
            this.pistonWasExtended = false;
            if (pistonState.method_26204() instanceof class_2665) {
                this.mineBlockRaw(this.bestPistonPos);
                return;
            }
            if (!this.isPistonPushPlanValid(this.bestPistonPos, this.bestFacing, crystalPos)) {
                return;
            }
            if (!this.canPlace(this.bestPistonPos)) {
                return;
            }
            if (this.hasBlockingEntity1x1(this.bestPistonPos)) {
                return;
            }
            if (!this.isConfirmReady(this.pistonAttemptTimer)) {
                return;
            }
            this.pistonAttemptTimer.reset();
            this.placePiston(this.bestPistonPos, this.bestFacing);
            return;
        }
        boolean extendedNow = this.isPistonExtended(this.bestPistonPos);
        if (extendedNow) {
            if (!this.pistonWasExtended) {
                this.pistonWasExtended = true;
                this.pistonStuckTimer.reset();
            }
            if (this.pistonStuckTimer.passedMs(this.pushStuckTimeout.getValue())) {
                this.mineBlockRaw(this.bestPistonPos);
                this.pistonWasExtended = false;
                return;
            }
            return;
        }
        this.pistonWasExtended = false;
        if (!this.isCrystalPresentAtBase(this.bestCrystalBase)) {
            if (!this.canPlanCrystal(this.bestCrystalBase)) {
                return;
            }
            if (!this.isConfirmReady(this.crystalAttemptTimer)) {
                return;
            }
            this.crystalAttemptTimer.reset();
            this.placeCrystal(this.bestCrystalBase);
            return;
        }
        if (this.fire.getValue().booleanValue() && this.hasItem(stack -> stack.method_31574(class_1802.field_8884)) && !PistonCrystalModule.mc.field_1687.method_8320(this.bestHolePos).method_27852(class_2246.field_10036) && this.doFire(this.bestHolePos)) {
            return;
        }
        class_2680 redstoneState = PistonCrystalModule.mc.field_1687.method_8320(this.bestRedstonePos);
        if (redstoneState.method_27852(class_2246.field_10002)) {
            return;
        }
        if (!this.canPlace(this.bestRedstonePos)) {
            return;
        }
        if (this.hasBlockingEntity1x1(this.bestRedstonePos)) {
            return;
        }
        if (!this.isConfirmReady(this.redstoneAttemptTimer)) {
            return;
        }
        this.redstoneAttemptTimer.reset();
        this.placeBlock(this.bestRedstonePos, stack -> stack.method_31574(class_1802.field_8793));
    }

    private boolean isPistonReady(class_2338 pistonPos, class_2350 facing) {
        class_2680 state = PistonCrystalModule.mc.field_1687.method_8320(pistonPos);
        return state.method_26204() instanceof class_2665 && state.method_11654((class_2769)class_2741.field_12525) == facing;
    }

    private boolean isPistonExtended(class_2338 pistonPos) {
        class_2680 state = PistonCrystalModule.mc.field_1687.method_8320(pistonPos);
        return state.method_26204() instanceof class_2665 && (Boolean)state.method_11654((class_2769)class_2741.field_12552) != false;
    }

    private boolean isCrystalPresentAtBase(class_2338 basePos) {
        double centerX = (double)basePos.method_10263() + 0.5;
        double centerZ = (double)basePos.method_10260() + 0.5;
        class_238 box = new class_238(basePos.method_10084()).method_1014(0.5);
        for (class_1511 crystal : PistonCrystalModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805)) {
            double distSq = (crystal.method_23317() - centerX) * (crystal.method_23317() - centerX) + (crystal.method_23321() - centerZ) * (crystal.method_23321() - centerZ);
            if (!(distSq < 0.25)) continue;
            return true;
        }
        return false;
    }

    private boolean checkAndAttackPushedCrystal(class_2338 targetPos) {
        class_2338[] checkPositions;
        for (class_2338 hole : checkPositions = new class_2338[]{targetPos, targetPos.method_10084(), targetPos.method_10086(2), this.bestHolePos, this.bestHolePos != null ? this.bestHolePos.method_10084() : null}) {
            class_1511 validCrystal;
            if (hole == null || (validCrystal = this.findPushedCrystalForHole(hole)) == null) continue;
            this.breakCrystal(validCrystal);
            return true;
        }
        return false;
    }

    private class_1511 findPushedCrystalForHole(class_2338 holePos) {
        class_238 holeBox = new class_238(holePos);
        double holeCenterX = (double)holePos.method_10263() + 0.5;
        double holeCenterZ = (double)holePos.method_10260() + 0.5;
        for (class_1511 crystal : PistonCrystalModule.mc.field_1687.method_8390(class_1511.class, holeBox.method_1014(1.2), class_1297::method_5805)) {
            if (this.bestCrystalBase != null) {
                boolean pistonExtended;
                double baseCenterX = (double)this.bestCrystalBase.method_10263() + 0.5;
                double baseCenterZ = (double)this.bestCrystalBase.method_10260() + 0.5;
                double distToHole = (crystal.method_23317() - holeCenterX) * (crystal.method_23317() - holeCenterX) + (crystal.method_23321() - holeCenterZ) * (crystal.method_23321() - holeCenterZ);
                double distToBase = (crystal.method_23317() - baseCenterX) * (crystal.method_23317() - baseCenterX) + (crystal.method_23321() - baseCenterZ) * (crystal.method_23321() - baseCenterZ);
                boolean bl = pistonExtended = this.bestPistonPos != null && this.isPistonExtended(this.bestPistonPos);
                if (!pistonExtended && distToBase <= distToHole || !(distToHole < distToBase) && !crystal.method_5829().method_994(holeBox)) continue;
                return crystal;
            }
            if (!crystal.method_5829().method_994(holeBox) && !(crystal.method_5649(holeCenterX, (double)holePos.method_10264() + 0.5, holeCenterZ) < 1.0)) continue;
            return crystal;
        }
        return null;
    }

    private void breakCrystal(class_1511 crystal) {
        if (crystal == null || !crystal.method_5805()) {
            return;
        }
        class_243 aim = new class_243(crystal.method_23317(), crystal.method_23318() + (double)crystal.method_17682() * 0.5, crystal.method_23321());
        this.executeWithRotation(Angles.pos(aim), () -> {
            PistonCrystalModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)crystal, (boolean)PistonCrystalModule.mc.field_1724.method_5715()));
            this.swing(class_1268.field_5808, null);
        });
    }

    private void beginPostPushCleanup() {
        if (this.cleanupStage != CleanupStage.NONE) {
            return;
        }
        if (SpeedMineModule.INSTANCE == null || !SpeedMineModule.INSTANCE.isEnabled()) {
            return;
        }
        if (this.bestRedstonePos == null) {
            return;
        }
        this.cleanupRedstonePos = this.bestRedstonePos.method_10062();
        this.mineDelayTimer.reset();
        this.cleanupStage = CleanupStage.WAIT_MINE_DELAY;
    }

    private void updatePostPushCleanup() {
        if (this.cleanupRedstonePos == null) {
            this.clearCleanup();
            return;
        }
        switch (this.cleanupStage.ordinal()) {
            case 0: {
                break;
            }
            case 1: {
                if (!this.mineDelayTimer.passedMs(this.mineDelay.getValue())) {
                    return;
                }
                this.cleanupStage = CleanupStage.MINE_REDSTONE;
                break;
            }
            case 2: {
                class_2680 redstoneState = PistonCrystalModule.mc.field_1687.method_8320(this.cleanupRedstonePos);
                if (redstoneState.method_27852(class_2246.field_10002)) {
                    this.mineBlockRaw(this.cleanupRedstonePos);
                    return;
                }
                this.finishPostPushCleanup();
            }
        }
    }

    private void finishPostPushCleanup() {
        this.clearCleanup();
        this.pistonAttemptTimer.reset();
        this.crystalAttemptTimer.reset();
        this.redstoneAttemptTimer.reset();
        this.placeTimer.reset();
    }

    private void mineBlockRaw(class_2338 pos) {
        if (!this.autoMine.getValue().booleanValue()) {
            return;
        }
        if (pos == null || SpeedMineModule.unbreakable(pos)) {
            return;
        }
        if (SpeedMineModule.INSTANCE != null && SpeedMineModule.INSTANCE.isEnabled()) {
            SpeedMineModule.INSTANCE.mine(pos);
        }
    }

    private boolean doFire(class_2338 holePos) {
        if (PistonCrystalModule.mc.field_1687.method_8320(holePos).method_27852(class_2246.field_10036)) {
            return true;
        }
        class_2338 below = holePos.method_10074();
        if (!PistonCrystalModule.mc.field_1687.method_8320(below).method_45474()) {
            return this.placeBlock(holePos, stack -> stack.method_31574(class_1802.field_8884));
        }
        return false;
    }

    private boolean placeBlock(class_2338 pos, Predicate<class_1799> matcher) {
        class_2680 current = PistonCrystalModule.mc.field_1687.method_8320(pos);
        if (matcher.test(new class_1799((class_1935)current.method_26204().method_8389()))) {
            return true;
        }
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        if (side == null || OyVey.switchManager == null) {
            return false;
        }
        class_243 hit = InteractionUtil.getPlaceHitVec(pos, side);
        Runnable action = () -> {
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(matcher, this.resolveSwitchMode(), this);
            if (!lease.isUsable()) {
                return;
            }
            try {
                InteractionUtil.place(pos, false, class_1268.field_5808, true, side);
            }
            finally {
                OyVey.switchManager.revert(lease);
            }
        };
        this.executeWithRotation(Angles.pos(hit), action);
        return true;
    }

    private boolean placePiston(class_2338 pos, class_2350 pushDir) {
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        if (side == null || OyVey.switchManager == null) {
            return false;
        }
        float yaw = this.dirToYaw(pushDir.method_10153());
        float pitch = this.calcSafePitch(pos);
        Runnable action = () -> {
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(this::isPistonItem, this.resolveSwitchMode(), this);
            if (!lease.isUsable()) {
                return;
            }
            try {
                InteractionUtil.place(pos, false, class_1268.field_5808, true, side);
            }
            finally {
                OyVey.switchManager.revert(lease);
            }
        };
        this.executeWithRotation(new Angles(yaw, pitch), action);
        return true;
    }

    private boolean placeCrystal(class_2338 basePos) {
        if (OyVey.switchManager == null) {
            return false;
        }
        class_3965 hit = new class_3965(new class_243((double)basePos.method_10263() + 0.5, (double)basePos.method_10264() + 1.0, (double)basePos.method_10260() + 0.5), class_2350.field_11036, basePos, false);
        Runnable action = () -> {
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8301), this.resolveSwitchMode(), this);
            if (!lease.isUsable()) {
                return;
            }
            try {
                class_1269 result = PistonCrystalModule.mc.field_1761.method_2896(PistonCrystalModule.mc.field_1724, class_1268.field_5808, hit);
                this.swing(class_1268.field_5808, result);
            }
            finally {
                OyVey.switchManager.revert(lease);
            }
        };
        this.executeWithRotation(hit.method_17784(), action);
        return true;
    }

    private void executeWithRotation(Angles angles, Runnable action) {
        AntiCheatModule.RotateMode mode = this.resolveRotateMode();
        if (!this.rotate.getValue().booleanValue() || angles == null || mode == AntiCheatModule.RotateMode.NONE || OyVey.rotationManager == null) {
            action.run();
            return;
        }
        if (mode == AntiCheatModule.RotateMode.C06) {
            OyVey.rotationManager.rotateC06(angles, 860, action);
            return;
        }
        OyVey.rotationManager.sync(angles, 860, action, mode, this, this::isEnabled);
    }

    private void executeWithRotation(class_243 aim, Runnable action) {
        this.executeWithRotation(Angles.pos(aim), action);
    }

    private boolean canPlace(class_2338 pos) {
        return PistonCrystalModule.mc.field_1687.method_8320(pos).method_45474() && InteractionUtil.getPlaceSide(pos, this.placeRange.getValue()) != null;
    }

    private boolean isWithinPlaceRange(class_243 pos) {
        double range = this.placeRange.getValue();
        return PistonCrystalModule.mc.field_1724.method_33571().method_1025(pos) <= range * range;
    }

    private boolean isCrystalBase(class_2680 state) {
        return state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
    }

    private boolean hasBlockingEntity1x1(class_2338 pos) {
        for (class_1297 entity : PistonCrystalModule.mc.field_1687.method_8390(class_1297.class, new class_238(pos), class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303) continue;
            return true;
        }
        return false;
    }

    private float calcSafePitch(class_2338 pos) {
        double dy = (double)pos.method_10264() + 0.5 - (PistonCrystalModule.mc.field_1724.method_23318() + (double)PistonCrystalModule.mc.field_1724.method_5751());
        double dx = (double)pos.method_10263() + 0.5 - PistonCrystalModule.mc.field_1724.method_23317();
        double dz = (double)pos.method_10260() + 0.5 - PistonCrystalModule.mc.field_1724.method_23321();
        double distance = Math.sqrt(dx * dx + dz * dz);
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, distance)));
        return Math.max(-25.0f, Math.min(25.0f, pitch));
    }

    private float dirToYaw(class_2350 dir) {
        return switch (dir) {
            case class_2350.field_11034 -> -90.0f;
            case class_2350.field_11039 -> 90.0f;
            case class_2350.field_11043 -> 180.0f;
            case class_2350.field_11035 -> 0.0f;
            default -> PistonCrystalModule.mc.field_1724.method_36454();
        };
    }

    private boolean isPistonItem(class_1799 stack) {
        class_1747 blockItem;
        class_1792 class_17922 = stack.method_7909();
        return class_17922 instanceof class_1747 && (blockItem = (class_1747)class_17922).method_7711() instanceof class_2665;
    }

    private boolean hasItem(Predicate<class_1799> matcher) {
        for (int slot = 0; slot < 36; ++slot) {
            if (!matcher.test(PistonCrystalModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return true;
        }
        return false;
    }

    private void swing(class_1268 hand, class_1269 result) {
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                PistonCrystalModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                PistonCrystalModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                PistonCrystalModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                PistonCrystalModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private class_1657 findTarget() {
        return PistonCrystalModule.mc.field_1687.method_18456().stream().filter(player -> player != PistonCrystalModule.mc.field_1724).filter(class_1309::method_5805).filter(player -> !player.method_7325()).filter(player -> !player.method_68878()).filter(player -> OyVey.friendManager == null || !OyVey.friendManager.isFriend((class_1657)player)).filter(player -> PistonCrystalModule.mc.field_1724.method_5858((class_1297)player) <= this.targetRange.getValue() * this.targetRange.getValue()).min(Comparator.comparingDouble((class_1657 player) -> PistonCrystalModule.mc.field_1724.method_5858((class_1297)player)).thenComparingInt(class_1297::method_5628)).orElse(null);
    }

    private AntiCheatModule.RotateMode resolveRotateMode() {
        RotateMode current = this.rotateMode.getValue();
        if (current != RotateMode.DEFAULT) {
            return current.toClientMode();
        }
        AntiCheatModule antiCheat = AntiCheatModule.getInstance();
        return antiCheat == null ? AntiCheatModule.RotateMode.NONE : antiCheat.rotateMode.getValue();
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode current = this.switchMode.getValue();
        if (current != SwitchMode.DEFAULT) {
            return current.toClientMode();
        }
        AntiCheatModule antiCheat = AntiCheatModule.getInstance();
        return antiCheat == null ? AntiCheatModule.SwitchMode.NONE : antiCheat.switchMode.getValue();
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue() || this.bestPistonPos == null) {
            return;
        }
        RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(this.bestPistonPos), this.pistonColor.getValue());
        if (this.bestCrystalBase != null) {
            RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(this.bestCrystalBase), this.crystalColor.getValue());
        }
        if (this.bestRedstonePos != null) {
            RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(this.bestRedstonePos), this.redstoneColor.getValue());
        }
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        AntiCheatModule.RotateMode toClientMode() {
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


        AntiCheatModule.SwitchMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.SwitchMode.NORMAL;
                case 3 -> AntiCheatModule.SwitchMode.SILENT;
                case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
                case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
            };
        }
    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }

    private static enum CleanupStage {
        NONE,
        WAIT_MINE_DELAY,
        MINE_REDSTONE;

    }
}

