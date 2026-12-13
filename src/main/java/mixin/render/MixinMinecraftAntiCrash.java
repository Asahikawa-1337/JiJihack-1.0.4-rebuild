/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 */
package mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.alpha432.oyvey.features.modules.client.AntiCrashModule;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_310.class})
public class MixinMinecraftAntiCrash {
    @WrapMethod(method={"method_1523"})
    private void lalahack$recoverRunTick(boolean tick, Operation<Void> original) {
        block3: {
            try {
                original.call(new Object[]{tick});
            }
            catch (Throwable throwable) {
                if (AntiCrashModule.recover((class_310)(Object)this, throwable)) break block3;
                if (throwable instanceof Error) {
                    Error error = (Error)throwable;
                    throw error;
                }
                throw new RuntimeException(throwable);
            }
        }
    }
}

