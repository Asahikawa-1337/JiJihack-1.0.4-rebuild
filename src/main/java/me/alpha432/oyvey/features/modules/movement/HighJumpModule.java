/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2886
 *  net.minecraft.class_7202
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.inventory.InventoryUtil;
import me.alpha432.oyvey.util.inventory.Result;
import me.alpha432.oyvey.util.inventory.ResultType;
import me.alpha432.oyvey.util.models.Angles;
import mixin.render.AccessorClientLevel;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2886;
import net.minecraft.class_7202;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class HighJumpModule
extends Module {
    public static HighJumpModule INSTANCE;
    public final Setting<Double> throwDelay = this.num("ThrowDelay", Double.valueOf(100.0), Double.valueOf(0.0), Double.valueOf(2000.0), 10.0);
    public final Setting<Double> upJumpSpeed = this.num("UpSpeed", Double.valueOf(4.0), Double.valueOf(0.1), Double.valueOf(5.0), 0.1);
    public final Setting<Double> forwardSpeed = this.num("ForwardSpeed", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> maintainTime = this.num("MaintainTime", Double.valueOf(1000.0), Double.valueOf(100.0), Double.valueOf(5000.0), 10.0);
    private long boostStartTime;
    private boolean hasThrown;
    private boolean hasJumped;

    public HighJumpModule() {
        super("HighJump", "Throws a wind charge down and rides the explosion upward", Module.Category.MOVEMENT);
        INSTANCE = this;
    }

    @Override
    @Oa7hExclude
    public String getDisplayInfo() {
        return "WindJump";
    }

    @Override
    @Oa7hExclude
    public void onEnable() {
        if (HighJumpModule.nullCheck()) {
            return;
        }
        this.hasThrown = false;
        this.hasJumped = false;
        this.boostStartTime = 0L;
        if (!this.throwWindChargeDown()) {
            this.disable();
            return;
        }
        this.hasThrown = true;
        this.boostStartTime = System.currentTimeMillis();
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.hasThrown = false;
        this.boostStartTime = 0L;
        if (HighJumpModule.mc.field_1724 != null) {
            class_243 velocity = HighJumpModule.mc.field_1724.method_18798();
            HighJumpModule.mc.field_1724.method_18800(0.0, velocity.field_1351, 0.0);
        }
    }

    @Subscribe
    @Oa7hExclude
    private void onTick(TickEvent.Pre event) {
        if (HighJumpModule.nullCheck()) {
            return;
        }
        this.handleWindJumpUpdate();
    }

    @Oa7hExclude
    private void handleWindJumpUpdate() {
        if (HighJumpModule.mc.field_1724 == null || !this.hasThrown || this.boostStartTime == 0L) {
            return;
        }
        long now = System.currentTimeMillis();
        long elapsed = now - this.boostStartTime;
        long waitTime = this.throwDelay.getValue().longValue();
        long totalTime = waitTime + this.maintainTime.getValue().longValue();
        if (elapsed >= waitTime && elapsed < totalTime) {
            if (!this.hasJumped) {
                if (HighJumpModule.mc.field_1724.method_24828()) {
                    HighJumpModule.mc.field_1724.method_6043();
                }
                class_243 velocity = HighJumpModule.mc.field_1724.method_18798();
                HighJumpModule.mc.field_1724.method_18800(velocity.field_1352, this.upJumpSpeed.getValue().doubleValue(), velocity.field_1350);
                this.hasJumped = true;
            }
            double yaw = Math.toRadians(HighJumpModule.mc.field_1724.method_36454());
            double speed = this.forwardSpeed.getValue();
            class_243 velocity = HighJumpModule.mc.field_1724.method_18798();
            HighJumpModule.mc.field_1724.method_18800(-Math.sin(yaw) * speed, velocity.field_1351, Math.cos(yaw) * speed);
        } else if (elapsed >= totalTime) {
            this.disable();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Oa7hExclude
    private boolean throwWindChargeDown() {
        if (HighJumpModule.mc.field_1724 == null || HighJumpModule.mc.field_1687 == null || HighJumpModule.mc.field_1761 == null || mc.method_1562() == null) {
            return false;
        }
        int slot = this.findItem(class_1802.field_49098, true);
        if (slot == -1) {
            return false;
        }
        Result result = this.resultFor(slot);
        if (result == null || !result.found()) {
            return false;
        }
        int previousSlot = HighJumpModule.mc.field_1724.method_31548().method_67532();
        if (!InventoryUtil.swap(result)) {
            return false;
        }
        float yaw = HighJumpModule.mc.field_1724.method_36454();
        float pitch = 90.0f;
        try {
            OyVey.rotationManager.rotateC06(new Angles(yaw, pitch), 90, () -> {
                try (class_7202 predictions = ((AccessorClientLevel)HighJumpModule.mc.field_1687).lalahack$getBlockStatePredictionHandler().method_41937();){
                    mc.method_1562().method_52787((class_2596)new class_2886(class_1268.field_5808, predictions.method_41942(), yaw, pitch));
                }
                HighJumpModule.mc.field_1724.method_6104(class_1268.field_5808);
            });
            boolean bl = true;
            return bl;
        }
        finally {
            InventoryUtil.swapBack(result, previousSlot);
            HighJumpModule.mc.field_1761.method_2911();
        }
    }

    @Oa7hExclude
    private Result resultFor(int slot) {
        if (slot < 0 || slot >= HighJumpModule.mc.field_1724.method_31548().method_5439()) {
            return null;
        }
        return new Result(slot, HighJumpModule.mc.field_1724.method_31548().method_5438(slot), slot < 9 ? ResultType.HOTBAR : ResultType.INVENTORY);
    }

    @Oa7hExclude
    private int findItem(class_1792 item, boolean inventory) {
        int bound = inventory ? HighJumpModule.mc.field_1724.method_31548().method_5439() : 9;
        for (int i = 0; i < bound; ++i) {
            if (!HighJumpModule.mc.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return i;
        }
        return -1;
    }
}

