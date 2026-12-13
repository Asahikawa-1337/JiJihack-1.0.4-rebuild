/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10799
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.class_10799;
import net.minecraft.class_290;
import net.minecraft.class_2960;

class Pipelines {
    static final RenderPipeline.Snippet GLOBAL_LINES_SNIPPET = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_60127, class_10799.field_60126}).withVertexShader(class_2960.method_60655((String)"lalahack", (String)"core/rendertype_lines_smooth")).withFragmentShader(class_2960.method_60655((String)"lalahack", (String)"core/rendertype_lines_smooth")).withVertexFormat(class_290.field_63455, VertexFormat.class_5596.field_27377).withBlend(BlendFunction.TRANSLUCENT).withCull(false).buildSnippet();
    static final RenderPipeline GLOBAL_QUADS_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56860}).withLocation("pipeline/global_fill_pipeline").withVertexFormat(class_290.field_1576, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withBlend(BlendFunction.TRANSLUCENT).withDepthWrite(false).withCull(false).build();
    static final RenderPipeline GLOBAL_LINES_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{GLOBAL_LINES_SNIPPET}).withLocation("pipeline/global_lines_pipeline").withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).build();
    static final RenderPipeline GLOBAL_QUADS_DEPTH_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56860}).withLocation("pipeline/global_fill_depth_pipeline").withVertexFormat(class_290.field_1576, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withBlend(BlendFunction.TRANSLUCENT).withDepthWrite(false).withCull(false).build();
    static final RenderPipeline GLOBAL_LINES_DEPTH_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{GLOBAL_LINES_SNIPPET}).withLocation("pipeline/global_lines_depth_pipeline").withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).build();
    static final RenderPipeline WORLD_FONT_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_60125}).withLocation("pipeline/world_font").withVertexShader(class_2960.method_60655((String)"lalahack", (String)"core/world_font")).withFragmentShader(class_2960.method_60655((String)"lalahack", (String)"core/world_font")).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).withSampler("Sampler0").withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).withCull(false).build();
    static final RenderPipeline SKY_TEXTURE_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_60125}).withLocation("pipeline/sky_texture").withVertexShader(class_2960.method_60655((String)"lalahack", (String)"core/sky_texture")).withFragmentShader(class_2960.method_60655((String)"lalahack", (String)"core/sky_texture")).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).withSampler("Sampler0").withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withBlend(BlendFunction.TRANSLUCENT).build();
    static final RenderPipeline SKY_SHADER_PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_60125, class_10799.field_60126}).withLocation("pipeline/sky_shader").withVertexShader(class_2960.method_60655((String)"lalahack", (String)"core/skybox")).withFragmentShader(class_2960.method_60655((String)"lalahack", (String)"core/skybox")).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withBlend(BlendFunction.TRANSLUCENT).build();

    Pipelines() {
    }
}

