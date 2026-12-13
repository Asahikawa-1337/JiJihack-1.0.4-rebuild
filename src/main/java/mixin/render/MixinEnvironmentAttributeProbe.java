/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12197
 *  net.minecraft.class_12202
 *  net.minecraft.class_12206
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import net.minecraft.class_12197;
import net.minecraft.class_12202;
import net.minecraft.class_12206;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_12202.class})
public class MixinEnvironmentAttributeProbe {
    @Inject(method={"method_75689"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$ambience(class_12197 attribute, float partialTick, CallbackInfoReturnable<Object> cir) {
        AmbienceModule module = AmbienceModule.INSTANCE;
        if (module != null && module.isEnabled() && attribute == class_12206.field_63742 && module.fog.getValue().booleanValue()) {
            cir.setReturnValue(module.color(module.fogColor.getValue()));
        } else if (module != null && module.isEnabled() && attribute == class_12206.field_63746 && module.sky.getValue().booleanValue()) {
            cir.setReturnValue(module.color(module.skyColor.getValue()));
        }
    }
}

