/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  net.minecraft.class_1041
 *  net.minecraft.class_10799
 *  net.minecraft.class_10868
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import me.alpha432.oyvey.util.render.strinova.Shader;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_10868;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class RoundedRect {
    private static Shader shader;
    private static Shader textureShader;
    private static Shader cornersShader;

    private RoundedRect() {
    }

    public static void fill(class_332 graphics, float x, float y, float width, float height, float radius, int argb) {
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        try {
            graphics.method_73199();
            if (shader == null) {
                shader = new Shader("passthrough.vert", "rounded_rect.frag");
            }
            class_1041 window = class_310.method_1551().method_22683();
            float scaleX = (float)window.method_4489() / (float)window.method_4486();
            float scaleY = (float)window.method_4506() / (float)window.method_4502();
            float fx = x * scaleX;
            float fy = y * scaleY;
            float fw = width * scaleX;
            float fh = height * scaleY;
            float clamped = Math.max(0.0f, Math.min(radius, Math.min(width, height) * 0.5f));
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
            GlStateManager._disableDepthTest();
            shader.bind();
            shader.set("uCenter", fx + fw * 0.5f, (float)window.method_4506() - (fy + fh * 0.5f));
            shader.set("uHalfSize", fw * 0.5f, fh * 0.5f);
            shader.set("uRadius", clamped * scaleX);
            shader.set("uColor", (double)(argb >> 16 & 0xFF) / 255.0, (double)(argb >> 8 & 0xFF) / 255.0, (double)(argb & 0xFF) / 255.0, (double)(argb >>> 24 & 0xFF) / 255.0);
            PostProcessRenderer.renderRect(fx, fy, fw, fh, window.method_4489(), window.method_4506());
            GlStateManager._glUseProgram((int)0);
            GlStateManager._enableBlend();
        }
        catch (Throwable ignored) {
            RenderUtil.rect(graphics, x, y, x + width, y + height, argb);
        }
    }

    public static void fillCorners(class_332 graphics, float x, float y, float width, float height, float radiusTopLeft, float radiusTopRight, float radiusBottomRight, float radiusBottomLeft, int argb) {
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        try {
            graphics.method_73199();
            if (cornersShader == null) {
                cornersShader = new Shader("passthrough.vert", "rounded_rect_corners.frag");
            }
            class_1041 window = class_310.method_1551().method_22683();
            float scaleX = (float)window.method_4489() / (float)window.method_4486();
            float scaleY = (float)window.method_4506() / (float)window.method_4502();
            float fx = x * scaleX;
            float fy = y * scaleY;
            float fw = width * scaleX;
            float fh = height * scaleY;
            float maxRadius = Math.min(width, height) * 0.5f;
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
            GlStateManager._disableDepthTest();
            cornersShader.bind();
            cornersShader.set("uCenter", fx + fw * 0.5f, (float)window.method_4506() - (fy + fh * 0.5f));
            cornersShader.set("uHalfSize", fw * 0.5f, fh * 0.5f);
            cornersShader.set("uRadii", Math.max(0.0f, Math.min(radiusTopRight, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusBottomRight, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusTopLeft, maxRadius)) * scaleX, Math.max(0.0f, Math.min(radiusBottomLeft, maxRadius)) * scaleX);
            cornersShader.set("uTint", (double)(argb >> 16 & 0xFF) / 255.0, (double)(argb >> 8 & 0xFF) / 255.0, (double)(argb & 0xFF) / 255.0, (double)(argb >>> 24 & 0xFF) / 255.0);
            PostProcessRenderer.renderRect(fx, fy, fw, fh, window.method_4489(), window.method_4506());
            GlStateManager._glUseProgram((int)0);
            GlStateManager._enableBlend();
        }
        catch (Throwable ignored) {
            RenderUtil.rect(graphics, x, y, x + width, y + height, argb);
        }
    }

    public static void texture(class_332 graphics, class_2960 texture, float x, float y, float size, float radius) {
        RoundedRect.texture(graphics, texture, x, y, size, radius, y, y + size);
    }

    public static void texture(class_332 graphics, class_2960 texture, float x, float y, float size, float radius, float clipTop, float clipBottom) {
        if (size <= 0.0f) {
            return;
        }
        float top = Math.max(y, clipTop);
        float bottom = Math.min(y + size, clipBottom);
        if (bottom <= top) {
            return;
        }
        try {
            graphics.method_73199();
            if (textureShader == null) {
                textureShader = new Shader("passthrough.vert", "rounded_texture.frag");
            }
            int id = ((class_10868)class_310.method_1551().method_1531().method_4619(texture).method_68004()).method_68427();
            class_1041 window = class_310.method_1551().method_22683();
            float scaleX = (float)window.method_4489() / (float)window.method_4486();
            float scaleY = (float)window.method_4506() / (float)window.method_4502();
            float fx = x * scaleX;
            float fy = y * scaleY;
            float fs = size * scaleX;
            float fh = size * scaleY;
            float clamped = Math.max(0.0f, Math.min(radius, size * 0.5f));
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)770, (int)771, (int)1, (int)771);
            GlStateManager._disableDepthTest();
            textureShader.bind();
            ShaderHelper.bindTexture(id, 0);
            textureShader.set("uTexture", 0);
            textureShader.set("uCenter", fx + fs * 0.5f, (float)window.method_4506() - (fy + fh * 0.5f));
            textureShader.set("uHalfSize", fs * 0.5f, fh * 0.5f);
            textureShader.set("uRadius", clamped * scaleX);
            PostProcessRenderer.renderRect(fx, top * scaleY, fs, (bottom - top) * scaleY, window.method_4489(), window.method_4506());
            GlStateManager._glUseProgram((int)0);
            GlStateManager._enableBlend();
        }
        catch (Throwable ignored) {
            int drawn = (int)size;
            graphics.method_25302(class_10799.field_56883, texture, (int)x, (int)y, 0.0f, 0.0f, drawn, drawn, drawn, drawn, drawn, drawn);
        }
    }
}

