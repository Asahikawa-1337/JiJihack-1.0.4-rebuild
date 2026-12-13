/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_8673
 *  net.minecraft.class_9812
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.network;

import me.alpha432.oyvey.features.modules.client.SilentDisconnectModule;
import net.minecraft.class_8673;
import net.minecraft.class_9812;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_8673.class})
public class MixinClientCommonPacketListener {
    @Inject(method={"method_10839"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$keepWorldOnServerDisconnect(class_9812 details, CallbackInfo ci) {
        if (SilentDisconnectModule.handleServerDisconnect(this, details)) {
            ci.cancel();
        }
    }
}

