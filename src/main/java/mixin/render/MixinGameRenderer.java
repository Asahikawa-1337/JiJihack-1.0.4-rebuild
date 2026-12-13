/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_4587
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.util.render.ChamsRenderQueue;
import me.alpha432.oyvey.util.render.NametagTextQueue;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_757.class})
public class MixinGameRenderer {
    @Inject(method={"method_3188"}, at={@At(value="HEAD")})
    private void lalahack$prepareHandMask(CallbackInfo ci) {
        ChamsRenderQueue.beginFrame();
        NametagTextQueue.beginFrame();
        if (OyVey.shaderManager != null) {
            OyVey.shaderManager.beginHandFrame();
        }
    }

    @Inject(method={"method_3188"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_761;method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V", shift=At.Shift.AFTER)})
    private void lalahack$renderChamsAfterWorld(CallbackInfo ci) {
        ChamsRenderQueue.renderAfterWorld();
        NametagTextQueue.renderAfterWorld();
    }

    @Inject(method={"method_3198"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noHurtCam(class_4587 pose, float partialTick, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.hurtCam)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_3189"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noTotem(class_1799 stack, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.totem)) {
            ci.cancel();
        }
    }
}

