/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL32C
 */
package me.alpha432.oyvey.util.render.sky;

import me.alpha432.oyvey.util.render.sky.SkyGL;
import org.lwjgl.opengl.GL32C;

final class SkyFramebuffer
implements AutoCloseable {
    private static final float[] CLEAR_COLOR = new float[]{0.0f, 0.0f, 0.0f, 0.0f};
    private int framebuffer;
    private int texture;
    private int auxiliary;

    SkyFramebuffer(int width, int height) {
        this(width, height, 34842);
    }

    SkyFramebuffer(int width, int height, int format) {
        try {
            this.framebuffer = SkyGL.genFramebuffer();
            this.texture = SkyGL.genTexture();
            SkyGL.bindTexture(this.texture, 0);
            GL32C.glTexParameteri((int)3553, (int)10241, (int)9729);
            GL32C.glTexParameteri((int)3553, (int)10240, (int)9729);
            GL32C.glTexParameteri((int)3553, (int)10242, (int)33071);
            GL32C.glTexParameteri((int)3553, (int)10243, (int)33071);
            GL32C.glTexImage2D((int)3553, (int)0, (int)format, (int)width, (int)height, (int)0, (int)6408, (int)5126, (long)0L);
            SkyGL.bindFramebuffer(this.framebuffer);
            GL32C.glFramebufferTexture2D((int)36160, (int)36064, (int)3553, (int)this.texture, (int)0);
            this.checkComplete();
            this.clear();
        }
        catch (RuntimeException exception) {
            this.close();
            throw exception;
        }
    }

    int texture() {
        return this.texture;
    }

    void addAuxiliary(int width, int height) {
        if (this.auxiliary != 0) {
            throw new IllegalStateException("Sky auxiliary target already exists");
        }
        SkyGL.bindFramebuffer(this.framebuffer);
        this.auxiliary = SkyGL.genTexture();
        SkyGL.bindTexture(this.auxiliary, 0);
        GL32C.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL32C.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL32C.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL32C.glTexParameteri((int)3553, (int)10243, (int)33071);
        GL32C.glTexImage2D((int)3553, (int)0, (int)34842, (int)width, (int)height, (int)0, (int)6408, (int)5126, (long)0L);
        GL32C.glFramebufferTexture2D((int)36160, (int)36065, (int)3553, (int)this.auxiliary, (int)0);
        GL32C.glDrawBuffers((int[])new int[]{36064, 36065});
        this.checkComplete();
        this.clear();
    }

    int auxiliary() {
        return this.auxiliary;
    }

    void bind(int width, int height) {
        SkyGL.bindFramebuffer(this.framebuffer);
        SkyGL.viewport(0, 0, width, height);
    }

    void attachDepth(int depthTexture) {
        GL32C.glFramebufferTexture2D((int)36160, (int)36096, (int)3553, (int)depthTexture, (int)0);
        this.checkComplete();
    }

    void clear() {
        GL32C.glClearBufferfv((int)6144, (int)0, (float[])CLEAR_COLOR);
        if (this.auxiliary != 0) {
            GL32C.glClearBufferfv((int)6144, (int)1, (float[])CLEAR_COLOR);
        }
    }

    private void checkComplete() {
        int status = GL32C.glCheckFramebufferStatus((int)36160);
        if (status != 36053) {
            throw new IllegalStateException("Incomplete sky framebuffer: 0x" + Integer.toHexString(status));
        }
    }

    @Override
    public void close() {
        if (this.framebuffer != 0) {
            SkyGL.deleteFramebuffer(this.framebuffer);
        }
        if (this.texture != 0) {
            SkyGL.deleteTexture(this.texture);
        }
        if (this.auxiliary != 0) {
            SkyGL.deleteTexture(this.auxiliary);
        }
        this.auxiliary = 0;
        this.texture = 0;
        this.framebuffer = 0;
    }
}

