/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.features.modules.render.ViewModelModule;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1309.class})
public abstract class MixinLivingEntityViewModel {
    @Inject(method={"method_6028"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$swingDuration(CallbackInfoReturnable<Integer> cir) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module != null && module.isEnabled() && module.slowAnimation.getValue().booleanValue()) {
            cir.setReturnValue(module.slowAnimationVal.getValue());
        }
    }
}

