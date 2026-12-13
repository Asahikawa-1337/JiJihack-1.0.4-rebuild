/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_10868
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL20C
 */
package me.alpha432.oyvey.util.render.strinova;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.textures.GpuTexture;
import java.nio.ByteBuffer;
import net.minecraft.class_10868;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL20C;

public final class ShaderHelper {
    public static int currentIbo;
    private static int previousIbo;

    private ShaderHelper() {
    }

    public static void bindVertexArray(int vao) {
        GlStateManager._glBindVertexArray((int)vao);
    }

    public static void bindIndexBuffer(int ibo) {
        if (ibo != 0) {
            previousIbo = currentIbo;
        }
        GlStateManager._glBindBuffer((int)34963, (int)(ibo != 0 ? ibo : previousIbo));
    }

    public static void compileShader(int shader) {
        GlStateManager.glCompileShader((int)shader);
        if (GlStateManager.glGetShaderi((int)shader, (int)35713) == 0) {
            throw new IllegalStateException(GlStateManager.glGetShaderInfoLog((int)shader, (int)4096));
        }
    }

    public static void linkProgram(int program, int vert, int frag) {
        GlStateManager.glAttachShader((int)program, (int)vert);
        GlStateManager.glAttachShader((int)program, (int)frag);
        GL20C.glBindAttribLocation((int)program, (int)0, (CharSequence)"pos");
        GlStateManager.glLinkProgram((int)program);
        if (GL20C.glGetProgrami((int)program, (int)35714) == 0) {
            throw new IllegalStateException(GL20C.glGetProgramInfoLog((int)program, (int)4096));
        }
    }

    public static int getUniformLocation(int program, String name) {
        return GlStateManager._glGetUniformLocation((int)program, (CharSequence)name);
    }

    public static void uniformFloat(int loc, float value) {
        GL20C.glUniform1f((int)loc, (float)value);
    }

    public static void uniformFloat2(int loc, float v1, float v2) {
        GL20C.glUniform2f((int)loc, (float)v1, (float)v2);
    }

    public static void defaultPixelStore() {
        GlStateManager._pixelStore((int)3314, (int)0);
        GlStateManager._pixelStore((int)3317, (int)4);
    }

    public static void textureImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, ByteBuffer pixels) {
        GL11C.glTexImage2D((int)target, (int)level, (int)internalFormat, (int)width, (int)height, (int)border, (int)format, (int)type, (ByteBuffer)pixels);
    }

    public static void bindTexture(class_2960 id) {
        GpuTexture gpuTexture = class_310.method_1551().method_1531().method_4619(id).method_68004();
        if (gpuTexture instanceof class_10868) {
            class_10868 glTexture = (class_10868)gpuTexture;
            ShaderHelper.bindTexture(glTexture.method_68427(), 0);
        }
    }

    public static void bindTexture(int texture, int slot) {
        GlStateManager._activeTexture((int)(33984 + slot));
        GlStateManager._bindTexture((int)texture);
    }

    public static void bindTexture(int texture) {
        ShaderHelper.bindTexture(texture, 0);
    }

    public static void bindTexture2D(int texture) {
        GlStateManager._bindTexture((int)texture);
    }

    public static int textureTarget() {
        return 3553;
    }
}

