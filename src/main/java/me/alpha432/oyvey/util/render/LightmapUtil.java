/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_10799
 *  net.minecraft.class_11285
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.class_10799;
import net.minecraft.class_11285;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class LightmapUtil {
    private static class_11285 lightmapUbo;
    private static GpuTextureView lightmapTextureView;

    private LightmapUtil() {
    }

    public static void setLightmap(class_11285 ubo, GpuTextureView textureView) {
        lightmapUbo = ubo;
        lightmapTextureView = textureView;
    }

    public static boolean isAvailable() {
        return lightmapUbo != null && lightmapTextureView != null;
    }

    public static void writeFullbright(Color color) {
        if (!LightmapUtil.isAvailable()) {
            return;
        }
        class_11285 ubo = lightmapUbo;
        GpuTextureView textureView = lightmapTextureView;
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView view = encoder.mapBuffer(ubo.method_71119(), false, true);){
            Std140Builder builder = Std140Builder.intoBuffer((ByteBuffer)view.data());
            builder.putFloat(1.0f);
            builder.putFloat(0.0f);
            builder.putFloat(0.0f);
            builder.putFloat(0.0f);
            builder.putFloat(0.0f);
            builder.putFloat(0.0f);
            builder.putFloat(1.0f);
            builder.putVec3((Vector3fc)new Vector3f(0.0f, 0.0f, 0.0f));
            builder.putVec3((Vector3fc)new Vector3f((float)color.getRed() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getBlue() / 255.0f));
        }
        try (RenderPass pass = encoder.createRenderPass(() -> "oyvey_fullbright_lightmap", textureView, OptionalInt.empty());){
            pass.setPipeline(class_10799.field_56844);
            RenderSystem.bindDefaultUniforms((RenderPass)pass);
            pass.setUniform("LightmapInfo", ubo.method_71119());
            pass.draw(0, 3);
        }
        ubo.method_71121();
    }
}

