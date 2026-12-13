/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  org.joml.Matrix4f
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL20C
 */
package me.alpha432.oyvey.util.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.alpha432.oyvey.util.render.sky.SkyGL;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20C;

final class SkyShader
implements AutoCloseable {
    private static final Pattern INCLUDE = Pattern.compile("\\s*#include\\s+\"([a-zA-Z0-9_./-]+)\"\\s*");
    private static final int MAX_LENGTH = 0x400000;
    private static final int MAX_DEPTH = 24;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer((int)16);
    static SkyShader BOUND;
    private final int id;
    private final Map<String, Integer> uniforms = new HashMap<String, Integer>();

    SkyShader(String vertexPath, String fragmentPath) {
        int vertex = SkyShader.compile(35633, vertexPath);
        int fragment = SkyShader.compile(35632, fragmentPath);
        int program = GlStateManager.glCreateProgram();
        try {
            GlStateManager.glAttachShader((int)program, (int)vertex);
            GlStateManager.glAttachShader((int)program, (int)fragment);
            GlStateManager.glLinkProgram((int)program);
            if (GlStateManager.glGetProgrami((int)program, (int)35714) == 0) {
                throw new IllegalStateException("Failed to link sky shader (" + vertexPath + ", " + fragmentPath + "): " + GL20C.glGetProgramInfoLog((int)program, (int)8192));
            }
            this.id = program;
        }
        catch (RuntimeException exception) {
            GlStateManager.glDeleteProgram((int)program);
            throw exception;
        }
        finally {
            GlStateManager.glDeleteShader((int)vertex);
            GlStateManager.glDeleteShader((int)fragment);
        }
    }

    private static int compile(int type, String path) {
        int shader = GlStateManager.glCreateShader((int)type);
        try {
            GlStateManager.glShaderSource((int)shader, (String)SkyShader.load(path));
            GlStateManager.glCompileShader((int)shader);
            if (GlStateManager.glGetShaderi((int)shader, (int)35713) == 0) {
                throw new IllegalStateException("Failed to compile sky shader (" + path + "): " + GL20C.glGetShaderInfoLog((int)shader, (int)8192));
            }
            return shader;
        }
        catch (RuntimeException exception) {
            GlStateManager.glDeleteShader((int)shader);
            throw exception;
        }
    }

    private static String load(String path) {
        StringBuilder source = new StringBuilder();
        SkyShader.expand(path, new ArrayDeque<String>(), source);
        return source.toString();
    }

    private static void expand(String path, Deque<String> stack, StringBuilder result) {
        String text;
        if (path.startsWith("/") || path.contains("..") || path.contains(":")) {
            throw new IllegalArgumentException("Invalid sky shader path: " + path);
        }
        if (stack.size() >= 24 || stack.contains(path)) {
            throw new IllegalStateException("Recursive sky shader include: " + String.valueOf(stack) + " -> " + path);
        }
        stack.push(path);
        class_2960 identifier = class_2960.method_60655((String)"lalahack", (String)("shaders/" + path));
        try (InputStream stream = ((class_3298)class_310.method_1551().method_1478().method_14486(identifier).orElseThrow(() -> new IllegalStateException("Missing sky shader resource " + String.valueOf(identifier)))).method_14482();){
            text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not read sky shader '" + path + "'", exception);
        }
        if (text.startsWith("\ufeff")) {
            text = text.substring(1);
        }
        String directory = path.substring(0, path.lastIndexOf(47) + 1);
        int lineNumber = 0;
        for (String line : text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1)) {
            ++lineNumber;
            Matcher include = INCLUDE.matcher(line);
            if (include.matches()) {
                SkyShader.append(result, "#line 1\n");
                SkyShader.expand(directory + include.group(1), stack, result);
                SkyShader.append(result, "#line " + (lineNumber + 1) + "\n");
                continue;
            }
            SkyShader.append(result, line + "\n");
        }
        stack.pop();
    }

    private static void append(StringBuilder result, String text) {
        if ((long)result.length() + (long)text.length() > 0x400000L) {
            throw new IllegalStateException("Expanded sky shader source exceeds 4194304 characters");
        }
        result.append(text);
    }

    void bind() {
        GlStateManager._glUseProgram((int)this.id);
        BOUND = this;
    }

    void set(String name, boolean value) {
        this.set(name, value ? 1 : 0);
    }

    void set(String name, int value) {
        GlStateManager._glUniform1i((int)this.uniform(name), (int)value);
    }

    void set(String name, double value) {
        GL20C.glUniform1f((int)this.uniform(name), (float)((float)value));
    }

    void set(String name, double x, double y) {
        GL20C.glUniform2f((int)this.uniform(name), (float)((float)x), (float)((float)y));
    }

    void set(String name, double x, double y, double z) {
        GL20C.glUniform3f((int)this.uniform(name), (float)((float)x), (float)((float)y), (float)((float)z));
    }

    void set(String name, double x, double y, double z, double w) {
        GL20C.glUniform4f((int)this.uniform(name), (float)((float)x), (float)((float)y), (float)((float)z), (float)((float)w));
    }

    void set(String name, Matrix4f matrix) {
        matrix.get(MATRIX);
        GL20C.glUniformMatrix4fv((int)this.uniform(name), (boolean)false, (FloatBuffer)MATRIX);
    }

    private int uniform(String name) {
        return this.uniforms.computeIfAbsent(name, key -> GL20C.glGetUniformLocation((int)this.id, (CharSequence)key));
    }

    @Override
    public void close() {
        if (BOUND == this) {
            SkyGL.useProgram(0);
            BOUND = null;
        }
        GlStateManager.glDeleteProgram((int)this.id);
        this.uniforms.clear();
    }

    void destroy() {
        this.close();
    }
}

