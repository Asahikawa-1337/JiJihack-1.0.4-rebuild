/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_742
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.features.modules.client.SkinModule;
import net.minecraft.class_310;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_742.class})
public abstract class MixinAbstractClientPlayerSkin {
    @Inject(method={"method_52814"}, at={@At(value="RETURN")}, cancellable=true)
    private void lalahack$skin(CallbackInfoReturnable<class_8685> cir) {
        SkinModule skin = SkinModule.getInstance();
        if (skin == null || !skin.isEnabled() || class_310.method_1551().field_1724 != (Object)this) {
            return;
        }
        class_8685 original = (class_8685)cir.getReturnValue();
        boolean useSkin = skin.hasSkin() && skin.isSkinRegistered();
        boolean useCape = skin.hasCape();
        cir.setReturnValue(new class_8685(useSkin ? skin.getSkinTexture() : original.comp_1626(), useCape ? skin.getCapeTexture() : original.comp_1627(), useCape ? skin.getCapeTexture() : original.comp_1628(), useSkin ? skin.getModel() : original.comp_1629(), original.comp_1630()));
    }
}

