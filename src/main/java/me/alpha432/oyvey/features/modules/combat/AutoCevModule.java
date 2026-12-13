/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2824
 *  net.minecraft.class_3489
 *  net.minecraft.class_3965
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Comparator;
import java.util.Iterator;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.EntitySpawnEvent;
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
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2824;
import net.minecraft.class_3489;
import net.minecraft.class_3965;

public class AutoCevModule
extends Module {
    public static final int ROTATION_PRIORITY = 850;
    public static AutoCevModule INSTANCE;
    public final Setting<Boolean> webPreBreak = this.bool("WebPreBreak", true);
    public final Setting<Boolean> rage = this.bool("RageMode", true);
    public final Setting<Long> breakDelay = this.num("BreakDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(500L), 5L);
    public final Setting<Long> explodeDelay = this.num("ExplodeDelay", Long.valueOf(0L), Long.valueOf(0L), Long.valueOf(500L), 5L);
    public final Setting<Boolean> civ = this.bool("Civ", true);
    public final Setting<Boolean> onlyHole = this.bool("OnlyHole", false);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(5.0), Double.valueOf(1.0), Double.valueOf(7.0), 0.1);
    public final Setting<Boolean> helper = this.bool("Helper", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> boxColor = this.color("BoxColor", 255, 0, 0, 70);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 255, 0, 0, 200);
    private final Timer breakTimer = new Timer();
    private final Timer explodeTimer = new Timer();
    private boolean rotationPending;
    private class_2338 currentRenderPos;
    private class_2338 activeBreakPos;

    public AutoCevModule() {
        super("AutoCev", "SpeedMine Synced Cev with Native InstantReady API.", Module.Category.COMBAT);
        INSTANCE = this;
        this.breakDelay.setVisibility(v -> this.rage.getValue() == false);
        this.explodeDelay.setVisibility(v -> this.rage.getValue() == false);
    }

    @Override
    public void onDisable() {
        this.rotationPending = false;
        this.currentRenderPos = null;
        this.activeBreakPos = null;
        this.breakTimer.reset();
        this.explodeTimer.reset();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        class_2338 breakTarget;
        class_2338 headPos;
        if (AutoCevModule.nullCheck() || this.rotationPending) {
            return;
        }
        SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
        if (speedMine == null || !speedMine.isEnabled()) {
            return;
        }
        class_1657 target = this.getTarget();
        if (target == null) {
            this.resetState();
            return;
        }
        class_2338 feetPos = target.method_24515();
        class_2338 burrowPos = this.getBurrowBlock(feetPos, headPos = feetPos.method_10084());
        if (burrowPos != null) {
            this.currentRenderPos = burrowPos;
            this.activeBreakPos = burrowPos;
            if (!burrowPos.equals((Object)SpeedMineModule.getBreakPos())) {
                speedMine.mine(burrowPos);
            }
            return;
        }
        AttackPlan plan = this.resolveAttackPlan(feetPos);
        if (plan == null) {
            this.resetState();
            return;
        }
        this.activeBreakPos = breakTarget = plan.breakPos();
        this.currentRenderPos = breakTarget;
        class_2338 crystalSpace = breakTarget.method_10084();
        class_2680 targetState = AutoCevModule.mc.field_1687.method_8320(breakTarget);
        class_1511 crystal = this.findCrystal(crystalSpace);
        boolean isInstant = SpeedMineModule.isInstantReady(breakTarget);
        if (targetState.method_26215()) {
            if (crystal != null) {
                if (this.rage.getValue().booleanValue() || this.explodeTimer.passedMs(this.explodeDelay.getValue())) {
                    this.breakCrystal(crystal);
                    this.explodeTimer.reset();
                    this.breakTimer.reset();
                }
                return;
            }
            if (isInstant) {
                this.placeBlock(breakTarget, false);
            } else {
                boolean canWebPre;
                boolean bl = canWebPre = this.webPreBreak.getValue() != false && this.hasItem(class_1802.field_8786) && this.hasSword();
                if (canWebPre) {
                    this.placeBlock(breakTarget, true);
                    speedMine.mine(breakTarget);
                } else {
                    this.placeBlock(breakTarget, false);
                    speedMine.mine(breakTarget);
                }
            }
            return;
        }
        if (targetState.method_27852(class_2246.field_10343)) {
            if (!breakTarget.equals((Object)SpeedMineModule.getBreakPos())) {
                speedMine.mine(breakTarget);
            }
            if (isInstant || SpeedMineModule.progress >= 0.8) {
                speedMine.breakCurrentInstant();
            }
            return;
        }
        if (targetState.method_27852(class_2246.field_10540)) {
            if (!breakTarget.equals((Object)SpeedMineModule.getBreakPos())) {
                speedMine.mine(breakTarget);
                return;
            }
            if (isInstant) {
                if (this.rage.getValue().booleanValue()) {
                    if (crystal == null && this.canPlaceCrystalSpace(crystalSpace)) {
                        this.placeCrystal(breakTarget);
                        crystal = this.findCrystal(crystalSpace);
                    }
                    speedMine.breakCurrentInstant();
                    if (crystal != null) {
                        this.breakCrystal(crystal);
                    }
                    return;
                }
                if (crystal == null) {
                    if (this.canPlaceCrystalSpace(crystalSpace)) {
                        this.placeCrystal(breakTarget);
                        this.breakTimer.reset();
                    }
                    return;
                }
                if (this.breakTimer.passedMs(this.breakDelay.getValue())) {
                    speedMine.breakCurrentInstant();
                    this.explodeTimer.reset();
                }
            } else {
                this.breakTimer.reset();
            }
        }
    }

    @Subscribe
    public void onEntitySpawn(EntitySpawnEvent event) {
        class_1297 class_12972;
        if (AutoCevModule.nullCheck() || !((class_12972 = event.getEntity()) instanceof class_1511)) {
            return;
        }
        class_1511 crystal = (class_1511)class_12972;
        if (this.activeBreakPos == null) {
            return;
        }
        class_2338 crystalSpace = this.activeBreakPos.method_10084();
        if ((crystal.method_24515().equals((Object)crystalSpace) || crystal.method_5829().method_994(new class_238(crystalSpace))) && this.rage.getValue().booleanValue() && AutoCevModule.mc.field_1687.method_8320(this.activeBreakPos).method_26215()) {
            this.breakCrystal(crystal);
        }
    }

    private boolean canPlaceCrystalSpace(class_2338 crystalPos) {
        class_2680 spaceState = AutoCevModule.mc.field_1687.method_8320(crystalPos);
        if (!spaceState.method_26215() && !spaceState.method_27852(class_2246.field_10036)) {
            return false;
        }
        class_238 box = new class_238(crystalPos);
        for (class_1297 e : AutoCevModule.mc.field_1687.method_8390(class_1297.class, box, class_1297::method_5805)) {
            if (e instanceof class_1511) continue;
            return false;
        }
        return true;
    }

    private AttackPlan resolveAttackPlan(class_2338 feetPos) {
        boolean cevValid;
        class_2338 cevPos = feetPos.method_10086(2);
        class_2338 crystalPos = feetPos.method_10086(3);
        boolean bl = cevValid = !AutoCevModule.mc.field_1687.method_8320(cevPos).method_27852(class_2246.field_9987) && !AutoCevModule.mc.field_1687.method_8320(crystalPos).method_27852(class_2246.field_9987) && this.isClearOrBreakable(crystalPos);
        if (cevValid) {
            if (!AutoCevModule.mc.field_1687.method_8320(crystalPos).method_45474()) {
                return new AttackPlan(crystalPos, AttackType.CEV_CLEAR);
            }
            return new AttackPlan(cevPos, AttackType.CEV);
        }
        if (!this.civ.getValue().booleanValue()) {
            return null;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            class_2338 sideFeet = feetPos.method_10093(dir);
            class_2338 civPos = sideFeet.method_10084();
            class_2338 civCrystalPos = civPos.method_10084();
            if (AutoCevModule.mc.field_1687.method_8320(civPos).method_27852(class_2246.field_9987) || AutoCevModule.mc.field_1687.method_8320(civCrystalPos).method_27852(class_2246.field_9987) || !this.isClearOrBreakable(civCrystalPos)) continue;
            if (!AutoCevModule.mc.field_1687.method_8320(civCrystalPos).method_45474()) {
                return new AttackPlan(civCrystalPos, AttackType.CIV_CLEAR);
            }
            return new AttackPlan(civPos, AttackType.CIV);
        }
        return null;
    }

    private boolean isClearOrBreakable(class_2338 pos) {
        class_2680 state = AutoCevModule.mc.field_1687.method_8320(pos);
        return state.method_45474() || !state.method_27852(class_2246.field_9987) && !SpeedMineModule.unbreakable(pos);
    }

    private void resetState() {
        this.currentRenderPos = null;
        this.activeBreakPos = null;
    }

    public boolean isCevTarget(class_2338 pos) {
        return this.activeBreakPos != null && this.activeBreakPos.equals((Object)pos);
    }

    private class_2338 getBurrowBlock(class_2338 feet, class_2338 head) {
        if (this.isBlastProof(feet)) {
            return feet;
        }
        if (this.isBlastProof(head)) {
            return head;
        }
        return null;
    }

    private boolean isBlastProof(class_2338 pos) {
        class_2680 state = AutoCevModule.mc.field_1687.method_8320(pos);
        if (state.method_26215() || state.method_45474()) {
            return false;
        }
        return state.method_26204().method_9520() >= 600.0f;
    }

    private void placeBlock(class_2338 pos, boolean isWeb) {
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.targetRange.getValue());
        if (side == null && this.helper.getValue().booleanValue()) {
            for (class_2350 dir : class_2350.class_2353.field_11062) {
                class_2338 sidePos = pos.method_10093(dir);
                class_2350 sideSupport = InteractionUtil.getPlaceSide(sidePos, this.targetRange.getValue());
                if (sideSupport == null || !AutoCevModule.mc.field_1687.method_8320(sidePos).method_45474()) continue;
                this.executePlaceBlock(sidePos, sideSupport, false);
                return;
            }
        }
        if (side != null) {
            this.executePlaceBlock(pos, side, isWeb);
        }
    }

    private void executePlaceBlock(class_2338 pos, class_2350 side, boolean isWeb) {
        AntiCheatModule.SwitchMode actualSwitchMode;
        if (OyVey.switchManager == null) {
            return;
        }
        class_1792 targetItem = isWeb ? class_1802.field_8786 : class_1802.field_8281;
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(targetItem), actualSwitchMode = this.resolveSwitchMode(), this);
        if (!lease.isUsable()) {
            return;
        }
        Runnable action = () -> InteractionUtil.place(pos, false, class_1268.field_5808, true, side);
        class_243 hitVec = InteractionUtil.getPlaceHitVec(pos, side);
        this.executeWithRotation(hitVec, action);
        OyVey.switchManager.revert(lease);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void placeCrystal(class_2338 basePos) {
        class_2350 side = InteractionUtil.getPlaceSide(basePos, this.targetRange.getValue());
        if (side == null || OyVey.switchManager == null) {
            return;
        }
        class_3965 hit = new class_3965(new class_243((double)basePos.method_10263() + 0.5, (double)basePos.method_10264() + 1.0, (double)basePos.method_10260() + 0.5), class_2350.field_11036, basePos, false);
        class_1268 hand = AutoCevModule.mc.field_1724.method_6079().method_31574(class_1802.field_8301) ? class_1268.field_5810 : class_1268.field_5808;
        SwitchManager.Lease lease = null;
        if (hand == class_1268.field_5808 && !(lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8301), this.resolveSwitchMode(), this)).isUsable()) {
            return;
        }
        try {
            Runnable action = () -> {
                AutoCevModule.mc.field_1761.method_2896(AutoCevModule.mc.field_1724, hand, hit);
                AutoCevModule.mc.field_1724.method_6104(hand);
            };
            this.executeWithRotation(hit.method_17784(), action);
        }
        finally {
            if (lease != null) {
                OyVey.switchManager.revert(lease);
            }
        }
    }

    private void breakCrystal(class_1511 crystal) {
        if (crystal == null || !crystal.method_5805()) {
            return;
        }
        Runnable action = () -> {
            AutoCevModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)crystal, (boolean)AutoCevModule.mc.field_1724.method_5715()));
            AutoCevModule.mc.field_1724.method_6104(class_1268.field_5808);
        };
        this.executeWithRotation(crystal.method_5829().method_1005(), action);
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
            OyVey.rotationManager.rotateC06(Angles.pos(aim), 850, action);
            return;
        }
        this.rotationPending = true;
        OyVey.rotationManager.sync(Angles.pos(aim), 850, () -> {
            try {
                action.run();
            }
            finally {
                this.rotationPending = false;
            }
        }, mode, this, this::isEnabled);
    }

    private boolean hasItem(class_1792 item) {
        if (AutoCevModule.mc.field_1724 == null) {
            return false;
        }
        for (int i = 0; i < 36; ++i) {
            if (!AutoCevModule.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return true;
        }
        return false;
    }

    private boolean hasSword() {
        if (AutoCevModule.mc.field_1724 == null) {
            return false;
        }
        if (AutoCevModule.mc.field_1724.method_6079().method_31573(class_3489.field_42611)) {
            return true;
        }
        for (int i = 0; i < 36; ++i) {
            class_1799 stack = AutoCevModule.mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7960() || !stack.method_31573(class_3489.field_42611)) continue;
            return true;
        }
        return false;
    }

    private class_1511 findCrystal(class_2338 crystalPos) {
        class_238 box = new class_238(crystalPos);
        Iterator iterator = AutoCevModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805).iterator();
        if (iterator.hasNext()) {
            class_1297 entity = (class_1297)iterator.next();
            return (class_1511)entity;
        }
        return null;
    }

    private class_1657 getTarget() {
        return AutoCevModule.mc.field_1687.method_18456().stream().filter(p -> p != AutoCevModule.mc.field_1724 && p.method_5805() && !p.method_7325() && !p.method_68878()).filter(p -> AutoCevModule.mc.field_1724.method_5858((class_1297)p) <= this.targetRange.getValue() * this.targetRange.getValue()).filter(p -> OyVey.friendManager == null || !OyVey.friendManager.isFriend((class_1657)p)).filter(p -> this.onlyHole.getValue() == false || this.isPureBedrockHole(p.method_24515())).min(Comparator.comparingDouble(p -> AutoCevModule.mc.field_1724.method_5858((class_1297)p))).orElse(null);
    }

    private boolean isPureBedrockHole(class_2338 pos) {
        if (AutoCevModule.mc.field_1687 == null) {
            return false;
        }
        if (!AutoCevModule.mc.field_1687.method_8320(pos.method_10074()).method_27852(class_2246.field_9987)) {
            return false;
        }
        for (class_2350 dir : class_2350.class_2353.field_11062) {
            if (AutoCevModule.mc.field_1687.method_8320(pos.method_10093(dir)).method_27852(class_2246.field_9987)) continue;
            return false;
        }
        return true;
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
        if (!this.render.getValue().booleanValue() || this.currentRenderPos == null) {
            return;
        }
        class_238 box = new class_238(this.currentRenderPos);
        if (this.boxColor.getValue().getAlpha() > 0) {
            RenderUtil.drawBoxFilled(event.getMatrix(), box, this.boxColor.getValue());
        }
        if (this.outlineColor.getValue().getAlpha() > 0) {
            RenderUtil.drawBox(event.getMatrix(), box, this.outlineColor.getValue(), 1.5f);
        }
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

    private record AttackPlan(class_2338 breakPos, AttackType type) {
    }

    private static enum AttackType {
        CEV,
        CEV_CLEAR,
        CIV,
        CIV_CLEAR;

    }
}

