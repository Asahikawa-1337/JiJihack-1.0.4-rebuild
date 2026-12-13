/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  io.netty.buffer.ByteBuf
 *  io.netty.channel.ChannelHandlerContext
 *  net.minecraft.class_2543
 *  org.spongepowered.asm.mixin.Mixin
 */
package mixin.network;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import me.alpha432.oyvey.features.modules.misc.NoPacketModule;
import net.minecraft.class_2543;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value={class_2543.class})
public class MixinPacketDecoder {
    @WrapMethod(method={"decode"})
    private void lalahack$safeDecode(ChannelHandlerContext ctx, ByteBuf buf, List<Object> out, Operation<Void> original) {
        block5: {
            if (!NoPacketModule.antiDecodeKick()) {
                original.call(new Object[]{ctx, buf, out});
                return;
            }
            try {
                original.call(new Object[]{ctx, buf, out});
            }
            catch (Throwable t) {
                Throwable root;
                if (buf.isReadable()) {
                    buf.skipBytes(buf.readableBytes());
                }
                if (!NoPacketModule.decodeLog()) break block5;
                for (root = t; root.getCause() != null && root.getCause() != root; root = root.getCause()) {
                }
                String msg = String.valueOf(t.getMessage());
                System.err.println("[NoPacket] Dropped undecodable packet: " + (String)(msg.length() > 200 ? msg.substring(0, 200) + "..." : msg) + " | cause: " + root.getClass().getSimpleName());
            }
        }
    }
}

