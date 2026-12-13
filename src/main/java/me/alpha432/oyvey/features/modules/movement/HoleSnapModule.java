/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1324
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_5134
 */
package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.movement.StepModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.HoleManager;
import net.minecraft.class_1324;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_5134;

public class HoleSnapModule
extends Module {
    public final Setting<Double> range = this.num("Range", 5.0, 0.0, 20.0);
    public final Setting<Mode> mode = this.mode("Mode", Mode.TIMER);
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(0.4), Double.valueOf(0.05), Double.valueOf(3.0), 0.05);
    public final Setting<Double> timerSpeed = this.num("TimerSpeed", Double.valueOf(2.0), Double.valueOf(1.0), Double.valueOf(15.0), 0.1);
    public final Setting<Boolean> timeout = this.bool("Timeout", true);
    public final Setting<Long> timeoutTime = this.num("TimeoutTime", 500L, 250L, 2000L);
    public final Setting<Boolean> step = this.bool("Step", true);
    public final Setting<Float> stepHeight = this.num("Height", Float.valueOf(2.0f), Float.valueOf(0.6f), Float.valueOf(2.0f));
    private long enabledAt;
    private double previousDistance = Double.MAX_VALUE;
    private int stuckTicks;
    private float previousStep = 0.6f;
    private boolean stepOverrideActive;
    public final Setting<Boolean> onlyOnGround = this.bool("OnlyOnGround", true);
    public final Setting<Boolean> checkCapped = this.bool("CheckCapped", true);

    public HoleSnapModule() {
        super("HoleSnap", "Drags you into the nearest hole", Module.Category.MOVEMENT);
        this.speed.setVisibility(value -> this.mode.getValue() == Mode.TIMER);
        this.timerSpeed.setVisibility(value -> this.mode.getValue() == Mode.TIMER);
        this.timeoutTime.setVisibility(value -> this.timeout.getValue());
        this.stepHeight.setVisibility(value -> this.step.getValue());
    }

    @Override
    public void onEnable() {
        this.enabledAt = System.currentTimeMillis();
        this.previousDistance = Double.MAX_VALUE;
        this.stuckTicks = 0;
        this.releaseTimer();
        this.stepOverrideActive = false;
        if (!HoleSnapModule.nullCheck()) {
            StepModule stepModule;
            class_1324 attribute = HoleSnapModule.mc.field_1724.method_5996(class_5134.field_47761);
            if (attribute != null) {
                this.previousStep = (float)attribute.method_6201();
            }
            StepModule stepModule2 = stepModule = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(StepModule.class);
            if (stepModule != null && stepModule.isEnabled()) {
                this.previousStep = stepModule.getSavedStepHeight();
            }
            if (this.step.getValue().booleanValue()) {
                this.stepOverrideActive = true;
                if (!this.isStepModuleEnabled()) {
                    this.setStep(this.stepHeight.getValue().floatValue());
                }
            }
        }
    }

    @Override
    public void onDisable() {
        if (!HoleSnapModule.nullCheck() && this.stepOverrideActive && !this.isStepModuleEnabled()) {
            this.setStep(this.previousStep);
        }
        this.stepOverrideActive = false;
        this.releaseTimer();
    }

    @Override
    public void onTick() {
        double motion;
        double distance;
        if (HoleSnapModule.nullCheck()) {
            this.releaseTimer();
            return;
        }
        if (this.timeout.getValue().booleanValue() && System.currentTimeMillis() - this.enabledAt >= this.timeoutTime.getValue()) {
            this.releaseTimer();
            this.disable();
            return;
        }
        if (HoleSnapModule.mc.field_1724.method_5799() || HoleSnapModule.mc.field_1724.method_5771() || HoleSnapModule.mc.field_1724.method_6101() || HoleSnapModule.mc.field_1724.method_6128()) {
            this.releaseTimer();
            this.disable();
            return;
        }
        if (this.onlyOnGround.getValue().booleanValue() && !HoleSnapModule.mc.field_1724.method_24828()) {
            this.releaseTimer();
            return;
        }
        if (OyVey.holeManager.isHole(HoleSnapModule.mc.field_1724.method_24515())) {
            this.releaseTimer();
            this.disable();
            return;
        }
        HoleManager.Hole nearest = null;
        double best = this.range.getValue() * this.range.getValue();
        for (HoleManager.Hole hole : OyVey.holeManager.getHoles()) {
            if (this.checkCapped.getValue().booleanValue() && !OyVey.holeManager.isEnterable(hole.pos()) || !((distance = HoleSnapModule.mc.field_1724.method_5707(class_243.method_24953((class_2382)hole.pos()))) < best)) continue;
            best = distance;
            nearest = hole;
        }
        if (nearest == null) {
            this.releaseTimer();
            this.disable();
            return;
        }
        class_243 center = class_243.method_24953((class_2382)nearest.pos());
        class_243 delta = center.method_1020(HoleSnapModule.mc.field_1724.method_73189());
        distance = delta.method_37267();
        if (distance < 0.12 || HoleSnapModule.mc.field_1724.method_24515().equals((Object)nearest.pos())) {
            this.releaseTimer();
            this.disable();
            return;
        }
        this.stuckTicks = distance >= this.previousDistance - 0.002 ? ++this.stuckTicks : 0;
        this.previousDistance = distance;
        if (this.stuckTicks > 8) {
            this.releaseTimer();
            this.disable();
            return;
        }
        if (this.mode.getValue() == Mode.TIMER) {
            this.requestTimer();
        } else {
            this.releaseTimer();
        }
        if (this.step.getValue().booleanValue() && !this.isStepModuleEnabled()) {
            this.setStep(this.stepHeight.getValue().floatValue());
            this.stepOverrideActive = true;
        }
        double d = motion = this.mode.getValue() == Mode.TIMER ? this.speed.getValue() : 0.2873;
        if (this.mode.getValue() == Mode.GRIM) {
            motion *= 0.75;
        }
        double factor = Math.min(1.0, motion / Math.max(distance, 1.0E-4));
        class_243 current = HoleSnapModule.mc.field_1724.method_18798();
        HoleSnapModule.mc.field_1724.method_18800(delta.field_1352 * factor, current.field_1351, delta.field_1350 * factor);
    }

    private void requestTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.request(this, this.timerSpeed.getValue().floatValue(), 200);
        }
    }

    private void releaseTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.release(this);
        }
    }

    private void setStep(float value) {
        if (HoleSnapModule.mc.field_1724 != null && HoleSnapModule.mc.field_1724.method_5996(class_5134.field_47761) != null) {
            HoleSnapModule.mc.field_1724.method_5996(class_5134.field_47761).method_6192((double)value);
        }
    }

    private boolean isStepModuleEnabled() {
        StepModule stepModule = OyVey.moduleManager.getModuleByClass(StepModule.class);
        return stepModule != null && stepModule.isEnabled();
    }

    public boolean hasStepOverride() {
        return this.stepOverrideActive;
    }

    public float getSavedStepHeight() {
        return this.previousStep;
    }

    public static enum Mode {
        TIMER,
        MOTION,
        GRIM;

    }
}

