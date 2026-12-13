/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_338
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.misc.PunctuationModule;
import net.minecraft.class_2561;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_338.class})
public class MixinChatComponentPunctuation {
    @Inject(method={"method_1812(Lnet/minecraft/class_2561;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$decodePunctuation(class_2561 message, CallbackInfo ci) {
        if (OyVey.moduleManager == null) {
            return;
        }
        PunctuationModule module = OyVey.moduleManager.getModuleByClass(PunctuationModule.class);
        if (module != null && module.receive(message.getString())) {
            ci.cancel();
        }
    }
}

