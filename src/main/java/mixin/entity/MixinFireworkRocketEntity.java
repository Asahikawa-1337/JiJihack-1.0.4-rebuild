/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1671
 *  net.minecraft.class_2394
 *  net.minecraft.class_2398
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.entity;

import me.alpha432.oyvey.event.impl.entity.FireworkShooterRotationEvent;
import me.alpha432.oyvey.event.impl.entity.RemoveFireworkEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1309;
import net.minecraft.class_1671;
import net.minecraft.class_2394;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1671.class})
public class MixinFireworkRocketEntity {
    @Shadow
    private int field_7613;

    @Inject(method={"method_5773"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1671;method_26962()V", shift=At.Shift.AFTER)}, cancellable=true)
    private void hookTickPre(CallbackInfo ci) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null) {
            return;
        }
        class_1671 rocketEntity = (class_1671)(Object)this;
        RemoveFireworkEvent removeFireworkEvent = new RemoveFireworkEvent(rocketEntity);
        Util.EVENT_BUS.post(removeFireworkEvent);
        if (removeFireworkEvent.isCancelled()) {
            ci.cancel();
            if (this.field_7613 == 0 && !rocketEntity.method_5701()) {
                mc.field_1687.method_8486(rocketEntity.method_23317(), rocketEntity.method_23318(), rocketEntity.method_23321(), class_3417.field_14702, class_3419.field_15256, 3.0f, 1.0f, false);
            }
            ++this.field_7613;
            if (mc.field_1687.method_8608()) {
                mc.field_1687.method_8406((class_2394)class_2398.field_11248, rocketEntity.method_23317(), rocketEntity.method_23318(), rocketEntity.method_23321(), mc.field_1687.field_9229.method_43059() * 0.05, -rocketEntity.method_18798().field_1351 * 0.5, mc.field_1687.field_9229.method_43059() * 0.05);
            }
        }
    }

    @Redirect(method={"method_5773"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1309;method_5720()Lnet/minecraft/class_243;"), require=0)
    public class_243 hookGetLookAngle(class_1309 instance) {
        FireworkShooterRotationEvent event = new FireworkShooterRotationEvent(instance, instance.method_36454(), instance.method_36455());
        Util.EVENT_BUS.post(event);
        return event.isCancelled() ? event.getRotationVector() : instance.method_5720();
    }
}

