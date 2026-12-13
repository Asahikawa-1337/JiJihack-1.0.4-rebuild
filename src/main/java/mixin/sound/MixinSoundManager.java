/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1140$class_11518
 *  net.minecraft.class_1144
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.sound;

import me.alpha432.oyvey.features.modules.misc.NoSoundModule;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import net.minecraft.class_1144;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1144.class})
public class MixinSoundManager {
    @Inject(method={"method_4873"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$onPlaySound(class_1113 soundInstance, CallbackInfoReturnable<class_1140.class_11518> cir) {
        if (soundInstance == null || soundInstance.method_4775() == null) {
            return;
        }
        String soundPath = soundInstance.method_4775().method_12832();
        if (NoSoundModule.shouldMute(soundPath)) {
            cir.setReturnValue(null);
        }
    }
}

