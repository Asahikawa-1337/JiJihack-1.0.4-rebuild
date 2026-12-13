/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_276
 *  net.minecraft.class_287
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_4588
 *  net.minecraft.class_9799
 *  net.minecraft.class_9801
 *  org.joml.Matrix4fStack
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import me.alpha432.oyvey.util.render.IrisHandShaderCompat;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4588;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import org.joml.Matrix4fStack;

public final class ChamsRenderQueue {
    private static final Batch[] BATCHES = new Batch[]{new Batch(false, true), new Batch(false, false), new Batch(true, true), new Batch(true, false)};
    private static boolean active;
    private static boolean failureLogged;
    private static boolean drawFailureLogged;

    private ChamsRenderQueue() {
    }

    private static boolean hasEnabledModule() {
        return ChamsModule.INSTANCE != null && ChamsModule.INSTANCE.isEnabled() || CrystalChamsModule.INSTANCE != null && CrystalChamsModule.INSTANCE.isEnabled();
    }

    public static void beginFrame() {
        block5: {
            ChamsRenderQueue.discard();
            active = false;
            if (!ChamsRenderQueue.hasEnabledModule()) {
                for (Batch batch : BATCHES) {
                    if (batch.storage != null) {
                        batch.storage.close();
                    }
                    batch.storage = null;
                }
                return;
            }
            try {
                active = IrisHandShaderCompat.isShaderPackActive();
            }
            catch (ReflectiveOperationException exception) {
                if (failureLogged) break block5;
                failureLogged = true;
                OyVey.LOGGER.warn("Could not detect Iris for Chams", (Throwable)exception);
            }
        }
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isShadowPass() {
        try {
            return IrisHandShaderCompat.isShadowPass();
        }
        catch (ReflectiveOperationException exception) {
            if (!failureLogged) {
                failureLogged = true;
                OyVey.LOGGER.warn("Could not inspect Iris shadow pass for Chams", (Throwable)exception);
            }
            return true;
        }
    }

    public static class_4588 buffer(boolean lines, boolean depth) {
        Batch batch = BATCHES[(lines ? 2 : 0) + (depth ? 0 : 1)];
        if (batch.storage == null) {
            batch.storage = new class_9799(65536);
        }
        if (batch.builder == null) {
            batch.builder = new class_287(batch.storage, lines ? VertexFormat.class_5596.field_27377 : VertexFormat.class_5596.field_27382, lines ? class_290.field_63455 : class_290.field_1576);
        }
        return batch.builder;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void renderAfterWorld() {
        if (!active) {
            return;
        }
        active = false;
        if (!ChamsRenderQueue.hasEnabledModule()) {
            ChamsRenderQueue.discard();
            return;
        }
        class_276 target = class_310.method_1551().method_1522();
        GpuTextureView oldColor = RenderSystem.outputColorTextureOverride;
        GpuTextureView oldDepth = RenderSystem.outputDepthTextureOverride;
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try {
            modelView.identity();
            RenderSystem.outputColorTextureOverride = target.method_71639();
            RenderSystem.outputDepthTextureOverride = target.method_71640();
            for (Batch batch : BATCHES) {
                if (batch.builder == null) continue;
                class_9801 mesh = batch.builder.method_60794();
                batch.builder = null;
                if (mesh == null) continue;
                (batch.lines ? Layers.lines(batch.depth) : Layers.quads(batch.depth)).method_60895(mesh);
            }
            drawFailureLogged = false;
        }
        catch (RuntimeException exception) {
            if (!drawFailureLogged) {
                drawFailureLogged = true;
                OyVey.LOGGER.error("Failed to draw Chams after Iris world rendering", (Throwable)exception);
            }
        }
        finally {
            RenderSystem.outputColorTextureOverride = oldColor;
            RenderSystem.outputDepthTextureOverride = oldDepth;
            modelView.popMatrix();
            ChamsRenderQueue.discard();
        }
    }

    private static void discard() {
        for (Batch batch : BATCHES) {
            batch.builder = null;
            if (batch.storage == null) continue;
            batch.storage.method_60809();
        }
    }

    private static final class Batch {
        private final boolean lines;
        private final boolean depth;
        private class_9799 storage;
        private class_287 builder;

        private Batch(boolean lines, boolean depth) {
            this.lines = lines;
            this.depth = depth;
        }
    }
}

