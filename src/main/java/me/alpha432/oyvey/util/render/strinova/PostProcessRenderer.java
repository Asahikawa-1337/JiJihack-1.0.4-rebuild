/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  net.minecraft.class_4587
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.system.MemoryUtil
 */
package me.alpha432.oyvey.util.render.strinova;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_4587;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.system.MemoryUtil;

public final class PostProcessRenderer {
    private static final Mesh MESH = new Mesh();
    private static final Mesh RECT_MESH = new Mesh();
    private static final class_4587 MATRICES = new class_4587();

    private PostProcessRenderer() {
    }

    public static void beginRender() {
        MESH.beginRender(MATRICES);
    }

    public static void render() {
        MESH.render();
    }

    public static void renderRect(float x, float y, float width, float height, float screenWidth, float screenHeight) {
        float x1 = x / screenWidth * 2.0f - 1.0f;
        float x2 = (x + width) / screenWidth * 2.0f - 1.0f;
        float y1 = 1.0f - y / screenHeight * 2.0f;
        float y2 = 1.0f - (y + height) / screenHeight * 2.0f;
        RECT_MESH.begin();
        RECT_MESH.quad(RECT_MESH.vec2(x1, y2).next(), RECT_MESH.vec2(x1, y1).next(), RECT_MESH.vec2(x2, y1).next(), RECT_MESH.vec2(x2, y2).next());
        RECT_MESH.end();
        RECT_MESH.beginRender(MATRICES);
        RECT_MESH.render();
        RECT_MESH.endRender();
    }

    public static void endRender() {
        MESH.endRender();
    }

    static {
        MESH.begin();
        MESH.quad(MESH.vec2(-1.0, -1.0).next(), MESH.vec2(-1.0, 1.0).next(), MESH.vec2(1.0, 1.0).next(), MESH.vec2(1.0, -1.0).next());
        MESH.end();
    }

    private static class Mesh {
        private final int vao;
        private final int vbo;
        private final int ibo;
        private final ByteBuffer vertices;
        private final long verticesPointerStart;
        private final ByteBuffer indices;
        private final long indicesPointer;
        private long verticesPointer;
        private int vertexI;
        private int indicesCount;
        private boolean building;
        private boolean beganRendering;

        private Mesh() {
            int previousVao = GL11C.glGetInteger((int)34229);
            int stride = 8;
            this.vertices = BufferUtils.createByteBuffer((int)(stride * 3 * 256 * 4));
            this.verticesPointerStart = MemoryUtil.memAddress0((Buffer)this.vertices);
            this.indices = BufferUtils.createByteBuffer((int)6144);
            this.indicesPointer = MemoryUtil.memAddress0((Buffer)this.indices);
            this.vao = GlStateManager._glGenVertexArrays();
            ShaderHelper.bindVertexArray(this.vao);
            this.vbo = GlStateManager._glGenBuffers();
            GlStateManager._glBindBuffer((int)34962, (int)this.vbo);
            this.ibo = GlStateManager._glGenBuffers();
            ShaderHelper.bindIndexBuffer(this.ibo);
            GlStateManager._enableVertexAttribArray((int)0);
            GlStateManager._vertexAttribPointer((int)0, (int)2, (int)5126, (boolean)false, (int)stride, (long)0L);
            ShaderHelper.bindVertexArray(previousVao);
        }

        private void begin() {
            this.verticesPointer = this.verticesPointerStart;
            this.vertexI = 0;
            this.indicesCount = 0;
            this.building = true;
        }

        private Mesh vec2(double x, double y) {
            long pointer = this.verticesPointer;
            MemoryUtil.memPutFloat((long)pointer, (float)((float)x));
            MemoryUtil.memPutFloat((long)(pointer + 4L), (float)((float)y));
            this.verticesPointer += 8L;
            return this;
        }

        private int next() {
            return this.vertexI++;
        }

        private void quad(int i1, int i2, int i3, int i4) {
            long pointer = this.indicesPointer + (long)this.indicesCount * 4L;
            MemoryUtil.memPutInt((long)pointer, (int)i1);
            MemoryUtil.memPutInt((long)(pointer + 4L), (int)i2);
            MemoryUtil.memPutInt((long)(pointer + 8L), (int)i3);
            MemoryUtil.memPutInt((long)(pointer + 12L), (int)i3);
            MemoryUtil.memPutInt((long)(pointer + 16L), (int)i4);
            MemoryUtil.memPutInt((long)(pointer + 20L), (int)i1);
            this.indicesCount += 6;
        }

        private void end() {
            if (this.indicesCount > 0) {
                int previousVao = GL11C.glGetInteger((int)34229);
                ShaderHelper.bindVertexArray(this.vao);
                GlStateManager._glBindBuffer((int)34962, (int)this.vbo);
                GlStateManager._glBufferData((int)34962, (ByteBuffer)this.vertices.limit((int)(this.verticesPointer - this.verticesPointerStart)), (int)35048);
                ShaderHelper.bindIndexBuffer(this.ibo);
                GlStateManager._glBufferData((int)34963, (ByteBuffer)this.indices.limit(this.indicesCount * 4), (int)35048);
                ShaderHelper.bindVertexArray(previousVao);
            }
            this.building = false;
        }

        private void beginRender(class_4587 matrices) {
            GlStateManager._disableCull();
            this.beganRendering = true;
        }

        private void render() {
            if (this.building) {
                this.end();
            }
            if (this.indicesCount > 0) {
                if (!this.beganRendering) {
                    this.beginRender(MATRICES);
                }
                int previousVao = GL11C.glGetInteger((int)34229);
                ShaderHelper.bindVertexArray(this.vao);
                GlStateManager._drawElements((int)4, (int)this.indicesCount, (int)5125, (long)0L);
                ShaderHelper.bindVertexArray(previousVao);
            }
        }

        private void endRender() {
            this.beganRendering = false;
        }
    }
}

