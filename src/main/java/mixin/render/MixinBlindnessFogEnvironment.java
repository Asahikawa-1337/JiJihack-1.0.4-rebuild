/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  net.minecraft.class_638
 *  net.minecraft.class_7283
 *  net.minecraft.class_7285
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_7283;
import net.minecraft.class_7285;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_7283.class})
public class MixinBlindnessFogEnvironment {
    @Inject(method={"method_42591"}, at={@At(value="TAIL")})
    private void lalahack$noBlindness(class_7285 data, class_4184 camera, class_638 level, float renderDistance, class_9779 deltaTracker, CallbackInfo ci) {
        float far;
        NoRenderModule module = NoRenderModule.getInstance();
        if (module == null || !NoRenderModule.option(module.blindness)) {
            return;
        }
        data.field_60582 = far = 1.0E9f;
        data.field_60584 = far;
        data.field_60583 = far;
        data.field_60585 = far;
        data.field_60099 = far;
        data.field_60100 = far;
    }
}

