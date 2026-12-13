/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10014
 *  net.minecraft.class_892
 *  net.minecraft.class_9946
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import net.minecraft.class_10014;
import net.minecraft.class_892;
import net.minecraft.class_9946;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_9946.class})
public class MixinEndCrystalModel {
    @Unique
    private class_10014 lalahack$current;

    @Redirect(method={"method_62083(Lnet/minecraft/class_10014;)V"}, at=@At(value="FIELD", opcode=180, target="Lnet/minecraft/class_10014;field_53328:F", ordinal=0))
    private float lalahack$spinAge(class_10014 state) {
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        class_10014 class_100142 = this.lalahack$current = module != null && module.isEnabled() && module.isCrystalState(state) ? state : null;
        if (this.lalahack$current != null && module.spin.getValue().booleanValue()) {
            return state.field_53328 * module.spinSpeed.getValue().floatValue();
        }
        return state.field_53328;
    }

    @Redirect(method={"method_62083(Lnet/minecraft/class_10014;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_892;method_23155(F)F"))
    private float lalahack$bobY(float age) {
        float y = class_892.method_23155((float)age);
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        if (this.lalahack$current != null && module.bob.getValue().booleanValue()) {
            return (y + 1.0f) * module.bobHeight.getValue().floatValue() - 1.0f;
        }
        return y;
    }

    @Inject(method={"method_62083(Lnet/minecraft/class_10014;)V"}, at={@At(value="TAIL")})
    private void lalahack$applyCrystalScales(class_10014 state, CallbackInfo ci) {
        float cScale;
        float iScale;
        float oScale;
        float bScale;
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        if (module == null || !module.isEnabled() || !module.isCrystalState(state)) {
            return;
        }
        class_9946 model = (class_9946)(Object)this;
        boolean showBase = module.renderBase.getValue() != false && state.field_53311;
        model.field_52899.field_37938 = bScale = showBase ? Math.max(0.01f, module.baseScale.getValue().floatValue()) : 1.0E-5f;
        model.field_52899.field_37939 = bScale;
        model.field_52899.field_37940 = bScale;
        boolean showOuter = module.renderOuter.getValue();
        model.field_52900.field_37938 = oScale = showOuter ? Math.max(0.01f, module.outerScale.getValue().floatValue()) : 1.0E-5f;
        model.field_52900.field_37939 = oScale;
        model.field_52900.field_37940 = oScale;
        boolean showInner = module.renderInner.getValue();
        float targetInner = showInner ? Math.max(0.01f, module.innerScale.getValue().floatValue()) : 1.0E-5f;
        model.field_52901.field_37938 = iScale = targetInner / oScale * 0.875f;
        model.field_52901.field_37939 = iScale;
        model.field_52901.field_37940 = iScale;
        boolean showCore = module.renderCore.getValue();
        float targetCore = showCore ? Math.max(0.01f, module.coreScale.getValue().floatValue()) : 1.0E-5f;
        model.field_52902.field_37938 = cScale = targetCore / targetInner * 0.765625f;
        model.field_52902.field_37939 = cScale;
        model.field_52902.field_37940 = cScale;
        if (module.baseHeight.getValue().booleanValue()) {
            model.field_52900.field_3656 += module.baseHeightOffset.getValue().floatValue() * 8.0f;
        }
    }
}

