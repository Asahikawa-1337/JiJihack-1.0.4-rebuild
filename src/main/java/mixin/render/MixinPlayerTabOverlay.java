/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_355
 *  net.minecraft.class_5250
 *  net.minecraft.class_640
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.misc.FriendModule;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_355;
import net.minecraft.class_5250;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_355.class})
public class MixinPlayerTabOverlay {
    @Inject(method={"method_1918"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$colorFriendName(class_640 playerInfo, CallbackInfoReturnable<class_2561> cir) {
        class_2561 original;
        String name = playerInfo.method_2966().name();
        class_2561 result = original = (class_2561)cir.getReturnValue();
        class_5250 clientPrefix = class_2561.method_43473();
        boolean hasClientPrefix = false;
        if (hasClientPrefix) {
            result = clientPrefix.method_10852((class_2561)(original != null ? original.method_27661() : class_2561.method_43470((String)name)));
        }
        if (FriendModule.isTabFriend(name)) {
            result = result.method_27661().method_27692(class_124.field_1060);
        }
        if (result != original) {
            cir.setReturnValue(result);
        }
    }
}

