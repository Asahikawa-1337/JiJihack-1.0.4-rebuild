/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.CameraModule;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_4184.class})
public abstract class MixinCamera {
    @Inject(method={"method_19318"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$clipDistance(float maxDistance, CallbackInfoReturnable<Float> cir) {
        CameraModule module = CameraModule.getInstance();
        if (module != null && module.isCameraClipOn()) {
            cir.setReturnValue(Float.valueOf(module.clipDistance.getValue().floatValue()));
        }
    }

    @ModifyArgs(method={"method_19321"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19324(FFF)V", ordinal=0))
    private void lalahack$modifyMoveDistance(Args args) {
        CameraModule module = CameraModule.getInstance();
        if (module != null && module.isCameraClipOn()) {
            args.set(0, (Object)Float.valueOf(-module.clipDistance.getValue().floatValue()));
        }
    }

    @ModifyArgs(method={"method_19321"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19327(DDD)V"))
    private void lalahack$motionCameraPosition(Args args) {
        CameraModule module = CameraModule.getInstance();
        if (module == null || !module.isMotionCameraOn()) {
            return;
        }
        args.set(0, (Object)module.getMotionFakeX());
        args.set(1, (Object)module.getMotionFakeY());
        args.set(2, (Object)module.getMotionFakeZ());
    }
}

