/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1799
 */
package me.alpha432.oyvey.util.inventory;

import me.alpha432.oyvey.util.inventory.InventoryUtil;
import me.alpha432.oyvey.util.inventory.ResultType;
import net.minecraft.class_1268;
import net.minecraft.class_1799;

public record Result(int slot, class_1799 stack, ResultType type, boolean holding) {
    public Result(int slot, class_1799 stack, ResultType type) {
        this(slot, stack, type, Result.isHolding(type, slot));
    }

    static Result fromOffhand(class_1799 stack) {
        return new Result(-1, stack, ResultType.OFFHAND);
    }

    public class_1268 hand() {
        return this.type == ResultType.OFFHAND ? class_1268.field_5810 : class_1268.field_5808;
    }

    public boolean found() {
        return this.type != ResultType.NONE;
    }

    private static boolean isHolding(ResultType type, int slot) {
        return type == ResultType.OFFHAND || type == ResultType.HOTBAR && slot == InventoryUtil.selected();
    }
}

