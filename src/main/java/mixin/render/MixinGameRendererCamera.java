/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  net.minecraft.class_757
 *  net.minecraft.class_9779
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.CameraModule;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_757.class})
public abstract class MixinGameRendererCamera {
    @Shadow
    private float field_4025;

    @Inject(method={"method_3196"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$cameraFov(class_4184 camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        CameraModule module = CameraModule.getInstance();
        if (module == null || !module.isFovOn()) {
            return;
        }
        cir.setReturnValue(Float.valueOf((changingFov ? module.fovValue : module.itemFov).getValue().floatValue()));
    }

    @Inject(method={"method_22973"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$cameraAspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        CameraModule module = CameraModule.getInstance();
        if (module == null || !module.isAspectRatioOn()) {
            return;
        }
        float far = Math.max(0.05f, this.field_4025 * 4.0f);
        Matrix4f projection = new Matrix4f().setPerspective((float)Math.toRadians(fov), module.ratio.getValue().floatValue(), 0.05f, far);
        cir.setReturnValue(projection);
    }

    @Inject(method={"method_3188"}, at={@At(value="TAIL")})
    private void lalahack$motionBlur(class_9779 deltaTracker, CallbackInfo ci) {
        CameraModule module = CameraModule.getInstance();
        if (module != null && module.isMotionBlurOn()) {
            module.renderMotionBlur();
        }
    }
}

