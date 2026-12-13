/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class FullbrightModule
extends Module {
    public static FullbrightModule INSTANCE;
    public final Setting<Boolean> modify = this.bool("Modify", true);
    public final Setting<Color> color = this.color("Color", Color.WHITE);

    public FullbrightModule() {
        super("Fullbright", "Removes shadows and optionally changes world light color.", Module.Category.RENDER);
        INSTANCE = this;
        this.color.setVisibility(v -> this.modify.getValue());
    }

    public static boolean isFullbright() {
        return INSTANCE != null && INSTANCE.isEnabled() && FullbrightModule.INSTANCE.modify.getValue() == false;
    }

    public static boolean isModified() {
        return INSTANCE != null && INSTANCE.isEnabled() && FullbrightModule.INSTANCE.modify.getValue() != false;
    }

    public static Color getColor() {
        return INSTANCE == null ? Color.WHITE : FullbrightModule.INSTANCE.color.getValue();
    }
}

