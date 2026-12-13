/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.util.models;

import me.alpha432.oyvey.util.MathUtil;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_243;

public record Angles(float yRot, float xRot) {
    public Angles(float[] rot) {
        this(rot[0], rot[1]);
    }

    public static Angles pos(class_243 pos) {
        return new Angles(MathUtil.calcAngle(Util.mc.field_1724.method_33571(), pos));
    }

    public static Angles entity(class_1297 entity) {
        return Angles.pos(MathUtil.clamp(Util.mc.field_1724.method_33571(), entity.method_5829()));
    }
}

