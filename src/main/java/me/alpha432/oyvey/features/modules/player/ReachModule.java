/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class ReachModule
extends Module {
    private static ReachModule INSTANCE;
    public final Setting<Double> blockRange = this.num("BlockRange", Double.valueOf(4.0), Double.valueOf(0.0), Double.valueOf(15.0), 0.1);
    public final Setting<Double> entityRange = this.num("EntityRange", Double.valueOf(4.0), Double.valueOf(0.0), Double.valueOf(15.0), 0.1);

    public ReachModule() {
        super("Reach", "Extends client-side block and entity interaction range.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    public static ReachModule getInstance() {
        return INSTANCE;
    }
}

