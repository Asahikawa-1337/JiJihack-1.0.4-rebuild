/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_309
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.input;

import me.alpha432.oyvey.event.impl.input.KeyInputEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_309.class})
public class MixinKeyboardHandler {
    @Inject(method={"method_1466"}, at={@At(value="TAIL")}, cancellable=true)
    private void keyPress(long window, int action, class_11908 input, CallbackInfo ci) {
        if (class_310.method_1551().field_1755 != null) {
            return;
        }
        if (Util.EVENT_BUS.post(new KeyInputEvent(input.comp_4795(), action))) {
            ci.cancel();
        }
    }
}

