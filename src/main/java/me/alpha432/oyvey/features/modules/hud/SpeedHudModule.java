/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.features.modules.hud;

import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.hud.TextHudModule;
import net.minecraft.class_1657;

public final class SpeedHudModule
extends TextHudModule {
    public SpeedHudModule() {
        super("Speed", "Displays horizontal movement in blocks per second.", 0.01f, 0.19f);
    }

    @Override
    protected String text() {
        double speed = SpeedHudModule.nullCheck() || OyVey.speedManager == null ? 0.0 : OyVey.speedManager.getSpeedBpS((class_1657)SpeedHudModule.mc.field_1724);
        return String.format(Locale.ROOT, "Speed: %.2f BPS", speed);
    }
}

