/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2664
 *  net.minecraft.class_2743
 *  net.minecraft.class_2781
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.network;

import me.alpha432.oyvey.features.modules.movement.AccelerationModule;
import me.alpha432.oyvey.features.modules.movement.VelocityModule;
import me.alpha432.oyvey.handler.NetworkHandler;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_2743;
import net.minecraft.class_2781;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_634.class})
public class MixinClientPacketListener {
    @Unique
    private class_243 lalahack$velocityBeforeExplosion = null;

    @Inject(method={"method_11124"}, at={@At(value="HEAD")})
    private void lalahack$onExplosionHead(class_2664 packet, CallbackInfo ci) {
        AccelerationModule.onDistanceFixExplosion(packet);
        if (VelocityModule.INSTANCE != null && VelocityModule.INSTANCE.isEnabled() && VelocityModule.INSTANCE.explosions.getValue().booleanValue()) {
            if (VelocityModule.INSTANCE.mode.getValue() == VelocityModule.Mode.Cancel) {
                if (class_310.method_1551().field_1724 != null) {
                    this.lalahack$velocityBeforeExplosion = class_310.method_1551().field_1724.method_18798();
                }
            } else if (VelocityModule.INSTANCE.mode.getValue() == VelocityModule.Mode.Modify) {
                VelocityModule.handleTranslatedExplosion(packet);
            }
        }
    }

    @Inject(method={"method_11124"}, at={@At(value="TAIL")})
    private void lalahack$onExplosionTail(class_2664 packet, CallbackInfo ci) {
        if (VelocityModule.INSTANCE != null && VelocityModule.INSTANCE.isEnabled() && VelocityModule.INSTANCE.explosions.getValue().booleanValue() && VelocityModule.INSTANCE.mode.getValue() == VelocityModule.Mode.Cancel && class_310.method_1551().field_1724 != null && this.lalahack$velocityBeforeExplosion != null) {
            class_310.method_1551().field_1724.method_18799(this.lalahack$velocityBeforeExplosion);
        }
        this.lalahack$velocityBeforeExplosion = null;
    }

    @Inject(method={"method_11132"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$translatedEntityMotion(class_2743 packet, CallbackInfo ci) {
        if (VelocityModule.handleTranslatedEntityMotion(packet)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_11149"}, at={@At(value="TAIL")})
    private void lalahack$removeSlownessAttribute(class_2781 packet, CallbackInfo ci) {
        NetworkHandler.handleUpdateAttributes(packet);
    }

    @Inject(method={"method_45729"}, at={@At(value="HEAD")}, cancellable=true)
    private void sendChat(String content, CallbackInfo ci) {
        if (NetworkHandler.handleSendChat(content)) {
            ci.cancel();
        }
    }

    @ModifyVariable(method={"method_45729"}, at=@At(value="HEAD"), argsOnly=true)
    private String lalahack$appendChatSuffix(String message) {
        return NetworkHandler.handleAppendChatSuffix(message);
    }
}

