/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL30C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;

final class SkyGL {
    private SkyGL() {
    }

    static int genFramebuffer() {
        return GL30C.glGenFramebuffers();
    }

    static int genTexture() {
        return GL11C.glGenTextures();
    }

    static void deleteFramebuffer(int id) {
        if (id == 0) {
            return;
        }
        if (GL11C.glGetInteger((int)36006) == id) {
            GlStateManager._glBindFramebuffer((int)36160, (int)0);
        }
        GL30C.glDeleteFramebuffers((int)id);
    }

    static void deleteTexture(int id) {
        GlStateManager._deleteTexture((int)id);
    }

    static void bindFramebuffer(int id) {
        GlStateManager._glBindFramebuffer((int)36160, (int)id);
    }

    static void bindTexture(int id, int slot) {
        GlStateManager._activeTexture((int)(33984 + slot));
        GlStateManager._bindTexture((int)id);
    }

    static void bindVertexArray(int id) {
        GlStateManager._glBindVertexArray((int)id);
    }

    static void bindVertexBuffer(int id) {
        GlStateManager._glBindBuffer((int)34962, (int)id);
    }

    static void useProgram(int id) {
        GlStateManager._glUseProgram((int)id);
    }

    static void viewport(int x, int y, int width, int height) {
        GlStateManager._viewport((int)x, (int)y, (int)width, (int)height);
    }

    static void disableScissor() {
        GlStateManager._disableScissorTest();
    }

    static void enableDepth() {
        GlStateManager._enableDepthTest();
    }

    static void disableDepth() {
        GlStateManager._disableDepthTest();
    }

    static void enableBlend() {
        GlStateManager._enableBlend();
    }

    static void disableBlend() {
        GlStateManager._disableBlend();
    }

    static void enableCull() {
        GlStateManager._enableCull();
    }

    static void disableCull() {
        GlStateManager._disableCull();
    }

    static void depthMask(boolean enabled) {
        GlStateManager._depthMask((boolean)enabled);
    }

    static void depthFunc(int function) {
        GlStateManager._depthFunc((int)function);
    }

    static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        GlStateManager._colorMask((boolean)red, (boolean)green, (boolean)blue, (boolean)alpha);
    }
}

