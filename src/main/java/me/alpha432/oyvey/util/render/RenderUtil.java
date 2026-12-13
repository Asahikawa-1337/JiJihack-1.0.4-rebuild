/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_259
 *  net.minecraft.class_265
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_327$class_6415
 *  net.minecraft.class_332
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_7833
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.font.FontRenderer;
import me.alpha432.oyvey.util.render.Layers;
import me.alpha432.oyvey.util.render.state.RectRenderState;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public class RenderUtil
implements Util {
    public static void rect(class_332 context, float x1, float y1, float x2, float y2, int color) {
        int ix1 = Math.round(x1);
        int iy1 = Math.round(y1);
        int ix2 = Math.round(x2);
        int iy2 = Math.round(y2);
        context.method_25294(ix1, iy1, ix2, iy2, color);
    }

    public static void rect(class_332 context, float x1, float y1, float x2, float y2, int color, float width) {
        int w = Math.max(1, Math.round(width));
        context.method_25294(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y1) + w, color);
        context.method_25294(Math.round(x2) - w, Math.round(y1), Math.round(x2), Math.round(y2), color);
        context.method_25294(Math.round(x1), Math.round(y2) - w, Math.round(x2), Math.round(y2), color);
        context.method_25294(Math.round(x1), Math.round(y1), Math.round(x1) + w, Math.round(y2), color);
    }

    public static void horizontalGradient(class_332 context, float x1, float y1, float x2, float y2, Color left, Color right) {
        int ix1 = Math.round(x1);
        int iy1 = Math.round(y1);
        int ix2 = Math.round(x2);
        int iy2 = Math.round(y2);
        RenderUtil.gradient(context, ix1, iy1, ix2, iy2, left.hashCode(), left.hashCode(), right.hashCode(), right.hashCode());
    }

    public static void verticalGradient(class_332 context, float x1, float y1, float x2, float y2, Color top, Color bottom) {
        int ix1 = Math.round(x1);
        int iy1 = Math.round(y1);
        int ix2 = Math.round(x2);
        int iy2 = Math.round(y2);
        RenderUtil.gradient(context, ix1, iy1, ix2, iy2, top.hashCode(), bottom.hashCode(), bottom.hashCode(), top.hashCode());
    }

    public static void gradient(class_332 graphics, int x1, int y1, int x2, int y2, int topLeft, int bottomLeft, int bottomRight, int topRight) {
        graphics.field_59826.method_70919((class_11244)new RectRenderState(class_10799.field_56879, class_11231.method_70899(), new Matrix3x2f((Matrix3x2fc)graphics.method_51448()), x1, y1, x2, y2, topLeft, bottomLeft, bottomRight, topRight, graphics.field_44659.method_70863()));
    }

    public static void rect(class_4587 stack, float x1, float y1, float x2, float y2, int color) {
        RenderUtil.rectFilled(stack, x1, y1, x2, y2, color);
    }

    public static void rect(class_4587 stack, float x1, float y1, float x2, float y2, int color, float width) {
        RenderUtil.drawHorizontalLine(stack, x1, x2, y1, color, width);
        RenderUtil.drawVerticalLine(stack, x2, y1, y2, color, width);
        RenderUtil.drawHorizontalLine(stack, x1, x2, y2, color, width);
        RenderUtil.drawVerticalLine(stack, x1, y1, y2, color, width);
    }

    protected static void drawHorizontalLine(class_4587 matrices, float x1, float x2, float y, int color) {
        if (x2 < x1) {
            float i = x1;
            x1 = x2;
            x2 = i;
        }
        RenderUtil.rectFilled(matrices, x1, y, x2 + 1.0f, y + 1.0f, color);
    }

    protected static void drawVerticalLine(class_4587 matrices, float x, float y1, float y2, int color) {
        if (y2 < y1) {
            float i = y1;
            y1 = y2;
            y2 = i;
        }
        RenderUtil.rectFilled(matrices, x, y1 + 1.0f, x + 1.0f, y2, color);
    }

    protected static void drawHorizontalLine(class_4587 matrices, float x1, float x2, float y, int color, float width) {
        if (x2 < x1) {
            float i = x1;
            x1 = x2;
            x2 = i;
        }
        RenderUtil.rectFilled(matrices, x1, y, x2 + width, y + width, color);
    }

    protected static void drawVerticalLine(class_4587 matrices, float x, float y1, float y2, int color, float width) {
        if (y2 < y1) {
            float i = y1;
            y1 = y2;
            y2 = i;
        }
        RenderUtil.rectFilled(matrices, x, y1 + width, x + width, y2, color);
    }

    public static void rectFilled(class_4587 matrix, float x1, float y1, float x2, float y2, int color) {
        float i;
        if (x1 < x2) {
            i = x1;
            x1 = x2;
            x2 = i;
        }
        if (y1 < y2) {
            i = y1;
            y1 = y2;
            y2 = i;
        }
        float f = (float)(color >> 24 & 0xFF) / 255.0f;
        float g = (float)(color >> 16 & 0xFF) / 255.0f;
        float h = (float)(color >> 8 & 0xFF) / 255.0f;
        float j = (float)(color & 0xFF) / 255.0f;
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y2, 0.0f).method_22915(g, h, j, f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y2, 0.0f).method_22915(g, h, j, f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y1, 0.0f).method_22915(g, h, j, f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y1, 0.0f).method_22915(g, h, j, f);
        Layers.quads().method_60895(bufferBuilder.method_60800());
    }

    public static void horizontalGradient(class_4587 matrix, float x1, float y1, float x2, float y2, Color left, Color right) {
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y1, 0.0f).method_22915((float)left.getRed() / 255.0f, (float)left.getGreen() / 255.0f, (float)left.getBlue() / 255.0f, (float)left.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y2, 0.0f).method_22915((float)left.getRed() / 255.0f, (float)left.getGreen() / 255.0f, (float)left.getBlue() / 255.0f, (float)left.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y2, 0.0f).method_22915((float)right.getRed() / 255.0f, (float)right.getGreen() / 255.0f, (float)right.getBlue() / 255.0f, (float)right.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y1, 0.0f).method_22915((float)right.getRed() / 255.0f, (float)right.getGreen() / 255.0f, (float)right.getBlue() / 255.0f, (float)right.getAlpha() / 255.0f);
        Layers.quads().method_60895(bufferBuilder.method_60800());
    }

    public static void verticalGradient(class_4587 matrix, float x1, float y1, float x2, float y2, Color top, Color bottom) {
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y1, 0.0f).method_22915((float)top.getRed() / 255.0f, (float)top.getGreen() / 255.0f, (float)top.getBlue() / 255.0f, (float)top.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x1, y2, 0.0f).method_22915((float)bottom.getRed() / 255.0f, (float)bottom.getGreen() / 255.0f, (float)bottom.getBlue() / 255.0f, (float)bottom.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y2, 0.0f).method_22915((float)bottom.getRed() / 255.0f, (float)bottom.getGreen() / 255.0f, (float)bottom.getBlue() / 255.0f, (float)bottom.getAlpha() / 255.0f);
        bufferBuilder.method_22918((Matrix4fc)matrix.method_23760().method_23761(), x2, y1, 0.0f).method_22915((float)top.getRed() / 255.0f, (float)top.getGreen() / 255.0f, (float)top.getBlue() / 255.0f, (float)top.getAlpha() / 255.0f);
        Layers.quads().method_60895(bufferBuilder.method_60800());
    }

    public static void drawBoxFilled(class_4587 stack, class_238 box, Color c) {
        RenderUtil.drawBoxFilled(stack, box, c, false);
    }

    public static void drawBoxFilled(class_4587 stack, class_238 box, Color c, boolean depth) {
        float minX = (float)(box.field_1323 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float minY = (float)(box.field_1322 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float minZ = (float)(box.field_1321 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        float maxX = (float)(box.field_1320 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float maxY = (float)(box.field_1325 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float maxZ = (float)(box.field_1324 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), maxX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, minZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, minY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, maxZ).method_39415(c.getRGB());
        bufferBuilder.method_22918((Matrix4fc)stack.method_23760().method_23761(), minX, maxY, minZ).method_39415(c.getRGB());
        Layers.quads(depth).method_60895(bufferBuilder.method_60800());
    }

    public static void drawBottomFilled(class_4587 stack, class_238 box, Color c) {
        float minX = (float)(box.field_1323 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float minY = (float)(box.field_1322 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float minZ = (float)(box.field_1321 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        float maxX = (float)(box.field_1320 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float maxZ = (float)(box.field_1324 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        class_287 builder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        class_4587.class_4665 pose = stack.method_23760();
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(c.getRGB());
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(c.getRGB());
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(c.getRGB());
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(c.getRGB());
        Layers.quads().method_60895(builder.method_60800());
    }

    public static void drawBottomOutline(class_4587 stack, class_238 box, Color c, float lineWidth) {
        float minX = (float)(box.field_1323 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float minY = (float)(box.field_1322 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float minZ = (float)(box.field_1321 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        float maxX = (float)(box.field_1320 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float maxZ = (float)(box.field_1324 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        class_287 builder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27377, class_290.field_63455);
        class_4587.class_4665 pose = stack.method_23760();
        int color = c.getRGB();
        RenderUtil.addLine(builder, pose, color, lineWidth, minX, minY, minZ, maxX, minY, minZ);
        RenderUtil.addLine(builder, pose, color, lineWidth, maxX, minY, minZ, maxX, minY, maxZ);
        RenderUtil.addLine(builder, pose, color, lineWidth, maxX, minY, maxZ, minX, minY, maxZ);
        RenderUtil.addLine(builder, pose, color, lineWidth, minX, minY, maxZ, minX, minY, minZ);
        Layers.lines().method_60895(builder.method_60800());
    }

    public static void drawBoxFade(class_4587 stack, class_238 box, Color bottom, Color top) {
        if (box.field_1320 <= box.field_1323 || box.field_1325 <= box.field_1322 || box.field_1324 <= box.field_1321) {
            return;
        }
        float minX = (float)(box.field_1323 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float minY = (float)(box.field_1322 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float minZ = (float)(box.field_1321 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        float maxX = (float)(box.field_1320 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10216());
        float maxY = (float)(box.field_1325 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10214());
        float maxZ = (float)(box.field_1324 - RenderUtil.mc.method_1561().field_4686.method_71156().method_10215());
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        class_4587.class_4665 pose = stack.method_23760();
        int bottomColor = bottom.getRGB();
        int topColor = top.getRGB();
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(bottomColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(topColor);
        bufferBuilder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(topColor);
        Layers.quads().method_60895(bufferBuilder.method_60800());
    }

    public static void drawBoxFilled(class_4587 stack, class_243 vec, Color c) {
        RenderUtil.drawBoxFilled(stack, class_238.method_29968((class_243)vec), c);
    }

    public static void drawBoxFilled(class_4587 stack, class_2338 bp, Color c) {
        RenderUtil.drawBoxFilled(stack, new class_238(bp), c);
    }

    public static void drawBox(class_4587 stack, class_238 box, Color c, float lineWidth) {
        RenderUtil.drawBox(stack, box, c, lineWidth, false);
    }

    public static void drawBox(class_4587 stack, class_238 box, Color c, float lineWidth, boolean depth) {
        RenderUtil.drawBox(stack, class_259.method_1078((class_238)box), c, lineWidth, depth);
    }

    public static void drawBox(class_4587 stack, class_265 shape, Color c, float lineWidth) {
        RenderUtil.drawBox(stack, shape, c, lineWidth, false);
    }

    public static void drawBox(class_4587 stack, class_265 shape, Color c, float lineWidth, boolean depth) {
        if (shape.method_1110() || shape.method_1107().method_17939() <= 0.0 || shape.method_1107().method_17940() <= 0.0 || shape.method_1107().method_17941() <= 0.0) {
            return;
        }
        class_243 camera = RenderUtil.mc.method_1561().field_4686.method_71156();
        class_287 bufferBuilder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27377, class_290.field_63455);
        class_4587.class_4665 pose = stack.method_23760();
        int color = c.getRGB();
        shape.method_1104((x1, y1, z1, x2, y2, z2) -> RenderUtil.addLine(bufferBuilder, pose, color, lineWidth, x1 - camera.field_1352, y1 - camera.field_1351, z1 - camera.field_1350, x2 - camera.field_1352, y2 - camera.field_1351, z2 - camera.field_1350));
        Layers.lines(depth).method_60895(bufferBuilder.method_60800());
    }

    private static void addLine(class_287 buf, class_4587.class_4665 pose, int color, float lineWidth, double x1, double y1, double z1, double x2, double y2, double z2) {
        float nx = (float)(x2 - x1);
        float ny = (float)(y2 - y1);
        float nz = (float)(z2 - z1);
        buf.method_56824(pose, (float)x1, (float)y1, (float)z1).method_39415(color).method_60831(pose, nx, ny, nz).method_75298(lineWidth);
        buf.method_56824(pose, (float)x2, (float)y2, (float)z2).method_39415(color).method_60831(pose, nx, ny, nz).method_75298(lineWidth);
    }

    public static void drawBox(class_4587 stack, class_243 vec, Color c, float lineWidth) {
        RenderUtil.drawBox(stack, class_238.method_29968((class_243)vec), c, lineWidth);
    }

    public static void drawBox(class_4587 stack, class_2338 bp, Color c, float lineWidth) {
        RenderUtil.drawBox(stack, new class_238(bp), c, lineWidth);
    }

    public static class_4587 matrixFrom(class_243 pos) {
        class_4587 matrices = new class_4587();
        class_4184 camera = RenderUtil.mc.field_1773.method_19418();
        matrices.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(camera.method_19329()));
        matrices.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(camera.method_19330() + 180.0f));
        matrices.method_22904(pos.method_10216() - camera.method_71156().field_1352, pos.method_10214() - camera.method_71156().field_1351, pos.method_10215() - camera.method_71156().field_1350);
        matrices.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-camera.method_19330()));
        matrices.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(camera.method_19329()));
        return matrices;
    }

    public static void drawText3D(class_243 pos, String text, float scale, float nudge, int argb, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        class_4587 matrices = RenderUtil.matrixFrom(pos);
        matrices.method_22905(-0.025f * scale, -0.025f * scale, 0.025f);
        class_4597.class_4598 buffers = mc.method_22940().method_23000();
        if (OyVey.fontManager != null && !OyVey.fontManager.useMinecraftFont()) {
            FontRenderer renderer = OyVey.fontManager.worldRenderer();
            int halfWidth = Math.round((float)renderer.width(text) / 4.0f / 2.0f);
            float inkShift = renderer.inkCenterShift(text) / 4.0f;
            matrices.method_22903();
            matrices.method_22905(0.25f, 0.25f, 1.0f);
            renderer.submitWorldText(matrices, buffers, text, (float)(-halfWidth) - inkShift - nudge * 4.0f, 0.0f, argb, shadow);
            matrices.method_22909();
            buffers.method_22994(Layers.worldFont(renderer.atlasId()));
            return;
        }
        int halfWidth = RenderUtil.mc.field_1772.method_1727(text) / 2;
        RenderUtil.mc.field_1772.method_27521(text, (float)(-halfWidth) - nudge, 0.0f, argb, shadow, matrices.method_23760().method_23761(), (class_4597)buffers, class_327.class_6415.field_33994, 0, 0xF000F0);
        buffers.method_22993();
    }
}

