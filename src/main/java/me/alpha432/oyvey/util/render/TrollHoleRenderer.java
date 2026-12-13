/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  org.joml.Matrix4fc
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.joml.Matrix4fc;

public final class TrollHoleRenderer {
    private TrollHoleRenderer() {
    }

    public static void render(class_4587 stack, class_243 camera, List<Entry> entries, Style style, boolean filled, boolean outline, boolean flatOutline) {
        class_287 buffer;
        if (entries.isEmpty()) {
            return;
        }
        class_4587.class_4665 pose = stack.method_23760();
        if (filled) {
            buffer = null;
            for (Entry entry : entries) {
                if (entry.fillColor >>> 24 == 0) continue;
                if (buffer == null) {
                    buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
                }
                TrollHoleRenderer.fill((class_4588)buffer, pose, camera, entry.box, entry.fillColor, style);
            }
            if (buffer != null) {
                Layers.quads().method_60895(buffer.method_60800());
            }
        }
        if (outline) {
            buffer = null;
            for (Entry entry : entries) {
                if (entry.lineColor >>> 24 == 0 || entry.lineWidth <= 0.0f) continue;
                if (buffer == null) {
                    buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27377, class_290.field_63455);
                }
                TrollHoleRenderer.outline((class_4588)buffer, pose, camera, entry.box, entry.lineColor, entry.lineWidth, style, flatOutline);
            }
            if (buffer != null) {
                Layers.lines().method_60895(buffer.method_60800());
            }
        }
    }

    static void fill(class_4588 buffer, class_4587.class_4665 pose, class_243 camera, class_238 box, int color, Style style) {
        float x0 = (float)(box.field_1323 - camera.field_1352);
        float x1 = (float)(box.field_1320 - camera.field_1352);
        float y0 = (float)(box.field_1322 - camera.field_1351);
        float y1 = (float)(box.field_1325 - camera.field_1351);
        float z0 = (float)(box.field_1321 - camera.field_1350);
        float z1 = (float)(box.field_1324 - camera.field_1350);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z0, color);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z0, color);
        if (style == Style.Flat || y1 <= y0) {
            return;
        }
        int top = style == Style.Glow ? color & 0xFFFFFF : color;
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z0, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y1, z1, top);
        TrollHoleRenderer.vertex(buffer, pose, x0, y1, z0, top);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z0, color);
        TrollHoleRenderer.vertex(buffer, pose, x1, y1, z0, top);
        TrollHoleRenderer.vertex(buffer, pose, x1, y1, z1, top);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z0, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z0, color);
        TrollHoleRenderer.vertex(buffer, pose, x0, y1, z0, top);
        TrollHoleRenderer.vertex(buffer, pose, x1, y1, z0, top);
        TrollHoleRenderer.vertex(buffer, pose, x0, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x1, y0, z1, color);
        TrollHoleRenderer.vertex(buffer, pose, x1, y1, z1, top);
        TrollHoleRenderer.vertex(buffer, pose, x0, y1, z1, top);
        if (style != Style.Glow) {
            TrollHoleRenderer.vertex(buffer, pose, x0, y1, z0, color);
            TrollHoleRenderer.vertex(buffer, pose, x0, y1, z1, color);
            TrollHoleRenderer.vertex(buffer, pose, x1, y1, z1, color);
            TrollHoleRenderer.vertex(buffer, pose, x1, y1, z0, color);
        }
    }

    static void outline(class_4588 buffer, class_4587.class_4665 pose, class_243 camera, class_238 box, int color, float width, Style style, boolean flatOutline) {
        float x0 = (float)(box.field_1323 - camera.field_1352);
        float x1 = (float)(box.field_1320 - camera.field_1352);
        float y0 = (float)(box.field_1322 - camera.field_1351);
        float y1 = (float)(box.field_1325 - camera.field_1351);
        float z0 = (float)(box.field_1321 - camera.field_1350);
        float z1 = (float)(box.field_1324 - camera.field_1350);
        TrollHoleRenderer.line(buffer, pose, x0, y0, z0, x1, y0, z0, color, color, width);
        TrollHoleRenderer.line(buffer, pose, x1, y0, z0, x1, y0, z1, color, color, width);
        TrollHoleRenderer.line(buffer, pose, x1, y0, z1, x0, y0, z1, color, color, width);
        TrollHoleRenderer.line(buffer, pose, x0, y0, z1, x0, y0, z0, color, color, width);
        if (y1 <= y0 || style == Style.Glow && flatOutline) {
            return;
        }
        int top = style == Style.Glow ? color & 0xFFFFFF : color;
        TrollHoleRenderer.line(buffer, pose, x0, y0, z0, x0, y1, z0, color, top, width);
        TrollHoleRenderer.line(buffer, pose, x1, y0, z0, x1, y1, z0, color, top, width);
        TrollHoleRenderer.line(buffer, pose, x1, y0, z1, x1, y1, z1, color, top, width);
        TrollHoleRenderer.line(buffer, pose, x0, y0, z1, x0, y1, z1, color, top, width);
        if (style != Style.Glow) {
            TrollHoleRenderer.line(buffer, pose, x0, y1, z0, x1, y1, z0, color, color, width);
            TrollHoleRenderer.line(buffer, pose, x1, y1, z0, x1, y1, z1, color, color, width);
            TrollHoleRenderer.line(buffer, pose, x1, y1, z1, x0, y1, z1, color, color, width);
            TrollHoleRenderer.line(buffer, pose, x0, y1, z1, x0, y1, z0, color, color, width);
        }
    }

    private static void vertex(class_4588 buffer, class_4587.class_4665 pose, float x, float y, float z, int color) {
        buffer.method_22918((Matrix4fc)pose.method_23761(), x, y, z).method_39415(color);
    }

    private static void line(class_4588 buffer, class_4587.class_4665 pose, float x0, float y0, float z0, float x1, float y1, float z1, int bottom, int top, float width) {
        float nx = x1 - x0;
        float ny = y1 - y0;
        float nz = z1 - z0;
        float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length <= 0.0f) {
            return;
        }
        buffer.method_56824(pose, x0, y0, z0).method_39415(bottom).method_60831(pose, nx /= length, ny /= length, nz /= length).method_75298(width);
        buffer.method_56824(pose, x1, y1, z1).method_39415(top).method_60831(pose, nx, ny, nz).method_75298(width);
    }

    public record Entry(class_238 box, int fillColor, int lineColor, float lineWidth) {
    }

    public static enum Style {
        Glow,
        Flat,
        BlockHole,
        BlockFloor;

    }
}

