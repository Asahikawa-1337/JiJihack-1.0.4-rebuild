/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_2879
 *  net.minecraft.class_3965
 *  net.minecraft.class_4969
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.AutoCrystalDamage;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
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
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2879;
import net.minecraft.class_3965;
import net.minecraft.class_4969;

public class AutoAnchorModule
extends Module {
    public static AutoAnchorModule INSTANCE;
    private static final DecimalFormat DF;
    public final Setting<Page> page = this.mode("Page", Page.GENERAL);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(15.0), 0.5);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(5.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Long> placeDelay = this.num("Delay", Long.valueOf(40L), Long.valueOf(0L), Long.valueOf(500L), 5L);
    public final Setting<Boolean> detectMining = this.bool("DetectMining", true);
    public final Setting<Boolean> breakCrystal = this.bool("BreakCrystal", true);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.PACKET);
    public final Setting<Boolean> asynchronous = this.bool("Async", true);
    public final Setting<Boolean> prediction = this.bool("Prediction", true);
    public final Setting<Integer> predictTicks = this.num("PredictTicks", 2, 0, 10);
    public final Setting<Boolean> predictSelf = this.bool("PredictSelf", true);
    public final Setting<Double> minDamage = this.num("MinDamage", Double.valueOf(4.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Double> maxSelfDamage = this.num("MaxSelfDamage", Double.valueOf(10.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Double> damageRatio = this.num("DamageRatio", Double.valueOf(1.2), Double.valueOf(0.1), Double.valueOf(3.0), 0.1);
    public final Setting<Boolean> safety = this.bool("Safety", true);
    public final Setting<Boolean> ignoreNakeds = this.bool("IgnoreNakeds", false);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> fill = this.color("Fill", 255, 120, 0, 40);
    public final Setting<Color> box = this.color("Box", 255, 140, 0, 255);
    public final Setting<Boolean> renderDamage = this.bool("RenderDamage", true);
    private final ExecutorService calculationExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "AutoAnchor-Calc-Thread");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicBoolean isCalculating = new AtomicBoolean(false);
    private final Timer timer = new Timer();
    private volatile TargetPos currentTarget;
    private static final CrystalPrediction.Settings PREDICTION_SETTINGS;

    public AutoAnchorModule() {
        super("AutoAnchor", "Automatically places, charges and explodes respawn anchors.", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
    }

    private void configureVisibility() {
        this.targetRange.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.placeRange.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.placeDelay.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.detectMining.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.breakCrystal.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.switchMode.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.swingMode.setVisibility(v -> this.page.getValue() == Page.GENERAL);
        this.asynchronous.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.prediction.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.predictTicks.setVisibility(v -> this.page.getValue() == Page.CALC && this.prediction.getValue() != false);
        this.predictSelf.setVisibility(v -> this.page.getValue() == Page.CALC && this.prediction.getValue() != false);
        this.minDamage.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.maxSelfDamage.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.damageRatio.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.safety.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.ignoreNakeds.setVisibility(v -> this.page.getValue() == Page.CALC);
        this.rotateMode.setVisibility(v -> this.page.getValue() == Page.ROTATION);
        this.render.setVisibility(v -> this.page.getValue() == Page.RENDER);
        this.fill.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.box.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
        this.renderDamage.setVisibility(v -> this.page.getValue() == Page.RENDER && this.render.getValue() != false);
    }

    @Override
    public void onEnable() {
        this.currentTarget = null;
        this.isCalculating.set(false);
        this.timer.reset();
    }

    @Override
    public void onDisable() {
        this.currentTarget = null;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getDisplayInfo() {
        if (this.currentTarget != null && this.currentTarget.target() != null) {
            return this.currentTarget.target().method_5477().getString() + ", " + DF.format(this.currentTarget.targetDamage());
        }
        return null;
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoAnchorModule.nullCheck() || AutoAnchorModule.mc.field_1724.method_7325()) {
            this.currentTarget = null;
            return;
        }
        if (AutoAnchorModule.mc.field_1687.method_27983() == class_1937.field_25180) {
            this.currentTarget = null;
            return;
        }
        if (!this.hasItem(class_1802.field_23141) || !this.hasItem(class_1802.field_8801)) {
            this.currentTarget = null;
            return;
        }
        if (this.asynchronous.getValue().booleanValue()) {
            this.requestAsyncCalculation();
        } else {
            this.currentTarget = this.calculateBestAnchor();
        }
        if (this.currentTarget != null && this.timer.passedMs(this.placeDelay.getValue())) {
            this.executeAnchorAction(this.currentTarget);
            this.timer.reset();
        }
    }

    private void executeAnchorAction(TargetPos target) {
        class_2338 pos = target.pos();
        if (pos == null) {
            return;
        }
        if (this.detectMining.getValue().booleanValue() && this.isMining(pos)) {
            return;
        }
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        if (side == null) {
            return;
        }
        class_243 hitVec = InteractionUtil.getPlaceHitVec(pos, side);
        this.executeWithRotation(hitVec, () -> {
            SwitchManager.Lease explodeLease;
            SwitchManager.Lease glowstoneLease;
            class_2680 state = AutoAnchorModule.mc.field_1687.method_8320(pos);
            if (!(state.method_26204() instanceof class_4969)) {
                SwitchManager.Lease anchorLease;
                if (this.isBlockedByEntities(pos)) {
                    return;
                }
                if (this.breakCrystal.getValue().booleanValue()) {
                    this.breakBlockingCrystals(pos);
                }
                if ((anchorLease = OyVey.switchManager.switchToOwned(s -> s.method_31574(class_1802.field_23141), this.resolveSwitchMode(), this)).isUsable()) {
                    try {
                        InteractionUtil.place(pos, false, class_1268.field_5808, true, side);
                        this.swing(class_1268.field_5808);
                    }
                    finally {
                        OyVey.switchManager.revert(anchorLease);
                    }
                }
                return;
            }
            int charges = (Integer)state.method_11654((class_2769)class_4969.field_23153);
            if (charges < 1 && (glowstoneLease = OyVey.switchManager.switchToOwned(s -> s.method_31574(class_1802.field_8801), this.resolveSwitchMode(), this)).isUsable()) {
                try {
                    this.useBlock(pos, side);
                }
                finally {
                    OyVey.switchManager.revert(glowstoneLease);
                }
            }
            if ((explodeLease = OyVey.switchManager.switchToOwned(s -> !s.method_31574(class_1802.field_8801), this.resolveSwitchMode(), this)).isUsable()) {
                try {
                    this.useBlock(pos, side);
                }
                finally {
                    OyVey.switchManager.revert(explodeLease);
                }
            }
        });
    }

    private void useBlock(class_2338 pos, class_2350 side) {
        class_3965 hit = new class_3965(class_243.method_24953((class_2382)pos), side, pos, false);
        AutoAnchorModule.mc.field_1761.method_2896(AutoAnchorModule.mc.field_1724, class_1268.field_5808, hit);
        this.swing(class_1268.field_5808);
    }

    private void breakBlockingCrystals(class_2338 pos) {
        for (class_1511 crystal : AutoAnchorModule.mc.field_1687.method_8390(class_1511.class, new class_238(pos), class_1297::method_5805)) {
            if (AutoAnchorModule.mc.field_1724.method_5858((class_1297)crystal) > 36.0) continue;
            AutoAnchorModule.mc.field_1761.method_2918((class_1657)AutoAnchorModule.mc.field_1724, (class_1297)crystal);
            this.swing(class_1268.field_5808);
        }
    }

    private void requestAsyncCalculation() {
        if (this.isCalculating.compareAndSet(false, true)) {
            List<class_1657> targetCandidates = this.getTargetSnapshots();
            this.calculationExecutor.execute(() -> {
                try {
                    this.currentTarget = this.calculateBestAnchorInternal(targetCandidates);
                }
                catch (Throwable throwable) {
                }
                finally {
                    this.isCalculating.set(false);
                }
            });
        }
    }

    private TargetPos calculateBestAnchor() {
        return this.calculateBestAnchorInternal(this.getTargetSnapshots());
    }

    private TargetPos calculateBestAnchorInternal(List<class_1657> targets) {
        if (AutoAnchorModule.mc.field_1724 == null || AutoAnchorModule.mc.field_1687 == null || targets.isEmpty()) {
            return null;
        }
        class_2338 playerPos = AutoAnchorModule.mc.field_1724.method_24515();
        int radius = (int)Math.ceil(this.placeRange.getValue());
        double maxReachSqr = this.placeRange.getValue() * this.placeRange.getValue();
        class_2338 bestPos = null;
        class_1657 bestTarget = null;
        double bestTargetDmg = 0.0;
        double bestSelfDmg = 0.0;
        int selfTicks = this.prediction.getValue() != false && this.predictSelf.getValue() != false ? this.predictTicks.getValue() : 0;
        class_238 selfBox = this.predictedBox((class_1657)AutoAnchorModule.mc.field_1724, selfTicks);
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    float selfHp;
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    if (AutoAnchorModule.mc.field_1724.method_33571().method_1025(class_243.method_24953((class_2382)pos)) > maxReachSqr) continue;
                    class_2680 state = AutoAnchorModule.mc.field_1687.method_8320(pos);
                    boolean isAnchor = state.method_26204() instanceof class_4969;
                    if (!state.method_45474() && !isAnchor || !isAnchor && this.isBlockedByEntities(pos) || InteractionUtil.getPlaceSide(pos, this.placeRange.getValue()) == null || this.detectMining.getValue().booleanValue() && this.isMining(pos)) continue;
                    class_243 explosionVec = class_243.method_24953((class_2382)pos);
                    float selfDmg = this.calculateAnchorDamage((class_1657)AutoAnchorModule.mc.field_1724, selfBox, explosionVec, pos);
                    if (this.safety.getValue().booleanValue() && selfDmg >= (selfHp = AutoAnchorModule.mc.field_1724.method_6032() + AutoAnchorModule.mc.field_1724.method_6067()) || (double)selfDmg > this.maxSelfDamage.getValue()) continue;
                    for (class_1657 target : targets) {
                        int targetTicks;
                        class_238 targetBox;
                        float targetDmg = this.calculateAnchorDamage(target, targetBox = this.predictedBox(target, targetTicks = this.prediction.getValue() != false ? this.predictTicks.getValue() : 0), explosionVec, pos);
                        if ((double)targetDmg < this.minDamage.getValue() || (double)(targetDmg / Math.max(1.0f, selfDmg)) < this.damageRatio.getValue() || !((double)targetDmg > bestTargetDmg)) continue;
                        bestTargetDmg = targetDmg;
                        bestSelfDmg = selfDmg;
                        bestPos = pos;
                        bestTarget = target;
                    }
                }
            }
        }
        if (bestPos != null && bestTarget != null) {
            return new TargetPos(bestTarget, bestPos, bestTargetDmg, bestSelfDmg);
        }
        return null;
    }

    private float calculateAnchorDamage(class_1657 entity, class_238 box, class_243 explosionVec, class_2338 anchorPos) {
        return AutoCrystalDamage.calculate((class_1937)AutoAnchorModule.mc.field_1687, (class_1309)entity, box, explosionVec, null, false, true, Set.of(anchorPos)) * 0.833f;
    }

    private boolean isBlockedByEntities(class_2338 pos) {
        class_238 box = new class_238(pos);
        for (class_1297 entity : AutoAnchorModule.mc.field_1687.method_8390(class_1297.class, box, class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303 || entity instanceof class_1511 && this.breakCrystal.getValue().booleanValue() || !entity.method_5829().method_994(box)) continue;
            return true;
        }
        return false;
    }

    private class_238 predictedBox(class_1657 player, int ticks) {
        if (player == null) {
            return null;
        }
        if (!this.prediction.getValue().booleanValue() || ticks <= 0) {
            return player.method_5829();
        }
        int clamped = Math.max(0, Math.min(10, ticks));
        class_238 box = CrystalPrediction.predict((class_1937)AutoAnchorModule.mc.field_1687, player, clamped, PREDICTION_SETTINGS);
        return box != null ? box : player.method_5829();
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
            OyVey.rotationManager.rotateC06(Angles.pos(aim), 750, action);
            return;
        }
        OyVey.rotationManager.silent(Angles.pos(aim), action, mode);
    }

    private void swing(class_1268 hand) {
        if (AutoAnchorModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoAnchorModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoAnchorModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (AutoAnchorModule.mc.field_1724.field_3944 == null) break;
                AutoAnchorModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoAnchorModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private boolean isMining(class_2338 pos) {
        return pos != null && (pos.equals((Object)SpeedMineModule.getBreakPos()) || pos.equals((Object)SpeedMineModule.secondPos));
    }

    private boolean hasItem(class_1792 item) {
        if (AutoAnchorModule.mc.field_1724 == null) {
            return false;
        }
        if (AutoAnchorModule.mc.field_1724.method_6047().method_31574(item) || AutoAnchorModule.mc.field_1724.method_6079().method_31574(item)) {
            return true;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (mode == AntiCheatModule.SwitchMode.NONE) {
            return false;
        }
        int limit = mode == AntiCheatModule.SwitchMode.INVENTORY ? 36 : 9;
        for (int i = 0; i < limit; ++i) {
            if (!AutoAnchorModule.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return true;
        }
        return false;
    }

    private List<class_1657> getTargetSnapshots() {
        ArrayList<class_1657> list = new ArrayList<class_1657>();
        double rangeSqr = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 p : AutoAnchorModule.mc.field_1687.method_18456()) {
            if (p == AutoAnchorModule.mc.field_1724 || !p.method_5805() || p.method_7325() || p.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || this.ignoreNakeds.getValue().booleanValue() && this.isNaked(p) || !(AutoAnchorModule.mc.field_1724.method_5858((class_1297)p) <= rangeSqr)) continue;
            list.add(p);
        }
        return list;
    }

    private boolean isNaked(class_1657 player) {
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 armor = player.method_6118(slot);
            if (armor.method_7960()) continue;
            return false;
        }
        return true;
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
        if (!this.render.getValue().booleanValue() || this.currentTarget == null || this.currentTarget.pos() == null) {
            return;
        }
        class_2338 pos = this.currentTarget.pos();
        class_238 renderBox = new class_238(pos);
        RenderUtil.drawBoxFilled(event.getMatrix(), renderBox, this.fill.getValue());
        RenderUtil.drawBox(event.getMatrix(), renderBox, this.box.getValue(), 1.0f);
        if (this.renderDamage.getValue().booleanValue() && this.currentTarget.targetDamage() > 0.0) {
            RenderUtil.drawText3D(class_243.method_24953((class_2382)pos), DF.format(this.currentTarget.targetDamage()), 1.0f, 7.0f, -1, true);
        }
    }

    static {
        DF = new DecimalFormat("0.0");
        PREDICTION_SETTINGS = new CrystalPrediction.Settings(false, 1.0, 1.0, 1.0);
    }

    public static enum Page {
        GENERAL,
        CALC,
        ROTATION,
        RENDER;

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

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;

    }

    private record TargetPos(class_1657 target, class_2338 pos, double targetDamage, double selfDamage) {
    }
}

