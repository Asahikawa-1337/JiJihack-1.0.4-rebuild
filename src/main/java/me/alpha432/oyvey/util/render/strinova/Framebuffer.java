/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.class_1041
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL11C
 */
package me.alpha432.oyvey.util.render.strinova;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.class_1041;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11C;

public class Framebuffer {
    private int id = -1;
    private GpuTexture gpuTexture;
    public int texture = -1;
    public double sizeMulti;
    public int width;
    public int height;

    public Framebuffer(double sizeMulti) {
        this.sizeMulti = sizeMulti;
        this.init();
    }

    private void init() {
        class_1041 window = class_310.method_1551().method_22683();
        this.width = Math.max(1, (int)((double)window.method_4489() * this.sizeMulti));
        this.height = Math.max(1, (int)((double)window.method_4506() * this.sizeMulti));
        int usage = 15;
        this.gpuTexture = RenderSystem.getDevice().createTexture(() -> "onyx blur framebuffer", usage, TextureFormat.RGBA8, this.width, this.height, 1, 1);
        GpuTexture gpuTexture = this.gpuTexture;
        if (!(gpuTexture instanceof class_10868)) {
            throw new IllegalStateException("Blur framebuffer requires OpenGL texture backend");
        }
        class_10868 glTexture = (class_10868)gpuTexture;
        this.texture = glTexture.method_68427();
        this.id = glTexture.method_68426(((class_10865)RenderSystem.getDevice()).method_68401(), null);
        GlStateManager._glBindFramebuffer((int)36160, (int)this.id);
        GlStateManager._bindTexture((int)this.texture);
        GlStateManager._texParameter((int)3553, (int)10242, (int)33071);
        GlStateManager._texParameter((int)3553, (int)10243, (int)33071);
        GlStateManager._texParameter((int)3553, (int)10241, (int)9729);
        GlStateManager._texParameter((int)3553, (int)10240, (int)9729);
        GL11C.glDrawBuffer((int)36064);
        GL11C.glReadBuffer((int)36064);
        this.unbind();
    }

    public void bind() {
        GlStateManager._glBindFramebuffer((int)36160, (int)this.id);
        GL11C.glDrawBuffer((int)36064);
    }

    public int id() {
        return this.id;
    }

    public void setViewport() {
        GlStateManager._viewport((int)0, (int)0, (int)this.width, (int)this.height);
    }

    public void unbind() {
        GlStateManager._glBindFramebuffer((int)36160, (int)GlStateManager.getFrameBuffer((int)36160));
    }

    public void resize() {
        if (this.gpuTexture != null) {
            this.gpuTexture.close();
        }
        this.gpuTexture = null;
        this.id = -1;
        this.texture = -1;
        this.init();
    }

    public void close() {
        if (this.gpuTexture != null) {
            this.gpuTexture.close();
        }
        this.gpuTexture = null;
        this.id = -1;
        this.texture = -1;
        this.width = 0;
        this.height = 0;
    }
}

