/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2868
 *  net.minecraft.class_4587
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
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2868;
import net.minecraft.class_4587;
import net.minecraft.class_9334;

public class AutoSpearModule
extends Module {
    private static AutoSpearModule INSTANCE;
    public static final int SPEAR_ROTATION_PRIORITY = 900;
    public final Setting<Double> targetRange = this.num("Range", Double.valueOf(100.0), Double.valueOf(10.0), Double.valueOf(100.0), 1.0);
    public final Setting<Double> hitRange = this.num("HitRange", Double.valueOf(0.5), Double.valueOf(0.5), Double.valueOf(3.0), 0.1);
    public final Setting<Double> passDistance = this.num("PassDist", Double.valueOf(9.0), Double.valueOf(1.0), Double.valueOf(40.0), 1.0);
    public final Setting<Double> aimYOffset = this.num("Y-Offset", Double.valueOf(-0.1), Double.valueOf(-2.0), Double.valueOf(2.0), 0.1);
    public final Setting<Double> downSpeed = this.num("DownSpeed", Double.valueOf(0.7), Double.valueOf(0.2), Double.valueOf(5.0), 0.1);
    public final Setting<Double> predictTicks = this.num("PredictTicks", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(6.0), 0.5);
    public final Setting<Boolean> boost = this.bool("Boost", false);
    public final Setting<Bind> boostBind = this.key("BoostBind", Bind.none());
    public final Setting<Double> boostYTolerance = this.num("BoostYTolerance", Double.valueOf(5.0), Double.valueOf(0.2), Double.valueOf(5.0), 0.1);
    public final Setting<Boolean> renderHitbox = this.bool("Render", true);
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.5f), Float.valueOf(0.5f), Float.valueOf(5.0f), Float.valueOf(0.1f));
    public final Setting<Color> targetFillColor = this.color("TargetFill", new Color(255, 50, 50, 45));
    public final Setting<Color> targetOutlineColor = this.color("TargetOutline", new Color(255, 50, 50, 220));
    private JoustState currentState = JoustState.CHARGING;
    private class_1309 target;
    private int originalSlot = -1;
    private class_243 passDirection = class_243.field_1353;
    private boolean isRepositioning = false;

    public AutoSpearModule() {
        super("AutoSpear", "Direct pass-through jousting with kinetic spear.", Module.Category.COMBAT);
        INSTANCE = this;
        this.targetFillColor.setVisibility(v -> this.renderHitbox.getValue() != false && this.filled.getValue() != false);
        this.targetOutlineColor.setVisibility(v -> this.renderHitbox.getValue() != false && this.outline.getValue() != false);
        this.lineWidth.setVisibility(v -> this.renderHitbox.getValue() != false && this.outline.getValue() != false);
    }

    public static AutoSpearModule getInstance() {
        return INSTANCE;
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MoveEvent.class ? 1000 : 0;
    }

    public boolean isBoosting() {
        if (!(this.isEnabled() && this.boost.getValue().booleanValue() && this.boostBind.getValue().isDown())) {
            return false;
        }
        if (this.target == null || AutoSpearModule.mc.field_1724 == null) {
            return false;
        }
        return Math.abs(AutoSpearModule.mc.field_1724.method_23318() - this.target.method_23318()) <= this.boostYTolerance.getValue();
    }

    @Override
    public void onDisable() {
        this.resetFlightInputs();
        this.stopCharging();
        this.currentState = JoustState.CHARGING;
        this.isRepositioning = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoSpearModule.nullCheck()) {
            return;
        }
        if (this.target != null && (!this.isValidTarget(this.target) || (double)AutoSpearModule.mc.field_1724.method_5739((class_1297)this.target) > this.targetRange.getValue() + this.passDistance.getValue())) {
            this.target = null;
            this.currentState = JoustState.CHARGING;
            this.isRepositioning = false;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
        }
        if (this.target == null) {
            this.target = this.findTarget();
            if (this.target == null) {
                this.resetFlightInputs();
                this.stopCharging();
                if (OyVey.rotationManager != null) {
                    OyVey.rotationManager.cancel(this);
                }
                return;
            }
        }
        int spearSlot = this.findSpearSlot();
        boolean hasOffhand = this.isKineticSpear(AutoSpearModule.mc.field_1724.method_6079());
        if (spearSlot == -1 && !hasOffhand) {
            this.resetFlightInputs();
            this.stopCharging();
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
            return;
        }
        if (spearSlot != -1 && this.getSelectedSlot() != spearSlot) {
            if (this.originalSlot == -1) {
                this.originalSlot = this.getSelectedSlot();
            }
            this.setSelectedSlot(spearSlot);
        }
        class_1268 hand = hasOffhand ? class_1268.field_5810 : class_1268.field_5808;
        double distToTarget = AutoSpearModule.mc.field_1724.method_5739((class_1297)this.target);
        this.maintainCharging(hand);
        AutoSpearModule.mc.field_1690.field_1894.method_23481(true);
        AutoSpearModule.mc.field_1690.field_1832.method_23481(false);
        if (this.currentState == JoustState.CHARGING) {
            boolean physicalHit;
            double dz;
            double realVX = this.target.method_23317() - this.target.field_6014;
            double realVY = this.target.method_23318() - this.target.field_6036;
            double realVZ = this.target.method_23321() - this.target.field_5969;
            class_243 realMotion = new class_243(realVX, realVY, realVZ);
            class_243 targetCenter = this.target.method_5829().method_1005();
            if (this.predictTicks.getValue() > 0.0 && realMotion.method_1027() > 1.0E-4) {
                targetCenter = targetCenter.method_1019(realMotion.method_1021(this.predictTicks.getValue().doubleValue()));
            }
            double targetY = targetCenter.field_1351 + this.aimYOffset.getValue();
            double yDiff = targetY - AutoSpearModule.mc.field_1724.method_23318();
            double dx = targetCenter.field_1352 - AutoSpearModule.mc.field_1724.method_23317();
            double horizontalDist = Math.sqrt(dx * dx + (dz = targetCenter.field_1350 - AutoSpearModule.mc.field_1724.method_23321()) * dz);
            if (horizontalDist < 3.5 && Math.abs(yDiff) > 2.0) {
                this.isRepositioning = true;
                this.requestSilentAim(new class_243(targetCenter.field_1352 + (double)(dx < 0.0 ? -10 : 10), AutoSpearModule.mc.field_1724.method_23318(), targetCenter.field_1350 + (double)(dz < 0.0 ? -10 : 10)));
            } else {
                this.isRepositioning = false;
                this.requestSilentAim(new class_243(targetCenter.field_1352, targetY, targetCenter.field_1350));
            }
            AutoSpearModule.mc.field_1690.field_1903.method_23481(false);
            class_238 playerBox = AutoSpearModule.mc.field_1724.method_5829();
            class_238 targetBox = this.target.method_5829();
            boolean bl = physicalHit = (playerBox.method_994(targetBox) || distToTarget <= this.hitRange.getValue()) && !this.isRepositioning;
            if (physicalHit) {
                class_243 forwardDir = new class_243(dx, 0.0, dz).method_1029();
                this.passDirection = forwardDir.method_1027() > 0.01 ? forwardDir : AutoSpearModule.mc.field_1724.method_5720();
                this.currentState = JoustState.PASSING;
            }
        } else if (this.currentState == JoustState.PASSING) {
            class_243 straightAhead = AutoSpearModule.mc.field_1724.method_33571().method_1019(this.passDirection.method_1021(10.0));
            this.requestSilentAim(straightAhead);
            AutoSpearModule.mc.field_1690.field_1903.method_23481(false);
            AutoSpearModule.mc.field_1690.field_1832.method_23481(false);
            if (distToTarget >= this.passDistance.getValue()) {
                this.currentState = JoustState.CHARGING;
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        if (AutoSpearModule.nullCheck() || this.target == null || this.currentState != JoustState.CHARGING) {
            return;
        }
        class_243 movement = event.getVec();
        if (movement == null) {
            movement = AutoSpearModule.mc.field_1724.method_18798();
        }
        class_243 targetCenter = this.target.method_5829().method_1005();
        double targetY = targetCenter.field_1351 + this.aimYOffset.getValue();
        double yDiff = targetY - AutoSpearModule.mc.field_1724.method_23318();
        double newY = yDiff < -0.2 ? -this.downSpeed.getValue().doubleValue() : (yDiff > 0.2 ? Math.min(1.2, yDiff * 0.5) : 0.0);
        double dx = targetCenter.field_1352 - AutoSpearModule.mc.field_1724.method_23317();
        double dz = targetCenter.field_1350 - AutoSpearModule.mc.field_1724.method_23321();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        double horizontalSpeed = Math.sqrt(movement.field_1352 * movement.field_1352 + movement.field_1350 * movement.field_1350);
        double newX = movement.field_1352;
        double newZ = movement.field_1350;
        if (this.isRepositioning) {
            double awayZ;
            double awayX = AutoSpearModule.mc.field_1724.method_23317() - targetCenter.field_1352;
            double awayDist = Math.sqrt(awayX * awayX + (awayZ = AutoSpearModule.mc.field_1724.method_23321() - targetCenter.field_1350) * awayZ);
            if (awayDist < 0.1) {
                class_243 look = AutoSpearModule.mc.field_1724.method_5720();
                awayX = look.field_1352;
                awayZ = look.field_1350;
                awayDist = Math.sqrt(awayX * awayX + awayZ * awayZ);
            }
            if (awayDist > 0.01) {
                newX = awayX / awayDist * horizontalSpeed;
                newZ = awayZ / awayDist * horizontalSpeed;
            }
        } else if (horizontalDist > 0.01) {
            newX = dx / horizontalDist * horizontalSpeed;
            newZ = dz / horizontalDist * horizontalSpeed;
        }
        class_243 finalMove = new class_243(newX, newY, newZ);
        event.setVec(finalMove);
        AutoSpearModule.mc.field_1724.method_18799(finalMove);
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (AutoSpearModule.nullCheck() || !this.renderHitbox.getValue().booleanValue() || this.target == null || !this.target.method_5805()) {
            return;
        }
        class_4587 poseStack = event.getMatrix();
        class_238 entityBox = this.target.method_5829();
        double dist = AutoSpearModule.mc.field_1724.method_5739((class_1297)this.target);
        boolean inReach = dist <= this.hitRange.getValue();
        Color fill = inReach ? new Color(50, 255, 100, 70) : this.targetFillColor.getValue();
        Color outlineCol = inReach ? new Color(50, 255, 100, 255) : this.targetOutlineColor.getValue();
        this.renderBox(poseStack, entityBox, fill, outlineCol);
    }

    private void renderBox(class_4587 poseStack, class_238 box, Color fill, Color outlineCol) {
        if (this.filled.getValue().booleanValue() && fill.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(poseStack, box, fill);
        }
        if (this.outline.getValue().booleanValue() && outlineCol.getAlpha() > 0) {
            RenderUtil.drawBox(poseStack, box, outlineCol, this.lineWidth.getValue().floatValue());
        }
    }

    private void requestSilentAim(class_243 targetPos) {
        if (targetPos == null || OyVey.rotationManager == null) {
            return;
        }
        Angles targetAngles = Angles.pos(targetPos);
        OyVey.rotationManager.sync(targetAngles, 900, () -> {}, AntiCheatModule.RotateMode.ONTICK, this, () -> this.isEnabled() && this.target != null && this.target.method_5805());
    }

    private void maintainCharging(class_1268 hand) {
        AutoSpearModule.mc.field_1690.field_1904.method_23481(true);
        if (!AutoSpearModule.mc.field_1724.method_6115() && AutoSpearModule.mc.field_1761 != null) {
            AutoSpearModule.mc.field_1761.method_2919((class_1657)AutoSpearModule.mc.field_1724, hand);
        }
    }

    private void stopCharging() {
        AutoSpearModule.mc.field_1690.field_1904.method_23481(false);
        if (AutoSpearModule.mc.field_1761 != null && AutoSpearModule.mc.field_1724 != null && AutoSpearModule.mc.field_1724.method_6115()) {
            AutoSpearModule.mc.field_1761.method_2897((class_1657)AutoSpearModule.mc.field_1724);
        }
        this.target = null;
        if (this.originalSlot != -1 && AutoSpearModule.mc.field_1724 != null) {
            this.setSelectedSlot(this.originalSlot);
            this.originalSlot = -1;
        }
    }

    private void resetFlightInputs() {
        AutoSpearModule.mc.field_1690.field_1894.method_23481(false);
        AutoSpearModule.mc.field_1690.field_1903.method_23481(false);
        AutoSpearModule.mc.field_1690.field_1832.method_23481(false);
    }

    private int getSelectedSlot() {
        return AutoSpearModule.mc.field_1724.method_31548().method_67532();
    }

    private void setSelectedSlot(int slot) {
        if (slot < 0 || slot > 8) {
            return;
        }
        AutoSpearModule.mc.field_1724.method_31548().method_61496(slot);
        if (AutoSpearModule.mc.field_1724.field_3944 != null) {
            AutoSpearModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(slot));
        }
    }

    private boolean isKineticSpear(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return false;
        }
        return stack.method_57826(class_9334.field_63632);
    }

    private int findSpearSlot() {
        for (int i = 0; i < 9; ++i) {
            class_1799 stack = AutoSpearModule.mc.field_1724.method_31548().method_5438(i);
            if (!this.isKineticSpear(stack)) continue;
            return i;
        }
        return -1;
    }

    private boolean isValidTarget(class_1309 entity) {
        if (entity == null || !entity.method_5805()) {
            return false;
        }
        if (entity instanceof class_1657) {
            class_1657 player = (class_1657)entity;
            if (player == AutoSpearModule.mc.field_1724 || player.method_7325() || player.method_68878()) {
                return false;
            }
            if (OyVey.friendManager != null && OyVey.friendManager.isFriend(player)) {
                return false;
            }
        }
        return true;
    }

    private class_1309 findTarget() {
        if (AutoSpearModule.mc.field_1687 == null || AutoSpearModule.mc.field_1724 == null) {
            return null;
        }
        double maxDistSq = this.targetRange.getValue() * this.targetRange.getValue();
        class_1657 closestTarget = null;
        double closestDistSq = Double.MAX_VALUE;
        for (class_1297 entity : AutoSpearModule.mc.field_1687.method_18112()) {
            double distSq;
            class_1657 player;
            if (!(entity instanceof class_1657) || !this.isValidTarget((class_1309)(player = (class_1657)entity)) || !((distSq = AutoSpearModule.mc.field_1724.method_5858((class_1297)player)) <= maxDistSq) || !(distSq < closestDistSq)) continue;
            closestDistSq = distSq;
            closestTarget = player;
        }
        return closestTarget;
    }

    private static enum JoustState {
        CHARGING,
        PASSING;

    }
}

