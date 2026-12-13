/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.PredictionRenderer;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1657;
import net.minecraft.class_1937;

public final class PredictionsModule
extends Module {
    public final Setting<Color> color = this.color("Color", Color.WHITE);
    public final Setting<Float> width = this.num("Width", Float.valueOf(1.2f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> self = this.bool("Self", false);
    public final Setting<Boolean> targetVelocity = this.bool("TargetVelocity", false);
    public final Setting<Integer> extrapolation = this.num("Extrapolation", 4, 0, 7);
    public final Setting<Double> range = this.num("Range", Double.valueOf(20.0), Double.valueOf(1.0), Double.valueOf(64.0), 0.5);

    public PredictionsModule() {
        super("Predictions", "Renders EarthHack remote interpolation predictions.", Module.Category.RENDER);
        this.targetVelocity.description("Suppresses target horizontal velocity in the custom preview mode.");
        this.extrapolation.description("Prediction step. Seven draws all EarthHack snapshots.");
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (PredictionsModule.nullCheck()) {
            return;
        }
        PredictionRenderer.draw(event.getMatrix(), CrystalPrediction.facingPaths((class_1937)PredictionsModule.mc.field_1687, (class_1657)PredictionsModule.mc.field_1724, this.self.getValue(), this.extrapolation.getValue(), new CrystalPrediction.Settings(false, 1.0, 1.0, 1.0), this.range.getValue(), this.targetVelocity.getValue()), this.color.getValue(), this.width.getValue().floatValue());
    }
}

