/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  org.joml.Matrix4f
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL20C
 */
package me.alpha432.oyvey.util.render.strinova;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20C;

public class Shader {
    private static final FloatBuffer MAT = BufferUtils.createFloatBuffer((int)16);
    private final int id;

    public Shader(String vertPath, String fragPath) {
        int vert = GlStateManager.glCreateShader((int)35633);
        int frag = GlStateManager.glCreateShader((int)35632);
        int program = 0;
        try {
            GlStateManager.glShaderSource((int)vert, (String)this.read(vertPath));
            ShaderHelper.compileShader(vert);
            GlStateManager.glShaderSource((int)frag, (String)this.read(fragPath));
            ShaderHelper.compileShader(frag);
            program = GlStateManager.glCreateProgram();
            ShaderHelper.linkProgram(program, vert, frag);
            this.id = program;
        }
        catch (RuntimeException e) {
            if (program != 0) {
                GL20C.glDeleteProgram((int)program);
            }
            throw new IllegalStateException("Failed to create shader program: " + vertPath + " + " + fragPath, e);
        }
        finally {
            GlStateManager.glDeleteShader((int)vert);
            GlStateManager.glDeleteShader((int)frag);
        }
    }

    private String read(String path) {
        try {
            class_2960 id = class_2960.method_60655((String)"lalahack", (String)("shaders/strinova/" + path));
            String source = new String(((class_3298)class_310.method_1551().method_1478().method_14486(id).orElseThrow()).method_14482().readAllBytes(), StandardCharsets.UTF_8);
            return Shader.sanitizeSource(source);
        }
        catch (IOException e) {
            throw new IllegalStateException("Shader not found: " + path, e);
        }
    }

    private static String sanitizeSource(String source) {
        if (source == null || source.isBlank()) {
            return "#version 120\n";
        }
        String text = source.startsWith("\ufeff") ? source.substring(1) : source;
        if ((text = text.replace("\r\n", "\n").replace('\r', '\n')).startsWith("#version")) {
            return text;
        }
        int version = text.indexOf("#version");
        if (version >= 0) {
            int lineEnd = text.indexOf(10, version);
            String versionLine = lineEnd >= 0 ? text.substring(version, lineEnd).trim() : text.substring(version).trim();
            String before = text.substring(0, version).trim();
            String after = lineEnd >= 0 ? text.substring(lineEnd + 1) : "";
            StringBuilder fixed = new StringBuilder(versionLine).append('\n');
            if (!before.isBlank()) {
                fixed.append(before).append('\n');
            }
            fixed.append(after);
            return fixed.toString();
        }
        return "#version 120\n" + text;
    }

    public void bind() {
        GlStateManager._glUseProgram((int)this.id);
    }

    public int id() {
        return this.id;
    }

    public String debugInfo(String ... uniforms) {
        StringBuilder builder = new StringBuilder();
        builder.append("program=").append(this.id).append(",link=").append(GL20C.glGetProgrami((int)this.id, (int)35714)).append(",info='").append(GL20C.glGetProgramInfoLog((int)this.id, (int)512).replace('\n', ' ').replace('\r', ' ')).append('\'');
        for (String uniform : uniforms) {
            builder.append(',').append(uniform).append('=').append(ShaderHelper.getUniformLocation(this.id, uniform));
        }
        return builder.toString();
    }

    public void set(String name, int value) {
        GlStateManager._glUniform1i((int)ShaderHelper.getUniformLocation(this.id, name), (int)value);
    }

    public void set(String name, double value) {
        GL20C.glUniform1f((int)ShaderHelper.getUniformLocation(this.id, name), (float)((float)value));
    }

    public void set(String name, double v1, double v2) {
        GL20C.glUniform2f((int)ShaderHelper.getUniformLocation(this.id, name), (float)((float)v1), (float)((float)v2));
    }

    public void set(String name, double v1, double v2, double v3, double v4) {
        GL20C.glUniform4f((int)ShaderHelper.getUniformLocation(this.id, name), (float)((float)v1), (float)((float)v2), (float)((float)v3), (float)((float)v4));
    }

    public void setDefaults() {
        int projLoc = ShaderHelper.getUniformLocation(this.id, "u_Proj");
        int modelLoc = ShaderHelper.getUniformLocation(this.id, "u_ModelView");
        new Matrix4f().get(MAT);
        GL20C.glUniformMatrix4fv((int)projLoc, (boolean)false, (FloatBuffer)MAT);
        RenderSystem.getModelViewMatrix().get(MAT);
        GL20C.glUniformMatrix4fv((int)modelLoc, (boolean)false, (FloatBuffer)MAT);
    }
}

