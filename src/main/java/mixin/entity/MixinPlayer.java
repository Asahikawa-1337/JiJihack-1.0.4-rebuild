/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.player.ReachModule;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1657.class})
public class MixinPlayer {
    @Inject(method={"method_55754"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$reachBlockRange(CallbackInfoReturnable<Double> cir) {
        ReachModule module = ReachModule.getInstance();
        if ((Object)this instanceof class_746 && module != null && module.isEnabled()) {
            cir.setReturnValue(module.blockRange.getValue());
        }
    }

    @Inject(method={"method_55755"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$reachEntityRange(CallbackInfoReturnable<Double> cir) {
        ReachModule module = ReachModule.getInstance();
        if ((Object)this instanceof class_746 && module != null && module.isEnabled()) {
            cir.setReturnValue(module.entityRange.getValue());
        }
    }

    @Inject(method={"method_6091"}, at={@At(value="HEAD")})
    private void lalahack$syncTravelPre(class_243 travelVector, CallbackInfo ci) {
        MixinPlayer mixinPlayer = this;
        if ((Object)mixinPlayer instanceof class_746) {
            class_746 player = (class_746)(Object)mixinPlayer;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.pushMoveFixRotation(player);
            }
        }
    }

    @Inject(method={"method_6091"}, at={@At(value="TAIL")})
    private void lalahack$syncTravelPost(class_243 travelVector, CallbackInfo ci) {
        MixinPlayer mixinPlayer = this;
        if ((Object)mixinPlayer instanceof class_746) {
            class_746 player = (class_746)(Object)mixinPlayer;
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.popMoveFixRotation(player);
            }
        }
    }
}

