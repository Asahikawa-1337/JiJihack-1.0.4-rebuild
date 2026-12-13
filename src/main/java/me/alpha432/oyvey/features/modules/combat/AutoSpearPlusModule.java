/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12123
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1531
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2868
 *  net.minecraft.class_3532
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_12123;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2868;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

public class AutoSpearPlusModule
extends Module {
    private static final int SPEAR_ROTATION_PRIORITY = 900;
    private static final double MIN_HIT_RELATIVE_SPEED = 4.6;
    private static AutoSpearPlusModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.General);
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(16.0), Double.valueOf(4.0), Double.valueOf(48.0), 0.5);
    public final Setting<Double> passDistance = this.num("PassDistance", Double.valueOf(8.0), Double.valueOf(2.0), Double.valueOf(30.0), 0.5);
    public final Setting<Double> hitRange = this.num("HitRange", Double.valueOf(1.2), Double.valueOf(0.5), Double.valueOf(4.0), 0.1);
    public final Setting<Double> chargeDistance = this.num("ChargeDistance", Double.valueOf(6.0), Double.valueOf(1.0), Double.valueOf(15.0), 0.5);
    public final Setting<Integer> extraCharge = this.num("ExtraCharge", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(20), 1);
    public final Setting<Double> yOffset = this.num("YOffset", Double.valueOf(0.0), Double.valueOf(-2.0), Double.valueOf(2.0), 0.1);
    public final Setting<TargetMode> targetMode = this.mode("TargetMode", TargetMode.Distance);
    public final Setting<Boolean> playersOnly = this.bool("PlayersOnly", true);
    public final Setting<Boolean> whileUsing = this.bool("WhileUsing", false);
    public final Setting<Boolean> returnAfter = this.bool("ReturnAfter", true);
    public final Setting<Double> moveSpeed = this.num("MoveSpeed", Double.valueOf(0.35), Double.valueOf(0.05), Double.valueOf(1.5), 0.01);
    public final Setting<Double> chargeSpeed = this.num("ChargeSpeed", Double.valueOf(0.6), Double.valueOf(0.05), Double.valueOf(2.0), 0.01);
    public final Setting<Boolean> autoSprint = this.bool("Sprint", true);
    public final Setting<Boolean> vertical = this.bool("Vertical", true);
    public final Setting<Double> climbSpeed = this.num("ClimbSpeed", Double.valueOf(0.35), Double.valueOf(0.05), Double.valueOf(1.0), 0.05);
    public final Setting<Boolean> rotate = this.bool("Rotate", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.Silent);
    public final Setting<Double> predictTicks = this.num("Predict", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.5);
    public final Setting<Boolean> targetEsp = this.bool("TargetESP", true);
    public final Setting<Color> espFill = this.color("ESPFill", new Color(80, 160, 255, 45));
    public final Setting<Color> espOutline = this.color("ESPOutline", new Color(80, 160, 255, 215));
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.5f), Float.valueOf(0.5f), Float.valueOf(4.0f), Float.valueOf(0.1f));
    private State state = State.IDLE;
    private class_1309 target;
    private class_243 retreatGoal;
    private class_243 passGoal;
    private class_243 returnGoal;
    private class_243 passDirection = class_243.field_1353;
    private int originalSlot = -1;
    private int chargeStartTick = -1;
    private boolean selfCharging;
    private boolean pendingRecharge;

    public AutoSpearPlusModule() {
        super("AutoSpear+", "Automatic kinetic spear pass-through (ported from Forever SpearAura).", Module.Category.COMBAT);
        INSTANCE = this;
        this.configureVisibility();
        this.displayName.setValueNoEvent("\u81ea\u52a8\u77db+");
    }

    public static AutoSpearPlusModule getInstance() {
        return INSTANCE;
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MoveEvent.class ? 1100 : 0;
    }

    private void configureVisibility() {
        this.targetRange.setVisibility(v -> this.page.getValue() == Page.General);
        this.passDistance.setVisibility(v -> this.page.getValue() == Page.General);
        this.hitRange.setVisibility(v -> this.page.getValue() == Page.General);
        this.yOffset.setVisibility(v -> this.page.getValue() == Page.General);
        this.targetMode.setVisibility(v -> this.page.getValue() == Page.General);
        this.playersOnly.setVisibility(v -> this.page.getValue() == Page.General);
        this.whileUsing.setVisibility(v -> this.page.getValue() == Page.General);
        this.returnAfter.setVisibility(v -> this.page.getValue() == Page.General);
        this.chargeDistance.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.extraCharge.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.moveSpeed.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.chargeSpeed.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.autoSprint.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.vertical.setVisibility(v -> this.page.getValue() == Page.Movement);
        this.climbSpeed.setVisibility(v -> this.page.getValue() == Page.Movement && this.vertical.getValue() != false);
        this.rotate.setVisibility(v -> this.page.getValue() == Page.Rotate);
        this.rotateMode.setVisibility(v -> this.page.getValue() == Page.Rotate && this.rotate.getValue() != false);
        this.predictTicks.setVisibility(v -> this.page.getValue() == Page.Rotate && this.rotate.getValue() != false);
        this.targetEsp.setVisibility(v -> this.page.getValue() == Page.Render);
        this.espFill.setVisibility(v -> this.page.getValue() == Page.Render && this.targetEsp.getValue() != false);
        this.espOutline.setVisibility(v -> this.page.getValue() == Page.Render && this.targetEsp.getValue() != false);
        this.lineWidth.setVisibility(v -> this.page.getValue() == Page.Render && this.targetEsp.getValue() != false);
    }

    @Override
    public void onEnable() {
        this.resetState(false);
    }

    @Override
    public void onDisable() {
        this.resetState(true);
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (AutoSpearPlusModule.nullCheck() || AutoSpearPlusModule.mc.field_1724 == null) {
            return;
        }
        if (!AutoSpearPlusModule.mc.field_1724.method_5805()) {
            this.resetState(false);
            return;
        }
        if (!this.whileUsing.getValue().booleanValue() && AutoSpearPlusModule.mc.field_1724.method_6115() && !this.selfCharging) {
            this.abort();
            return;
        }
        int spearSlot = this.findSpearSlot();
        if (spearSlot == -1) {
            this.abort();
            return;
        }
        this.ensureSpear(spearSlot);
        if (this.target != null && (!this.isValidTarget(this.target) || this.eyeDist((class_1297)this.target) > this.targetRange.getValue() + this.passDistance.getValue())) {
            this.target = null;
            if (this.state != State.IDLE) {
                this.stopCharge();
                this.state = State.IDLE;
            }
        }
        if (this.target == null) {
            this.target = this.findTarget();
        }
        if (this.target == null) {
            if (this.state != State.IDLE) {
                this.stopCharge();
                this.state = State.IDLE;
            }
            return;
        }
        switch (this.state.ordinal()) {
            case 0: {
                this.beginApproach();
                break;
            }
            case 1: {
                this.tickRetreat();
                break;
            }
            case 2: {
                this.tickCharge();
                break;
            }
            case 3: {
                this.tickPass();
                break;
            }
            case 4: {
                this.tickReturn();
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        double dy;
        class_243 horizontal;
        class_243 goal;
        if (AutoSpearPlusModule.nullCheck() || AutoSpearPlusModule.mc.field_1724 == null || this.state == State.IDLE || this.target == null) {
            return;
        }
        switch (this.state.ordinal()) {
            case 1: {
                goal = this.retreatGoal;
                break;
            }
            case 2: {
                goal = this.aimPoint();
                break;
            }
            case 3: {
                goal = this.passGoal;
                break;
            }
            case 4: {
                goal = this.returnGoal;
                break;
            }
            default: {
                goal = null;
            }
        }
        if (goal == null) {
            return;
        }
        double speed = this.state == State.CHARGE || this.state == State.PASS ? this.chargeSpeed.getValue() : this.moveSpeed.getValue();
        class_243 pos = AutoSpearPlusModule.mc.field_1724.method_73189();
        class_243 dir = new class_243(goal.field_1352 - pos.field_1352, 0.0, goal.field_1350 - pos.field_1350);
        double len = Math.sqrt(dir.field_1352 * dir.field_1352 + dir.field_1350 * dir.field_1350);
        class_243 class_2433 = horizontal = len < 0.01 ? this.facing() : new class_243(dir.field_1352 / len, 0.0, dir.field_1350 / len);
        double vy = this.vertical.getValue() != false ? (Math.abs(dy = goal.field_1351 - pos.field_1351) > 0.2 ? class_3532.method_15350((double)(dy * 0.3), (double)(-this.climbSpeed.getValue().doubleValue()), (double)this.climbSpeed.getValue()) : 0.0) : AutoSpearPlusModule.mc.field_1724.method_18798().field_1351;
        class_243 move = new class_243(horizontal.field_1352 * speed, vy, horizontal.field_1350 * speed);
        event.setVec(move);
        AutoSpearPlusModule.mc.field_1724.method_18800(move.field_1352, move.field_1351, move.field_1350);
        if (this.autoSprint.getValue().booleanValue()) {
            AutoSpearPlusModule.mc.field_1724.method_5728(true);
        }
    }

    private void beginApproach() {
        this.returnGoal = AutoSpearPlusModule.mc.field_1724.method_73189();
        this.beginCharge();
        class_243 dir = this.horizontalDir(AutoSpearPlusModule.mc.field_1724.method_73189(), this.target.method_73189());
        if (dir.method_1027() < 1.0E-6) {
            dir = this.facing();
        }
        this.retreatGoal = this.retreatPoint(dir);
        this.state = State.RETREAT;
    }

    private void tickRetreat() {
        class_243 dir;
        if (!this.isValidTarget(this.target)) {
            this.finishPass();
            return;
        }
        this.beginCharge();
        if (this.retreatGoal == null) {
            this.retreatGoal = this.retreatPoint(this.horizontalDir(AutoSpearPlusModule.mc.field_1724.method_73189(), this.target.method_73189()));
        }
        if ((dir = this.horizontalDir(AutoSpearPlusModule.mc.field_1724.method_73189(), this.target.method_73189())).method_1027() > 1.0E-6) {
            this.retreatGoal = this.retreatPoint(dir);
        }
        if (this.rotate.getValue().booleanValue()) {
            this.aimAt(this.aimPoint());
        }
        if (this.chargeArmed() && this.horizontalDist(AutoSpearPlusModule.mc.field_1724.method_73189(), this.retreatGoal) < 1.2) {
            this.passDirection = dir.method_1027() > 1.0E-6 ? dir : this.facing();
            this.state = State.CHARGE;
        }
    }

    private void tickCharge() {
        double gap;
        if (!this.isValidTarget(this.target)) {
            this.finishPass();
            return;
        }
        this.beginCharge();
        if (this.rotate.getValue().booleanValue()) {
            this.aimAt(this.aimPoint());
        }
        if ((gap = this.eyeDist((class_1297)this.target)) <= this.hitRange.getValue() && this.chargeArmed() || AutoSpearPlusModule.mc.field_1724.method_5829().method_994(this.target.method_5829()) && this.chargeArmed()) {
            class_243 dir = this.horizontalDir(AutoSpearPlusModule.mc.field_1724.method_73189(), this.target.method_73189());
            this.passDirection = dir.method_1027() > 1.0E-6 ? dir : this.facing();
            this.passGoal = AutoSpearPlusModule.mc.field_1724.method_73189().method_1019(this.passDirection.method_1021(this.passDistance.getValue().doubleValue()));
            this.state = State.PASS;
            return;
        }
        if (!this.chargeArmed() && gap > this.chargeDistance.getValue() + 2.0) {
            this.state = State.RETREAT;
        }
    }

    private void tickPass() {
        this.beginCharge();
        boolean ahead = false;
        if (this.isValidTarget(this.target)) {
            class_243 toTarget = this.horizontalDir(AutoSpearPlusModule.mc.field_1724.method_73189(), this.target.method_73189());
            boolean bl = ahead = toTarget.method_1026(this.passDirection) > 0.0;
        }
        if (this.rotate.getValue().booleanValue()) {
            if (ahead && this.isValidTarget(this.target)) {
                this.aimAt(this.aimPoint());
            } else {
                this.aimAt(new class_243(AutoSpearPlusModule.mc.field_1724.method_23317() + this.passDirection.field_1352 * 8.0, AutoSpearPlusModule.mc.field_1724.method_23320(), AutoSpearPlusModule.mc.field_1724.method_23321() + this.passDirection.field_1350 * 8.0));
            }
        }
        if (this.passGoal == null || this.horizontalDist(AutoSpearPlusModule.mc.field_1724.method_73189(), this.passGoal) < 1.0) {
            this.stopCharge();
            if (this.returnAfter.getValue().booleanValue() && this.returnGoal != null) {
                this.state = State.RETURN;
            } else {
                this.state = State.IDLE;
                this.target = null;
            }
        }
    }

    private void tickReturn() {
        if (this.returnGoal == null || this.horizontalDist(AutoSpearPlusModule.mc.field_1724.method_73189(), this.returnGoal) < 1.0) {
            this.state = State.IDLE;
            this.target = null;
            return;
        }
        if (this.rotate.getValue().booleanValue()) {
            this.aimAt(new class_243(this.returnGoal.field_1352, AutoSpearPlusModule.mc.field_1724.method_23320(), this.returnGoal.field_1350));
        }
    }

    private void beginCharge() {
        if (AutoSpearPlusModule.mc.field_1724 == null || AutoSpearPlusModule.mc.field_1761 == null) {
            return;
        }
        if (!this.isSpearStack(AutoSpearPlusModule.mc.field_1724.method_6047())) {
            return;
        }
        if (this.pendingRecharge) {
            this.pendingRecharge = false;
            AutoSpearPlusModule.mc.field_1690.field_1904.method_23481(true);
            AutoSpearPlusModule.mc.field_1761.method_2919((class_1657)AutoSpearPlusModule.mc.field_1724, class_1268.field_5808);
            this.selfCharging = true;
            this.chargeStartTick = AutoSpearPlusModule.mc.field_1724.field_6012;
            return;
        }
        if (!this.selfCharging) {
            this.selfCharging = true;
            this.chargeStartTick = AutoSpearPlusModule.mc.field_1724.field_6012;
            AutoSpearPlusModule.mc.field_1690.field_1904.method_23481(true);
            AutoSpearPlusModule.mc.field_1761.method_2919((class_1657)AutoSpearPlusModule.mc.field_1724, class_1268.field_5808);
            return;
        }
        if (this.chargeExpired()) {
            AutoSpearPlusModule.mc.field_1761.method_2897((class_1657)AutoSpearPlusModule.mc.field_1724);
            AutoSpearPlusModule.mc.field_1690.field_1904.method_23481(false);
            this.selfCharging = false;
            this.chargeStartTick = -1;
            this.pendingRecharge = true;
            return;
        }
        AutoSpearPlusModule.mc.field_1690.field_1904.method_23481(true);
        if (!AutoSpearPlusModule.mc.field_1724.method_6115()) {
            AutoSpearPlusModule.mc.field_1761.method_2919((class_1657)AutoSpearPlusModule.mc.field_1724, class_1268.field_5808);
            this.chargeStartTick = AutoSpearPlusModule.mc.field_1724.field_6012;
        }
    }

    private void stopCharge() {
        boolean wasCharging = this.selfCharging;
        this.selfCharging = false;
        this.pendingRecharge = false;
        this.chargeStartTick = -1;
        if (AutoSpearPlusModule.mc.field_1690 != null) {
            AutoSpearPlusModule.mc.field_1690.field_1904.method_23481(false);
        }
        if (wasCharging && AutoSpearPlusModule.mc.field_1724 != null && AutoSpearPlusModule.mc.field_1761 != null && AutoSpearPlusModule.mc.field_1724.method_6115()) {
            AutoSpearPlusModule.mc.field_1761.method_2897((class_1657)AutoSpearPlusModule.mc.field_1724);
        }
    }

    private int chargeElapsed() {
        if (!this.selfCharging || this.chargeStartTick < 0 || AutoSpearPlusModule.mc.field_1724 == null || !AutoSpearPlusModule.mc.field_1724.method_6115()) {
            return 0;
        }
        return AutoSpearPlusModule.mc.field_1724.field_6012 - this.chargeStartTick;
    }

    private boolean chargeArmed() {
        int elapsed = this.chargeElapsed();
        return elapsed >= this.requiredChargeTicks() && elapsed <= this.maxChargeTicks();
    }

    private boolean chargeExpired() {
        return this.selfCharging && this.chargeElapsed() > this.maxChargeTicks();
    }

    private int requiredChargeTicks() {
        class_12123 component = this.chargeComponent();
        return (component != null ? component.comp_4957() : 12) + this.extraCharge.getValue();
    }

    private int maxChargeTicks() {
        class_12123 component = this.chargeComponent();
        return component != null ? Math.max(component.method_75228(), this.requiredChargeTicks() + 1) : 240;
    }

    private class_12123 chargeComponent() {
        if (AutoSpearPlusModule.mc.field_1724 == null) {
            return null;
        }
        return (class_12123)AutoSpearPlusModule.mc.field_1724.method_6047().method_58694(class_9334.field_63632);
    }

    private int findSpearSlot() {
        if (AutoSpearPlusModule.mc.field_1724 == null) {
            return -1;
        }
        for (int i = 0; i < 9; ++i) {
            if (!this.isSpearStack(AutoSpearPlusModule.mc.field_1724.method_31548().method_5438(i))) continue;
            return i;
        }
        return -1;
    }

    private boolean isSpearStack(class_1799 stack) {
        return stack != null && !stack.method_7960() && stack.method_57826(class_9334.field_63632);
    }

    private void ensureSpear(int slot) {
        if (AutoSpearPlusModule.mc.field_1724 == null) {
            return;
        }
        int selected = AutoSpearPlusModule.mc.field_1724.method_31548().method_67532();
        if (selected != slot) {
            if (this.selfCharging) {
                this.stopCharge();
            }
            if (this.originalSlot == -1) {
                this.originalSlot = selected;
            }
            AutoSpearPlusModule.mc.field_1724.method_31548().method_61496(slot);
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787((class_2596)new class_2868(slot));
            }
        }
    }

    private void restoreSlot() {
        if (this.originalSlot != -1 && AutoSpearPlusModule.mc.field_1724 != null) {
            AutoSpearPlusModule.mc.field_1724.method_31548().method_61496(this.originalSlot);
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787((class_2596)new class_2868(this.originalSlot));
            }
            this.originalSlot = -1;
        }
    }

    private class_1309 findTarget() {
        if (AutoSpearPlusModule.mc.field_1687 == null || AutoSpearPlusModule.mc.field_1724 == null) {
            return null;
        }
        double range = this.targetRange.getValue();
        double rangeSq = range * range;
        class_1309 best = null;
        double bestScore = Double.MAX_VALUE;
        for (class_1297 entity : AutoSpearPlusModule.mc.field_1687.method_18112()) {
            double distanceSq;
            class_1309 living;
            if (!(entity instanceof class_1309) || !this.isValidTarget(living = (class_1309)entity) || (distanceSq = AutoSpearPlusModule.mc.field_1724.method_5858(entity)) > rangeSq) continue;
            double d = this.targetMode.getValue() == TargetMode.Health ? (double)(living.method_6032() + living.method_6067()) : distanceSq;
            double score = d;
            if (!(score < bestScore)) continue;
            bestScore = score;
            best = living;
        }
        return best;
    }

    private boolean isValidTarget(class_1309 entity) {
        if (entity == null || entity == AutoSpearPlusModule.mc.field_1724 || !entity.method_5805() || entity.method_31481()) {
            return false;
        }
        if (entity instanceof class_1531) {
            return false;
        }
        if (entity instanceof class_1657) {
            class_1657 player = (class_1657)entity;
            if (player.method_7325() || player.method_68878()) {
                return false;
            }
            return OyVey.friendManager == null || !OyVey.friendManager.isFriend(player);
        }
        return this.playersOnly.getValue() == false;
    }

    private class_243 aimPoint() {
        if (this.target == null) {
            return AutoSpearPlusModule.mc.field_1724.method_73189();
        }
        class_243 center = this.target.method_5829().method_1005();
        class_243 velocity = this.target.method_18798();
        class_243 predicted = center.method_1019(velocity.method_1021(this.predictTicks.getValue().doubleValue()));
        return new class_243(predicted.field_1352, center.field_1351 + this.yOffset.getValue(), predicted.field_1350);
    }

    private class_243 retreatPoint(class_243 towardTarget) {
        class_243 base = this.target.method_73189();
        double distance = Math.max(this.chargeDistance.getValue(), 1.0);
        double x = base.field_1352 - towardTarget.field_1352 * distance;
        double z = base.field_1350 - towardTarget.field_1350 * distance;
        double y = this.vertical.getValue() != false ? this.target.method_23318() + this.yOffset.getValue() : AutoSpearPlusModule.mc.field_1724.method_23318();
        return new class_243(x, y, z);
    }

    private class_243 horizontalDir(class_243 from, class_243 to) {
        class_243 delta = new class_243(to.field_1352 - from.field_1352, 0.0, to.field_1350 - from.field_1350);
        double len = Math.sqrt(delta.field_1352 * delta.field_1352 + delta.field_1350 * delta.field_1350);
        return len < 0.01 ? class_243.field_1353 : new class_243(delta.field_1352 / len, 0.0, delta.field_1350 / len);
    }

    private class_243 facing() {
        double yaw = Math.toRadians(AutoSpearPlusModule.mc.field_1724.method_36454());
        return new class_243(-Math.sin(yaw), 0.0, Math.cos(yaw)).method_1029();
    }

    private double eyeDist(class_1297 entity) {
        class_243 eyes = AutoSpearPlusModule.mc.field_1724.method_33571();
        class_238 box = entity.method_5829();
        double dx = Math.max(0.0, Math.max(box.field_1323 - eyes.field_1352, eyes.field_1352 - box.field_1320));
        double dy = Math.max(0.0, Math.max(box.field_1322 - eyes.field_1351, eyes.field_1351 - box.field_1325));
        double dz = Math.max(0.0, Math.max(box.field_1321 - eyes.field_1350, eyes.field_1350 - box.field_1324));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private double horizontalDist(class_243 a, class_243 b) {
        double dx = a.field_1352 - b.field_1352;
        double dz = a.field_1350 - b.field_1350;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void aimAt(class_243 point) {
        if (point == null || AutoSpearPlusModule.mc.field_1724 == null) {
            return;
        }
        Angles angles = Angles.pos(point);
        if (this.rotateMode.getValue() == RotateMode.Silent && OyVey.rotationManager != null) {
            OyVey.rotationManager.sync(angles, 900, () -> {}, AntiCheatModule.RotateMode.ONTICK, this, () -> this.isEnabled() && this.target != null && this.isValidTarget(this.target));
        } else {
            AutoSpearPlusModule.mc.field_1724.method_36456(angles.yRot());
            AutoSpearPlusModule.mc.field_1724.method_36457(angles.xRot());
        }
    }

    private void releaseRotation() {
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (AutoSpearPlusModule.nullCheck() || this.target == null || !this.targetEsp.getValue().booleanValue()) {
            return;
        }
        class_238 box = this.target.method_5829();
        boolean armed = this.chargeArmed();
        Color fill = armed ? new Color(60, 255, 120, 60) : this.espFill.getValue();
        Color outline = armed ? new Color(60, 255, 120, 235) : this.espOutline.getValue();
        RenderUtil.drawBoxFilled(event.getMatrix(), box, fill);
        RenderUtil.drawBox(event.getMatrix(), box, outline, this.lineWidth.getValue().floatValue());
    }

    private void finishPass() {
        this.stopCharge();
        this.releaseRotation();
        this.state = State.IDLE;
        this.target = null;
        this.passGoal = null;
    }

    private void abort() {
        this.stopCharge();
        this.releaseRotation();
        this.restoreSlot();
        this.state = State.IDLE;
        this.target = null;
        this.retreatGoal = null;
        this.passGoal = null;
        this.returnGoal = null;
    }

    private void resetState(boolean restoreSlot) {
        this.stopCharge();
        this.releaseRotation();
        if (restoreSlot) {
            this.restoreSlot();
        }
        this.state = State.IDLE;
        this.target = null;
        this.retreatGoal = null;
        this.passGoal = null;
        this.returnGoal = null;
        this.passDirection = class_243.field_1353;
        if (AutoSpearPlusModule.mc.field_1690 != null) {
            AutoSpearPlusModule.mc.field_1690.field_1894.method_23481(false);
        }
    }

    public static enum Page {
        General,
        Movement,
        Rotate,
        Render;

    }

    public static enum TargetMode {
        Distance,
        Health;

    }

    public static enum RotateMode {
        Silent,
        Client;

    }

    private static enum State {
        IDLE,
        RETREAT,
        CHARGE,
        PASS,
        RETURN;

    }
}

