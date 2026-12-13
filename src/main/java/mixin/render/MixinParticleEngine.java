/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11930
 *  net.minecraft.class_3937
 *  net.minecraft.class_677
 *  net.minecraft.class_691
 *  net.minecraft.class_702
 *  net.minecraft.class_703
 *  net.minecraft.class_711
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import net.minecraft.class_11930;
import net.minecraft.class_3937;
import net.minecraft.class_677;
import net.minecraft.class_691;
import net.minecraft.class_702;
import net.minecraft.class_703;
import net.minecraft.class_711;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_702.class})
public class MixinParticleEngine {
    @Inject(method={"method_3058"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noParticle(class_703 particle, CallbackInfo ci) {
        boolean hide;
        NoRenderModule module = NoRenderModule.getInstance();
        if (module == null || !module.isEnabled() || particle == null) {
            return;
        }
        boolean bl = hide = module.effect.getValue() != false && particle instanceof class_711 || module.guardian.getValue() != false && particle instanceof class_11930 || module.explosions.getValue() != false && particle instanceof class_691 || module.campFire.getValue() != false && particle instanceof class_3937 || module.fireworks.getValue() != false && particle.getClass().getEnclosingClass() == class_677.class;
        if (hide) {
            ci.cancel();
        }
    }
}

