/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_418
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import net.minecraft.class_418;

public class AutoRespawnModule
extends Module {
    public AutoRespawnModule() {
        super("AutoRespawn", "Automatically respawns after death.", Module.Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (AutoRespawnModule.mc.field_1724 == null || !(AutoRespawnModule.mc.field_1755 instanceof class_418)) {
            return;
        }
        AutoRespawnModule.mc.field_1724.method_7331();
        mc.method_1507(null);
    }
}

