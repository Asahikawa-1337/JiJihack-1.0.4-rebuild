/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;

public class NoEffectModule
extends Module {
    public static NoEffectModule INSTANCE;
    public final Setting<Boolean> levitation = this.bool("Levitation", true);
    public final Setting<Boolean> slowFalling = this.bool("SlowFalling", true);
    public final Setting<Boolean> slowness = this.bool("Slowness", true);
    private boolean wasSuppressingSlowness;

    public NoEffectModule() {
        super("NoEffect", "Disables selected movement effects locally.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    public static boolean disablesLevitation() {
        return INSTANCE != null && INSTANCE.isEnabled() && NoEffectModule.INSTANCE.levitation.getValue() != false;
    }

    public static boolean disablesSlowFalling() {
        return INSTANCE != null && INSTANCE.isEnabled() && NoEffectModule.INSTANCE.slowFalling.getValue() != false;
    }

    public static boolean disablesSlowness() {
        return INSTANCE != null && INSTANCE.isEnabled() && NoEffectModule.INSTANCE.slowness.getValue() != false;
    }

    @Override
    public void onTick() {
        if (NoEffectModule.nullCheck()) {
            this.wasSuppressingSlowness = false;
            return;
        }
        if (this.slowness.getValue().booleanValue()) {
            this.removeSlownessModifier();
            this.wasSuppressingSlowness = true;
        } else if (this.wasSuppressingSlowness) {
            this.restoreSlownessModifier();
            this.wasSuppressingSlowness = false;
        }
    }

    @Override
    public void onDisable() {
        this.restoreSlownessModifier();
        this.wasSuppressingSlowness = false;
    }

    private void removeSlownessModifier() {
        ((class_1291)class_1294.field_5909.comp_349()).method_5562(NoEffectModule.mc.field_1724.method_6127());
    }

    private void restoreSlownessModifier() {
        if (NoEffectModule.nullCheck()) {
            return;
        }
        class_1293 effect = NoEffectModule.mc.field_1724.method_6112(class_1294.field_5909);
        if (effect != null) {
            ((class_1291)class_1294.field_5909.comp_349()).method_5555(NoEffectModule.mc.field_1724.method_6127(), effect.method_5578());
        }
    }
}

