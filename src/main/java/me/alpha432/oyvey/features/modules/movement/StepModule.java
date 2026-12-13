/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_5134
 */
package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.movement.HoleSnapModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_5134;

public class StepModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.VANILLA);
    public final Setting<Float> height = this.num("Height", Float.valueOf(2.5f), Float.valueOf(0.6f), Float.valueOf(5.0f));
    private float prev;

    public StepModule() {
        super("Step", "step..", Module.Category.MOVEMENT);
        this.height.setVisibility(value -> this.mode.getValue() != Mode.NORMAL);
    }

    @Override
    public void onEnable() {
        if (StepModule.nullCheck()) {
            this.prev = 0.6f;
            return;
        }
        HoleSnapModule holeSnap = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(HoleSnapModule.class);
        this.prev = holeSnap != null && holeSnap.isEnabled() && holeSnap.hasStepOverride() ? holeSnap.getSavedStepHeight() : StepModule.mc.field_1724.method_49476();
    }

    @Override
    public void onDisable() {
        HoleSnapModule holeSnap;
        if (StepModule.nullCheck()) {
            return;
        }
        HoleSnapModule holeSnapModule = holeSnap = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(HoleSnapModule.class);
        if (holeSnap != null && holeSnap.isEnabled() && holeSnap.step.getValue().booleanValue()) {
            StepModule.mc.field_1724.method_5996(class_5134.field_47761).method_6192((double)holeSnap.stepHeight.getValue().floatValue());
        } else {
            StepModule.mc.field_1724.method_5996(class_5134.field_47761).method_6192((double)this.prev);
        }
    }

    @Override
    public void onTick() {
        if (StepModule.nullCheck()) {
            return;
        }
        StepModule.mc.field_1724.method_5996(class_5134.field_47761).method_6192((double)this.height.getValue().floatValue());
    }

    public float getSavedStepHeight() {
        return this.prev;
    }

    public static enum Mode {
        VANILLA,
        NORMAL;

    }
}

