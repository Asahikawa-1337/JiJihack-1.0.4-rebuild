/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.render;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;

public class WeatherModule
extends Module {
    public final Setting<Boolean> snow = this.register(new Setting<Boolean>("Snow", Boolean.valueOf(true), "Render snow instead of rain in every biome."));
    public final Setting<Integer> height = this.register(new Setting<Integer>("Height", 0, -64, 320, "Bottom Y level where weather columns stop rendering."));
    public final Setting<Float> strength = this.register(new Setting<Float>("Strength", 0.8f, 0.1f, 2.0f, "Opacity/intensity multiplier for the weather columns."));

    public WeatherModule() {
        super("Weather", "Controls rain and snow rendering", Module.Category.RENDER);
    }
}

