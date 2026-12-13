/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.channel.Channel
 *  io.netty.channel.ChannelFutureListener
 *  io.netty.channel.ChannelHandlerContext
 *  net.minecraft.class_1297
 *  net.minecraft.class_2535
 *  net.minecraft.class_2596
 *  net.minecraft.class_2598
 *  net.minecraft.class_2824
 *  net.minecraft.class_2824$class_5907
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.util.traits.Util;
import mixin.network.AccessorServerboundInteractPacket;
import net.minecraft.class_1297;
import net.minecraft.class_2535;
import net.minecraft.class_2596;
import net.minecraft.class_2598;
import net.minecraft.class_2824;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_2535.class})
public class MixinConnection {
    @Shadow
    private Channel field_11651;
    @Shadow
    @Final
    private class_2598 field_11643;

    @Inject(method={"method_10770"}, at={@At(value="HEAD")}, cancellable=true)
    public void channelRead0(ChannelHandlerContext chc, class_2596<?> packet, CallbackInfo ci) {
        if (this.field_11651.isOpen() && packet != null) {
            try {
                if (Util.EVENT_BUS.post(new PacketEvent.Receive(packet))) {
                    ci.cancel();
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    @Inject(method={"exceptionCaught"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$ignoreMalformedTranslatedItemHover(ChannelHandlerContext context, Throwable throwable, CallbackInfo ci) {
        if (!MixinConnection.isMalformedTranslatedItemHover(throwable)) {
            return;
        }
        OyVey.LOGGER.warn("Dropped malformed translated system-chat item hover to keep the connection alive");
        ci.cancel();
    }

    private static boolean isMalformedTranslatedItemHover(Throwable throwable) {
        boolean systemChat = false;
        boolean unknownRegistryValue = false;
        boolean itemHover = false;
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            String message = current.getMessage();
            if (message == null) continue;
            String value = message.toLowerCase(Locale.ROOT);
            systemChat |= value.contains("clientbound/minecraft:system_chat");
            unknownRegistryValue |= value.contains("failed to get element minecraft:");
            itemHover |= value.contains("hover_event") && value.contains("enchantments");
        }
        return systemChat && unknownRegistryValue && itemHover;
    }

    @Inject(method={"method_10764"}, at={@At(value="HEAD")}, cancellable=true)
    private void sendPacket(class_2596<?> packet, ChannelFutureListener callbacks, boolean flush, CallbackInfo ci) {
        class_2824 interaction;
        AccessorServerboundInteractPacket accessor;
        if (this.field_11643 != class_2598.field_11942) {
            return;
        }
        if (packet instanceof class_2824 && (accessor = (AccessorServerboundInteractPacket)(interaction = (class_2824)packet)).lalahack$getAction().method_34211() == class_2824.class_5907.field_29172) {
            class_310 client = class_310.method_1551();
            class_1297 class_12972 = client.field_1687 == null ? null : client.field_1687.method_8469(accessor.lalahack$getEntityId());
        }
        try {
            if (Util.EVENT_BUS.post(new PacketEvent.Send(packet))) {
                ci.cancel();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

