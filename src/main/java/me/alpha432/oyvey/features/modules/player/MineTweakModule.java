/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class MineTweakModule
extends Module {
    public static MineTweakModule INSTANCE;
    public final Setting<Boolean> noMineAbort = this.bool("NoMineAbort", true);
    public final Setting<Boolean> noMineReset = this.bool("NoMineReset", true);
    public final Setting<Boolean> noMineDelay = this.bool("NoMineDelay", true);

    public MineTweakModule() {
        super("MineTweak", "Tweaks vanilla block-breaking behavior.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    public static boolean preventsAbort() {
        return INSTANCE != null && INSTANCE.isEnabled() && MineTweakModule.INSTANCE.noMineAbort.getValue() != false && !MineTweakModule.mc.field_1690.field_1904.method_1434();
    }

    public static boolean preventsReset() {
        return INSTANCE != null && INSTANCE.isEnabled() && MineTweakModule.INSTANCE.noMineReset.getValue() != false;
    }

    public static boolean preventsDelay() {
        return INSTANCE != null && INSTANCE.isEnabled() && MineTweakModule.INSTANCE.noMineDelay.getValue() != false;
    }
}

