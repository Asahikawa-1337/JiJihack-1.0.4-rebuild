/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  org.joml.Matrix4f
 */
package me.alpha432.oyvey.util.render.batch;

import java.util.LinkedHashMap;
import java.util.Map;
import me.alpha432.oyvey.util.render.LuminRenderSystem;
import me.alpha432.oyvey.util.render.batch.BatchStats;
import me.alpha432.oyvey.util.render.immediate.LuminImmediateRenderer;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import org.joml.Matrix4f;

public final class BatchRenderer {
    private static final Matrix4f IDENTITY = new Matrix4f();
    private static final int INITIAL_CAPACITY = 512;
    private float[] x0 = new float[512];
    private float[] y0 = new float[512];
    private float[] x1 = new float[512];
    private float[] y1 = new float[512];
    private float[] u0 = new float[512];
    private float[] v0 = new float[512];
    private float[] u1 = new float[512];
    private float[] v1 = new float[512];
    private int[] colorTopLeft = new int[512];
    private int[] colorBottomLeft = new int[512];
    private int[] colorBottomRight = new int[512];
    private int[] colorTopRight = new int[512];
    private class_2960[] textures = new class_2960[512];
    private int count;
    private boolean active;
    private final BatchStats live = new BatchStats();
    private final BatchStats lastStats = new BatchStats();

    public boolean isActive() {
        return this.active;
    }

    public BatchStats lastStats() {
        return this.lastStats;
    }

    public Scope open(class_332 graphics) {
        this.active = true;
        this.count = 0;
        this.live.reset();
        return Scope.INSTANCE;
    }

    public void submitGlyph(class_2960 texture, float px0, float py0, float px1, float py1, float tu0, float tv0, float tu1, float tv1, int colorLeft, int colorRight) {
        if (!this.active) {
            return;
        }
        int index = this.reserve();
        this.store(index, texture, px0, py0, px1, py1, tu0, tv0, tu1, tv1, colorLeft, colorLeft, colorRight, colorRight);
        this.live.addGlyph();
        this.live.addQuad();
    }

    public void submitImage(class_2960 texture, float x, float y, float width, float height, float tu0, float tv0, float tu1, float tv1, int color) {
        this.submitImageGradient(texture, x, y, width, height, tu0, tv0, tu1, tv1, color, color, color, color);
    }

    public void submitImageGradient(class_2960 texture, float x, float y, float width, float height, float tu0, float tv0, float tu1, float tv1, int cTopLeft, int cBottomLeft, int cBottomRight, int cTopRight) {
        if (!this.active || width <= 0.0f || height <= 0.0f) {
            return;
        }
        int index = this.reserve();
        this.store(index, texture, x, y, x + width, y + height, tu0, tv0, tu1, tv1, cTopLeft, cBottomLeft, cBottomRight, cTopRight);
        this.live.addImage();
        this.live.addQuad();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void flush() {
        block8: {
            if (this.count != 0) break block8;
            this.lastStats.copyFrom(this.live);
            this.active = false;
            this.count = 0;
            for (int i = 0; i < this.textures.length; ++i) {
                this.textures[i] = null;
            }
            return;
        }
        try {
            LinkedHashMap<class_2960, IntList> groups = new LinkedHashMap<class_2960, IntList>();
            for (int i = 0; i < this.count; ++i) {
                groups.computeIfAbsent(this.textures[i], ignored -> new IntList()).add(i);
            }
            LuminRenderSystem.applyMinecraftGuiProjection();
            for (Map.Entry entry : groups.entrySet()) {
                this.emitGroup((class_2960)entry.getKey(), (IntList)entry.getValue());
                this.live.addDrawCall();
            }
            LuminImmediateRenderer.endFrame();
            this.lastStats.copyFrom(this.live);
            this.active = false;
            this.count = 0;
        }
        catch (Throwable throwable) {
            this.lastStats.copyFrom(this.live);
            this.active = false;
            this.count = 0;
            for (int i = 0; i < this.textures.length; ++i) {
                this.textures[i] = null;
            }
            throw throwable;
        }
        for (int i = 0; i < this.textures.length; ++i) {
            this.textures[i] = null;
        }
    }

    private void emitGroup(class_2960 texture, IntList indices) {
        LuminImmediateRenderer.PosTexColorQuads quads = LuminImmediateRenderer.beginPosTexColorQuads(class_10799.field_56883, texture);
        for (int n = 0; n < indices.size; ++n) {
            int i = indices.data[n];
            quads.vertex(IDENTITY, this.x0[i], this.y0[i], 0.0f, this.u0[i], this.v0[i], this.colorTopLeft[i]);
            quads.vertex(IDENTITY, this.x0[i], this.y1[i], 0.0f, this.u0[i], this.v1[i], this.colorBottomLeft[i]);
            quads.vertex(IDENTITY, this.x1[i], this.y1[i], 0.0f, this.u1[i], this.v1[i], this.colorBottomRight[i]);
            quads.vertex(IDENTITY, this.x1[i], this.y0[i], 0.0f, this.u1[i], this.v0[i], this.colorTopRight[i]);
        }
        quads.end();
    }

    private int reserve() {
        if (this.count == this.textures.length) {
            this.grow();
        }
        return this.count++;
    }

    private void store(int i, class_2960 texture, float px0, float py0, float px1, float py1, float tu0, float tv0, float tu1, float tv1, int cTopLeft, int cBottomLeft, int cBottomRight, int cTopRight) {
        this.x0[i] = px0;
        this.y0[i] = py0;
        this.x1[i] = px1;
        this.y1[i] = py1;
        this.u0[i] = tu0;
        this.v0[i] = tv0;
        this.u1[i] = tu1;
        this.v1[i] = tv1;
        this.colorTopLeft[i] = cTopLeft;
        this.colorBottomLeft[i] = cBottomLeft;
        this.colorBottomRight[i] = cBottomRight;
        this.colorTopRight[i] = cTopRight;
        this.textures[i] = texture;
    }

    private void grow() {
        int newSize = this.textures.length * 2;
        this.x0 = BatchRenderer.grow(this.x0, newSize);
        this.y0 = BatchRenderer.grow(this.y0, newSize);
        this.x1 = BatchRenderer.grow(this.x1, newSize);
        this.y1 = BatchRenderer.grow(this.y1, newSize);
        this.u0 = BatchRenderer.grow(this.u0, newSize);
        this.v0 = BatchRenderer.grow(this.v0, newSize);
        this.u1 = BatchRenderer.grow(this.u1, newSize);
        this.v1 = BatchRenderer.grow(this.v1, newSize);
        this.colorTopLeft = BatchRenderer.grow(this.colorTopLeft, newSize);
        this.colorBottomLeft = BatchRenderer.grow(this.colorBottomLeft, newSize);
        this.colorBottomRight = BatchRenderer.grow(this.colorBottomRight, newSize);
        this.colorTopRight = BatchRenderer.grow(this.colorTopRight, newSize);
        class_2960[] newTextures = new class_2960[newSize];
        System.arraycopy(this.textures, 0, newTextures, 0, this.textures.length);
        this.textures = newTextures;
    }

    private static float[] grow(float[] array, int newSize) {
        float[] out = new float[newSize];
        System.arraycopy(array, 0, out, 0, array.length);
        return out;
    }

    private static int[] grow(int[] array, int newSize) {
        int[] out = new int[newSize];
        System.arraycopy(array, 0, out, 0, array.length);
        return out;
    }

    public static final class Scope
    implements AutoCloseable {
        private static final Scope INSTANCE = new Scope();

        private Scope() {
        }

        @Override
        public void close() {
        }
    }

    private static final class IntList {
        private int[] data = new int[16];
        private int size;

        private IntList() {
        }

        private void add(int value) {
            if (this.size == this.data.length) {
                int[] out = new int[this.data.length * 2];
                System.arraycopy(this.data, 0, out, 0, this.data.length);
                this.data = out;
            }
            this.data[this.size++] = value;
        }
    }
}

