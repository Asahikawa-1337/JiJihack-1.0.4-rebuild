/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1533
 *  net.minecraft.class_1534
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_2399
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2886
 *  net.minecraft.class_3532
 *  net.minecraft.class_3736
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.movement.ElytraFlyModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1533;
import net.minecraft.class_1534;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2399;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2886;
import net.minecraft.class_3532;
import net.minecraft.class_3736;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public final class PearlClipModule
extends Module {
    public static PearlClipModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.PEARL);
    public final Setting<Boolean> onEnable = this.bool("OnEnable", true);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", true);
    public final Setting<Boolean> breakBlock = this.bool("Break", true);
    public final Setting<Boolean> scaffolding = this.bool("Scaffolding", true);
    public final Setting<Boolean> packetMine = this.bool("PacketMine", false);
    public final Setting<Boolean> crystal = this.bool("Crystal", true);
    public final Setting<Boolean> itemFrame = this.bool("ItemFrame", true);
    public final Setting<Boolean> paint = this.bool("Paint", true);
    public final Setting<Boolean> rotate = this.bool("Rotate", true);
    public final Setting<Boolean> correct = this.bool("Correct", true);
    public final Setting<Boolean> dynamicPitch = this.bool("DynamicPitch", false);
    public final Setting<Double> factor = this.num("Factor", Double.valueOf(0.5), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Boolean> onlyHard = this.bool("OnlyHard", false);
    public final Setting<Double> pitch = this.num("Pitch", Double.valueOf(88.0), Double.valueOf(0.0), Double.valueOf(90.0), 1.0);
    public final Setting<Timing> timing = this.mode("Timing", Timing.ALL);
    public final Setting<Boolean> yawStep = this.bool("YawStep", true);
    public final Setting<Boolean> fallFlying = this.bool("FallFlying", true);
    public final Setting<Double> steps = this.num("Steps", Double.valueOf(1.0), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Double> fov = this.num("Fov", Double.valueOf(360.0), Double.valueOf(0.0), Double.valueOf(360.0), 0.1);
    public final Setting<Integer> priority = this.num("Priority", 1000000, 0, 1000000);
    public final Setting<Boolean> sync = this.bool("Sync", true);
    private boolean pendingThrow;
    private class_243 stepTarget;

    public PearlClipModule() {
        super("PearlClip", "Throws a corrected ender pearl to phase through blocks.", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.scaffolding.setParent(this.breakBlock);
        this.packetMine.setParent(this.breakBlock);
        this.crystal.setParent(this.breakBlock);
        this.itemFrame.setParent(this.breakBlock);
        this.paint.setParent(this.breakBlock);
        this.rotate.setParent(this.breakBlock);
        this.dynamicPitch.setParent(this.correct);
        this.factor.setParent(this.dynamicPitch);
        this.onlyHard.setParent(this.dynamicPitch);
        this.fallFlying.setParent(this.yawStep);
        this.steps.setParent(this.yawStep);
        this.fov.setParent(this.yawStep);
        this.priority.setParent(this.yawStep);
        this.sync.setParent(this.yawStep);
        this.scaffolding.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.packetMine.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.crystal.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.itemFrame.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.paint.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.rotate.setVisibility(value -> this.breakBlock.getValue() != false && this.breakBlock.isExpanded());
        this.dynamicPitch.setVisibility(value -> this.correct.getValue() != false && this.correct.isExpanded());
        this.factor.setVisibility(value -> this.correct.getValue() != false && this.dynamicPitch.getValue() != false && this.dynamicPitch.isExpanded());
        this.onlyHard.setVisibility(value -> this.correct.getValue() != false && this.dynamicPitch.getValue() != false && this.dynamicPitch.isExpanded());
        this.pitch.setVisibility(value -> this.correct.getValue() == false || this.dynamicPitch.getValue() == false);
        this.fallFlying.setVisibility(value -> this.yawStep.getValue() != false && this.yawStep.isExpanded());
        this.steps.setVisibility(value -> this.yawStep.getValue() != false && this.yawStep.isExpanded());
        this.fov.setVisibility(value -> this.yawStep.getValue() != false && this.yawStep.isExpanded());
        this.priority.setVisibility(value -> this.yawStep.getValue() != false && this.yawStep.isExpanded());
        this.sync.setVisibility(value -> this.yawStep.getValue() != false && this.yawStep.isExpanded());
    }

    @Override
    @Oa7hExclude
    public void onEnable() {
        this.pendingThrow = false;
        this.stepTarget = null;
        if (PearlClipModule.nullCheck() || !this.hasPearl()) {
            this.disable();
            return;
        }
        if (this.onEnable.getValue().booleanValue()) {
            this.tickPhase();
        }
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.pendingThrow = false;
        this.stepTarget = null;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    @Oa7hExclude
    public String getDisplayInfo() {
        return this.mode.getValue().name();
    }

    @Subscribe
    @Oa7hExclude
    private void onPreTick(TickEvent.Pre event) {
        if (this.timing.getValue() != Timing.POST) {
            this.tickPhase();
        }
    }

    @Override
    @Oa7hExclude
    public void onTick() {
        if (this.timing.getValue() != Timing.PRE) {
            this.tickPhase();
        }
    }

    @Oa7hExclude
    private void tickPhase() {
        if (!this.isEnabled() || this.pendingThrow || PearlClipModule.nullCheck()) {
            return;
        }
        if (!this.hasPearl()) {
            this.disable();
            return;
        }
        if (!this.canUseHere()) {
            return;
        }
        if (this.clearObstruction()) {
            return;
        }
        if (!this.shouldYawStep()) {
            this.throwWithRotation(new Angles(this.correctYaw(), this.correctPitch()));
            return;
        }
        this.stepTarget = this.snappedTarget();
        Angles desired = Angles.pos(this.stepTarget);
        AntiCheatModule.RotateMode rotateMode = AntiCheatModule.globalRotateMode();
        if (rotateMode == AntiCheatModule.RotateMode.NONE || OyVey.rotationManager == null) {
            this.throwWithRotation(new Angles(this.correctYaw(), this.correctPitch()));
            return;
        }
        Angles stepped = this.stepTowards(desired);
        OyVey.rotationManager.sync(stepped, this.priority.getValue(), () -> {}, rotateMode, this, () -> this.isEnabled() && !this.pendingThrow && this.stepTarget != null);
        if (!OyVey.rotationManager.inFov(desired, this.fov.getValue().floatValue())) {
            return;
        }
        if (this.sync.getValue().booleanValue()) {
            this.throwWithRotation(new Angles(this.correctYaw(), this.correctPitch()));
        } else {
            this.throwWithRotation(new Angles(OyVey.rotationManager.getServerYaw(), OyVey.rotationManager.getServerPitch()));
        }
    }

    @Oa7hExclude
    private boolean canUseHere() {
        if (!this.onlyGround.getValue().booleanValue()) {
            return true;
        }
        return PearlClipModule.mc.field_1724.method_24828() || PearlClipModule.mc.field_1687.method_8320(PearlClipModule.mc.field_1724.method_24515()).method_26204() instanceof class_2399;
    }

    @Oa7hExclude
    private boolean clearObstruction() {
        if (!this.breakBlock.getValue().booleanValue()) {
            return false;
        }
        class_2338 self = PearlClipModule.mc.field_1724.method_24515();
        if (this.scaffolding.getValue().booleanValue()) {
            if (PearlClipModule.mc.field_1687.method_8320(self).method_26204() instanceof class_3736) {
                this.mine(self);
                return true;
            }
            class_2338 above = self.method_10084();
            if (PearlClipModule.mc.field_1687.method_8320(above).method_26204() instanceof class_3736) {
                this.mine(above);
                return true;
            }
        }
        class_238 playerBox = PearlClipModule.mc.field_1724.method_5829();
        for (class_1297 entity : PearlClipModule.mc.field_1687.method_18112()) {
            if (entity instanceof class_1511) {
                class_1511 endCrystal = (class_1511)entity;
                if (this.crystal.getValue().booleanValue() && endCrystal.method_23318() < PearlClipModule.mc.field_1724.method_23318() && endCrystal.method_5829().method_994(playerBox)) {
                    this.attack((class_1297)endCrystal);
                    continue;
                }
            }
            if (entity instanceof class_1533) {
                class_1533 frame = (class_1533)entity;
                if (this.itemFrame.getValue().booleanValue() && frame.method_5829().method_994(new class_238(self))) {
                    if (!frame.method_6940().method_7960()) {
                        this.attack((class_1297)frame);
                    }
                    this.attack((class_1297)frame);
                    continue;
                }
            }
            if (!(entity instanceof class_1534)) continue;
            class_1534 painting = (class_1534)entity;
            if (!this.paint.getValue().booleanValue() || !painting.method_5829().method_994(new class_238(self))) continue;
            this.attack((class_1297)painting);
        }
        return false;
    }

    @Oa7hExclude
    private void mine(class_2338 pos) {
        SpeedMineModule speedMine;
        InteractionUtil.breakBlock(pos);
        if (this.packetMine.getValue().booleanValue() && (speedMine = SpeedMineModule.INSTANCE) != null && speedMine.isEnabled()) {
            speedMine.mine(pos);
        }
    }

    @Oa7hExclude
    private void attack(class_1297 entity) {
        if (PearlClipModule.mc.field_1761 == null) {
            return;
        }
        Runnable attack = () -> PearlClipModule.mc.field_1761.method_2918((class_1657)PearlClipModule.mc.field_1724, entity);
        if (!this.rotate.getValue().booleanValue() || OyVey.rotationManager == null) {
            attack.run();
        } else {
            OyVey.rotationManager.rotateC06(Angles.entity(entity), this.priority.getValue(), attack);
        }
    }

    @Oa7hExclude
    private void throwWithRotation(Angles angles) {
        if (this.pendingThrow) {
            return;
        }
        this.pendingThrow = true;
        AntiCheatModule.RotateMode rotationMode = AntiCheatModule.globalRotateMode();
        Runnable action = () -> {
            try {
                if (this.sendPearl(angles.yRot(), angles.xRot())) {
                    this.disable();
                } else {
                    this.pendingThrow = false;
                }
            }
            finally {
                if (!this.isEnabled()) {
                    this.pendingThrow = false;
                }
            }
        };
        if (OyVey.rotationManager == null || rotationMode == AntiCheatModule.RotateMode.NONE) {
            action.run();
        } else if (rotationMode == AntiCheatModule.RotateMode.C06) {
            OyVey.rotationManager.rotateC06(angles, this.priority.getValue(), action);
        } else {
            OyVey.rotationManager.sync(angles, this.priority.getValue(), action, rotationMode, this, () -> this.isEnabled() && this.pendingThrow);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Oa7hExclude
    private boolean sendPearl(float yaw, float pitch) {
        if (PearlClipModule.mc.field_1724.field_3944 == null) {
            return false;
        }
        if (PearlClipModule.mc.field_1724.method_6079().method_31574(class_1802.field_8634)) {
            this.sendPearlPacket(class_1268.field_5810, yaw, pitch);
            return true;
        }
        if (OyVey.switchManager == null) {
            return false;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(this::isPearl, AntiCheatModule.globalSwitchMode(), this);
        if (!lease.isUsable()) {
            return false;
        }
        try {
            this.sendPearlPacket(class_1268.field_5808, yaw, pitch);
            boolean bl = true;
            return bl;
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private void sendPearlPacket(class_1268 hand, float yaw, float pitch) {
        PearlClipModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2886(hand, 0, yaw, pitch));
        PearlClipModule.mc.field_1724.method_6104(hand);
    }

    @Oa7hExclude
    private boolean hasPearl() {
        if (PearlClipModule.nullCheck()) {
            return false;
        }
        if (PearlClipModule.mc.field_1724.method_6079().method_31574(class_1802.field_8634)) {
            return true;
        }
        AntiCheatModule.SwitchMode switchMode = AntiCheatModule.globalSwitchMode();
        int limit = switchMode == AntiCheatModule.SwitchMode.INVENTORY ? 36 : 9;
        for (int slot = 0; slot < limit; ++slot) {
            if (!this.isPearl(PearlClipModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return true;
        }
        return false;
    }

    @Oa7hExclude
    private boolean isPearl(class_1799 stack) {
        return stack != null && stack.method_31574(class_1802.field_8634);
    }

    @Oa7hExclude
    private boolean shouldYawStep() {
        if (!this.yawStep.getValue().booleanValue()) {
            return false;
        }
        if (this.fallFlying.getValue().booleanValue()) {
            return true;
        }
        ElytraFlyModule elytraFly = ElytraFlyModule.getInstance();
        return !PearlClipModule.mc.field_1724.method_6128() && (elytraFly == null || !elytraFly.isEnabled());
    }

    @Oa7hExclude
    private class_243 snappedTarget() {
        double x = PearlClipModule.mc.field_1724.method_23317();
        double z = PearlClipModule.mc.field_1724.method_23321();
        return new class_243(x + class_3532.method_15350((double)(PearlClipModule.closest(x, Math.floor(x) + 0.241, Math.floor(x) + 0.759) - x), (double)-0.2, (double)0.2), PearlClipModule.mc.field_1724.method_23318() - 0.5, z + class_3532.method_15350((double)(PearlClipModule.closest(z, Math.floor(z) + 0.241, Math.floor(z) + 0.759) - z), (double)-0.2, (double)0.2));
    }

    @Oa7hExclude
    private Angles stepTowards(Angles desired) {
        if (OyVey.rotationManager == null || this.steps.getValue() >= 1.0) {
            return desired;
        }
        float progress = this.steps.getValue().floatValue();
        float yaw = OyVey.rotationManager.getServerYaw();
        float pitch = OyVey.rotationManager.getServerPitch();
        return new Angles(yaw + class_3532.method_15393((float)(desired.yRot() - yaw)) * progress, pitch + (desired.xRot() - pitch) * progress);
    }

    @Oa7hExclude
    private float correctYaw() {
        if (!this.correct.getValue().booleanValue()) {
            return PearlClipModule.mc.field_1724.method_36454();
        }
        if (this.dynamicPitch.getValue().booleanValue()) {
            return Angles.pos(this.correctTarget()).yRot();
        }
        return class_3532.method_15393((float)(Angles.pos(PearlClipModule.mc.field_1724.method_24515().method_46558()).yRot() - 180.0f));
    }

    @Oa7hExclude
    private float correctPitch() {
        if (this.correct.getValue().booleanValue() && this.dynamicPitch.getValue().booleanValue()) {
            return Angles.pos(this.correctTarget()).xRot();
        }
        return this.pitch.getValue().floatValue();
    }

    @Oa7hExclude
    private class_243 correctTarget() {
        class_243 center;
        class_2338 base = PearlClipModule.mc.field_1724.method_24515();
        class_243 closest = center = base.method_46558();
        double closestDistance = Double.MAX_VALUE;
        for (int x : new int[]{1, -1}) {
            for (int z : new int[]{1, -1}) {
                class_243 point;
                double distance;
                
                class_2338 xPos = base.method_10069(x, 0, 0);
                class_2338 zPos = base.method_10069(0, 0, z);
                class_2338 diagonal = base.method_10069(x, 0, z);
                boolean candidate = this.onlyHard.getValue().booleanValue() ? this.isHard(xPos) || this.isHard(zPos) || this.isHard(diagonal) : (!PearlClipModule.mc.field_1687.method_8320(xPos).method_26215() || !PearlClipModule.mc.field_1687.method_8320(zPos).method_26215() || !PearlClipModule.mc.field_1687.method_8320(diagonal).method_26215());
                if (!candidate || !((distance = (point = center.method_1031((double)x * this.factor.getValue(), 0.0, (double)z * this.factor.getValue())).method_1025(PearlClipModule.mc.field_1724.method_73189())) < closestDistance)) continue;
                closestDistance = distance;
                closest = point;
            }
        }
        return closest;
    }

    @Oa7hExclude
    private boolean isHard(class_2338 pos) {
        return PearlClipModule.mc.field_1687.method_8320(pos).method_26214((class_1922)PearlClipModule.mc.field_1687, pos) < 0.0f;
    }

    @Oa7hExclude
    private static double closest(double value, double low, double high) {
        return high - value > value - low ? low : high;
    }

    public static enum Mode {
        PEARL;

    }

    public static enum Timing {
        PRE,
        POST,
        ALL;

    }
}

