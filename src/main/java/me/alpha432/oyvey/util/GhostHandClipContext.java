/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_259
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 */
package me.alpha432.oyvey.util;

import me.alpha432.oyvey.features.modules.player.GhostHandModule;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3959;

public final class GhostHandClipContext
extends class_3959 {
    public GhostHandClipContext(class_243 from, class_243 to, boolean includeFluids, class_1297 entity) {
        super(from, to, class_3959.class_3960.field_17559, includeFluids ? class_3959.class_242.field_1347 : class_3959.class_242.field_1348, entity);
    }

    public class_265 method_17748(class_2680 state, class_1922 level, class_2338 pos) {
        return GhostHandModule.shouldIgnore(state) ? class_259.method_1073() : super.method_17748(state, level, pos);
    }
}

