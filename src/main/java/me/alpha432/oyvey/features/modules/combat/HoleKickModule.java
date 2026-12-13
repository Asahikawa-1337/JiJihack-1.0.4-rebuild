/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_1812
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_247
 *  net.minecraft.class_259
 *  net.minecraft.class_2596
 *  net.minecraft.class_265
 *  net.minecraft.class_2665
 *  net.minecraft.class_2671
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2824
 *  net.minecraft.class_2848
 *  net.minecraft.class_2848$class_2849
 *  net.minecraft.class_2879
 *  net.minecraft.class_3532
 *  net.minecraft.class_465
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.player.AutoPotModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1812;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_247;
import net.minecraft.class_259;
import net.minecraft.class_2596;
import net.minecraft.class_265;
import net.minecraft.class_2665;
import net.minecraft.class_2671;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2824;
import net.minecraft.class_2848;
import net.minecraft.class_2879;
import net.minecraft.class_3532;
import net.minecraft.class_465;
import net.minecraft.class_9334;

public class HoleKickModule
extends Module {
    public static final int ROTATION_PRIORITY = 800;
    public static HoleKickModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.BREAK);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(6.0), Double.valueOf(2.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(6.0), Double.valueOf(2.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> delay = this.num("Delay", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(500.0), 1.0);
    public final Setting<Double> redstoneDelay = this.num("RedstoneDelay", Double.valueOf(150.0), Double.valueOf(50.0), Double.valueOf(1000.0), 10.0);
    public final Setting<Boolean> rotate = this.bool("Rotate", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Boolean> pauseOnMove = this.bool("PauseOnMove", false);
    public final Setting<Boolean> pauseOnUse = this.bool("PauseOnUse", true);
    public final Setting<Boolean> eatPause = this.bool("EatPause", true);
    public final Setting<Boolean> containerPause = this.bool("ContainerPause", true);
    public final Setting<MoveFixMode> moveFix = this.mode("MoveFix", MoveFixMode.OFF);
    public final Setting<Boolean> breakCrystal = this.bool("BreakCrystal", true);
    public final Setting<ExplodeMode> explodeMode = this.mode("ExplodeMode", ExplodeMode.PACKET);
    public final Setting<Boolean> sidePush = this.bool("SidePush", true);
    public final Setting<Long> sidePushDelay = this.num("SidePushDelay", Long.valueOf(200L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Double> sidePushMin = this.num("MinExposure", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(100.0), 5.0);
    public final Setting<Double> sidePushMax = this.num("MaxExposure", Double.valueOf(70.0), Double.valueOf(0.0), Double.valueOf(100.0), 5.0);
    public final Setting<Boolean> bedrockPush = this.bool("BedrockPush", true);
    public final Setting<Long> bedrockDelay = this.num("BedrockDelay", Long.valueOf(200L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Boolean> autoMine = this.bool("AutoMine", true);
    public final Setting<MineTarget> mineTarget = this.mode("MineTarget", MineTarget.PISTON);
    public final Setting<Double> mineDelay = this.num("MineDelay", Double.valueOf(200.0), Double.valueOf(0.0), Double.valueOf(500.0), 10.0);
    public final Setting<Boolean> savePiston = this.bool("SavePiston", false);
    public final Setting<Integer> tryCount = this.num("TryCount", 3, 1, 20);
    public final Setting<Double> updateDelay = this.num("UpdateDelay", Double.valueOf(2000.0), Double.valueOf(500.0), Double.valueOf(10000.0), 100.0);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> pistonColor = this.color("PistonColor", new Color(98, 207, 216, 21));
    public final Setting<Color> pistonOutline = this.color("PistonOutline", new Color(105, 216, 216, 255));
    public final Setting<Color> redstoneColor = this.color("RedstoneColor", new Color(98, 207, 216, 21));
    public final Setting<Color> redstoneOutline = this.color("RedstoneOutline", new Color(105, 216, 216, 255));
    private final Timer timer = new Timer();
    private final Timer pushActionTimer = new Timer();
    private final Timer bedrockTimer = new Timer();
    private final Timer sidePushTimer = new Timer();
    private class_1657 currentTarget;
    private boolean isPushing;
    private class_2338 renderPistonPos;
    private class_2338 renderRedstonePos;
    private final Map<UUID, ActivePlan> targetPlans = new HashMap<UUID, ActivePlan>();
    private final Map<UUID, Integer> playerTryCountMap = new HashMap<UUID, Integer>();
    private final Map<UUID, Long> playerCooldownMap = new HashMap<UUID, Long>();
    private final Map<class_2338, Long> poweredPistons = new HashMap<class_2338, Long>();
    private boolean wasSprinting = false;
    private UUID pushWaitId;
    private int pushWaitRemain;
    private static final int PUSH_WAIT_TICKS = 3;
    private static final double[] EXPOSURE_SAMPLES;

    public HoleKickModule() {
        super("BlockOuter", "Violently kicks enemies out of holes using pistons.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    private void configureVisibility() {
        this.targetRange.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.placeRange.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.delay.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.redstoneDelay.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.rotate.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.rotateMode.setVisibility(v -> this.page.getValue() == Page.GENERAL && this.rotate.getValue() != false);
        this.switchMode.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.swingMode.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.pauseOnMove.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.pauseOnUse.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.eatPause.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.containerPause.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.moveFix.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.breakCrystal.setVisibility(v -> this.page.getValue() == Page.BREAK);
        this.explodeMode.setVisibility(v -> this.page.getValue() == Page.BREAK && this.breakCrystal.getValue() != false);
        this.sidePush.setVisibility(v -> this.page.getValue() == Page.SPECIAL);
        this.sidePushDelay.setVisibility(v -> this.page.getValue() == Page.SPECIAL && this.sidePush.getValue() != false);
        this.sidePushMin.setVisibility(v -> this.page.getValue() == Page.SPECIAL && this.sidePush.getValue() != false);
        this.sidePushMax.setVisibility(v -> this.page.getValue() == Page.SPECIAL && this.sidePush.getValue() != false);
        this.bedrockPush.setVisibility(v -> this.page.getValue() == Page.SPECIAL);
        this.bedrockDelay.setVisibility(v -> this.page.getValue() == Page.SPECIAL && this.bedrockPush.getValue() != false);
        this.autoMine.setVisibility(v -> this.page.getValue() == Page.MINING);
        this.mineTarget.setVisibility(v -> this.page.getValue() == Page.MINING && this.autoMine.getValue() != false);
        this.mineDelay.setVisibility(v -> this.page.getValue() == Page.MINING && this.autoMine.getValue() != false);
        this.savePiston.setVisibility(v -> this.page.getValue() == Page.MINING);
        this.tryCount.setVisibility(v -> this.page.getValue() == Page.MINING && this.savePiston.getValue() != false);
        this.updateDelay.setVisibility(v -> this.page.getValue() == Page.MINING && this.savePiston.getValue() != false);
        this.render.setVisibility(v -> this.page.getValue() == Page.RENDER);
        this.pistonColor.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.pistonOutline.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.redstoneColor.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.redstoneOutline.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
    }

    public boolean isActive() {
        return this.isEnabled() && this.isPushing && this.currentTarget != null;
    }

    public boolean isHoleKickTarget(class_2338 pos) {
        if (!this.isEnabled() || !this.isPushing || pos == null) {
            return false;
        }
        class_2338 currentTargetBlock = this.mineTarget.getValue() == MineTarget.PISTON ? this.renderPistonPos : this.renderRedstonePos;
        return pos.equals((Object)currentTargetBlock);
    }

    @Override
    public void onEnable() {
        this.currentTarget = null;
        this.isPushing = false;
        this.renderPistonPos = null;
        this.renderRedstonePos = null;
        this.targetPlans.clear();
        this.playerTryCountMap.clear();
        this.playerCooldownMap.clear();
        this.poweredPistons.clear();
        this.pushActionTimer.reset();
        this.bedrockTimer.reset();
        this.sidePushTimer.reset();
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

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        AutoPotModule autoPot;
        if (HoleKickModule.nullCheck()) {
            return;
        }
        if (!this.timer.passedMs(this.delay.getValue().longValue())) {
            return;
        }
        if (this.pauseOnMove.getValue().booleanValue() && this.isMoving()) {
            return;
        }
        if (this.pauseOnUse.getValue().booleanValue() && HoleKickModule.mc.field_1724.method_6115()) {
            return;
        }
        if (this.containerPause.getValue().booleanValue() && HoleKickModule.mc.field_1755 instanceof class_465) {
            this.isPushing = false;
            return;
        }
        if (this.shouldEatPause()) {
            this.isPushing = false;
            return;
        }
        AutoPotModule autoPotModule = autoPot = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(AutoPotModule.class);
        if (autoPot != null && autoPot.isEnabled() && autoPot.isActivelyThrowing()) {
            return;
        }
        if (!this.hasItem(class_1802.field_8249) && !this.hasItem(class_1802.field_8105)) {
            this.isPushing = false;
            this.renderPistonPos = null;
            return;
        }
        if (!this.hasItem(class_1802.field_8793)) {
            this.isPushing = false;
            this.renderRedstonePos = null;
            return;
        }
        this.timer.reset();
        this.currentTarget = null;
        this.isPushing = false;
        List<class_1657> enemies = this.getEnemies();
        if (enemies.isEmpty()) {
            this.renderPistonPos = null;
            this.renderRedstonePos = null;
            this.targetPlans.clear();
            return;
        }
        if (this.savePiston.getValue().booleanValue()) {
            this.cleanupRecords(enemies);
        }
        long now = System.currentTimeMillis();
        this.targetPlans.entrySet().removeIf(e -> now - ((ActivePlan)e.getValue()).lastActiveTime > 2500L);
        this.poweredPistons.entrySet().removeIf(e -> now - (Long)e.getValue() > this.redstoneDelay.getValue().longValue() * 2L);
        for (class_1657 target : enemies) {
            boolean planIntersects;
            UUID id = target.method_5667();
            ActivePlan existingPlan = this.targetPlans.get(id);
            List<class_2338> burrowBlocks = this.getBurrowBlocks(target);
            if (burrowBlocks.isEmpty()) {
                this.pushWaitId = null;
                this.targetPlans.remove(id);
                continue;
            }
            int lowerBodyY = class_3532.method_15357((double)target.method_5829().field_1322);
            boolean isUpperBuried = false;
            boolean hasBedrock = false;
            for (class_2338 b : burrowBlocks) {
                if (b.method_10264() > lowerBodyY) {
                    isUpperBuried = true;
                }
                if (!HoleKickModule.mc.field_1687.method_8320(b).method_27852(class_2246.field_9987)) continue;
                hasBedrock = true;
            }
            boolean bl = planIntersects = existingPlan != null && new class_238(existingPlan.burrowOrigin).method_1014(1.6).method_994(target.method_5829());
            if (!(!this.isEscaped(target.method_24515()) || planIntersects || this.sidePush.getValue().booleanValue() && this.isSidePushTarget(target) || hasBedrock)) {
                this.targetPlans.remove(id);
                if (!this.savePiston.getValue().booleanValue()) continue;
                this.clearRecord(target);
                continue;
            }
            if (id.equals(this.pushWaitId)) {
                if (this.pushWaitRemain > 0) {
                    --this.pushWaitRemain;
                    this.currentTarget = target;
                    this.isPushing = true;
                    return;
                }
                this.pushWaitId = null;
            }
            if (this.isOnCooldown(target)) continue;
            if (this.bedrockPush.getValue().booleanValue() && hasBedrock) {
                List<class_2338> bedrockBodyCells = this.getBodyCells(target);
                boolean fullyInBedrock = true;
                for (class_2338 c : bedrockBodyCells) {
                    if (HoleKickModule.mc.field_1687.method_8320(c).method_51366()) continue;
                    fullyInBedrock = false;
                    break;
                }
                if (fullyInBedrock) {
                    this.targetPlans.remove(id);
                    if (!this.savePiston.getValue().booleanValue()) continue;
                    this.clearRecord(target);
                    continue;
                }
                if (this.bedrockTimer.passedMs(this.bedrockDelay.getValue()) && this.tryBedrockPush(target, burrowBlocks)) {
                    this.bedrockTimer.reset();
                    this.currentTarget = target;
                    this.isPushing = true;
                    return;
                }
            }
            if (isUpperBuried) {
                if (!this.sidePush.getValue().booleanValue() || !this.isSidePushTarget(target) || !this.sidePushTimer.passedMs(this.sidePushDelay.getValue()) || !this.trySidePush(target)) continue;
                this.sidePushTimer.reset();
                this.currentTarget = target;
                this.isPushing = true;
                return;
            }
            List<PushCandidate> candidates = this.findViableCandidates(target, burrowBlocks);
            if (candidates.isEmpty() || !this.doPushSmart(target, candidates)) continue;
            this.currentTarget = target;
            this.isPushing = true;
            return;
        }
        if (!this.isPushing) {
            this.renderPistonPos = null;
            this.renderRedstonePos = null;
        }
    }

    private List<PushCandidate> findViableCandidates(class_1657 target, List<class_2338> burrowBlocks) {
        ArrayList<PushCandidate> candidates = new ArrayList<PushCandidate>();
        HashSet<class_2338> burrowSet = new HashSet<class_2338>(burrowBlocks);
        ArrayList<ValidGapRoute> validGapRoutes = new ArrayList<ValidGapRoute>();
        for (class_2350 pushDir : class_2350.class_2353.field_11062) {
            class_2350 placeDir = pushDir.method_10153();
            for (class_2338 bPos : burrowBlocks) {
                class_2338 exitVertical;
                class_2338 behind = bPos.method_10093(placeDir);
                if (burrowSet.contains(behind)) continue;
                class_2338 cursor = bPos.method_10093(pushDir);
                for (int depth = 0; burrowSet.contains(cursor) && depth < 6; ++depth) {
                    cursor = cursor.method_10093(pushDir);
                }
                class_2338 exit = cursor;
                boolean ceilingBlocked = HoleKickModule.mc.field_1687.method_8320(bPos.method_10086(2)).method_51366();
                class_2338 class_23382 = exitVertical = ceilingBlocked ? exit.method_10074() : exit.method_10084();
                if (HoleKickModule.mc.field_1687.method_8320(exit).method_51366() || HoleKickModule.mc.field_1687.method_8320(exitVertical).method_51366()) continue;
                validGapRoutes.add(new ValidGapRoute(pushDir, placeDir, bPos, exit));
            }
        }
        if (validGapRoutes.isEmpty()) {
            return candidates;
        }
        ArrayList<PushCandidate> directKickouts = new ArrayList<PushCandidate>();
        for (ValidGapRoute route : validGapRoutes) {
            class_2338 pistonPos = route.basePos.method_10093(route.placeDir).method_10084();
            if (!this.isPistonSlotViable(pistonPos, route.placeDir) || !this.isEntireBodyClear(target, burrowBlocks, route.pushDir, route.basePos)) continue;
            directKickouts.add(new PushCandidate(route.pushDir, route.placeDir, route.basePos, route.exitPos, true));
        }
        if (!directKickouts.isEmpty()) {
            return directKickouts;
        }
        for (ValidGapRoute route : validGapRoutes) {
            class_2350 targetPushDir = route.pushDir;
            class_2350 perpA = targetPushDir.method_10170();
            class_2350 perpB = targetPushDir.method_10160();
            for (class_2338 bPos : burrowBlocks) {
                if (this.dotPerp(bPos.method_10059((class_2382)route.basePos), perpA) == 0) continue;
                for (class_2350 alignDir : new class_2350[]{perpA, perpB}) {
                    class_2350 alignPlaceDir;
                    class_2338 alignPistonPos;
                    class_2338 targetLinePos = bPos.method_10093(alignDir);
                    if (this.dotPerp(targetLinePos.method_10059((class_2382)route.basePos), perpA) != 0 || !this.isPistonSlotViable(alignPistonPos = bPos.method_10093(alignPlaceDir = alignDir.method_10153()).method_10084(), alignPlaceDir)) continue;
                    candidates.add(new PushCandidate(alignDir, alignPlaceDir, bPos, targetLinePos, false));
                }
            }
        }
        return candidates;
    }

    private boolean isEntireBodyClear(class_1657 target, List<class_2338> burrowBlocks, class_2350 pushDir, class_2338 lineBase) {
        class_2350 perp = pushDir.method_10170();
        for (class_2338 b : burrowBlocks) {
            if (this.dotPerp(b.method_10059((class_2382)lineBase), perp) == 0) continue;
            class_2338 checkAhead = b.method_10093(pushDir);
            while (burrowBlocks.contains(checkAhead)) {
                checkAhead = checkAhead.method_10093(pushDir);
            }
            if (!HoleKickModule.mc.field_1687.method_8320(checkAhead).method_51366()) continue;
            return false;
        }
        return true;
    }

    private int dotPerp(class_2338 diff, class_2350 perp) {
        return diff.method_10263() * perp.method_10148() + diff.method_10260() * perp.method_10165();
    }

    private boolean doPushSmart(class_1657 target, List<PushCandidate> candidates) {
        ActivePlan plan = this.targetPlans.get(target.method_5667());
        for (PushCandidate c2 : candidates) {
            class_2680 pState;
            class_2338 pistonPos;
            double score = 0.0;
            score = c2.isKickout ? (score += 5000.0) : (score += 1000.0);
            if (plan != null && c2.placeDir == plan.pushDir) {
                score += 500.0;
            }
            if (plan != null && c2.placeDir == plan.pushDir.method_10153()) {
                score -= 9999.0;
            }
            int extended = this.openSidesExtended(c2.exitPos, c2.placeDir);
            score += (double)(extended * 40);
            if (extended == 0) {
                score -= 150.0;
            }
            if (this.canPlaceBlockStrict(pistonPos = c2.basePos.method_10093(c2.placeDir).method_10084())) {
                score += 25.0;
            }
            if (InteractionUtil.getPlaceSide(pistonPos, this.placeRange.getValue()) != null) {
                score += 15.0;
            }
            if ((pState = HoleKickModule.mc.field_1687.method_8320(pistonPos)).method_26204() instanceof class_2665 && this.checkPistonFacing(pistonPos, c2.placeDir)) {
                score += 150.0;
            }
            c2.score = score;
        }
        candidates.sort(Comparator.comparingDouble(c -> -c.score));
        for (PushCandidate best : candidates) {
            class_2338 pistonPos = best.basePos.method_10093(best.placeDir).method_10084();
            class_2680 state = HoleKickModule.mc.field_1687.method_8320(pistonPos);
            if (state.method_26204() instanceof class_2665) {
                if (!this.checkPistonFacing(pistonPos, best.placeDir)) {
                    if (!this.autoMine.getValue().booleanValue()) continue;
                    this.breakTargetInstant(pistonPos);
                    continue;
                }
                this.renderPistonPos = pistonPos;
                class_2338 powerPos = this.findAdjacentRedstone(pistonPos);
                this.bindPlan(target, best.placeDir, best.basePos);
                if (powerPos != null) {
                    this.renderRedstonePos = powerPos;
                    if (this.autoMine.getValue().booleanValue()) {
                        class_2338 targetToMine = this.mineTarget.getValue() == MineTarget.PISTON ? pistonPos : powerPos;
                        this.prepareSpeedMine(targetToMine);
                        if (this.pushActionTimer.passedMs(this.mineDelay.getValue().longValue())) {
                            this.breakTargetInstant(targetToMine);
                            this.recordTry(target);
                        }
                    }
                    return true;
                }
                if (this.doPower(pistonPos, best.placeDir, best.basePos)) {
                    this.pushActionTimer.reset();
                    this.recordTry(target);
                    return true;
                }
            }
            if (this.tooCloseToSelf(pistonPos, target)) continue;
            this.clearCrystalAt(pistonPos);
            if (!this.canPlaceBlockStrict(pistonPos)) continue;
            if (InteractionUtil.getPlaceSide(pistonPos, this.placeRange.getValue()) == null && this.downPower(pistonPos, best.basePos, best.placeDir)) break;
            this.bindPlan(target, best.placeDir, best.basePos);
            this.doPiston(best.placeDir, pistonPos, best.basePos);
            this.pushActionTimer.reset();
            this.recordTry(target);
            return true;
        }
        return false;
    }

    private void bindPlan(class_1657 target, class_2350 dir, class_2338 origin) {
        ActivePlan plan = this.targetPlans.computeIfAbsent(target.method_5667(), u -> new ActivePlan(dir, origin.method_10062()));
        plan.lastActiveTime = System.currentTimeMillis();
    }

    private int openSidesExtended(class_2338 pos, class_2350 exclude) {
        int open = 0;
        for (class_2350 d : class_2350.class_2353.field_11062) {
            class_2338 n;
            if (d == exclude || HoleKickModule.mc.field_1687.method_8320(n = pos.method_10093(d)).method_51366() || HoleKickModule.mc.field_1687.method_8320(n.method_10084()).method_51366()) continue;
            ++open;
        }
        return open;
    }

    private int openSides(class_2338 feet) {
        int open = 0;
        for (class_2350 d : class_2350.class_2353.field_11062) {
            class_2338 n = feet.method_10093(d);
            if (HoleKickModule.mc.field_1687.method_8320(n).method_51366() || HoleKickModule.mc.field_1687.method_8320(n.method_10084()).method_51366()) continue;
            ++open;
        }
        return open;
    }

    private boolean isEscaped(class_2338 feet) {
        return !HoleKickModule.mc.field_1687.method_8320(feet).method_51366() && this.openSides(feet) >= 3;
    }

    private boolean isIntersectingTarget(class_2338 pos, class_1657 target) {
        if (HoleKickModule.mc.field_1687 == null || pos == null || target == null) {
            return false;
        }
        if (target.method_23318() - target.field_6036 > 0.05) {
            return false;
        }
        if (target.method_23318() >= (double)pos.method_10264() + 0.5) {
            return false;
        }
        class_2680 state = HoleKickModule.mc.field_1687.method_8320(pos);
        if (!state.method_51366()) {
            return false;
        }
        class_265 shape = state.method_26220((class_1922)HoleKickModule.mc.field_1687, pos);
        if (shape.method_1110()) {
            return false;
        }
        class_265 worldShape = shape.method_1096((double)pos.method_10263(), (double)pos.method_10264(), (double)pos.method_10260());
        class_238 box = target.method_5829().method_35580(0.04, 0.0, 0.04);
        return class_259.method_1074((class_265)class_259.method_1078((class_238)box), (class_265)worldShape, (class_247)class_247.field_16896);
    }

    private List<class_2338> getBurrowBlocks(class_1657 target) {
        ArrayList<class_2338> list = new ArrayList<class_2338>();
        if (HoleKickModule.mc.field_1687 == null) {
            return list;
        }
        class_238 box = target.method_5829();
        int minX = class_3532.method_15357((double)box.field_1323);
        int maxX = class_3532.method_15357((double)box.field_1320);
        int minY = class_3532.method_15357((double)box.field_1322);
        int maxY = class_3532.method_15357((double)box.field_1325);
        int minZ = class_3532.method_15357((double)box.field_1321);
        int maxZ = class_3532.method_15357((double)box.field_1324);
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (int x = minX; x <= maxX; ++x) {
            for (int y = minY; y <= maxY; ++y) {
                for (int z = minZ; z <= maxZ; ++z) {
                    cursor.method_10103(x, y, z);
                    if (!this.isIntersectingTarget((class_2338)cursor, target)) continue;
                    list.add(cursor.method_10062());
                }
            }
        }
        return list;
    }

    private double getExposurePercent(class_1657 target) {
        class_238 box = target.method_5829().method_35580(0.04, 0.0, 0.04);
        int minY = class_3532.method_15357((double)box.field_1322);
        int maxY = class_3532.method_15357((double)box.field_1325);
        int open = 0;
        int total = 0;
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (int y = minY; y <= maxY; ++y) {
            for (double fx : EXPOSURE_SAMPLES) {
                for (double fz : EXPOSURE_SAMPLES) {
                    double x = box.field_1323 + (box.field_1320 - box.field_1323) * fx;
                    double z = box.field_1321 + (box.field_1324 - box.field_1321) * fz;
                    cursor.method_10103(class_3532.method_15357((double)x), y, class_3532.method_15357((double)z));
                    ++total;
                    if (HoleKickModule.mc.field_1687.method_8320((class_2338)cursor).method_51366()) continue;
                    ++open;
                }
            }
        }
        return total == 0 ? 0.0 : 100.0 * (double)open / (double)total;
    }

    private boolean isSidePushTarget(class_1657 target) {
        double exposure = this.getExposurePercent(target);
        return exposure >= this.sidePushMin.getValue() && exposure <= this.sidePushMax.getValue();
    }

    private List<class_2338> getBodyCells(class_1657 target) {
        ArrayList<class_2338> list = new ArrayList<class_2338>();
        class_238 box = target.method_5829().method_35580(0.04, 0.0, 0.04);
        int minX = class_3532.method_15357((double)box.field_1323);
        int maxX = class_3532.method_15357((double)box.field_1320);
        int minY = class_3532.method_15357((double)box.field_1322);
        int maxY = class_3532.method_15357((double)box.field_1325);
        int minZ = class_3532.method_15357((double)box.field_1321);
        int maxZ = class_3532.method_15357((double)box.field_1324);
        for (int x = minX; x <= maxX; ++x) {
            for (int y = minY; y <= maxY; ++y) {
                for (int z = minZ; z <= maxZ; ++z) {
                    if (!new class_238((double)x, (double)y, (double)z, (double)x + 1.0, (double)y + 1.0, (double)z + 1.0).method_994(box)) continue;
                    list.add(new class_2338(x, y, z));
                }
            }
        }
        return list;
    }

    private class_2338 getPrimaryExposedAirCell(class_1657 target) {
        class_238 box = target.method_5829().method_35580(0.04, 0.0, 0.04);
        int feetY = class_3532.method_15357((double)target.method_23318());
        class_2338 footCell = null;
        class_2338 chestCell = null;
        for (class_2338 cell : this.getBodyCells(target)) {
            if (!new class_238(cell).method_994(box) || HoleKickModule.mc.field_1687.method_8320(cell).method_51366()) continue;
            if (cell.method_10264() == feetY) {
                footCell = cell;
                continue;
            }
            if (cell.method_10264() != feetY + 1) continue;
            chestCell = cell;
        }
        return footCell != null ? footCell : chestCell;
    }

    private boolean trySidePush(class_1657 target) {
        class_2338 airCell = this.getPrimaryExposedAirCell(target);
        if (airCell == null) {
            return false;
        }
        int feetY = class_3532.method_15357((double)target.method_23318());
        for (class_2350 pushDir : class_2350.class_2353.field_11062) {
            class_2338 pistonPos;
            class_2338 destPos;
            if (!this.canExtract(target, pushDir) || HoleKickModule.mc.field_1687.method_8320(destPos = airCell.method_10093(pushDir)).method_51366() || (pistonPos = airCell.method_10093(pushDir.method_10153())).method_10264() > feetY + 1 || this.tooCloseToSelf(pistonPos, target)) continue;
            class_2680 pistonState = HoleKickModule.mc.field_1687.method_8320(pistonPos);
            if (pistonState.method_26204() instanceof class_2665) {
                if (!this.checkPistonFacing(pistonPos, pushDir.method_10153())) {
                    if (!this.autoMine.getValue().booleanValue()) continue;
                    this.breakTargetInstant(pistonPos);
                    continue;
                }
                this.bindPlan(target, pushDir.method_10153(), airCell);
                if (this.findAdjacentRedstone(pistonPos) != null) {
                    this.recordTry(target);
                    this.startPushWait(target);
                    return true;
                }
                if (!this.doPower(pistonPos, pushDir.method_10153(), airCell)) continue;
                this.recordTry(target);
                this.startPushWait(target);
                return true;
            }
            if (!this.canPlaceBlockStrict(pistonPos)) {
                if (!this.isPistonDebris(pistonState) || !this.autoMine.getValue().booleanValue()) continue;
                this.breakTargetInstant(pistonPos);
                continue;
            }
            if (InteractionUtil.getPlaceSide(pistonPos, this.placeRange.getValue()) == null) {
                this.downPower(pistonPos, airCell, pushDir.method_10153());
                continue;
            }
            this.bindPlan(target, pushDir.method_10153(), airCell);
            if (!this.doPiston(pushDir.method_10153(), pistonPos, airCell)) continue;
            this.recordTry(target);
            this.startPushWait(target);
            return true;
        }
        return false;
    }

    private boolean tryBedrockPush(class_1657 target, List<class_2338> burrowBlocks) {
        List<class_2338> bodyCells = this.getBodyCells(target);
        int feetY = class_3532.method_15357((double)target.method_23318());
        for (class_2338 b : burrowBlocks) {
            if (!HoleKickModule.mc.field_1687.method_8320(b).method_27852(class_2246.field_9987)) continue;
            for (class_2350 out : class_2350.class_2353.field_11062) {
                class_2338 pistonPos;
                class_2338 exposed = b.method_10093(out);
                if (HoleKickModule.mc.field_1687.method_8320(exposed).method_51366() || !bodyCells.contains(exposed) || (pistonPos = exposed.method_10093(out)).method_10264() > feetY + 1 || this.tooCloseToSelf(pistonPos, target)) continue;
                class_2680 pistonState = HoleKickModule.mc.field_1687.method_8320(pistonPos);
                if (pistonState.method_26204() instanceof class_2665) {
                    if (!this.checkPistonFacing(pistonPos, out)) continue;
                    this.bindPlan(target, out, b);
                    if (this.findAdjacentRedstone(pistonPos) != null) {
                        this.recordTry(target);
                        this.startPushWait(target);
                        return true;
                    }
                    if (!this.doPower(pistonPos, out, b)) continue;
                    this.recordTry(target);
                    this.startPushWait(target);
                    return true;
                }
                if (!this.canPlaceBlockStrict(pistonPos) || InteractionUtil.getPlaceSide(pistonPos, this.placeRange.getValue()) == null) continue;
                this.bindPlan(target, out, b);
                if (!this.doPiston(out, pistonPos, b)) continue;
                this.recordTry(target);
                this.startPushWait(target);
                return true;
            }
        }
        return false;
    }

    private boolean canExtract(class_1657 target, class_2350 dir) {
        class_238 box = target.method_5829().method_35580(0.04, 0.0, 0.04);
        class_2350.class_2351 axis = dir.method_10166();
        boolean xAxis = axis == class_2350.class_2351.field_11048;
        boolean positive = dir.method_10171().method_10181() > 0;
        double lo = xAxis ? box.field_1323 : box.field_1321;
        double hi = xAxis ? box.field_1320 : box.field_1324;
        double bLo = xAxis ? box.field_1321 : box.field_1323;
        double bHi = xAxis ? box.field_1324 : box.field_1320;
        int aMin = class_3532.method_15357((double)(positive ? lo : lo - 1.0));
        int aMax = class_3532.method_15357((double)(positive ? hi + 1.0 : hi));
        int bMin = class_3532.method_15357((double)bLo);
        int bMax = class_3532.method_15357((double)bHi);
        int yMin = class_3532.method_15357((double)box.field_1322);
        int yMax = class_3532.method_15357((double)box.field_1325);
        double needed = 0.0;
        double available = 1.0;
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (int a = aMin; a <= aMax; ++a) {
            for (int b = bMin; b <= bMax; ++b) {
                for (int y = yMin; y <= yMax; ++y) {
                    boolean transverse;
                    if (xAxis) {
                        cursor.method_10103(a, y, b);
                    } else {
                        cursor.method_10103(b, y, a);
                    }
                    class_2680 state = HoleKickModule.mc.field_1687.method_8320((class_2338)cursor);
                    if (!state.method_51366()) continue;
                    double cMin = a;
                    double cMax = (double)a + 1.0;
                    boolean bl = transverse = bHi > (double)b && bLo < (double)b + 1.0 && box.field_1325 > (double)y && box.field_1322 < (double)y + 1.0;
                    if (!transverse) continue;
                    if (cMax > lo && cMin < hi) {
                        needed = Math.max(needed, positive ? cMax - lo : hi - cMin);
                        continue;
                    }
                    if (!(positive ? cMin >= hi : cMax <= lo)) continue;
                    available = Math.min(available, Math.max(0.0, positive ? cMin - hi : lo - cMax));
                }
            }
        }
        return available >= needed - 1.0E-6;
    }

    private boolean isPistonDebris(class_2680 s) {
        return s.method_26204() instanceof class_2665 || s.method_26204() instanceof class_2671 || s.method_26204() == class_2246.field_10008;
    }

    private boolean isPistonSlotViable(class_2338 pistonPos, class_2350 i) {
        class_2680 state = HoleKickModule.mc.field_1687.method_8320(pistonPos);
        if (state.method_26204() instanceof class_2665) {
            return this.checkPistonFacing(pistonPos, i);
        }
        if (this.isPistonDebris(state) && this.autoMine.getValue().booleanValue()) {
            this.breakTargetInstant(pistonPos);
        }
        return state.method_45474();
    }

    private void prepareSpeedMine(class_2338 pos) {
        class_2338 currentMine;
        SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
        if (speedMine != null && speedMine.isEnabled() && ((currentMine = SpeedMineModule.getBreakPos()) == null || !currentMine.equals((Object)pos))) {
            speedMine.mine(pos);
        }
    }

    private void breakTargetInstant(class_2338 pos) {
        SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
        if (speedMine != null && speedMine.isEnabled()) {
            class_2338 currentMine = SpeedMineModule.getBreakPos();
            if (currentMine != null && currentMine.equals((Object)pos)) {
                speedMine.breakCurrentInstant();
            } else {
                speedMine.mine(pos);
            }
        }
    }

    private boolean doPiston(class_2350 lookDir, class_2338 pos, class_2338 targetPos) {
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        if (side == null) {
            return false;
        }
        this.renderPistonPos = pos;
        float pistonYaw = this.dirToYaw(lookDir);
        float pistonPitch = this.calcSafePistonPitch(pos);
        Runnable placeAction = () -> {
            this.beginPlaceFix();
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> {
                class_1747 bi;
                class_1792 patt0$temp = stack.method_7909();
                return patt0$temp instanceof class_1747 && (bi = (class_1747)patt0$temp).method_7711() instanceof class_2665;
            }, this.resolveSwitchMode(), this);
            boolean placed = false;
            if (lease.isUsable()) {
                placed = InteractionUtil.place(pos, false, class_1268.field_5808, true, side);
                OyVey.switchManager.revert(lease);
            }
            this.endPlaceFix();
            if (!placed) {
                return;
            }
            if (this.findAdjacentRedstone(pos) != null) {
                this.pushActionTimer.reset();
                return;
            }
            this.doPower(pos, lookDir, targetPos);
        };
        this.executeWithRotation(new Angles(pistonYaw, pistonPitch), placeAction);
        return true;
    }

    private boolean doPower(class_2338 pistonPos, class_2350 pistonDir, class_2338 targetPos) {
        Long lastPowerTime = this.poweredPistons.get(pistonPos);
        if (lastPowerTime != null && System.currentTimeMillis() - lastPowerTime < this.redstoneDelay.getValue().longValue()) {
            return true;
        }
        class_2350 facing = this.getPistonFacing(pistonPos);
        class_2350 pushDir = pistonDir.method_10153();
        class_2338 dest = targetPos.method_10093(pushDir);
        for (class_2350 d : class_2350.values()) {
            class_2338 powerPos;
            if (d == facing || (powerPos = pistonPos.method_10093(d)).equals((Object)dest) || powerPos.equals((Object)dest.method_10084())) continue;
            this.clearCrystalAt(powerPos);
            if (this.doPowerAt(powerPos)) continue;
            this.poweredPistons.put(pistonPos.method_10062(), System.currentTimeMillis());
            return true;
        }
        return false;
    }

    private boolean doPowerAt(class_2338 powerPos) {
        if (!this.canPlaceBlockStrict(powerPos)) {
            return true;
        }
        class_2350 side = InteractionUtil.getPlaceSide(powerPos, this.placeRange.getValue());
        if (side == null) {
            return true;
        }
        class_243 hitVec = InteractionUtil.getPlaceHitVec(powerPos, side);
        Runnable placeAction = () -> {
            this.beginPlaceFix();
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8793), this.resolveSwitchMode(), this);
            if (lease.isUsable()) {
                InteractionUtil.place(powerPos, false, class_1268.field_5808, true, side);
                OyVey.switchManager.revert(lease);
            }
            this.endPlaceFix();
        };
        this.renderRedstonePos = powerPos;
        this.executeWithRotation(Angles.pos(hitVec), placeAction);
        return false;
    }

    private boolean downPower(class_2338 pistonPos, class_2338 targetPos, class_2350 pistonDir) {
        class_2350 pushDir;
        class_2338 dest;
        if (InteractionUtil.getPlaceSide(pistonPos, this.placeRange.getValue()) != null) {
            return false;
        }
        class_2338 below = pistonPos.method_10074();
        if (below.equals((Object)(dest = targetPos.method_10093(pushDir = pistonDir.method_10153()))) || below.equals((Object)dest.method_10084())) {
            return true;
        }
        if (!this.canPlaceBlockStrict(below)) {
            return true;
        }
        class_2350 side = InteractionUtil.getPlaceSide(below, this.placeRange.getValue());
        if (side == null) {
            return true;
        }
        class_243 hitVec = InteractionUtil.getPlaceHitVec(below, side);
        Runnable placeAction = () -> {
            this.beginPlaceFix();
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8793), this.resolveSwitchMode(), this);
            if (lease.isUsable()) {
                InteractionUtil.place(below, false, class_1268.field_5808, true, side);
                OyVey.switchManager.revert(lease);
            }
            this.endPlaceFix();
        };
        this.renderRedstonePos = below;
        this.executeWithRotation(Angles.pos(hitVec), placeAction);
        return false;
    }

    private class_2338 findAdjacentRedstone(class_2338 pos) {
        for (class_2350 d : class_2350.values()) {
            class_2338 side = pos.method_10093(d);
            if (!HoleKickModule.mc.field_1687.method_8320(side).method_27852(class_2246.field_10002)) continue;
            return side;
        }
        return null;
    }

    private boolean canPlaceBlockStrict(class_2338 pos) {
        if (HoleKickModule.mc.field_1724.method_33571().method_1025(pos.method_46558()) > this.placeRange.getValue() * this.placeRange.getValue()) {
            return false;
        }
        if (!HoleKickModule.mc.field_1687.method_8320(pos).method_45474()) {
            return false;
        }
        class_238 box = new class_238(pos);
        for (class_1297 entity : HoleKickModule.mc.field_1687.method_8390(class_1297.class, box, class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303) continue;
            return false;
        }
        return true;
    }

    private void executeWithRotation(Angles angles, Runnable action) {
        if (!this.rotate.getValue().booleanValue() || OyVey.rotationManager == null || this.rotateMode.getValue() == RotateMode.NONE) {
            action.run();
            return;
        }
        RotateMode mode = this.rotateMode.getValue();
        if (mode == RotateMode.C06) {
            OyVey.rotationManager.rotateC06(angles, 800, action);
        } else {
            OyVey.rotationManager.sync(angles, 800, action, mode.toClientMode(), this, this::isEnabled);
        }
    }

    private void clearCrystalAt(class_2338 pos) {
        if (!this.breakCrystal.getValue().booleanValue() || HoleKickModule.mc.field_1687 == null) {
            return;
        }
        if (this.explodeMode.getValue() == ExplodeMode.PACKET) {
            for (class_1511 crystal : HoleKickModule.mc.field_1687.method_18467(class_1511.class, new class_238(pos).method_1014(2.0))) {
                if (!(crystal.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264(), (double)pos.method_10260() + 0.5) <= 4.0)) continue;
                HoleKickModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)crystal, (boolean)HoleKickModule.mc.field_1724.method_5715()));
                this.swing(class_1268.field_5808);
                return;
            }
        } else {
            for (class_1511 crystal : HoleKickModule.mc.field_1687.method_18467(class_1511.class, new class_238(pos).method_1014(2.0))) {
                if (!(crystal.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264(), (double)pos.method_10260() + 0.5) <= 4.0)) continue;
                HoleKickModule.mc.field_1761.method_2918((class_1657)HoleKickModule.mc.field_1724, (class_1297)crystal);
                this.swing(class_1268.field_5808);
                return;
            }
        }
    }

    private boolean checkPistonFacing(class_2338 pistonPos, class_2350 i) {
        class_2350 facing = this.getPistonFacing(pistonPos);
        return facing != null && facing.method_10153() == i;
    }

    private class_2350 getPistonFacing(class_2338 pos) {
        class_2680 state = HoleKickModule.mc.field_1687.method_8320(pos);
        if (state.method_26204() instanceof class_2665) {
            return (class_2350)state.method_11654((class_2769)class_2741.field_12525);
        }
        return null;
    }

    private float calcSafePistonPitch(class_2338 pistonPos) {
        double dy = (double)pistonPos.method_10264() + 0.5 - (HoleKickModule.mc.field_1724.method_23318() + (double)HoleKickModule.mc.field_1724.method_5751());
        double dx = (double)pistonPos.method_10263() + 0.5 - HoleKickModule.mc.field_1724.method_23317();
        double dz = (double)pistonPos.method_10260() + 0.5 - HoleKickModule.mc.field_1724.method_23321();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, horizontalDist)));
        return (float)Math.max(-30.0, Math.min(30.0, (double)pitch));
    }

    private float dirToYaw(class_2350 dir) {
        return switch (dir) {
            case class_2350.field_11034 -> -90.0f;
            case class_2350.field_11039 -> 90.0f;
            case class_2350.field_11043 -> 180.0f;
            case class_2350.field_11035 -> 0.0f;
            default -> HoleKickModule.mc.field_1724.method_36454();
        };
    }

    private boolean tooCloseToSelf(class_2338 pos, class_1657 target) {
        double hDiff = HoleKickModule.mc.field_1724.method_23318() - target.method_23318();
        return (hDiff <= -1.0 || hDiff >= 2.0) && HoleKickModule.mc.field_1724.method_5707(pos.method_46558()) < 6.76;
    }

    private boolean isMoving() {
        return HoleKickModule.mc.field_1724.field_6250 != 0.0f || HoleKickModule.mc.field_1724.field_6212 != 0.0f;
    }

    private boolean shouldEatPause() {
        if (!this.eatPause.getValue().booleanValue()) {
            return false;
        }
        if (HoleKickModule.mc.field_1724.method_6115()) {
            return HoleKickModule.mc.field_1724.method_6030().method_7909() instanceof class_1812 || HoleKickModule.mc.field_1724.method_6030().method_57826(class_9334.field_50075);
        }
        return false;
    }

    private boolean hasItem(class_1792 item) {
        for (int i = 0; i < 36; ++i) {
            if (!HoleKickModule.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return true;
        }
        return false;
    }

    private List<class_1657> getEnemies() {
        ArrayList<class_1657> list = new ArrayList<class_1657>();
        double maxDistSq = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 p : HoleKickModule.mc.field_1687.method_18456()) {
            if (p == HoleKickModule.mc.field_1724 || !p.method_5805() || p.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !(HoleKickModule.mc.field_1724.method_5858((class_1297)p) <= maxDistSq)) continue;
            list.add(p);
        }
        return list;
    }

    private boolean isOnCooldown(class_1657 target) {
        if (!this.savePiston.getValue().booleanValue()) {
            return false;
        }
        Long end = this.playerCooldownMap.get(target.method_5667());
        if (end != null) {
            if (System.currentTimeMillis() < end) {
                return true;
            }
            this.playerCooldownMap.remove(target.method_5667());
            this.playerTryCountMap.remove(target.method_5667());
        }
        return false;
    }

    private void recordTry(class_1657 target) {
        if (!this.savePiston.getValue().booleanValue()) {
            return;
        }
        UUID id = target.method_5667();
        int count = this.playerTryCountMap.getOrDefault(id, 0) + 1;
        this.playerTryCountMap.put(id, count);
        if (count >= this.tryCount.getValue()) {
            this.playerCooldownMap.put(id, System.currentTimeMillis() + this.updateDelay.getValue().longValue());
            this.playerTryCountMap.remove(id);
        }
    }

    private void clearRecord(class_1657 target) {
        this.playerTryCountMap.remove(target.method_5667());
        this.playerCooldownMap.remove(target.method_5667());
    }

    private void cleanupRecords(List<class_1657> enemies) {
        HashSet<UUID> alive = new HashSet<UUID>();
        for (class_1657 p : enemies) {
            alive.add(p.method_5667());
        }
        this.playerTryCountMap.keySet().removeIf(u -> !alive.contains(u));
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode mode = this.switchMode.getValue();
        if (mode != SwitchMode.DEFAULT) {
            return mode.toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    private void beginPlaceFix() {
        if (this.moveFix.getValue() == MoveFixMode.OFF) {
            return;
        }
        if (this.moveFix.getValue() == MoveFixMode.SPRINT_PACKET) {
            this.wasSprinting = HoleKickModule.mc.field_1724.method_5624();
            if (this.wasSprinting) {
                HoleKickModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2848((class_1297)HoleKickModule.mc.field_1724, class_2848.class_2849.field_12985));
            }
        }
    }

    private void endPlaceFix() {
        if (this.moveFix.getValue() == MoveFixMode.OFF) {
            return;
        }
        if (this.moveFix.getValue() == MoveFixMode.SPRINT_PACKET && this.wasSprinting) {
            HoleKickModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2848((class_1297)HoleKickModule.mc.field_1724, class_2848.class_2849.field_12981));
        }
    }

    private void startPushWait(class_1657 target) {
        this.pushWaitId = target.method_5667();
        this.pushWaitRemain = 3;
    }

    private void swing(class_1268 hand) {
        if (HoleKickModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                HoleKickModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                HoleKickModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (HoleKickModule.mc.field_1724.field_3944 == null) break;
                HoleKickModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                HoleKickModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue()) {
            return;
        }
        if (this.renderPistonPos != null) {
            RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(this.renderPistonPos), this.pistonColor.getValue());
            RenderUtil.drawBox(event.getMatrix(), new class_238(this.renderPistonPos), this.pistonOutline.getValue(), 1.5f);
        }
        if (this.renderRedstonePos != null) {
            RenderUtil.drawBoxFilled(event.getMatrix(), new class_238(this.renderRedstonePos), this.redstoneColor.getValue());
            RenderUtil.drawBox(event.getMatrix(), new class_238(this.renderRedstonePos), this.redstoneOutline.getValue(), 1.5f);
        }
    }

    static {
        EXPOSURE_SAMPLES = new double[]{0.1, 0.3, 0.5, 0.7, 0.9};
    }

    public static enum Page {
        GENERAL,
        BREAK,
        SPECIAL,
        MINING,
        RENDER;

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


        public AntiCheatModule.SwitchMode toClientMode() {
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

    public static enum MoveFixMode {
        OFF,
        SPRINT_PACKET;

    }

    public static enum ExplodeMode {
        NORMAL,
        PACKET;

    }

    public static enum MineTarget {
        PISTON,
        REDSTONE;

    }

    private static final class ActivePlan {
        final class_2350 pushDir;
        final class_2338 burrowOrigin;
        long lastActiveTime;

        ActivePlan(class_2350 pushDir, class_2338 burrowOrigin) {
            this.pushDir = pushDir;
            this.burrowOrigin = burrowOrigin;
            this.lastActiveTime = System.currentTimeMillis();
        }
    }

    private static class ValidGapRoute {
        final class_2350 pushDir;
        final class_2350 placeDir;
        final class_2338 basePos;
        final class_2338 exitPos;

        ValidGapRoute(class_2350 pushDir, class_2350 placeDir, class_2338 basePos, class_2338 exitPos) {
            this.pushDir = pushDir;
            this.placeDir = placeDir;
            this.basePos = basePos;
            this.exitPos = exitPos;
        }
    }

    public static class PushCandidate {
        public final class_2350 pushDir;
        public final class_2350 placeDir;
        public final class_2338 basePos;
        public final class_2338 exitPos;
        public final boolean isKickout;
        public double score;

        public PushCandidate(class_2350 pushDir, class_2350 placeDir, class_2338 basePos, class_2338 exitPos, boolean isKickout) {
            this.pushDir = pushDir;
            this.placeDir = placeDir;
            this.basePos = basePos;
            this.exitPos = exitPos;
            this.isKickout = isKickout;
        }
    }
}

