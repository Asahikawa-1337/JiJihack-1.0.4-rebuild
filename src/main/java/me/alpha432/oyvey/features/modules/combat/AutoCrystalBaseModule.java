/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2879
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.AutoCrystalDamage;
import me.alpha432.oyvey.features.modules.player.SwitchEatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2879;

public class AutoCrystalBaseModule
extends Module {
    public static final int ROTATION_PRIORITY = 600;
    public final Setting<Long> placeDelay = this.num("PlaceDelay", Long.valueOf(100L), Long.valueOf(0L), Long.valueOf(1000L), 10L);
    public final Setting<Double> placeRange = this.num("PlaceRange", Double.valueOf(5.0), Double.valueOf(1.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(12.0), Double.valueOf(5.0), Double.valueOf(15.0), 0.5);
    public final Setting<Double> minDamage = this.num("MinDamage", Double.valueOf(8.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Double> maxSelfDamage = this.num("MaxSelfDamage", Double.valueOf(36.0), Double.valueOf(1.0), Double.valueOf(36.0), 0.5);
    public final Setting<Boolean> eatPause = this.bool("EatPause", true);
    public final Setting<Boolean> support = this.bool("Support", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> boxColor = this.color("BoxColor", 99, 201, 219, 45);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 98, 207, 216, 21);
    private final Timer placeTimer = new Timer();
    private final Timer calcTimer = new Timer();
    private class_2338 renderPos = null;
    private boolean rotationPending;
    private final Map<class_2338, Long> placedBases = new ConcurrentHashMap<class_2338, Long>();

    public AutoCrystalBaseModule() {
        super("AutoCrystalBase", "\u667a\u80fd\u9ed1\u66dc\u77f3\u5e95\u5ea7\u94fa\u8bbe\u6a21\u5757\uff08\u9632\u4e71\u94fa\u7248\uff09", Module.Category.COMBAT);
    }

    @Override
    public void onDisable() {
        this.renderPos = null;
        this.rotationPending = false;
        this.placedBases.clear();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (AutoCrystalBaseModule.nullCheck() || this.rotationPending) {
            return;
        }
        if (this.eatPause.getValue().booleanValue() && (AutoCrystalBaseModule.mc.field_1724.method_6115() || SwitchEatModule.isEating())) {
            this.renderPos = null;
            return;
        }
        long delayVal = Math.max(50L, this.placeDelay.getValue());
        if (!this.calcTimer.passedMs(delayVal)) {
            return;
        }
        this.calcTimer.reset();
        long now = System.currentTimeMillis();
        this.placedBases.entrySet().removeIf(entry -> now - (Long)entry.getValue() > 1000L);
        class_1657 target = this.getNearestTarget();
        if (target == null) {
            this.renderPos = null;
            return;
        }
        if (this.hasExistingUsableBaseOrCrystal(target)) {
            this.renderPos = null;
            return;
        }
        class_2338 bestPos = null;
        float bestDamage = 0.0f;
        class_2338 center = class_2338.method_49638((class_2374)AutoCrystalBaseModule.mc.field_1724.method_33571());
        int radius = (int)Math.ceil(this.placeRange.getValue());
        double rangeSqr = this.placeRange.getValue() * this.placeRange.getValue();
        double targetDistLimitSqr = 36.0;
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    float targetDamage;
                    class_2350 side;
                    double distToTargetSqr;
                    class_2338 pos = center.method_10069(x, y, z);
                    double distToPlayerSqr = AutoCrystalBaseModule.mc.field_1724.method_33571().method_1028((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5);
                    if (distToPlayerSqr > rangeSqr || (distToTargetSqr = target.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5)) > targetDistLimitSqr || this.isBaseBlock(pos) || this.placedBases.containsKey(pos) || !this.isReplaceable(pos) || !this.isReplaceable(pos.method_10084()) || !this.isReplaceable(pos.method_10086(2)) || !this.noEntityBlocking(pos) || !this.noEntityBlocking(pos.method_10084()) || (side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue())) == null) continue;
                    class_243 crystalPos = new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.01, (double)pos.method_10260() + 0.5);
                    float selfDamage = AutoCrystalDamage.calculate((class_1937)AutoCrystalBaseModule.mc.field_1687, (class_1309)AutoCrystalBaseModule.mc.field_1724, AutoCrystalBaseModule.mc.field_1724.method_5829(), crystalPos, pos, false);
                    if ((double)selfDamage > this.maxSelfDamage.getValue() || (double)(targetDamage = AutoCrystalDamage.calculateNoResistance((class_1937)AutoCrystalBaseModule.mc.field_1687, (class_1309)target, target.method_5829(), crystalPos, pos, false)) < this.minDamage.getValue() || !(targetDamage > bestDamage)) continue;
                    bestDamage = targetDamage;
                    bestPos = pos.method_10062();
                }
            }
        }
        if (bestPos != null) {
            this.placeBase(bestPos);
        } else {
            this.renderPos = null;
        }
    }

    private boolean hasExistingUsableBaseOrCrystal(class_1657 target) {
        class_238 targetBox = target.method_5829().method_1014(6.0);
        for (class_1511 crystal : AutoCrystalBaseModule.mc.field_1687.method_8390(class_1511.class, targetBox, class_1297::method_5805)) {
            float crystalDamage = AutoCrystalDamage.calculateNoResistance((class_1937)AutoCrystalBaseModule.mc.field_1687, (class_1309)target, target.method_5829(), crystal.method_73189(), null, false);
            if (!((double)crystalDamage >= this.minDamage.getValue())) continue;
            return true;
        }
        class_2338 center = class_2338.method_49638((class_2374)AutoCrystalBaseModule.mc.field_1724.method_33571());
        int radius = (int)Math.ceil(this.placeRange.getValue());
        double rangeSqr = this.placeRange.getValue() * this.placeRange.getValue();
        double targetDistLimitSqr = 36.0;
        for (int x = -radius; x <= radius; ++x) {
            for (int y = -radius; y <= radius; ++y) {
                for (int z = -radius; z <= radius; ++z) {
                    double distToTargetSqr;
                    class_2338 pos = center.method_10069(x, y, z);
                    if (AutoCrystalBaseModule.mc.field_1724.method_33571().method_1028((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5) > rangeSqr || (distToTargetSqr = target.method_5649((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5)) > targetDistLimitSqr || !this.isBaseBlock(pos) && !this.placedBases.containsKey(pos)) continue;
                    class_2338 space1 = pos.method_10084();
                    class_2338 space2 = pos.method_10086(2);
                    if (!this.isReplaceable(space1) || !this.isReplaceable(space2) || !this.noEntityBlocking(space1) || !this.noEntityBlocking(space2)) continue;
                    class_243 crystalPos = new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.01, (double)pos.method_10260() + 0.5);
                    float targetDamage = AutoCrystalDamage.calculateNoResistance((class_1937)AutoCrystalBaseModule.mc.field_1687, (class_1309)target, target.method_5829(), crystalPos, null, false);
                    if (!((double)targetDamage >= this.minDamage.getValue())) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private void placeBase(class_2338 pos) {
        class_2350 side = InteractionUtil.getPlaceSide(pos, this.placeRange.getValue());
        class_2338 supportPos = pos.method_10074();
        class_2350 supportSide = InteractionUtil.getPlaceSide(supportPos, this.placeRange.getValue());
        if (side == null && this.support.getValue().booleanValue() && supportSide != null && !this.isBaseBlock(supportPos) && !this.placedBases.containsKey(supportPos) && this.isReplaceable(supportPos) && this.noEntityBlocking(supportPos)) {
            this.executePlace(supportPos, supportSide);
            return;
        }
        if (side != null) {
            this.executePlace(pos, side);
            this.renderPos = pos;
        } else {
            this.renderPos = null;
        }
    }

    private void executePlace(class_2338 pos, class_2350 side) {
        if (OyVey.switchManager == null) {
            return;
        }
        AntiCheatModule.SwitchMode actualSwitchMode = this.resolveSwitchMode();
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8281), actualSwitchMode, this);
        if (!lease.isUsable()) {
            return;
        }
        Runnable action = () -> {
            if (InteractionUtil.place(pos, false, class_1268.field_5808, true, side)) {
                this.swing(class_1268.field_5808);
                this.placedBases.put(pos.method_10062(), System.currentTimeMillis());
                this.placeTimer.reset();
            }
        };
        class_243 hitVec = InteractionUtil.getPlaceHitVec(pos, side);
        this.executeWithRotation(hitVec, action);
        OyVey.switchManager.revert(lease);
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
        this.rotationPending = true;
        OyVey.rotationManager.sync(Angles.pos(aim), 600, () -> {
            try {
                action.run();
            }
            finally {
                this.rotationPending = false;
            }
        }, mode, this, this::isEnabled);
    }

    private boolean isBaseBlock(class_2338 pos) {
        class_2680 state = AutoCrystalBaseModule.mc.field_1687.method_8320(pos);
        return state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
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

    private class_1657 getNearestTarget() {
        class_1657 closest = null;
        double closestDist = Double.MAX_VALUE;
        double targetRangeSqr = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 p : AutoCrystalBaseModule.mc.field_1687.method_18456()) {
            double dist;
            if (p == AutoCrystalBaseModule.mc.field_1724 || !p.method_5805() || p.method_7325() || p.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !((dist = AutoCrystalBaseModule.mc.field_1724.method_5858((class_1297)p)) <= targetRangeSqr) || !(dist < closestDist)) continue;
            closestDist = dist;
            closest = p;
        }
        return closest;
    }

    private boolean isReplaceable(class_2338 pos) {
        return AutoCrystalBaseModule.mc.field_1687.method_8320(pos).method_45474();
    }

    private boolean noEntityBlocking(class_2338 pos) {
        class_238 box = new class_238(pos).method_1011(0.01);
        for (class_1297 entity : AutoCrystalBaseModule.mc.field_1687.method_8390(class_1297.class, box, class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303) continue;
            return false;
        }
        return true;
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue() || this.renderPos == null) {
            return;
        }
        class_238 box = new class_238(this.renderPos);
        if (this.boxColor.getValue().getAlpha() > 0) {
            RenderUtil.drawBoxFilled(event.getMatrix(), box, this.boxColor.getValue());
        }
        if (this.outlineColor.getValue().getAlpha() > 0) {
            RenderUtil.drawBox(event.getMatrix(), box, this.outlineColor.getValue(), 1.5f);
        }
    }

    private void swing(class_1268 hand) {
        if (AutoCrystalBaseModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoCrystalBaseModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoCrystalBaseModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (AutoCrystalBaseModule.mc.field_1724.field_3944 == null) break;
                AutoCrystalBaseModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoCrystalBaseModule.mc.field_1724.method_6104(hand);
            }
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

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }
}

