/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import me.alpha432.oyvey.util.render.Layers;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class CaptureMark
implements Util {
    private static final class_2960 CAPTURE = class_2960.method_60655((String)"lalahack", (String)"textures/hud/elements/capture.png");
    private static float espValue = 1.0f;
    private static float prevEspValue;
    private static float espSpeed;
    private static boolean flipSpeed;
    private static float hue;

    private CaptureMark() {
    }

    public static void render(class_1297 target, Color color, boolean rainbow, float tickDelta) {
        if (CaptureMark.mc.field_1687 == null || CaptureMark.mc.field_1724 == null || CaptureMark.mc.field_1773 == null || target == null) {
            return;
        }
        class_243 pos = target.method_30950(tickDelta);
        double y = pos.field_1351 + (double)target.method_18381(target.method_18376()) / 2.0;
        class_4587 matrices = RenderUtil.matrixFrom(new class_243(pos.field_1352, y, pos.field_1350));
        matrices.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(CaptureMark.lerp(prevEspValue, espValue, tickDelta)));
        matrices.method_22904(-0.75, -0.75, -0.01);
        Matrix4f matrix = matrices.method_23760().method_23761();
        float alpha = (float)color.getAlpha() / 255.0f;
        class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1575);
        if (rainbow) {
            float[] color1 = CaptureMark.getRainbowColor(hue);
            float[] color2 = CaptureMark.getRainbowColor((hue + 0.25f) % 1.0f);
            float[] color3 = CaptureMark.getRainbowColor((hue + 0.5f) % 1.0f);
            float[] color4 = CaptureMark.getRainbowColor((hue + 0.75f) % 1.0f);
            buffer.method_22918((Matrix4fc)matrix, 0.0f, 1.5f, 0.0f).method_22913(0.0f, 1.0f).method_22915(color1[0], color1[1], color1[2], alpha);
            buffer.method_22918((Matrix4fc)matrix, 1.5f, 1.5f, 0.0f).method_22913(1.0f, 1.0f).method_22915(color2[0], color2[1], color2[2], alpha);
            buffer.method_22918((Matrix4fc)matrix, 1.5f, 0.0f, 0.0f).method_22913(1.0f, 0.0f).method_22915(color3[0], color3[1], color3[2], alpha);
            buffer.method_22918((Matrix4fc)matrix, 0.0f, 0.0f, 0.0f).method_22913(0.0f, 0.0f).method_22915(color4[0], color4[1], color4[2], alpha);
        } else {
            float red = (float)color.getRed() / 255.0f;
            float green = (float)color.getGreen() / 255.0f;
            float blue = (float)color.getBlue() / 255.0f;
            buffer.method_22918((Matrix4fc)matrix, 0.0f, 1.5f, 0.0f).method_22913(0.0f, 1.0f).method_22915(red, green, blue, alpha);
            buffer.method_22918((Matrix4fc)matrix, 1.5f, 1.5f, 0.0f).method_22913(1.0f, 1.0f).method_22915(red, green, blue, alpha);
            buffer.method_22918((Matrix4fc)matrix, 1.5f, 0.0f, 0.0f).method_22913(1.0f, 0.0f).method_22915(red, green, blue, alpha);
            buffer.method_22918((Matrix4fc)matrix, 0.0f, 0.0f, 0.0f).method_22913(0.0f, 0.0f).method_22915(red, green, blue, alpha);
        }
        Layers.particle(CAPTURE).method_60895(buffer.method_60800());
    }

    public static void tick() {
        prevEspValue = espValue;
        espValue += espSpeed;
        if (espSpeed > 25.0f) {
            flipSpeed = true;
        }
        if (espSpeed < -25.0f) {
            flipSpeed = false;
        }
        espSpeed = flipSpeed ? espSpeed - 0.5f : espSpeed + 0.5f;
        hue = (hue + 0.01f) % 1.0f;
    }

    private static float lerp(float prev, float current, float delta) {
        return prev + (current - prev) * delta;
    }

    private static float[] getRainbowColor(float hue) {
        float h = hue * 6.0f;
        int i = (int)h;
        float f = h - i;
        float q = 1.0f - f;
        return switch (i % 6) {
            case 0 -> new float[]{1.0f, f, 0.0f};
            case 1 -> new float[]{q, 1.0f, 0.0f};
            case 2 -> new float[]{0.0f, 1.0f, f};
            case 3 -> new float[]{0.0f, q, 1.0f};
            case 4 -> new float[]{f, 0.0f, 1.0f};
            case 5 -> new float[]{1.0f, 0.0f, q};
            default -> new float[]{1.0f, 0.0f, 0.0f};
        };
    }
    static {
        espSpeed = 1.0f;
    }
}

