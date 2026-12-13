/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class MultiTaskModule
extends Module {
    private static MultiTaskModule INSTANCE;

    public MultiTaskModule() {
        super("MultiTask", "Allows mining while using an item.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}

