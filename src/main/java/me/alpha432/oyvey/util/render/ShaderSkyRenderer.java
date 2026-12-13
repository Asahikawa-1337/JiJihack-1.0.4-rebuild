/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL30C
 */
package me.alpha432.oyvey.util.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.util.render.Layers;
import me.alpha432.oyvey.util.render.sky.BlackHoleSkyRenderer;
import me.alpha432.oyvey.util.render.sky.IrisSkyRenderer;
import me.alpha432.oyvey.util.render.sky.PeakSkyRenderer;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL30C;

public final class ShaderSkyRenderer {
    private static final BlackHoleSkyRenderer BLACK_HOLE_2 = new BlackHoleSkyRenderer();
    private static final IrisSkyRenderer IRIS = new IrisSkyRenderer();
    private static final PeakSkyRenderer PEAK = new PeakSkyRenderer();
    private static final Matrix4f CURRENT_PROJECTION = new Matrix4f();
    private static final Matrix4f CURRENT_VIEW = new Matrix4f();
    private static Object BLACK_HOLE_LEVEL;
    private static long lastNanoTime;
    private static float accumulatedTime;

    private ShaderSkyRenderer() {
    }

    public static void renderShaderCube(AmbienceModule module) {
        ShaderSkyRenderer.render(module, true);
    }

    public static boolean isIrisActive() {
        return IRIS.isActive();
    }

    public static boolean render(AmbienceModule module, boolean shader) {
        if (IRIS.isActive()) {
            return IRIS.renderCube(CURRENT_VIEW, () -> ShaderSkyRenderer.renderCube(module, shader));
        }
        IRIS.close();
        ShaderSkyRenderer.renderCube(module, shader);
        return true;
    }

    public static boolean renderNew(AmbienceModule module, Runnable vanillaSky) {
        PEAK.prepare(module, class_310.method_1551().field_1687);
        if (!PEAK.available()) {
            return false;
        }
        try {
            Runnable draw = () -> {
                try {
                    PEAK.render(module, CURRENT_VIEW, CURRENT_PROJECTION, vanillaSky);
                }
                catch (RuntimeException error) {
                    PEAK.report(error);
                    throw error;
                }
            };
            if (IRIS.isActive()) {
                return IRIS.renderCube(CURRENT_VIEW, draw);
            }
            IRIS.close();
            draw.run();
            return true;
        }
        catch (RuntimeException error) {
            PEAK.report(error);
            return false;
        }
    }

    public static void cleanupNew() {
        if (RenderSystem.isOnRenderThread()) {
            PEAK.close();
        }
    }

    public static void cleanup() {
        if (RenderSystem.isOnRenderThread()) {
            BLACK_HOLE_2.close();
            PEAK.close();
            IRIS.close();
            BLACK_HOLE_LEVEL = null;
        }
    }

    public static void setProjection(Matrix4f projection) {
        if (projection != null) {
            CURRENT_PROJECTION.set((Matrix4fc)projection);
        }
    }

    public static void setViewProjection(Matrix4f view, Matrix4f projection) {
        PEAK.prepare(AmbienceModule.INSTANCE, class_310.method_1551().field_1687);
        if (view != null) {
            CURRENT_VIEW.set((Matrix4fc)view);
        }
        if (projection != null) {
            CURRENT_PROJECTION.set((Matrix4fc)projection);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean renderBlackHole2(AmbienceModule module, Matrix4f view, Matrix4f projection) {
        class_10868 texture;
        class_10868 depthTextureObject;
        if (module == null || module.shaderSpeed == null || module.blackHole2Budget == null) {
            return false;
        }
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1687 != BLACK_HOLE_LEVEL) {
            BLACK_HOLE_2.resetHistory();
            BLACK_HOLE_LEVEL = minecraft.field_1687;
        }
        if (minecraft.method_1522() == null || minecraft.field_1687 == null) {
            return false;
        }
        GpuTexture gpuTexture = minecraft.method_1522().method_30277();
        if (!(gpuTexture instanceof class_10868)) {
            return false;
        }
        class_10868 colorTexture = (class_10868)gpuTexture;
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (!(gpuDevice instanceof class_10865)) {
            return false;
        }
        class_10865 device = (class_10865)gpuDevice;
        GpuTexture gpuTexture2 = minecraft.method_1522().method_30278();
        class_10868 class_108682 = depthTextureObject = gpuTexture2 instanceof class_10868 ? (texture = (class_10868)gpuTexture2) : null;
        if (IRIS.isActive()) {
            return IRIS.renderBlackHole(BLACK_HOLE_2, minecraft.method_1522().field_1482, minecraft.method_1522().field_1481, depthTextureObject == null ? 0 : depthTextureObject.method_68427(), new Matrix4f((Matrix4fc)(view == null ? CURRENT_VIEW : view)).setTranslation(0.0f, 0.0f, 0.0f), new Matrix4f((Matrix4fc)(projection == null ? CURRENT_PROJECTION : projection)), module.shaderSpeed.getValue().floatValue(), module.blackHole2Budget.getValue().floatValue());
        }
        int destinationFramebuffer = colorTexture.method_68426(device.method_68401(), (GpuTexture)depthTextureObject);
        if (destinationFramebuffer <= 0) {
            return false;
        }
        int depthTexture = depthTextureObject == null ? 0 : depthTextureObject.method_68427();
        int previousDraw = GL11C.glGetInteger((int)36006);
        int previousRead = GL11C.glGetInteger((int)36010);
        try {
            GlStateManager._glBindFramebuffer((int)36160, (int)destinationFramebuffer);
            if (GL30C.glCheckFramebufferStatus((int)36160) != 36053) {
                boolean bl = false;
                return bl;
            }
            boolean bl = BLACK_HOLE_2.render(minecraft.method_1522().field_1482, minecraft.method_1522().field_1481, depthTexture, new Matrix4f((Matrix4fc)(view == null ? CURRENT_VIEW : view)).setTranslation(0.0f, 0.0f, 0.0f), new Matrix4f((Matrix4fc)(projection == null ? CURRENT_PROJECTION : projection)), module.shaderSpeed.getValue().floatValue(), module.blackHole2Budget.getValue().floatValue(), true);
            return bl;
        }
        finally {
            GlStateManager._glBindFramebuffer((int)36009, (int)previousDraw);
            GlStateManager._glBindFramebuffer((int)36008, (int)previousRead);
        }
    }

    private static void renderCube(AmbienceModule module, boolean shader) {
        int base = module.skyColor.getValue().getRGB();
        class_310 minecraft = class_310.method_1551();
        float time = minecraft.field_1687 == null ? 0.0f : (float)((double)minecraft.field_1687.method_75260() * 0.02);
        long now = System.nanoTime();
        float dt = (float)(now - lastNanoTime) / 1.0E9f;
        lastNanoTime = now;
        if (dt > 0.1f) {
            dt = 0.1f;
        }
        if (dt < 0.0f) {
            dt = 0.0f;
        }
        float speed = module.shaderSpeed != null && module.shaderSpeed.getValue() != null ? module.shaderSpeed.getValue().floatValue() : 1.0f;
        float renderTime = accumulatedTime += dt * speed;
        AmbienceModule.ShaderStyle style = module.shaderStyle != null ? module.shaderStyle.getValue() : null;
        float modeIndex = style != null ? (float)style.ordinal() : 0.0f;
        boolean texture = !shader;
        boolean procedural = shader;
        if (style == AmbienceModule.ShaderStyle.BLACKHOLE2) {
            modeIndex = AmbienceModule.ShaderStyle.BLACKHOLE.ordinal();
        }
        class_4587 stack = new class_4587();
        class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, procedural ? class_290.field_1575 : (texture ? class_290.field_1575 : class_290.field_1576));
        for (int face = 0; face < 6; ++face) {
            stack.method_22903();
            switch (face) {
                case 1: {
                    stack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(90.0f));
                    break;
                }
                case 2: {
                    stack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(-90.0f));
                    stack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(180.0f));
                    break;
                }
                case 3: {
                    stack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(180.0f));
                    break;
                }
                case 4: {
                    stack.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(90.0f));
                    stack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-90.0f));
                    break;
                }
                case 5: {
                    stack.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(-90.0f));
                    stack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(90.0f));
                }
            }
            Matrix4f pose = stack.method_23760().method_23761();
            int color = ShaderSkyRenderer.faceColor(base, face, time, shader);
            if (procedural) {
                ShaderSkyRenderer.textureVertex(buffer, pose, -100.0f, -100.0f, -100.0f, renderTime, modeIndex, -1);
                ShaderSkyRenderer.textureVertex(buffer, pose, -100.0f, -100.0f, 100.0f, renderTime, modeIndex, -1);
                ShaderSkyRenderer.textureVertex(buffer, pose, 100.0f, -100.0f, 100.0f, renderTime, modeIndex, -1);
                ShaderSkyRenderer.textureVertex(buffer, pose, 100.0f, -100.0f, -100.0f, renderTime, modeIndex, -1);
            } else if (texture) {
                ShaderSkyRenderer.textureVertex(buffer, pose, -100.0f, -100.0f, -100.0f, 0.0f, 0.0f, color);
                ShaderSkyRenderer.textureVertex(buffer, pose, -100.0f, -100.0f, 100.0f, 0.0f, 1.0f, color);
                ShaderSkyRenderer.textureVertex(buffer, pose, 100.0f, -100.0f, 100.0f, 1.0f, 1.0f, color);
                ShaderSkyRenderer.textureVertex(buffer, pose, 100.0f, -100.0f, -100.0f, 1.0f, 0.0f, color);
            } else {
                ShaderSkyRenderer.vertex(buffer, pose, -100.0f, -100.0f, -100.0f, color);
                ShaderSkyRenderer.vertex(buffer, pose, -100.0f, -100.0f, 100.0f, color);
                ShaderSkyRenderer.vertex(buffer, pose, 100.0f, -100.0f, 100.0f, color);
                ShaderSkyRenderer.vertex(buffer, pose, 100.0f, -100.0f, -100.0f, color);
            }
            stack.method_22909();
        }
        (procedural ? Layers.skyShader() : (texture ? Layers.skyTexture() : Layers.quads())).method_60895(buffer.method_60800());
    }

    private static void vertex(class_287 buffer, Matrix4f pose, float x, float y, float z, int color) {
        buffer.method_22918((Matrix4fc)pose, x, y, z).method_39415(color);
    }

    private static void textureVertex(class_287 buffer, Matrix4f pose, float x, float y, float z, float u, float v, int color) {
        buffer.method_22918((Matrix4fc)pose, x, y, z).method_22913(u, v).method_39415(color);
    }

    private static int faceColor(int argb, int face, float time, boolean shader) {
        float factor = shader ? 0.72f + 0.28f * (float)Math.sin(time + (float)face * 0.9f) : 0.78f + 0.07f * (float)(face % 3);
        int r = ShaderSkyRenderer.clamp((float)(argb >> 16 & 0xFF) * factor);
        int g = ShaderSkyRenderer.clamp((float)(argb >> 8 & 0xFF) * (shader ? factor * 0.9f + 0.1f : factor));
        int b = ShaderSkyRenderer.clamp((float)(argb & 0xFF) * (shader ? 1.05f : 1.0f));
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static int clamp(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    static {
        lastNanoTime = System.nanoTime();
        accumulatedTime = 0.0f;
    }
}

