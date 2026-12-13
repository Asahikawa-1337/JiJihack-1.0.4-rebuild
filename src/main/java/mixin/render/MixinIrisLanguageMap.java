/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import java.util.Map;
import me.alpha432.oyvey.util.render.IrisLanguageCompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/irisshaders/iris/shaderpack/LanguageMap"}, remap=false)
public abstract class MixinIrisLanguageMap {
    @Shadow
    @Final
    private Map<String, Map<String, String>> translationMaps;

    @Inject(method={"getTranslations"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void lalahack$selectPackLanguage(String gameLocale, CallbackInfoReturnable<Map<String, String>> cir) {
        String locale = IrisLanguageCompat.selectedLocale(this);
        if (locale != null && this.translationMaps.containsKey(locale)) {
            cir.setReturnValue(this.translationMaps.get(locale));
        }
    }
}

