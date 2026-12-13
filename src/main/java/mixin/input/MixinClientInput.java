/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_241
 *  net.minecraft.class_744
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.input;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_241;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_744.class})
public class MixinClientInput {
    @Inject(method={"method_3128"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$moveFix(CallbackInfoReturnable<class_241> cir) {
        if (Util.mc.field_1724 == null || OyVey.rotationManager == null || !OyVey.rotationManager.shouldMoveFix()) {
            return;
        }
        class_241 original = (class_241)cir.getReturnValue();
        float yawDelta = (float)Math.toRadians(Util.mc.field_1724.method_36454() - OyVey.rotationManager.getServerYaw());
        float cosine = (float)Math.cos(yawDelta);
        float sine = (float)Math.sin(yawDelta);
        float strafe = original.field_1343;
        float forward = original.field_1342;
        cir.setReturnValue(new class_241((float)Math.round(strafe * cosine - forward * sine), (float)Math.round(forward * cosine + strafe * sine)));
    }
}

