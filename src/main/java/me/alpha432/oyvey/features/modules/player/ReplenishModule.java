/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1799
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;

public class ReplenishModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.QuickMove);
    public final Setting<Double> delay = this.num("Delay", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(5.0), 0.01);
    public final Setting<Integer> min = this.num("Min", 50, 1, 100);
    public final Setting<Double> forceDelay = this.num("ForceDelay", Double.valueOf(0.2), Double.valueOf(0.0), Double.valueOf(4.0), 0.01);
    public final Setting<Integer> forceMin = this.num("ForceMin", 31, 1, 100);
    private final Timer timer = new Timer();

    public ReplenishModule() {
        super("Replenish", "Refills partial hotbar stacks from the inventory.", Module.Category.PLAYER);
        this.timer.reset();
    }

    @Override
    public void onTick() {
        if (ReplenishModule.nullCheck() || ReplenishModule.mc.field_1761 == null) {
            return;
        }
        for (int slot = 0; slot < 9; ++slot) {
            if (!this.replenish(slot)) continue;
            this.timer.reset();
            return;
        }
    }

    private boolean replenish(int hotbarSlot) {
        class_1799 stack = ReplenishModule.mc.field_1724.method_31548().method_5438(hotbarSlot);
        if (stack.method_7960() || !stack.method_7946()) {
            return false;
        }
        int percent = (int)((double)stack.method_7947() / (double)stack.method_7914() * 100.0);
        if (percent > this.min.getValue()) {
            return false;
        }
        for (int inventorySlot = 9; inventorySlot < 36; ++inventorySlot) {
            class_1799 source = ReplenishModule.mc.field_1724.method_31548().method_5438(inventorySlot);
            if (!ReplenishModule.canMerge(stack, source)) continue;
            long requiredDelay = (long)((percent > this.forceMin.getValue() ? this.delay.getValue() : this.forceDelay.getValue()) * 1000.0);
            if (!this.timer.passedMs(requiredDelay)) {
                return false;
            }
            if (this.mode.getValue() == Mode.QuickMove) {
                ReplenishModule.mc.field_1761.method_2906(ReplenishModule.mc.field_1724.field_7498.field_7763, inventorySlot, 0, class_1713.field_7794, (class_1657)ReplenishModule.mc.field_1724);
            } else {
                int hotbarMenuSlot = hotbarSlot + 36;
                ReplenishModule.mc.field_1761.method_2906(ReplenishModule.mc.field_1724.field_7498.field_7763, inventorySlot, 0, class_1713.field_7790, (class_1657)ReplenishModule.mc.field_1724);
                ReplenishModule.mc.field_1761.method_2906(ReplenishModule.mc.field_1724.field_7498.field_7763, hotbarMenuSlot, 0, class_1713.field_7790, (class_1657)ReplenishModule.mc.field_1724);
                ReplenishModule.mc.field_1761.method_2906(ReplenishModule.mc.field_1724.field_7498.field_7763, inventorySlot, 0, class_1713.field_7790, (class_1657)ReplenishModule.mc.field_1724);
            }
            return true;
        }
        return false;
    }

    private static boolean canMerge(class_1799 destination, class_1799 source) {
        return !source.method_7960() && class_1799.method_31577((class_1799)destination, (class_1799)source) && destination.method_7946() && destination.method_7947() < destination.method_7914();
    }

    public static enum Mode {
        QuickMove,
        ClickSlot;

    }
}

