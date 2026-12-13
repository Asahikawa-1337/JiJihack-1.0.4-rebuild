/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL15C
 *  org.lwjgl.opengl.GL30C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL30C;

final class SkyCube
implements AutoCloseable {
    private final int vao;
    private final int vbo;

    private SkyCube() {
        float[] vertices = new float[]{-1.0f, -1.0f, -1.0f, 1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, -1.0f, -1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, -1.0f, -1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, -1.0f, -1.0f, -1.0f, -1.0f, 1.0f, 1.0f, -1.0f, -1.0f, 1.0f, -1.0f, -1.0f, -1.0f, 1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, 1.0f, -1.0f, -1.0f, -1.0f, -1.0f, -1.0f, 1.0f, -1.0f, 1.0f, 1.0f, -1.0f, -1.0f, -1.0f, -1.0f, 1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f, 1.0f, -1.0f, 1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, -1.0f, 1.0f, 1.0f, 1.0f};
        this.vao = GlStateManager._glGenVertexArrays();
        this.vbo = GlStateManager._glGenBuffers();
        SkyGL.bindVertexArray(this.vao);
        GlStateManager._glBindBuffer((int)34962, (int)this.vbo);
        ByteBuffer data = BufferUtils.createByteBuffer((int)(vertices.length * 4));
        data.asFloatBuffer().put(vertices);
        GlStateManager._glBufferData((int)34962, (ByteBuffer)data, (int)35044);
        GlStateManager._enableVertexAttribArray((int)0);
        GlStateManager._vertexAttribPointer((int)0, (int)3, (int)5126, (boolean)false, (int)12, (long)0L);
        SkyGL.bindVertexArray(0);
    }

    static SkyCube create() {
        return new SkyCube();
    }

    void bind() {
        SkyGL.bindVertexArray(this.vao);
    }

    void draw() {
        GL11C.glDrawArrays((int)4, (int)0, (int)36);
    }

    @Override
    public void close() {
        GL15C.glDeleteBuffers((int)this.vbo);
        GL30C.glDeleteVertexArrays((int)this.vao);
    }
}

