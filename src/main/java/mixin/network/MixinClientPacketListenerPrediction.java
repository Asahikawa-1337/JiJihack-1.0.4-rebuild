/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10182
 *  net.minecraft.class_10264
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_2684
 *  net.minecraft.class_2777
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_7422
 *  net.minecraft.class_745
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.network;

import java.util.Set;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionTracker;
import net.minecraft.class_10182;
import net.minecraft.class_10264;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2684;
import net.minecraft.class_2777;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_7422;
import net.minecraft.class_745;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_634.class})
public abstract class MixinClientPacketListenerPrediction {
    @Shadow
    @Final
    private class_638 field_3699;

    @Inject(method={"method_11155"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V", shift=At.Shift.AFTER)})
    private void lalahack$captureRemoteMove(class_2684 packet, CallbackInfo ci) {
        if (this.field_3699 == null || !packet.method_22826()) {
            return;
        }
        class_1297 entity = packet.method_11645((class_1937)(Object)this.field_3699);
        if (!(entity instanceof class_745)) {
            return;
        }
        class_745 remote = (class_745)entity;
        class_7422 codec = remote.method_43389();
        class_243 previousTarget = codec.method_60933();
        class_243 target = codec.method_43489((long)packet.method_36150(), (long)packet.method_36151(), (long)packet.method_36152());
        RemotePredictionTracker.capture(remote, previousTarget, target);
    }

    @Inject(method={"method_11086"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V", shift=At.Shift.AFTER)})
    private void lalahack$resetRemotePredictionOnTeleport(class_2777 packet, CallbackInfo ci) {
        if (this.field_3699 == null) {
            return;
        }
        class_1297 entity = this.field_3699.method_8469(packet.comp_3237());
        if (!(entity instanceof class_745)) {
            return;
        }
        class_745 remote = (class_745)entity;
        class_10182 absolute = class_10182.method_63639((class_10182)class_10182.method_63638((class_1297)remote), (class_10182)packet.comp_3238(), (Set)packet.comp_3239());
        RemotePredictionTracker.reset(remote, absolute.comp_3148());
    }

    @Inject(method={"method_64553"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V", shift=At.Shift.AFTER)})
    private void lalahack$resetRemotePredictionOnPositionSync(class_10264 packet, CallbackInfo ci) {
        if (this.field_3699 == null) {
            return;
        }
        class_1297 entity = this.field_3699.method_8469(packet.comp_3223());
        if (entity instanceof class_745) {
            class_745 remote = (class_745)entity;
            RemotePredictionTracker.reset(remote, packet.comp_3224().comp_3148());
        }
    }
}

