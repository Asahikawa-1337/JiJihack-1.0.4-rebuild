/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  org.lwjgl.opengl.GL33C
 */
package me.alpha432.oyvey.util.render.shader;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import me.alpha432.oyvey.util.render.shader.ShaderProgram;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import org.lwjgl.opengl.GL33C;

public final class MaskOccupancyCache
implements AutoCloseable {
    private final class_10868[] levels = new class_10868[4];
    private ShaderProgram reduce;
    private int sourceWidth;
    private int sourceHeight;
    private int tileSize;
    private int texture;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void update(int mask, int width, int height, int radius) {
        if (width != this.sourceWidth || height != this.sourceHeight) {
            this.releaseTextures();
            this.sourceWidth = width;
            this.sourceHeight = height;
        }
        if (this.reduce == null) {
            this.reduce = new ShaderProgram("mask_occupancy.fsh");
        }
        this.reduce.bind();
        this.reduce.set("DiffuseSampler", 0);
        GlStateManager._activeTexture((int)33984);
        GL33C.glBindSampler((int)0, (int)0);
        GlStateManager._disableBlend();
        GlStateManager._disableDepthTest();
        GlStateManager._disableCull();
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        int source = mask;
        int w = width;
        int h = height;
        this.tileSize = 1;
        for (int i = 0; i < this.levels.length; ++i) {
            int nextW = (w + 3) / 4;
            int nextH = (h + 3) / 4;
            if (this.levels[i] == null) {
                this.levels[i] = (class_10868)RenderSystem.getDevice().createTexture(() -> "lalahack shader mask occupancy", 12, TextureFormat.RGBA8, nextW, nextH, 1, 1);
            }
            class_10868 target = this.levels[i];
            int fbo = target.method_68426(((class_10865)RenderSystem.getDevice()).method_68401(), null);
            GlStateManager._glBindFramebuffer((int)36160, (int)fbo);
            GlStateManager._viewport((int)0, (int)0, (int)nextW, (int)nextH);
            GlStateManager._bindTexture((int)source);
            this.reduce.set("SourceIsMask", i == 0 ? 1 : 0);
            PostProcessRenderer.beginRender();
            try {
                PostProcessRenderer.render();
            }
            finally {
                PostProcessRenderer.endRender();
            }
            source = target.method_68427();
            w = nextW;
            h = nextH;
            this.tileSize *= 4;
            if (this.tileSize >= radius * 2 + 3) break;
        }
        this.texture = source;
    }

    public void bind(ShaderProgram program) {
        GlStateManager._activeTexture((int)33986);
        GL33C.glBindSampler((int)2, (int)0);
        GlStateManager._bindTexture((int)this.texture);
        GL33C.glTexParameteri((int)3553, (int)10241, (int)9728);
        GL33C.glTexParameteri((int)3553, (int)10240, (int)9728);
        program.set("MaskOccupancy", 2);
        program.set("MaskTileSize", this.tileSize);
        GlStateManager._activeTexture((int)33984);
    }

    private void releaseTextures() {
        for (int i = 0; i < this.levels.length; ++i) {
            if (this.levels[i] != null) {
                this.levels[i].close();
            }
            this.levels[i] = null;
        }
        this.texture = 0;
    }

    @Override
    public void close() {
        this.releaseTextures();
        if (this.reduce != null) {
            this.reduce.close();
        }
        this.reduce = null;
        this.sourceHeight = 0;
        this.sourceWidth = 0;
    }
}

