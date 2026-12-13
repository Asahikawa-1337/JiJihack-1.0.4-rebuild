/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_3489
 *  net.minecraft.class_5632
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import java.util.Optional;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.misc.TooltipsModule;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_3489;
import net.minecraft.class_5632;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1799.class})
public abstract class MixinItemStackTooltip {
    @Inject(method={"method_32347"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$filterTooltipImage(CallbackInfoReturnable<Optional<class_5632>> cir) {
        TooltipsModule module = OyVey.moduleManager.getModuleByClass(TooltipsModule.class);
        if (module == null || !module.isEnabled() || ((Optional)cir.getReturnValue()).isEmpty()) {
            return;
        }
        class_1799 stack = (class_1799)(Object)this;
        if (stack.method_31574(class_1802.field_8204) && !module.maps.getValue().booleanValue()) {
            cir.setReturnValue(Optional.empty());
        } else if (stack.method_31573(class_3489.field_54293) && !module.shulkers.getValue().booleanValue()) {
            cir.setReturnValue(Optional.empty());
        }
    }
}

