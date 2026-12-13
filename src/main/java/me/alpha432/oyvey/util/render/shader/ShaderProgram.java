/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  org.lwjgl.opengl.GL20C
 */
package me.alpha432.oyvey.util.render.shader;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import me.alpha432.oyvey.util.render.shader.EntityShaderSource;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import org.lwjgl.opengl.GL20C;

public final class ShaderProgram
implements AutoCloseable {
    private static final String FULL_SCREEN_VERTEX = "#version 150\n\nin vec2 pos;\nout vec2 texCoord;\nout vec2 oneTexel;\nuniform vec2 InSize;\n\nvoid main() {\n    gl_Position = vec4(pos, 0.0, 1.0);\n    texCoord = (pos + 1.0) * 0.5;\n    oneTexel = 1.0 / max(InSize, vec2(1.0));\n}\n";
    private final int id;
    private final Map<String, Integer> uniforms = new HashMap<String, Integer>();

    public ShaderProgram(String fragmentPath) {
        int vertex = GlStateManager.glCreateShader((int)35633);
        int fragment = GlStateManager.glCreateShader((int)35632);
        int program = 0;
        try {
            GlStateManager.glShaderSource((int)vertex, (String)FULL_SCREEN_VERTEX);
            ShaderProgram.compile(vertex, "full-screen vertex shader");
            GlStateManager.glShaderSource((int)fragment, (String)ShaderProgram.read(fragmentPath));
            ShaderProgram.compile(fragment, fragmentPath);
            program = GlStateManager.glCreateProgram();
            GlStateManager.glAttachShader((int)program, (int)vertex);
            GlStateManager.glAttachShader((int)program, (int)fragment);
            GL20C.glBindAttribLocation((int)program, (int)0, (CharSequence)"pos");
            GlStateManager.glLinkProgram((int)program);
            if (GlStateManager.glGetProgrami((int)program, (int)35714) == 0) {
                throw new IllegalStateException(GlStateManager.glGetProgramInfoLog((int)program, (int)8192));
            }
            this.id = program;
        }
        catch (RuntimeException exception) {
            if (program != 0) {
                GlStateManager.glDeleteProgram((int)program);
            }
            throw new IllegalStateException("Failed to create Earthhack shader program " + fragmentPath, exception);
        }
        finally {
            GlStateManager.glDeleteShader((int)vertex);
            GlStateManager.glDeleteShader((int)fragment);
        }
    }

    public void bind() {
        GlStateManager._glUseProgram((int)this.id);
    }

    public int id() {
        return this.id;
    }

    public void set(String name, int value) {
        int location = this.uniform(name);
        if (location >= 0) {
            GlStateManager._glUniform1i((int)location, (int)value);
        }
    }

    public void set(String name, float value) {
        int location = this.uniform(name);
        if (location >= 0) {
            GL20C.glUniform1f((int)location, (float)value);
        }
    }

    public void set(String name, float x, float y) {
        int location = this.uniform(name);
        if (location >= 0) {
            GL20C.glUniform2f((int)location, (float)x, (float)y);
        }
    }

    public void set(String name, float x, float y, float z) {
        int location = this.uniform(name);
        if (location >= 0) {
            GL20C.glUniform3f((int)location, (float)x, (float)y, (float)z);
        }
    }

    public void set(String name, float x, float y, float z, float w) {
        int location = this.uniform(name);
        if (location >= 0) {
            GL20C.glUniform4f((int)location, (float)x, (float)y, (float)z, (float)w);
        }
    }

    @Override
    public void close() {
        GlStateManager.glDeleteProgram((int)this.id);
        this.uniforms.clear();
    }

    private int uniform(String name) {
        return this.uniforms.computeIfAbsent(name, key -> GlStateManager._glGetUniformLocation((int)this.id, (CharSequence)key));
    }

    private static void compile(int shader, String name) {
        GlStateManager.glCompileShader((int)shader);
        if (GlStateManager.glGetShaderi((int)shader, (int)35713) == 0) {
            throw new IllegalStateException(name + ": " + GlStateManager.glGetShaderInfoLog((int)shader, (int)8192));
        }
    }

    private static String read(String path) {
        class_2960 identifier = class_2960.method_60655("lalahack", "shaders/earthhack/" + path);
        try (InputStream stream = class_310.method_1551().method_1478().method_14486(identifier)
                .orElseThrow(() -> new IllegalStateException("Missing shader resource " + identifier)).method_14482()) {
            String source = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            source = source.startsWith("\ufeff") ? source.substring(1) : source;
            source = EntityShaderSource.optimizeOutlineSampling(path, source);
            return !"glow.fsh".equals(path) && source.contains("uniform int quality;")
                    ? EntityShaderSource.skipEmptyTiles(source) : source;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read shader resource " + identifier, exception);
        }
    }
}
