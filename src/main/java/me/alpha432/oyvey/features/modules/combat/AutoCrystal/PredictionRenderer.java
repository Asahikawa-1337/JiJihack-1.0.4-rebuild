/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_243
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.CrystalPrediction;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;

public final class PredictionRenderer {
    private PredictionRenderer() {
    }

    public static void draw(class_4587 stack, Collection<CrystalPrediction.PredictionPath> paths, Color color, float width) {
        if (stack == null || paths == null || paths.isEmpty() || color == null || width <= 0.0f) {
            return;
        }
        class_243 camera = class_310.method_1551().method_1561().field_4686.method_71156();
        class_287 builder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27377, class_290.field_63455);
        class_4587.class_4665 pose = stack.method_23760();
        int argb = color.getRGB();
        boolean hasVertices = false;
        for (CrystalPrediction.PredictionPath path : paths) {
            List<class_243> points = path.positions();
            for (int index = 1; index < points.size(); ++index) {
                class_243 to;
                class_243 from = points.get(index - 1);
                if (from.method_1025(to = points.get(index)) <= 1.0E-8) continue;
                float x1 = (float)(from.field_1352 - camera.field_1352);
                float y1 = (float)(from.field_1351 - camera.field_1351);
                float z1 = (float)(from.field_1350 - camera.field_1350);
                float x2 = (float)(to.field_1352 - camera.field_1352);
                float y2 = (float)(to.field_1351 - camera.field_1351);
                float z2 = (float)(to.field_1350 - camera.field_1350);
                float nx = x2 - x1;
                float ny = y2 - y1;
                float nz = z2 - z1;
                builder.method_56824(pose, x1, y1, z1).method_39415(argb).method_60831(pose, nx, ny, nz).method_75298(width);
                builder.method_56824(pose, x2, y2, z2).method_39415(argb).method_60831(pose, nx, ny, nz).method_75298(width);
                hasVertices = true;
            }
        }
        if (hasVertices) {
            Layers.lines().method_60895(builder.method_60800());
        }
    }
}

