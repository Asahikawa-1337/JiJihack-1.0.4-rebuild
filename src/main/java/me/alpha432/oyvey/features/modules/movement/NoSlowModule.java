/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.SlowDownEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1799;
import net.minecraft.class_9334;

public class NoSlowModule
extends Module {
    public final Setting<Boolean> sword = this.bool("Sword", true);
    public final Setting<Boolean> food = this.bool("Food", true);
    public final Setting<Boolean> sneak = this.bool("Sneak", true);

    public NoSlowModule() {
        super("NoSlow", "Disables consumable and sneak slowdown", Module.Category.MOVEMENT);
    }

    @Subscribe
    public void onSlow(SlowDownEvent event) {
        if (NoSlowModule.nullCheck() || !NoSlowModule.mc.field_1724.method_6115()) {
            return;
        }
        class_1799 stack = NoSlowModule.mc.field_1724.method_6030();
        boolean isSword = stack.method_57826(class_9334.field_55878);
        boolean isFood = stack.method_57826(class_9334.field_50075);
        if (isSword && this.sword.getValue().booleanValue() || isFood && this.food.getValue().booleanValue()) {
            event.setFactor(1.0f);
        }
    }

    public boolean sneaksFree() {
        return this.isEnabled() && this.sneak.getValue() != false;
    }
}

