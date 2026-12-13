/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  org.lwjgl.opengl.GL33C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import me.alpha432.oyvey.util.render.sky.SkyShader;
import org.lwjgl.opengl.GL33C;

final class SkyRenderState
implements AutoCloseable {
    private final int drawFramebuffer = GL33C.glGetInteger((int)36006);
    private final int readFramebuffer = GL33C.glGetInteger((int)36010);
    private final int program = GL33C.glGetInteger((int)35725);
    private final int vertexArray = GL33C.glGetInteger((int)34229);
    private final int arrayBuffer = GL33C.glGetInteger((int)34964);
    private final int activeTexture = GL33C.glGetInteger((int)34016);
    private final int[] textures = new int[5];
    private final int[] cubes = new int[5];
    private final int[] samplers = new int[5];
    private final boolean seamless = GL33C.glIsEnabled((int)34895);
    private final int[] viewport = new int[4];
    private final boolean depth = GL33C.glIsEnabled((int)2929);
    private final boolean depthMask = GL33C.glGetBoolean((int)2930);
    private final int depthFunction = GL33C.glGetInteger((int)2932);
    private final boolean blend = GL33C.glIsEnabled((int)3042);
    private final int blendSrcRgb = GL33C.glGetInteger((int)32969);
    private final int blendDstRgb = GL33C.glGetInteger((int)32968);
    private final int blendSrcAlpha = GL33C.glGetInteger((int)32971);
    private final int blendDstAlpha = GL33C.glGetInteger((int)32970);
    private final boolean cull = GL33C.glIsEnabled((int)2884);
    private final boolean scissor = GL33C.glIsEnabled((int)3089);
    private final int[] colorMask = new int[4];
    private final SkyShader boundShader = SkyShader.BOUND;

    SkyRenderState() {
        GL33C.glGetIntegerv((int)2978, (int[])this.viewport);
        GL33C.glGetIntegerv((int)3107, (int[])this.colorMask);
        for (int slot = 0; slot < this.textures.length; ++slot) {
            GlStateManager._activeTexture((int)(33984 + slot));
            this.textures[slot] = GL33C.glGetInteger((int)32873);
            this.cubes[slot] = GL33C.glGetInteger((int)34068);
            this.samplers[slot] = GL33C.glGetInteger((int)35097);
            GL33C.glBindSampler((int)slot, (int)0);
        }
        GlStateManager._activeTexture((int)this.activeTexture);
    }

    void bindDestination() {
        GlStateManager._glBindFramebuffer((int)36009, (int)this.drawFramebuffer);
        SkyGL.viewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
    }

    @Override
    public void close() {
        this.bindDestination();
        GlStateManager._glBindFramebuffer((int)36008, (int)this.readFramebuffer);
        SkyGL.bindVertexArray(this.vertexArray);
        SkyGL.bindVertexBuffer(this.arrayBuffer);
        SkyGL.useProgram(this.program);
        SkyShader.BOUND = this.boundShader;
        for (int slot = 0; slot < this.textures.length; ++slot) {
            GlStateManager._activeTexture((int)(33984 + slot));
            GlStateManager._bindTexture((int)this.textures[slot]);
            GL33C.glBindTexture((int)34067, (int)this.cubes[slot]);
            GL33C.glBindSampler((int)slot, (int)this.samplers[slot]);
        }
        GlStateManager._activeTexture((int)this.activeTexture);
        if (this.seamless) {
            GL33C.glEnable((int)34895);
        } else {
            GL33C.glDisable((int)34895);
        }
        SkyGL.depthMask(this.depthMask);
        SkyGL.depthFunc(this.depthFunction);
        if (this.depth) {
            SkyGL.enableDepth();
        } else {
            SkyGL.disableDepth();
        }
        GlStateManager._blendFuncSeparate((int)this.blendSrcRgb, (int)this.blendDstRgb, (int)this.blendSrcAlpha, (int)this.blendDstAlpha);
        if (this.blend) {
            SkyGL.enableBlend();
        } else {
            SkyGL.disableBlend();
        }
        if (this.cull) {
            SkyGL.enableCull();
        } else {
            SkyGL.disableCull();
        }
        if (this.scissor) {
            GlStateManager._enableScissorTest();
        } else {
            SkyGL.disableScissor();
        }
        SkyGL.colorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
    }
}

