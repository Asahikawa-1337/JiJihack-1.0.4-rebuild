/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  org.lwjgl.opengl.GL
 *  org.lwjgl.opengl.GL33C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import me.alpha432.oyvey.util.render.sky.SkyShader;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;

final class SkyDirectionalCache
implements AutoCloseable {
    static final double STAR_FIELD_HEIGHT = 1080.0;
    private int stars;
    private int lens;

    SkyDirectionalCache() {
        RenderSystem.assertOnRenderThread();
        int framebuffer = SkyGL.genFramebuffer();
        try {
            this.lens = SkyDirectionalCache.allocate(512, 34836, false);
            SkyDirectionalCache.bake(framebuffer, this.lens, 512, "lens-cache.frag");
            this.stars = SkyDirectionalCache.allocate(1024, 35898, true);
            SkyDirectionalCache.bake(framebuffer, this.stars, 1024, "star-cache.frag");
            this.bindStars(0);
            GL33C.glGenerateMipmap((int)34067);
        }
        catch (RuntimeException exception) {
            this.close();
            throw exception;
        }
        finally {
            SkyGL.deleteFramebuffer(framebuffer);
        }
    }

    private static int allocate(int size, int format, boolean mipmaps) {
        int texture = SkyGL.genTexture();
        SkyDirectionalCache.bind(texture, 0);
        GL33C.glTexParameteri((int)34067, (int)10241, (int)(mipmaps ? 9987 : 9729));
        GL33C.glTexParameteri((int)34067, (int)10240, (int)9729);
        GL33C.glTexParameteri((int)34067, (int)10242, (int)33071);
        GL33C.glTexParameteri((int)34067, (int)10243, (int)33071);
        GL33C.glTexParameteri((int)34067, (int)32882, (int)33071);
        GL33C.glTexParameteri((int)34067, (int)33085, (int)(mipmaps ? 10 : 0));
        if (mipmaps && GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
            GL33C.glTexParameterf((int)34067, (int)34046, (float)Math.min(4.0f, GL33C.glGetFloat((int)34047)));
        }
        for (int face = 0; face < 6; ++face) {
            GL33C.glTexImage2D((int)(34069 + face), (int)0, (int)format, (int)size, (int)size, (int)0, (int)6408, (int)5126, (long)0L);
        }
        return texture;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void bake(int framebuffer, int texture, int size, String fragment) {
        try (SkyShader shader = new SkyShader("sky/blackhole/fullscreen.vert", "sky/blackhole/" + fragment);){
            SkyGL.bindFramebuffer(framebuffer);
            SkyGL.viewport(0, 0, size, size);
            shader.bind();
            shader.set("iResolution", size, size);
            shader.set("u_StarFieldHeight", 1080.0);
            shader.set("u_StarPixelAngle", 0.0);
            for (int face = 0; face < 6; ++face) {
                GL33C.glFramebufferTexture2D((int)36160, (int)36064, (int)(34069 + face), (int)texture, (int)0);
                if (GL33C.glCheckFramebufferStatus((int)36160) != 36053) {
                    throw new IllegalStateException("Incomplete directional sky cache");
                }
                shader.set("u_Face", face);
                GL33C.glDrawArrays((int)4, (int)0, (int)3);
            }
        }
    }

    void bindLens(int slot) {
        SkyDirectionalCache.bind(this.lens, slot);
    }

    void bindStars(int slot) {
        SkyDirectionalCache.bind(this.stars, slot);
    }

    private static void bind(int texture, int slot) {
        GlStateManager._activeTexture((int)(33984 + slot));
        GL33C.glBindTexture((int)34067, (int)texture);
    }

    @Override
    public void close() {
        if (this.stars != 0) {
            SkyGL.deleteTexture(this.stars);
        }
        if (this.lens != 0) {
            SkyGL.deleteTexture(this.lens);
        }
        this.lens = 0;
        this.stars = 0;
    }
}

