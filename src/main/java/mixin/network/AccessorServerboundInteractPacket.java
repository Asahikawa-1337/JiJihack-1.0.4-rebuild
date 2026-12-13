/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2824
 *  net.minecraft.class_2824$class_5906
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package mixin.network;

import net.minecraft.class_2824;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_2824.class})
public interface AccessorServerboundInteractPacket {
    @Accessor(value="field_12871")
    public class_2824.class_5906 lalahack$getAction();

    @Accessor(value="field_12870")
    public int lalahack$getEntityId();

    @Invoker(value="<init>")
    public static class_2824 lalahack$create(int entityId, boolean usingSecondaryAction, class_2824.class_5906 action) {
        throw new AssertionError();
    }

    @Accessor(value="field_29170")
    public static class_2824.class_5906 lalahack$attackAction() {
        throw new AssertionError();
    }
}

