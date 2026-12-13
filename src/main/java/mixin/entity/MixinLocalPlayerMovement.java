/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package mixin.entity;

import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_243;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_746.class})
public class MixinLocalPlayerMovement {
    @ModifyArg(method={"method_5784"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_742;method_5784(Lnet/minecraft/class_1313;Lnet/minecraft/class_243;)V"), index=1)
    private class_243 lalahack$moveEvent(class_243 movement) {
        MoveEvent event = new MoveEvent(movement);
        Util.EVENT_BUS.post(event);
        return event.isCancelled() ? movement : event.getVec();
    }
}

