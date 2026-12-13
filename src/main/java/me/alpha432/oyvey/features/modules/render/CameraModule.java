/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  net.minecraft.class_10865
 *  net.minecraft.class_10868
 *  net.minecraft.class_3532
 *  org.lwjgl.opengl.GL11C
 */
package me.alpha432.oyvey.features.modules.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.strinova.Framebuffer;
import me.alpha432.oyvey.util.render.strinova.PostProcessRenderer;
import me.alpha432.oyvey.util.render.strinova.Shader;
import me.alpha432.oyvey.util.render.strinova.ShaderHelper;
import net.minecraft.class_10865;
import net.minecraft.class_10868;
import net.minecraft.class_3532;
import org.lwjgl.opengl.GL11C;

public class CameraModule
extends Module {
    private static CameraModule INSTANCE;
    public final Setting<Boolean> cameraClipEnabled = this.bool("CameraClip", true);
    public final Setting<Double> clipDistance = this.num("ClipDistance", Double.valueOf(4.0), Double.valueOf(1.0), Double.valueOf(20.0), 0.1);
    public final Setting<Boolean> aspectRatioEnabled = this.bool("AspectRatio", false);
    public final Setting<Double> ratio = this.num("Ratio", Double.valueOf(1.7100000000000002), Double.valueOf(0.1), Double.valueOf(5.0), 0.01);
    public final Setting<Boolean> fovEnabled = this.bool("Fov", true);
    public final Setting<Double> fovValue = this.num("FovValue", Double.valueOf(125.0), Double.valueOf(30.0), Double.valueOf(170.0), 1.0);
    public final Setting<Double> itemFov = this.num("ItemFov", Double.valueOf(70.0), Double.valueOf(30.0), Double.valueOf(170.0), 1.0);
    public final Setting<Boolean> motionCameraEnabled = this.bool("MotionCamera", false);
    public final Setting<Boolean> motionNoFirstPerson = this.bool("MotionNoFirstPerson", true);
    public final Setting<Double> motionFirstPersonSpeed = this.num("MotionFPSpeed", Double.valueOf(0.6), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Double> motionSpeed = this.num("MotionSpeed", Double.valueOf(0.3), Double.valueOf(0.0), Double.valueOf(1.0), 0.01);
    public final Setting<Boolean> motionBlurEnabled = this.bool("MotionBlur", true);
    public final Setting<Double> blurAmount = this.num("BlurAmount", Double.valueOf(60.0), Double.valueOf(0.0), Double.valueOf(99.0), 1.0);
    private double fakeX;
    private double fakeY;
    private double fakeZ;
    private double prevFakeX;
    private double prevFakeY;
    private double prevFakeZ;
    private Shader blurShader;
    private Shader passthroughShader;
    private Framebuffer previousFrame;
    private boolean blurInitialized;

    public CameraModule() {
        super("Camera", "Camera clip, FOV, motion camera and motion blur.", Module.Category.RENDER);
        this.cameraClipEnabled.setVisibility(value -> this.isEnabled());
        this.clipDistance.setVisibility(value -> this.cameraClipEnabled.getValue());
        this.aspectRatioEnabled.setVisibility(value -> this.isEnabled());
        this.ratio.setVisibility(value -> this.aspectRatioEnabled.getValue());
        this.fovEnabled.setVisibility(value -> this.isEnabled());
        this.fovValue.setVisibility(value -> this.fovEnabled.getValue());
        this.itemFov.setVisibility(value -> this.fovEnabled.getValue());
        this.motionCameraEnabled.setVisibility(value -> this.isEnabled());
        this.motionNoFirstPerson.setVisibility(value -> this.motionCameraEnabled.getValue());
        this.motionFirstPersonSpeed.setVisibility(value -> this.motionCameraEnabled.getValue());
        this.motionSpeed.setVisibility(value -> this.motionCameraEnabled.getValue());
        this.motionBlurEnabled.setVisibility(value -> this.isEnabled());
        this.blurAmount.setVisibility(value -> this.motionBlurEnabled.getValue());
        INSTANCE = this;
    }

    public static CameraModule getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEnable() {
        if (!CameraModule.nullCheck() && this.motionCameraEnabled.getValue().booleanValue()) {
            this.fakeX = CameraModule.mc.field_1724.method_23317();
            this.fakeY = CameraModule.mc.field_1724.method_23318() + (double)CameraModule.mc.field_1724.method_5751();
            this.fakeZ = CameraModule.mc.field_1724.method_23321();
            this.prevFakeX = this.fakeX;
            this.prevFakeY = this.fakeY;
            this.prevFakeZ = this.fakeZ;
        }
    }

    @Override
    public void onDisable() {
        this.disposeBlur();
    }

    @Override
    public void onTick() {
        if (CameraModule.nullCheck()) {
            if (this.blurInitialized) {
                this.disposeBlur();
            }
            return;
        }
        if (this.isMotionCameraOn()) {
            this.prevFakeX = this.fakeX;
            this.prevFakeY = this.fakeY;
            this.prevFakeZ = this.fakeZ;
            double speed = CameraModule.mc.field_1690.method_31044().method_31034() ? this.motionFirstPersonSpeed.getValue() : this.motionSpeed.getValue();
            this.fakeX = CameraModule.lerp(this.fakeX, CameraModule.mc.field_1724.method_23317(), speed);
            this.fakeY = CameraModule.lerp(this.fakeY, CameraModule.mc.field_1724.method_23318() + (double)CameraModule.mc.field_1724.method_5751(), speed);
            this.fakeZ = CameraModule.lerp(this.fakeZ, CameraModule.mc.field_1724.method_23321(), speed);
        }
        if (this.motionBlurEnabled.getValue().booleanValue()) {
            if (!this.blurInitialized) {
                this.initBlur();
            }
        } else if (this.blurInitialized) {
            this.disposeBlur();
        }
    }

    public void renderMotionBlur() {
        if (!this.isMotionBlurOn() || this.blurShader == null || this.passthroughShader == null || this.previousFrame == null) {
            return;
        }
        try {
            int winW = mc.method_22683().method_4489();
            int winH = mc.method_22683().method_4506();
            if (winW <= 0 || winH <= 0) {
                return;
            }
            if (this.previousFrame.width != winW || this.previousFrame.height != winH) {
                this.previousFrame.resize();
            }
            int mainTex = this.mainTexture();
            int mainFbo = this.mainFramebuffer();
            if (mainTex <= 0 || mainFbo <= 0) {
                return;
            }
            float blendFactor = (float)Math.min(this.blurAmount.getValue(), 99.0) / 100.0f;
            GlStateManager._glBindFramebuffer((int)36160, (int)mainFbo);
            GlStateManager._viewport((int)0, (int)0, (int)winW, (int)winH);
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            this.blurShader.bind();
            ShaderHelper.bindTexture(mainTex, 0);
            this.blurShader.set("uCurrent", 0);
            ShaderHelper.bindTexture(this.previousFrame.texture, 1);
            this.blurShader.set("uPrevious", 1);
            this.blurShader.set("uBlendFactor", blendFactor);
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
            GlStateManager._glUseProgram((int)0);
            this.previousFrame.bind();
            this.previousFrame.setViewport();
            GlStateManager._disableDepthTest();
            GlStateManager._disableBlend();
            this.passthroughShader.bind();
            ShaderHelper.bindTexture(mainTex, 0);
            this.passthroughShader.set("uTexture", 0);
            PostProcessRenderer.beginRender();
            PostProcessRenderer.render();
            PostProcessRenderer.endRender();
            GlStateManager._glUseProgram((int)0);
            GlStateManager._glBindFramebuffer((int)36160, (int)mainFbo);
            GlStateManager._viewport((int)0, (int)0, (int)winW, (int)winH);
            GlStateManager._enableBlend();
        }
        catch (Throwable ignored) {
            GlStateManager._glUseProgram((int)0);
        }
    }

    private void initBlur() {
        try {
            this.blurShader = new Shader("passthrough.vert", "motion_blur.frag");
            this.passthroughShader = new Shader("passthrough.vert", "passthrough.frag");
            this.previousFrame = new Framebuffer(1.0);
            this.blurInitialized = true;
        }
        catch (Throwable ignored) {
            this.disposeBlur();
        }
    }

    private void disposeBlur() {
        if (this.previousFrame != null) {
            this.previousFrame.close();
            this.previousFrame = null;
        }
        this.blurShader = null;
        this.passthroughShader = null;
        this.blurInitialized = false;
    }

    private int mainFramebuffer() {
        GpuTexture gpuTexture = mc.method_1522().method_30277();
        if (gpuTexture instanceof class_10868) {
            class_10868 texture = (class_10868)gpuTexture;
            if (RenderSystem.getDevice() instanceof class_10865 device) {
                return texture.method_68426(device.method_68401(), null);
            }
        }
        return 0;
    }

    private int mainTexture() {
        GpuTexture gpuTexture = mc.method_1522().method_30277();
        if (gpuTexture instanceof class_10868) {
            class_10868 texture = (class_10868)gpuTexture;
            int id = texture.method_68427();
            return GL11C.glIsTexture((int)id) ? id : 0;
        }
        return 0;
    }

    private static double lerp(double current, double target, double speed) {
        return current + (target - current) * class_3532.method_15350((double)speed, (double)0.0, (double)1.0);
    }

    public boolean isCameraClipOn() {
        return this.isEnabled() && this.cameraClipEnabled.getValue() != false;
    }

    public boolean isAspectRatioOn() {
        return this.isEnabled() && this.aspectRatioEnabled.getValue() != false;
    }

    public boolean isFovOn() {
        return this.isEnabled() && this.fovEnabled.getValue() != false;
    }

    public boolean isMotionCameraOn() {
        return this.isEnabled() && this.motionCameraEnabled.getValue() != false && (this.motionNoFirstPerson.getValue() == false || !CameraModule.mc.field_1690.method_31044().method_31034());
    }

    public boolean isMotionBlurOn() {
        return this.isEnabled() && this.motionBlurEnabled.getValue() != false && this.blurInitialized;
    }

    public double getMotionFakeX() {
        return class_3532.method_16439((float)mc.method_61966().method_60637(true), (float)((float)this.prevFakeX), (float)((float)this.fakeX));
    }

    public double getMotionFakeY() {
        return class_3532.method_16439((float)mc.method_61966().method_60637(true), (float)((float)this.prevFakeY), (float)((float)this.fakeY));
    }

    public double getMotionFakeZ() {
        return class_3532.method_16439((float)mc.method_61966().method_60637(true), (float)((float)this.prevFakeZ), (float)((float)this.fakeZ));
    }
}

