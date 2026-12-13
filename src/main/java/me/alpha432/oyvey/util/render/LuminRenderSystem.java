/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_10366
 *  net.minecraft.class_11278
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_10366;
import net.minecraft.class_11278;

public final class LuminRenderSystem {
    private static final class_11278 MINECRAFT_GUI_PROJECTION = new class_11278("oyvey-font-batch", -1000.0f, 1000.0f, true);
    private static long renderFrameId;

    private LuminRenderSystem() {
    }

    public static void beginRenderFrame() {
        ++renderFrameId;
    }

    public static long getRenderFrameId() {
        return renderFrameId;
    }

    public static void applyMinecraftGuiProjection() {
        float width = Util.mc.method_22683().method_4486();
        float height = Util.mc.method_22683().method_4502();
        GpuBufferSlice projection = MINECRAFT_GUI_PROJECTION.method_71092(width, height);
        RenderSystem.setProjectionMatrix((GpuBufferSlice)projection, (class_10366)class_10366.field_54954);
    }

    public static GpuTextureView resolveColorView() {
        return Util.mc.method_1522().method_71639();
    }

    public static GpuTextureView resolveDepthView() {
        return Util.mc.method_1522().method_71640();
    }
}

