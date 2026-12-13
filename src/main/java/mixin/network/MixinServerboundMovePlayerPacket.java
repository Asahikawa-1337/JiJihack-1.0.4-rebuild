/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2828
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Mutable
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package mixin.network;

import me.alpha432.oyvey.ducks.network.IPlayerMovePacket;
import net.minecraft.class_2828;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_2828.class})
public interface MixinServerboundMovePlayerPacket
extends IPlayerMovePacket {
    @Override
    @Mutable
    @Accessor(value="field_29179")
    public void lalahack$setOnGround(boolean var1);
}

