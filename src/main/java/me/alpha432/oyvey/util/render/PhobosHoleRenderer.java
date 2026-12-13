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

public final class PhobosHoleRenderer {
    private static final int[] FACES = new int[]{0, 1, 5, 4, 2, 6, 7, 3, 0, 2, 3, 1, 1, 3, 7, 5, 4, 5, 7, 6, 0, 4, 6, 2};
    private static final int[] EDGES = new int[]{0, 1, 1, 5, 5, 4, 4, 0, 0, 2, 1, 3, 5, 7, 4, 6, 2, 3, 3, 7, 7, 6, 6, 2};

    private PhobosHoleRenderer() {
    }

    public static void render(class_4587 stack, class_243 camera, List<Entry> entries) {
        OrderedBatch batch = new OrderedBatch();
        for (Entry entry : entries) {
            PhobosHoleRenderer.emit(batch, stack.method_23760(), camera, entry);
        }
        batch.flush();
    }

    static void emit(Sink sink, class_4587.class_4665 pose, class_243 camera, Entry entry) {
        class_238 box = entry.box;
        float x0 = (float)(box.field_1323 - camera.field_1352);
        float x1 = (float)(box.field_1320 - camera.field_1352);
        float y0 = (float)(box.field_1322 - camera.field_1351);
        float y1 = (float)(box.field_1325 - camera.field_1351);
        float z0 = (float)(box.field_1321 - camera.field_1350);
        float z1 = (float)(box.field_1324 - camera.field_1350);
        if (entry.fill >>> 24 != 0) {
            PhobosHoleRenderer.faces(sink.buffer(false), pose, x0, y0, z0, x1, y1, z1, entry.fill, entry.fill, entry.glowing ? 4 : 24);
        }
        if (entry.line >>> 24 != 0 && entry.width > 0.0f && (entry.glowing || box.field_1325 > box.field_1322)) {
            class_4588 buffer = sink.buffer(true);
            int count = entry.glowing ? 8 : EDGES.length;
            for (int i = 0; i < count; i += 2) {
                int a = EDGES[i];
                int b = EDGES[i + 1];
                float ax = (a & 1) == 0 ? x0 : x1;
                float bx = (b & 1) == 0 ? x0 : x1;
                float ay = (a & 2) == 0 ? y0 : y1;
                float by = (b & 2) == 0 ? y0 : y1;
                float az = (a & 4) == 0 ? z0 : z1;
                float bz = (b & 4) == 0 ? z0 : z1;
                buffer.method_56824(pose, ax, ay, az).method_39415(entry.line).method_60831(pose, bx - ax, by - ay, bz - az).method_75298(entry.width);
                buffer.method_56824(pose, bx, by, bz).method_39415(entry.line).method_60831(pose, bx - ax, by - ay, bz - az).method_75298(entry.width);
            }
        }
        if (entry.glowing && entry.glow >>> 24 != 0 && box.field_1325 > box.field_1322) {
            PhobosHoleRenderer.faces(sink.buffer(false), pose, x0, y0, z0, x1, y1, z1, entry.glow, 0, 24);
        }
    }

    private static void faces(class_4588 buffer, class_4587.class_4665 pose, float x0, float y0, float z0, float x1, float y1, float z1, int bottom, int top, int count) {
        for (int i = 0; i < count; ++i) {
            int corner = FACES[i];
            buffer.method_22918((Matrix4fc)pose.method_23761(), (corner & 1) == 0 ? x0 : x1, (corner & 2) == 0 ? y0 : y1, (corner & 4) == 0 ? z0 : z1).method_39415((corner & 2) == 0 ? bottom : top);
        }
    }

    private static final class OrderedBatch
    implements Sink {
        private class_287 builder;
        private boolean lines;

        private OrderedBatch() {
        }

        @Override
        public class_4588 buffer(boolean nextLines) {
            if (this.builder != null && this.lines != nextLines) {
                this.flush();
            }
            if (this.builder == null) {
                this.lines = nextLines;
                this.builder = class_289.method_1348().method_60827(this.lines ? VertexFormat.class_5596.field_27377 : VertexFormat.class_5596.field_27382, this.lines ? class_290.field_63455 : class_290.field_1576);
            }
            return this.builder;
        }

        private void flush() {
            if (this.builder == null) {
                return;
            }
            (this.lines ? Layers.lines() : Layers.quads()).method_60895(this.builder.method_60800());
            this.builder = null;
        }
    }

    public record Entry(class_238 box, int fill, int line, int glow, float width, boolean glowing) {
    }

    static interface Sink {
        public class_4588 buffer(boolean var1);
    }
}

