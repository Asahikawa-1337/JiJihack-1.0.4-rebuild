/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util;

import java.awt.Color;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;

public class ColorUtil {
    public static Color rainbow(int delay) {
        double rainbowState = Math.ceil((double)(System.currentTimeMillis() + (long)delay) / 20.0);
        return Color.getHSBColor((float)(rainbowState % 360.0 / 360.0), ClickGuiModule.getInstance().rainbowSaturation.getValue().floatValue() / 255.0f, ClickGuiModule.getInstance().rainbowBrightness.getValue().floatValue() / 255.0f);
    }
}

