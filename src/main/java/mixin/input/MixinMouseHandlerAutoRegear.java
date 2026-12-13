/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.input;

import me.alpha432.oyvey.features.modules.combat.AntiRegearModule;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_312.class})
public class MixinMouseHandlerAutoRegear {
    @Inject(method={"method_1610"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$keepMouseCaptured(CallbackInfo ci) {
        if (AutoRegearModule.shouldKeepMouseCaptured() || AntiRegearModule.shouldKeepMouseCaptured()) {
            ci.cancel();
        }
    }
}

