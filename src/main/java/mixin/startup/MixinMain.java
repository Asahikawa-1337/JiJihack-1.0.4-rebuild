/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.main.Main
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.startup;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={Main.class})
public abstract class MixinMain {
    @Inject(method={"main"}, at={@At(value="HEAD")})
    private static void lalahack$loginPreflight(String[] args, CallbackInfo ci) {
    }

    @ModifyConstant(method={"main"}, constant={@Constant(intValue=854)})
    private static int didahack$defaultWindowWidth(int original) {
        return 1280;
    }

    @ModifyConstant(method={"main"}, constant={@Constant(intValue=480)})
    private static int didahack$defaultWindowHeight(int original) {
        return 720;
    }
}

