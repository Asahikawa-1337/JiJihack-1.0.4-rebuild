/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.util.traits;

import bichi.event.system.EventBus;
import net.minecraft.class_310;

public interface Util {
    public static final class_310 mc = class_310.method_1551();
    public static final EventBus EVENT_BUS = new EventBus();

    public static boolean isLocalPlayer(Object o) {
        return o == Util.mc.field_1724;
    }
}

