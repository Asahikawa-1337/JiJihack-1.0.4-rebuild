/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1291
 *  net.minecraft.class_1309
 *  net.minecraft.class_4048
 *  net.minecraft.class_4050
 *  net.minecraft.class_6880
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.handler.PlayerHandler;
import net.minecraft.class_1291;
import net.minecraft.class_1309;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1309.class})
public class MixinLivingEntity {
    @Shadow
    private int field_6228;

    @Inject(method={"method_6059"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noEffect(class_6880<class_1291> effect, CallbackInfoReturnable<Boolean> cir) {
        Boolean result = PlayerHandler.handleHasEffect(this, effect);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method={"method_6003"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$elytraFlyNoAnimationTicks(CallbackInfoReturnable<Integer> cir) {
        Integer result = PlayerHandler.handleElytraFlyNoAnimationTicks(this);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method={"method_18377"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$elytraFlyNoAnimationDimensions(class_4050 pose, CallbackInfoReturnable<class_4048> cir) {
        class_4048 result = PlayerHandler.handleElytraFlyNoAnimationDimensions(this);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void lalahack$jumpDelayTick(CallbackInfo ci) {
        this.field_6228 = PlayerHandler.handleJumpDelayTick(this, this.field_6228);
    }

    @Inject(method={"method_6043"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$syncJumpPre(CallbackInfo ci) {
        if (PlayerHandler.handleSyncJumpPre(this)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_6043"}, at={@At(value="TAIL")})
    private void lalahack$syncJumpPost(CallbackInfo ci) {
        PlayerHandler.handleSyncJumpPost(this);
    }
}

