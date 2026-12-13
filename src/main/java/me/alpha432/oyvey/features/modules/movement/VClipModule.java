/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_2886
 */
package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_2886;

public class VClipModule
extends Module {
    public final Setting<Double> height = this.num("Height", Double.valueOf(4.0), Double.valueOf(1.0), Double.valueOf(5.0), 1.0);
    public final Setting<Boolean> useWindCharge = this.bool("UseWindCharge", true);
    public final Setting<Integer> windChargeDelay = this.num("WindChargeDelay", 1, 0, 10);
    public final Setting<Boolean> auto = this.bool("Auto", true);
    public final Setting<Integer> autoCheckRange = this.num("CheckRange", 3, 1, 3);
    public final Setting<Integer> autoDelay = this.num("Delay", Integer.valueOf(5), Integer.valueOf(0), Integer.valueOf(100), 5);
    private int autoTickCounter;
    private boolean wasBlockedAbove;
    private boolean hasExecutedOnce;
    private int pendingClipTicks = -1;

    public VClipModule() {
        super("VClip", "Clips the player through the ceiling.", Module.Category.MOVEMENT);
        this.windChargeDelay.setParent(this.useWindCharge);
        this.autoCheckRange.setParent(this.auto);
        this.autoDelay.setParent(this.auto);
    }

    @Override
    public void onEnable() {
        this.autoTickCounter = 0;
        this.wasBlockedAbove = false;
        this.hasExecutedOnce = false;
        this.pendingClipTicks = -1;
    }

    @Override
    public void onDisable() {
        this.wasBlockedAbove = false;
        this.hasExecutedOnce = false;
        this.pendingClipTicks = -1;
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
    }

    @Override
    public void onTick() {
        if (VClipModule.nullCheck()) {
            return;
        }
        if (this.pendingClipTicks > 0) {
            --this.pendingClipTicks;
            if (this.pendingClipTicks == 0) {
                this.doActualClip();
                this.pendingClipTicks = -1;
            }
            return;
        }
        if (this.pendingClipTicks == 0) {
            this.doActualClip();
            this.pendingClipTicks = -1;
            return;
        }
        if (this.auto.getValue().booleanValue()) {
            if (this.autoTickCounter++ < this.autoDelay.getValue()) {
                return;
            }
            this.autoTickCounter = 0;
            boolean shouldClip = this.shouldAutoClip();
            if (shouldClip && !this.wasBlockedAbove) {
                this.startClipSequence();
            }
            this.wasBlockedAbove = shouldClip;
            return;
        }
        if (!this.hasExecutedOnce) {
            this.hasExecutedOnce = true;
            this.startClipSequence();
        }
    }

    private void startClipSequence() {
        if (this.useWindCharge.getValue().booleanValue() && this.throwWindChargeDown()) {
            this.pendingClipTicks = this.windChargeDelay.getValue();
            if (this.pendingClipTicks <= 0) {
                this.doActualClip();
                this.pendingClipTicks = -1;
            }
            return;
        }
        this.doActualClip();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean throwWindChargeDown() {
        if (OyVey.switchManager == null || OyVey.rotationManager == null || VClipModule.mc.field_1724.field_3944 == null) {
            return false;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(this::isWindCharge, AntiCheatModule.SwitchMode.INVENTORY, this);
        if (!lease.isUsable()) {
            return false;
        }
        float yaw = VClipModule.mc.field_1724.method_36454();
        try {
            OyVey.rotationManager.rotateC06(new Angles(yaw, 90.0f), Integer.MAX_VALUE, () -> {
                VClipModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2886(class_1268.field_5808, 0, yaw, 90.0f));
                VClipModule.mc.field_1724.method_6104(class_1268.field_5808);
            });
            boolean bl = true;
            return bl;
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private boolean shouldAutoClip() {
        int offset;
        class_2338 playerPos = VClipModule.mc.field_1724.method_24515();
        int checkRange = this.autoCheckRange.getValue();
        if (!this.isSolid(VClipModule.mc.field_1687.method_8320(playerPos.method_10086(2)))) {
            return false;
        }
        boolean hasBlockInRange = false;
        for (offset = 1; offset <= checkRange; ++offset) {
            if (!this.isSolid(VClipModule.mc.field_1687.method_8320(playerPos.method_10086(offset)))) continue;
            hasBlockInRange = true;
            break;
        }
        if (!hasBlockInRange) {
            return false;
        }
        for (offset = checkRange + 1; offset <= checkRange + 2; ++offset) {
            if (this.isAirLike(VClipModule.mc.field_1687.method_8320(playerPos.method_10086(offset)))) continue;
            return false;
        }
        return true;
    }

    private boolean isSolid(class_2680 state) {
        if (state.method_26215() || !state.method_26227().method_15769()) {
            return false;
        }
        if (state.method_51366()) {
            return true;
        }
        return state.method_27852(class_2246.field_10033) || state.method_27852(class_2246.field_10285) || state.method_27852(class_2246.field_10295) || state.method_27852(class_2246.field_10225) || state.method_27852(class_2246.field_10384) || state.method_27852(class_2246.field_10499);
    }

    private boolean isAirLike(class_2680 state) {
        if (state.method_26215() || !state.method_26227().method_15769()) {
            return true;
        }
        if (state.method_27852(class_2246.field_10033) || state.method_27852(class_2246.field_10285) || state.method_27852(class_2246.field_10295) || state.method_27852(class_2246.field_10225) || state.method_27852(class_2246.field_10384) || state.method_27852(class_2246.field_10499)) {
            return false;
        }
        return !state.method_51366();
    }

    private void doActualClip() {
        this.executeSameCommandClip();
        if (!this.auto.getValue().booleanValue()) {
            this.disable();
        }
    }

    private void executeSameCommandClip() {
        if (VClipModule.mc.field_1724.field_3944 == null) {
            return;
        }
        class_243 target = VClipModule.mc.field_1724.method_73189().method_1031(0.0, this.height.getValue().doubleValue(), 0.0);
        VClipModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(target.field_1352, target.field_1351, target.field_1350, true, VClipModule.mc.field_1724.field_5976));
        VClipModule.mc.field_1724.method_5814(target.field_1352, target.field_1351, target.field_1350);
    }

    private boolean isWindCharge(class_1799 stack) {
        return stack.method_31574(class_1802.field_49098);
    }

    @Override
    public String getInfo() {
        return this.auto.getValue() != false ? "Auto" : "SameCommand";
    }
}

