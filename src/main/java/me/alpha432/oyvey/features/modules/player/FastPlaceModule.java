/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1802
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import net.minecraft.class_1802;

public class FastPlaceModule
extends Module {
    public FastPlaceModule() {
        super("FastPlace", "Makes you throw exp faster", Module.Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (FastPlaceModule.nullCheck()) {
            return;
        }
        if (FastPlaceModule.mc.field_1724.method_24518(class_1802.field_8287)) {
            FastPlaceModule.mc.field_1752 = 0;
        }
    }
}

