/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11910
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.input;

import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_11910;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_312.class})
public class MixinMouseHandler {
    @Inject(method={"method_1601"}, at={@At(value="HEAD")}, cancellable=true)
    private void onButton(long window, class_11910 input, int action, CallbackInfo ci) {
        if (Util.EVENT_BUS.post(new MouseInputEvent(input.comp_4801(), action))) {
            ci.cancel();
        }
    }
}

