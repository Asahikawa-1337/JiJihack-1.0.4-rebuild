/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_6367
 *  net.minecraft.class_9975
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.util.render.ShaderSkyRenderer;
import me.alpha432.oyvey.util.render.sky.PeakSkyRenderer;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import net.minecraft.class_9975;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_9975.class})
public class MixinSkyRenderer {
    @Inject(method={"close"}, at={@At(value="TAIL")})
    private void lalahack$releasePeakSky(CallbackInfo ci) {
        ShaderSkyRenderer.cleanupNew();
    }

    @WrapOperation(method={"method_62302", "method_62305", "method_62303", "method_62304", "method_62310", "method_62306", "method_62312", "method_73244"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_310;method_1522()Lnet/minecraft/class_276;")})
    private class_276 lalahack$peakSkyCapture(class_310 minecraft, Operation<class_276> original) {
        class_6367 capture = PeakSkyRenderer.captureTarget();
        return capture != null ? capture : (class_276)original.call(new Object[]{minecraft});
    }

    @Inject(method={"method_62302"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$renderSkyMode(int vanillaColor, CallbackInfo ci) {
        AmbienceModule module = AmbienceModule.INSTANCE;
        if (module == null || !module.isEnabled() || !module.sky.getValue().booleanValue() || module.skyMode.getValue() == AmbienceModule.SkyMode.COLOR || module.skyMode.getValue() == AmbienceModule.SkyMode.New) {
            return;
        }
        if (module.skyMode.getValue() == AmbienceModule.SkyMode.SHADER && module.shaderStyle.getValue() == AmbienceModule.ShaderStyle.BLACKHOLE2) {
            ci.cancel();
            return;
        }
        if (ShaderSkyRenderer.render(module, module.skyMode.getValue() == AmbienceModule.SkyMode.SHADER)) {
            ci.cancel();
        }
    }
}

