/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_239
 *  net.minecraft.class_241
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.handler.PlayerHandler;
import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_746.class})
public class MixinClientPlayerEntity {
    @Inject(method={"method_76762"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$ghostHandEntity(float partialTick, class_1297 cameraEntity, CallbackInfoReturnable<class_239> cir) {
        class_239 result = PlayerHandler.handleGhostHandRaycast((class_746)(Object)this, cameraEntity, partialTick);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method={"method_30673"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$cancelBlockPush(double x, double z, CallbackInfo ci) {
        if (PlayerHandler.handleBlockPush()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_75410"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$noSlowMultiplier(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(Float.valueOf(PlayerHandler.handleNoSlowMultiplier((class_746)(Object)this, ((Float)cir.getReturnValue()).floatValue())));
    }

    @Inject(method={"method_75409"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$noSlowFlag(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(PlayerHandler.handleNoSlowFlag((class_746)(Object)this, (Boolean)cir.getReturnValue()));
    }

    @ModifyVariable(method={"method_67270"}, at=@At(value="HEAD"), argsOnly=true)
    private class_241 lalahack$noSlowSneak(class_241 input) {
        return PlayerHandler.handleNoSlowSneak((class_746)(Object)this, input);
    }

    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void tickPreHook(CallbackInfo ci) {
        PlayerHandler.handleTickPre((class_746)(Object)this);
    }

    @Inject(method={"method_5773"}, at={@At(value="TAIL")})
    private void tickHook(CallbackInfo ci) {
        PlayerHandler.handleTickPost();
    }

    @Inject(method={"method_3136"}, at={@At(value="HEAD")})
    private void sendPositionPreHook(CallbackInfo ci) {
        PlayerHandler.handleSendPositionPre((class_746)(Object)this);
    }

    @Inject(method={"method_3136"}, at={@At(value="TAIL")})
    private void sendPositionPostHook(CallbackInfo ci) {
        PlayerHandler.handleSendPositionPost((class_746)(Object)this);
    }
}

