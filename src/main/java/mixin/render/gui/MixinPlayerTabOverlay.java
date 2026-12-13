/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_355
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package mixin.render.gui;

import java.util.stream.Stream;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_355.class})
public abstract class MixinPlayerTabOverlay {
    @ModifyConstant(method={"method_48213"}, constant={@Constant(longValue=80L)}, require=0)
    private long lalahack$modifyTabLimit(long original) {
        return 1000L;
    }

    @Redirect(method={"method_48213"}, at=@At(value="INVOKE", target="Ljava/util/stream/Stream;limit(J)Ljava/util/stream/Stream;"), require=0)
    private <T> Stream<T> lalahack$redirectTabLimit(Stream<T> stream, long originalLimit) {
        return stream.limit(1000L);
    }
}

