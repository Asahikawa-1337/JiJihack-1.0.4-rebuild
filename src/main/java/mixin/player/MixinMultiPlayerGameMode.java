/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_636
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.player;

import me.alpha432.oyvey.features.modules.player.MineTweakModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_636.class})
public class MixinMultiPlayerGameMode {
    @Shadow
    private class_1799 field_3718;

    @Inject(method={"method_2910"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$speedMineStartDestroyBlock(class_2338 pos, class_2350 direction, CallbackInfoReturnable<Boolean> cir) {
        if (SpeedMineModule.handleManualAttack(pos, direction)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method={"method_2925"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noMineAbort(CallbackInfo ci) {
        if (MineTweakModule.preventsAbort()) {
            ci.cancel();
        }
    }

    @ModifyVariable(method={"method_2922"}, at=@At(value="STORE"), ordinal=0)
    private class_1799 lalahack$noMineReset(class_1799 currentStack) {
        return MineTweakModule.preventsReset() ? this.field_3718 : currentStack;
    }

    @ModifyConstant(method={"method_2902"}, constant={@Constant(intValue=5)})
    private int lalahack$noMineDelay(int vanillaDelay) {
        return MineTweakModule.preventsDelay() ? 0 : vanillaDelay;
    }
}

