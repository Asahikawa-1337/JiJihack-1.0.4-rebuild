/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1304
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1665
 *  net.minecraft.class_1683
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2292
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2879
 *  net.minecraft.class_3532
 *  net.minecraft.class_4050
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1683;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2292;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2879;
import net.minecraft.class_3532;
import net.minecraft.class_4050;

public final class AutoTrapModule
extends Module {
    public static final int ROTATION_PRIORITY = 750;
    public static AutoTrapModule INSTANCE;
    public final Setting<Long> delay = this.num("Delay", Long.valueOf(100L), Long.valueOf(0L), Long.valueOf(500L), 1L);
    public final Setting<TargetMode> targetMode = this.mode("TargetMode", TargetMode.SINGLE);
    public final Setting<HeadMode> blockForHead = this.mode("BlockForHead", HeadMode.OBSIDIAN);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Integer> blocksPer = this.num("BlocksPer", 8, 1, 8);
    public final Setting<Integer> predictTicks = this.num("PredictTicks", 4, 0, 50);
    public final Setting<Boolean> rotate = this.bool("Rotate", false);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<Boolean> yawStep = this.bool("YawStep", false);
    public final Setting<Boolean> whenElytra = this.bool("FallFlying", true);
    public final Setting<Double> steps = this.num("Steps", Double.valueOf(0.05), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Boolean> onlyLooking = this.bool("OnlyLooking", true);
    public final Setting<Double> fov = this.num("Fov", Double.valueOf(20.0), Double.valueOf(0.0), Double.valueOf(360.0), 0.1);
    public final Setting<Integer> priority = this.num("Priority", 10, 0, 100);
    public final Setting<Boolean> autoDisable = this.bool("AutoDisable", false);
    public final Setting<Double> range = this.num("Range", Double.valueOf(5.3), Double.valueOf(1.0), Double.valueOf(8.0), 0.1);
    public final Setting<Boolean> detectMining = this.bool("DetectMining", true);
    public final Setting<Boolean> helper = this.bool("Helper", true);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Boolean> onlyCrawling = this.bool("OnlyCrawling", false);
    public final Setting<Boolean> checkElytra = this.bool("CheckElytra", false);
    public final Setting<Boolean> extend = this.bool("Extend", true);
    public final Setting<Boolean> antiStep = this.bool("AntiStep", true);
    public final Setting<Boolean> onlyBreak = this.bool("OnlyBreak", false);
    public final Setting<Boolean> antiVClip = this.bool("AntiVClip", true);
    public final Setting<Integer> vClipHeight = this.num("VClipHeight", 4, 3, 10);
    public final Setting<Boolean> head = this.bool("Head", true);
    public final Setting<Boolean> headExtend = this.bool("HeadExtend", true);
    public final Setting<Boolean> chestUp = this.bool("ChestUp", true);
    public final Setting<Boolean> onlyBreaking = this.bool("OnlyBreaking", false);
    public final Setting<Boolean> chest = this.bool("Chest", true);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", false);
    public final Setting<Boolean> ignoreCrawling = this.bool("IgnoreCrawling", false);
    public final Setting<Boolean> legs = this.bool("Legs", true);
    public final Setting<Boolean> legAnchor = this.bool("LegAnchor", true);
    public final Setting<Boolean> down = this.bool("Down", false);
    public final Setting<Boolean> onlyHole = this.bool("OnlyHole", false);
    public final Setting<Boolean> skipBedrockHole = this.bool("SkipBedrockHole", true);
    public final Setting<Boolean> breakCrystal = this.bool("Break", true);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", true);
    public final Setting<Boolean> selfGround = this.bool("SelfGround", false);
    private final Timer timer = new Timer();
    private final Set<class_2338> trapPositions = new HashSet<class_2338>();
    private final Set<class_2338> attemptedPositions = new LinkedHashSet<class_2338>();
    private class_1657 target;
    private PendingPlacement pendingPlacement;
    private int progress;

    public AutoTrapModule() {
        super("AutoTrap", "Traps nearby enemies with configurable block layers.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 750 : 0;
    }

    private void configureVisibility() {
        this.rotateMode.setVisibility(value -> this.rotate.getValue());
        this.yawStep.setVisibility(value -> this.rotate.getValue());
        this.yawStep.setParent(this.rotate);
        this.whenElytra.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.whenElytra.setParent(this.yawStep);
        this.steps.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.steps.setParent(this.yawStep);
        this.onlyLooking.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.onlyLooking.setParent(this.yawStep);
        this.fov.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false && this.onlyLooking.getValue() != false);
        this.fov.setParent(this.onlyLooking);
        this.priority.setVisibility(value -> this.rotate.getValue() != false && this.yawStep.getValue() != false);
        this.priority.setParent(this.yawStep);
        this.checkElytra.setParent(this.onlyCrawling);
        this.onlyBreak.setParent(this.antiStep);
        this.vClipHeight.setParent(this.antiVClip);
        this.onlyBreaking.setParent(this.chestUp);
        this.onlyGround.setParent(this.chest);
        this.ignoreCrawling.setParent(this.chest);
        this.legAnchor.setParent(this.legs);
    }

    @Override
    public void onEnable() {
        this.target = null;
        this.pendingPlacement = null;
        this.progress = 0;
        this.trapPositions.clear();
        this.attemptedPositions.clear();
        this.timer.setMs(this.delay.getValue());
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    public void onDisable() {
        this.target = null;
        this.pendingPlacement = null;
        this.progress = 0;
        this.trapPositions.clear();
        this.attemptedPositions.clear();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getDisplayInfo() {
        return this.target == null ? null : this.target.method_5476().getString();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoTrapModule.nullCheck() || AutoTrapModule.mc.field_1761 == null) {
            return;
        }
        if (this.pendingPlacement != null) {
            if (this.isPendingValid(this.pendingPlacement)) {
                return;
            }
            this.pendingPlacement = null;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
        }
        if (this.selfGround.getValue().booleanValue() && !AutoTrapModule.mc.field_1724.method_24828()) {
            return;
        }
        if (this.usingPause.getValue().booleanValue() && AutoTrapModule.mc.field_1724.method_6115()) {
            return;
        }
        if (!this.timer.passedMs(this.delay.getValue())) {
            return;
        }
        this.trapPositions.clear();
        this.attemptedPositions.clear();
        this.progress = 0;
        this.target = null;
        if (this.targetMode.getValue() == TargetMode.SINGLE) {
            class_1657 closest = this.closestEnemy();
            if (closest == null) {
                if (this.autoDisable.getValue().booleanValue()) {
                    this.disable();
                }
                return;
            }
            this.target = closest;
            this.trapTarget(closest);
            return;
        }
        List<class_1657> enemies = this.enemies();
        if (enemies.isEmpty()) {
            if (this.autoDisable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        for (class_1657 enemy : enemies) {
            if (this.pendingPlacement != null || this.progress >= this.blocksPer.getValue()) {
                return;
            }
            this.target = enemy;
            this.trapTarget(enemy);
        }
    }

    private void trapTarget(class_1657 enemy) {
        class_2338 current = enemy.method_24515();
        if (this.onlyHole.getValue().booleanValue() && !this.isHole(current)) {
            return;
        }
        if (this.skipBedrockHole.getValue().booleanValue() && this.isInBedrockHole(enemy)) {
            return;
        }
        if (this.onlyCrawling.getValue().booleanValue() && !this.isCrawling(enemy) && !this.isEligibleElytraTarget(enemy)) {
            return;
        }
        class_243 predicted = this.predict(enemy);
        this.trap(enemy, class_2338.method_49637((double)predicted.field_1352, (double)predicted.field_1351, (double)predicted.field_1350));
    }

    private void trap(class_1657 enemy, class_2338 position) {
        class_2338 offset;
        int chestOffset;
        if (position == null || this.pendingPlacement != null || this.progress >= this.blocksPer.getValue()) {
            return;
        }
        if (!this.trapPositions.add(position.method_10062())) {
            return;
        }
        boolean crawling = this.isCrawling(enemy);
        int headOffset = crawling ? 1 : 2;
        int n = chestOffset = crawling ? 0 : 1;
        if (this.legs.getValue().booleanValue()) {
            for (class_2350 direction : class_2350.class_2353.field_11062) {
                class_2338 leg = position.method_10093(direction);
                if (this.haltAfter(this.tryPlace(leg, this.legAnchor.getValue() != false ? BlockChoice.ANCHOR : BlockChoice.OBSIDIAN))) {
                    return;
                }
                if (!this.needsHelper(leg) || !this.haltAfter(this.tryPlaceObsidian(this.helperFor(leg, null)))) continue;
                return;
            }
        }
        if (this.headExtend.getValue().booleanValue()) {
            for (int x : new int[]{1, 0, -1}) {
                for (int z : new int[]{1, 0, -1}) {
                    offset = position.method_10069(z, 0, (int)x);
                    if (!this.occupies(enemy, offset) || !this.haltAfter(this.tryPlace(offset.method_10086(headOffset), this.headBlockChoice()))) continue;
                    return;
                }
            }
        }
        if (this.head.getValue().booleanValue()) {
            class_2338 headPos = position.method_10086(headOffset);
            if (this.canReplace(headPos) && InteractionUtil.getPlaceSide(headPos, this.placeRange.getValue()) == null) {
                class_2338 support = this.helperFor(headPos, null);
                if (support != null && this.haltAfter(this.tryPlaceObsidian(support))) {
                    return;
                }
                if (support == null && this.haltAfter(this.placeHeadHelper(position, chestOffset))) {
                    return;
                }
            }
            if (this.haltAfter(this.tryPlace(headPos, this.headBlockChoice()))) {
                return;
            }
        }
        if (this.antiStep.getValue().booleanValue() && (!this.onlyBreak.getValue().booleanValue() || this.isMining(position.method_10086(headOffset)))) {
            class_2338 antiStepPos = position.method_10086(3);
            if (this.needsHelper(antiStepPos) && this.haltAfter(this.tryPlaceObsidian(this.helperFor(antiStepPos, class_2350.field_11033)))) {
                return;
            }
            if (this.haltAfter(this.tryPlaceObsidian(antiStepPos))) {
                return;
            }
        }
        if (this.antiVClip.getValue().booleanValue()) {
            class_2338 vclip;
            for (int height = headOffset + 1; height <= this.vClipHeight.getValue() && this.canReplace(vclip = position.method_10086(height)); ++height) {
                if (this.needsHelper(vclip) && this.haltAfter(this.tryPlaceObsidian(this.helperFor(vclip, class_2350.field_11033)))) {
                    return;
                }
                if (!this.haltAfter(this.tryPlaceObsidian(vclip))) continue;
                return;
            }
        }
        if (this.down.getValue().booleanValue()) {
            class_2338 below = position.method_10074();
            if (this.haltAfter(this.tryPlaceObsidian(below))) {
                return;
            }
            if (this.needsHelper(below) && this.haltAfter(this.tryPlaceObsidian(this.helperFor(below, null)))) {
                return;
            }
        }
        if (this.chestUp.getValue().booleanValue()) {
            for (class_2350 direction : class_2350.class_2353.field_11062) {
                if (this.onlyBreaking.getValue().booleanValue() && !this.isMining(position.method_10086(headOffset))) continue;
                class_2338 chestTop = position.method_10093(direction).method_10086(headOffset);
                if (this.haltAfter(this.tryPlaceObsidian(chestTop))) {
                    return;
                }
                if (this.needsHelper(chestTop) && this.haltAfter(this.tryPlaceObsidian(this.helperFor(chestTop, null)))) {
                    return;
                }
                if (!this.needsHelper(chestTop.method_10074()) || !this.haltAfter(this.tryPlaceObsidian(this.helperFor(chestTop.method_10074(), null)))) continue;
                return;
            }
        }
        if (!(!this.chest.getValue().booleanValue() || this.onlyGround.getValue().booleanValue() && !enemy.method_24828() || this.ignoreCrawling.getValue().booleanValue() && crawling)) {
            for (class_2350 direction : class_2350.class_2353.field_11062) {
                class_2338 chestPos = position.method_10093(direction).method_10086(chestOffset);
                if (this.haltAfter(this.tryPlaceObsidian(chestPos))) {
                    return;
                }
                if (this.needsHelper(chestPos) && this.haltAfter(this.tryPlaceObsidian(this.helperFor(chestPos, null)))) {
                    return;
                }
                if (!this.needsHelper(chestPos.method_10074()) || !this.haltAfter(this.tryPlaceObsidian(this.helperFor(chestPos.method_10074(), null)))) continue;
                return;
            }
        }
        if (this.extend.getValue().booleanValue()) {
            int[] nArray = new int[]{1, 0, -1};
            int n2 = nArray.length;
            for (int i = 0; i < n2; ++i) {
                Object x;
                x = nArray[i];
                for (int z : new int[]{1, 0, -1}) {
                    offset = position.method_10069((int)x, 0, z);
                    if (this.occupies(enemy, offset)) {
                        this.trap(enemy, offset);
                    }
                    if (this.pendingPlacement == null && this.progress < this.blocksPer.getValue()) continue;
                    return;
                }
            }
        }
    }

    private PlacementResult placeHeadHelper(class_2338 position, int chestOffset) {
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            class_2338 side = position.method_10093(direction).method_10086(chestOffset);
            if (!this.canPlace(side)) continue;
            return this.tryPlaceObsidian(side);
        }
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            class_2338 sideBelow = position.method_10093(direction).method_10086(chestOffset).method_10074();
            if (!this.canPlace(sideBelow)) continue;
            return this.tryPlaceObsidian(sideBelow);
        }
        return PlacementResult.SKIPPED;
    }

    private PlacementResult tryPlaceObsidian(class_2338 position) {
        return this.tryPlace(position, BlockChoice.OBSIDIAN);
    }

    private PlacementResult tryPlace(class_2338 position, BlockChoice requestedChoice) {
        if (position == null || this.pendingPlacement != null || this.progress >= this.blocksPer.getValue()) {
            return PlacementResult.SKIPPED;
        }
        class_2338 immutable = position.method_10062();
        if (this.attemptedPositions.contains(immutable) || this.detectMining.getValue().booleanValue() && this.isMining(immutable) || !this.canPlace(immutable)) {
            return PlacementResult.SKIPPED;
        }
        BlockChoice choice = this.resolveChoice(requestedChoice);
        if (choice == null) {
            return PlacementResult.SKIPPED;
        }
        class_2350 support = InteractionUtil.getPlaceSide(immutable, this.placeRange.getValue());
        if (support == null) {
            return PlacementResult.SKIPPED;
        }
        class_243 hit = InteractionUtil.getPlaceHitVec(immutable, support);
        this.attemptedPositions.add(immutable);
        if (this.advanceYawStep(hit)) {
            return PlacementResult.PENDING;
        }
        RotationRequest request = this.rotationRequest();
        PendingPlacement placement = new PendingPlacement(immutable, support, choice);
        if (request == RotationRequest.NONE) {
            return this.placeNow(placement) ? PlacementResult.PLACED : PlacementResult.SKIPPED;
        }
        if (request == RotationRequest.C06) {
            boolean[] placed = new boolean[]{false};
            OyVey.rotationManager.rotateC06(Angles.pos(hit), this.effectivePriority(), () -> {
                placed[0] = this.placeNow(placement);
            });
            return placed[0] ? PlacementResult.PLACED : PlacementResult.SKIPPED;
        }
        this.pendingPlacement = placement;
        OyVey.rotationManager.sync(Angles.pos(hit), this.effectivePriority(), () -> {
            try {
                this.placeNow(placement);
            }
            finally {
                if (this.pendingPlacement == placement) {
                    this.pendingPlacement = null;
                }
            }
        }, request.toClientMode(), this, () -> this.isPendingValid(placement));
        return PlacementResult.PENDING;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean placeNow(PendingPlacement placement) {
        if (!this.isEnabled() || AutoTrapModule.nullCheck() || !this.canPlace(placement.position())) {
            return false;
        }
        if (this.breakCrystal.getValue().booleanValue()) {
            this.breakCrystals(placement.position());
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null) {
            return false;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> this.matchesChoice((class_1799)stack, placement.choice()), mode, this);
        if (!lease.isUsable()) {
            return false;
        }
        try {
            if (!this.matchesChoice(AutoTrapModule.mc.field_1724.method_6047(), placement.choice())) {
                boolean bl = false;
                return bl;
            }
            boolean placed = InteractionUtil.place(placement.position(), false, class_1268.field_5808, true, placement.support());
            if (placed) {
                this.swing(class_1268.field_5808);
                ++this.progress;
                this.timer.reset();
            }
            boolean bl = placed;
            return bl;
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private boolean isPendingValid(PendingPlacement placement) {
        return this.isEnabled() && placement != null && this.pendingPlacement == placement && this.canPlace(placement.position()) && this.resolveChoice(placement.choice()) != null && InteractionUtil.getPlaceSide(placement.position(), this.placeRange.getValue()) != null;
    }

    private boolean advanceYawStep(class_243 hit) {
        if (!this.shouldYawStep() || !this.onlyLooking.getValue().booleanValue() || OyVey.rotationManager == null) {
            return false;
        }
        Angles targetAngles = Angles.pos(hit);
        if (OyVey.rotationManager.inFov(targetAngles, this.fov.getValue().floatValue())) {
            return false;
        }
        float fraction = this.steps.getValue().floatValue();
        float yaw = OyVey.rotationManager.getServerYaw();
        float pitch = OyVey.rotationManager.getServerPitch();
        Angles next = new Angles(yaw + class_3532.method_15393((float)(targetAngles.yRot() - yaw)) * fraction, pitch + (targetAngles.xRot() - pitch) * fraction);
        OyVey.rotationManager.sync(next, this.effectivePriority(), () -> {}, AntiCheatModule.RotateMode.SMOOTH, this, this::isEnabled);
        return true;
    }

    private boolean haltAfter(PlacementResult result) {
        return result == PlacementResult.PENDING || this.pendingPlacement != null || this.progress >= this.blocksPer.getValue();
    }

    private class_2338 helperFor(class_2338 position, class_2350 ignoredDirection) {
        if (!this.helper.getValue().booleanValue() || position == null) {
            return null;
        }
        for (class_2350 direction : class_2350.values()) {
            if (direction == ignoredDirection) continue;
            class_2338 candidate = position.method_10093(direction);
            if (this.detectMining.getValue().booleanValue() && this.isMining(candidate) || !this.canPlace(candidate)) continue;
            return candidate;
        }
        return null;
    }

    private boolean needsHelper(class_2338 position) {
        return position != null && this.canReplace(position) && InteractionUtil.getPlaceSide(position, this.placeRange.getValue()) == null;
    }

    private boolean canPlace(class_2338 position) {
        return position != null && this.canReplace(position) && !this.hasBlockingEntity(position) && InteractionUtil.getPlaceSide(position, this.placeRange.getValue()) != null;
    }

    private boolean canReplace(class_2338 position) {
        if (position == null || !AutoTrapModule.mc.field_1687.method_8320(position).method_45474()) {
            return false;
        }
        return AutoTrapModule.mc.field_1724.method_33571().method_1025(class_243.method_24953((class_2382)position)) <= this.placeRange.getValue() * this.placeRange.getValue();
    }

    private boolean hasBlockingEntity(class_2338 position) {
        for (class_1297 entity : AutoTrapModule.mc.field_1687.method_8390(class_1297.class, new class_238(position), class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303 || entity instanceof class_1683 || entity instanceof class_1665 || entity instanceof class_1511 && this.breakCrystal.getValue().booleanValue()) continue;
            return true;
        }
        return false;
    }

    private void breakCrystals(class_2338 position) {
        if (this.usingPause.getValue().booleanValue() && AutoTrapModule.mc.field_1724.method_6115()) {
            return;
        }
        for (class_1511 crystal : AutoTrapModule.mc.field_1687.method_8390(class_1511.class, new class_238(position), class_1297::method_5805)) {
            if (AutoTrapModule.mc.field_1724.method_5858((class_1297)crystal) > 36.0) continue;
            AutoTrapModule.mc.field_1761.method_2918((class_1657)AutoTrapModule.mc.field_1724, (class_1297)crystal);
            this.swing(class_1268.field_5808);
        }
    }

    private BlockChoice headBlockChoice() {
        return switch (this.blockForHead.getValue().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> BlockChoice.OBSIDIAN;
            case 1 -> BlockChoice.ANCHOR;
            case 2 -> BlockChoice.WEB;
            case 3 -> BlockChoice.CONCRETE;
        };
    }

    private BlockChoice resolveChoice(BlockChoice requested) {
        if (requested != BlockChoice.OBSIDIAN && this.hasChoice(requested)) {
            return requested;
        }
        return this.hasChoice(BlockChoice.OBSIDIAN) ? BlockChoice.OBSIDIAN : null;
    }

    private boolean hasChoice(BlockChoice choice) {
        if (this.matchesChoice(AutoTrapModule.mc.field_1724.method_6047(), choice)) {
            return true;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (mode == AntiCheatModule.SwitchMode.NONE) {
            return false;
        }
        int limit = mode == AntiCheatModule.SwitchMode.INVENTORY ? 36 : 9;
        for (int slot = 0; slot < limit; ++slot) {
            if (!this.matchesChoice(AutoTrapModule.mc.field_1724.method_31548().method_5438(slot), choice)) continue;
            return true;
        }
        return false;
    }

    private boolean matchesChoice(class_1799 stack, BlockChoice choice) {
        if (stack == null || stack.method_7960()) {
            return false;
        }
        return switch (choice.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> stack.method_31574(class_1802.field_8281);
            case 1 -> stack.method_31574(class_1802.field_23141);
            case 2 -> stack.method_31574(class_1802.field_8786);
            case 3 -> {
                class_1747 blockItem;
                class_1792 var4_3 = stack.method_7909();
                yield var4_3 instanceof class_1747 && (blockItem = (class_1747)var4_3).method_7711() instanceof class_2292;
            }
        };
    }

    private class_1657 closestEnemy() {
        class_1657 closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (class_1657 player : this.enemies()) {
            double distance = AutoTrapModule.mc.field_1724.method_5858((class_1297)player);
            if (!(distance < closestDistance)) continue;
            closestDistance = distance;
            closest = player;
        }
        return closest;
    }

    private List<class_1657> enemies() {
        double radius = this.range.getValue();
        double radiusSqr = radius * radius;
        ArrayList<class_1657> result = new ArrayList<class_1657>();
        for (class_1657 player : AutoTrapModule.mc.field_1687.method_8390(class_1657.class, AutoTrapModule.mc.field_1724.method_5829().method_1014(radius), class_1297::method_5805)) {
            if (player == AutoTrapModule.mc.field_1724 || player.method_7325() || player.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !(AutoTrapModule.mc.field_1724.method_5858((class_1297)player) <= radiusSqr)) continue;
            result.add(player);
        }
        return result;
    }

    private class_243 predict(class_1657 player) {
        int ticks = this.predictTicks.getValue();
        if (ticks <= 0) {
            return player.method_73189();
        }
        class_238 box = CrystalPrediction.predict((class_1937)AutoTrapModule.mc.field_1687, player, ticks, new CrystalPrediction.Settings(false, 1.0, 1.0, 1.0));
        return new class_243((box.field_1323 + box.field_1320) * 0.5, box.field_1322, (box.field_1321 + box.field_1324) * 0.5);
    }

    private boolean isEligibleElytraTarget(class_1657 player) {
        return this.checkElytra.getValue() != false && player.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) && (AutoTrapModule.mc.field_1724.method_23318() >= player.method_23318() + 1.0 || player.method_6128());
    }

    private boolean occupies(class_1657 player, class_2338 position) {
        return position != null && !AutoTrapModule.mc.field_1724.method_5829().method_994(new class_238(position)) && player.method_5829().method_994(new class_238(position));
    }

    private boolean isCrawling(class_1657 player) {
        return player.method_18376() == class_4050.field_18079 && !player.method_5799();
    }

    private boolean isMining(class_2338 position) {
        return position != null && (position.equals((Object)SpeedMineModule.getBreakPos()) || position.equals((Object)SpeedMineModule.secondPos));
    }

    private boolean isHole(class_2338 position) {
        int hardSides = 0;
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            if (!this.isHardHoleBlock(position.method_10093(direction))) continue;
            ++hardSides;
        }
        return hardSides > 3 && !AutoTrapModule.mc.field_1687.method_8320(position.method_10074()).method_26220((class_1922)AutoTrapModule.mc.field_1687, position.method_10074()).method_1110();
    }

    private boolean isInBedrockHole(class_1657 player) {
        class_2338 position = player.method_24515();
        if (!AutoTrapModule.mc.field_1687.method_8320(position.method_10074()).method_27852(class_2246.field_9987)) {
            return false;
        }
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            if (AutoTrapModule.mc.field_1687.method_8320(position.method_10093(direction)).method_27852(class_2246.field_9987)) continue;
            return false;
        }
        return true;
    }

    private boolean isHardHoleBlock(class_2338 position) {
        class_2248 block = AutoTrapModule.mc.field_1687.method_8320(position).method_26204();
        return block == class_2246.field_9987 || block == class_2246.field_10540 || block == class_2246.field_10443 || block == class_2246.field_22108 || block == class_2246.field_22423 || block == class_2246.field_23152 || block == class_2246.field_22109 || block == class_2246.field_10535;
    }

    private boolean shouldYawStep() {
        return this.rotate.getValue() != false && this.yawStep.getValue() != false && (this.whenElytra.getValue() != false || !AutoTrapModule.mc.field_1724.method_6128());
    }

    private int effectivePriority() {
        return 750 + this.priority.getValue();
    }

    private RotationRequest rotationRequest() {
        if (!this.rotate.getValue().booleanValue() || OyVey.rotationManager == null) {
            return RotationRequest.NONE;
        }
        if (this.shouldYawStep()) {
            return RotationRequest.SMOOTH;
        }
        return switch (this.resolveRotateMode().ordinal()) {
            default -> throw new MatchException(null, null);
            case 4 -> RotationRequest.C06;
            case 2 -> RotationRequest.SMOOTH;
            case 3 -> RotationRequest.ONTICK;
            case 0, 1 -> RotationRequest.NONE;
        };
    }

    private RotateMode resolveRotateMode() {
        RotateMode configured = this.rotateMode.getValue();
        if (configured != RotateMode.DEFAULT) {
            return configured;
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

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode configured = this.switchMode.getValue();
        if (configured != SwitchMode.DEFAULT) {
            return configured.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    private void swing(class_1268 hand) {
        if (AutoTrapModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoTrapModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoTrapModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (AutoTrapModule.mc.field_1724.field_3944 == null) break;
                AutoTrapModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoTrapModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    public static enum TargetMode {
        SINGLE,
        MULTI;

    }

    public static enum HeadMode {
        OBSIDIAN,
        ANCHOR,
        WEB,
        CONCRETE;

    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;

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

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }

    private record PendingPlacement(class_2338 position, class_2350 support, BlockChoice choice) {
    }

    private static enum BlockChoice {
        OBSIDIAN,
        ANCHOR,
        WEB,
        CONCRETE;

    }

    private static enum PlacementResult {
        SKIPPED,
        PLACED,
        PENDING;

    }

    private static enum RotationRequest {
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 1 -> AntiCheatModule.RotateMode.SMOOTH;
                case 2 -> AntiCheatModule.RotateMode.ONTICK;
                case 3 -> AntiCheatModule.RotateMode.C06;
                case 0 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }
}

