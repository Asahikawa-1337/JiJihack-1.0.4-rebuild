/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.event.impl.entity.PushEvent;
import me.alpha432.oyvey.features.modules.movement.NoPushModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1297.class})
public class MixinEntityPush {
    @Inject(method={"method_5762(DDD)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$cancelEntityMomentum(double x, double y, double z, CallbackInfo ci) {
        if ((Object)this instanceof class_746 && NoPushModule.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_5810"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$pushEvent(CallbackInfoReturnable<Boolean> cir) {
        if (!((Boolean)cir.getReturnValue()).booleanValue() || !((Object)this instanceof class_746)) {
            return;
        }
        PushEvent event = new PushEvent();
        if (Util.EVENT_BUS.post(event) || event.isCancelled()) {
            cir.setReturnValue(false);
        }
    }
}

