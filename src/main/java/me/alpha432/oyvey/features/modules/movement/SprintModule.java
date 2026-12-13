/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10185
 */
package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_10185;

public class SprintModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.Legit);
    public final Setting<Boolean> omni = this.bool("Omni", false);

    public SprintModule() {
        super("Sprint", "Modifies sprint", Module.Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        
        boolean moving;
        if (SprintModule.nullCheck() || SprintModule.mc.field_1755 != null || SprintModule.mc.field_1724.method_6128() || SprintModule.mc.field_1724.method_5799() || SprintModule.mc.field_1724.method_5771()) {
            return;
        }
        class_10185 input = SprintModule.mc.field_1724.field_3913.field_54155;
        boolean forward = input.comp_3159();
        boolean bl = moving = forward || input.comp_3160() || input.comp_3161() || input.comp_3162();
        boolean allowed = this.mode.getValue() == Mode.Rage ? moving : (this.mode.getValue() == Mode.Directional ? moving : forward);
        if (this.omni.getValue().booleanValue()) {
            allowed = moving;
        }
        SprintModule.mc.field_1724.method_5728(allowed && !SprintModule.mc.field_1724.method_5715() && SprintModule.mc.field_1724.method_7344().method_75882());
    }

    public static enum Mode {
        Legit,
        Rage,
        Directional;

    }
}

