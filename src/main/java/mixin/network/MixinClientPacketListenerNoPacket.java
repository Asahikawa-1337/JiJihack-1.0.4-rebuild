/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10182
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2708
 *  net.minecraft.class_2793
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.network;

import java.util.Set;
import me.alpha432.oyvey.features.modules.misc.NoPacketModule;
import net.minecraft.class_10182;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2708;
import net.minecraft.class_2793;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_634.class})
public class MixinClientPacketListenerNoPacket {
    @Inject(method={"method_11157"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V", shift=At.Shift.AFTER)}, cancellable=true)
    private void lalahack$keepLocalRotation(class_2708 packet, CallbackInfo ci) {
        if (!NoPacketModule.blocksServerRotation()) {
            return;
        }
        class_310 mc = class_310.method_1551();
        class_746 player = mc.field_1724;
        if (player == null) {
            return;
        }
        ci.cancel();
        float savedYaw = player.method_36454();
        float savedPitch = player.method_36455();
        float oldYaw = player.field_5982;
        float oldPitch = player.field_6004;
        class_10182 current = class_10182.method_63638((class_1297)player);
        class_10182 applied = class_10182.method_63639((class_10182)current, (class_10182)packet.comp_3228(), (Set)packet.comp_3229());
        if (!player.method_5765()) {
            class_10182 previous = new class_10182(player.method_61411(), class_243.field_1353, oldYaw, oldPitch);
            class_10182 previousApplied = class_10182.method_63639((class_10182)previous, (class_10182)packet.comp_3228(), (Set)packet.comp_3229());
            player.method_33574(applied.comp_3148());
            player.method_18799(applied.comp_3149());
            player.method_36456(savedYaw);
            player.method_36457(savedPitch);
            player.method_63615(previousApplied.comp_3148(), oldYaw, oldPitch);
        }
        float serverYaw = NoPacketModule.applyServerYaw() ? applied.comp_3150() : savedYaw;
        float serverPitch = NoPacketModule.applyServerYaw() ? applied.comp_3151() : savedPitch;
        class_634 listener = (class_634)(Object)this;
        listener.method_48296().method_10743((class_2596)new class_2793(packet.comp_3133()));
        listener.method_48296().method_10743((class_2596)new class_2828.class_2830(player.method_23317(), player.method_23318(), player.method_23321(), serverYaw, serverPitch, false, false));
    }
}

