/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_11659
 *  net.minecraft.class_11661
 *  net.minecraft.class_11682
 *  net.minecraft.class_11691
 *  net.minecraft.class_11788
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_9799
 *  org.joml.Matrix4fStack
 *  org.joml.Matrix4fc
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.NametagsModule;
import me.alpha432.oyvey.util.render.IrisHandShaderCompat;
import net.minecraft.class_11659;
import net.minecraft.class_11661;
import net.minecraft.class_11682;
import net.minecraft.class_11691;
import net.minecraft.class_11788;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_9799;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;

public final class NametagTextQueue {
    private static final class_11661 SUBMITS = new class_11661();
    private static final class_11691 TEXT = new class_11691();
    private static final class_11682 CUSTOM = new class_11682();
    private static class_9799 storage;
    private static class_4597.class_4598 buffers;
    private static boolean active;
    private static boolean failureLogged;

    private NametagTextQueue() {
    }

    private static boolean enabled() {
        return NametagsModule.INSTANCE != null && NametagsModule.INSTANCE.isEnabled();
    }

    public static void beginFrame() {
        SUBMITS.method_72953();
        SUBMITS.method_72954();
        active = false;
        if (!NametagTextQueue.enabled()) {
            NametagTextQueue.releaseBuffers();
            return;
        }
        try {
            active = IrisHandShaderCompat.isShaderPackActive();
        }
        catch (ReflectiveOperationException exception) {
            NametagTextQueue.report(exception);
        }
        if (!active) {
            NametagTextQueue.releaseBuffers();
        }
    }

    public static boolean skipShadowPass() {
        if (!active) {
            return false;
        }
        try {
            return IrisHandShaderCompat.isShadowPass();
        }
        catch (ReflectiveOperationException exception) {
            NametagTextQueue.report(exception);
            return true;
        }
    }

    public static class_11659 collector(class_11659 original) {
        return active ? SUBMITS : original;
    }

    public static class_4587 pose(class_4587 original) {
        if (!active) {
            return original;
        }
        class_4587 copy = new class_4587();
        copy.method_34425((Matrix4fc)RenderSystem.getModelViewStack());
        copy.method_34425((Matrix4fc)original.method_23760().method_23761());
        return copy;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void renderAfterWorld() {
        if (!active) {
            return;
        }
        active = false;
        if (!NametagTextQueue.enabled()) {
            SUBMITS.method_72953();
            return;
        }
        class_276 target = class_310.method_1551().method_1522();
        GpuTextureView oldColor = RenderSystem.outputColorTextureOverride;
        GpuTextureView oldDepth = RenderSystem.outputDepthTextureOverride;
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try (IrisHandShaderCompat.Scope ignored = IrisHandShaderCompat.pauseShaderOverrides();){
            modelView.identity();
            RenderSystem.outputColorTextureOverride = target.method_71639();
            RenderSystem.outputDepthTextureOverride = target.method_71640();
            if (buffers == null) {
                storage = new class_9799(65536);
                buffers = class_4597.method_22991((class_9799)storage);
            }
            for (class_11788 submits : SUBMITS.method_73532().values()) {
                TEXT.method_73017(submits, buffers);
                CUSTOM.method_72999(submits, buffers);
            }
            buffers.method_22993();
            failureLogged = false;
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            NametagTextQueue.report(exception);
            NametagTextQueue.releaseBuffers();
        }
        finally {
            RenderSystem.outputColorTextureOverride = oldColor;
            RenderSystem.outputDepthTextureOverride = oldDepth;
            modelView.popMatrix();
            SUBMITS.method_72953();
        }
    }

    private static void releaseBuffers() {
        buffers = null;
        if (storage != null) {
            storage.close();
        }
        storage = null;
    }

    private static void report(Exception exception) {
        if (!failureLogged) {
            failureLogged = true;
            OyVey.LOGGER.error("Could not render Nametags text after Iris", (Throwable)exception);
        }
    }
}

