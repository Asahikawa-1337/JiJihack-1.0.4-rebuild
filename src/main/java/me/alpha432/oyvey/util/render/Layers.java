/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  net.minecraft.class_12247
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.util.render.Pipelines;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

public class Layers {
    private static final class_1921 GLOBAL_QUADS = class_1921.method_75940((String)"global_fill", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.GLOBAL_QUADS_PIPELINE).method_75938());
    private static final class_1921 GLOBAL_QUADS_DEPTH = class_1921.method_75940((String)"global_fill_depth", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.GLOBAL_QUADS_DEPTH_PIPELINE).method_75938());
    private static final class_1921 GLOBAL_LINES = class_1921.method_75940((String)"global_lines", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.GLOBAL_LINES_PIPELINE).method_75938());
    private static final class_1921 GLOBAL_LINES_DEPTH = class_1921.method_75940((String)"global_lines_depth", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.GLOBAL_LINES_DEPTH_PIPELINE).method_75938());
    private static final class_1921 SKY_TEXTURE = class_1921.method_75940((String)"sky_texture", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.SKY_TEXTURE_PIPELINE).method_75934("Sampler0", class_2960.method_60655((String)"lalahack", (String)"textures/shader.png")).method_75938());
    private static final class_1921 SKY_SHADER = class_1921.method_75940((String)"sky_shader", (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.SKY_SHADER_PIPELINE).method_75938());
    private static final Map<class_2960, class_1921> WORLD_FONT_TYPES = new ConcurrentHashMap<class_2960, class_1921>();
    private static final Map<class_2960, class_1921> PARTICLE_TYPES = new ConcurrentHashMap<class_2960, class_1921>();

    public static class_1921 quads() {
        return GLOBAL_QUADS;
    }

    public static class_1921 lines() {
        return GLOBAL_LINES;
    }

    public static class_1921 quads(boolean depth) {
        return depth ? GLOBAL_QUADS_DEPTH : GLOBAL_QUADS;
    }

    public static class_1921 lines(boolean depth) {
        return depth ? GLOBAL_LINES_DEPTH : GLOBAL_LINES;
    }

    public static class_1921 skyTexture() {
        return SKY_TEXTURE;
    }

    public static class_1921 skyShader() {
        return SKY_SHADER;
    }

    public static class_1921 worldFont(class_2960 texture) {
        return WORLD_FONT_TYPES.computeIfAbsent(texture, atlas -> class_1921.method_75940((String)("world_font_" + atlas.method_12836() + "_" + atlas.method_12832().replace('/', '_')), (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.WORLD_FONT_PIPELINE).method_75934("Sampler0", atlas).method_75938()));
    }

    public static class_1921 particle(class_2960 texture) {
        return PARTICLE_TYPES.computeIfAbsent(texture, atlas -> class_1921.method_75940((String)("particle_" + atlas.method_12836() + "_" + atlas.method_12832().replace('/', '_')), (class_12247)class_12247.method_75927((RenderPipeline)Pipelines.WORLD_FONT_PIPELINE).method_75934("Sampler0", atlas).method_75938()));
    }
}

