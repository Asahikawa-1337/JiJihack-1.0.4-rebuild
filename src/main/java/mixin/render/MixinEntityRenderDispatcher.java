/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_898
 *  org.joml.Quaternionf
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import net.minecraft.class_10017;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_898;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_898.class})
public class MixinEntityRenderDispatcher {
    @Redirect(method={"method_72976"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73488(Lnet/minecraft/class_4587;Lnet/minecraft/class_10017;Lorg/joml/Quaternionf;)V"))
    private void lalahack$skipFireForShaderEntities(class_11659 collector, class_4587 poseStack, class_10017 state, Quaternionf rotation) {
        boolean noEntityFire;
        NoRenderModule noRender = NoRenderModule.getInstance();
        boolean bl = noEntityFire = noRender != null && NoRenderModule.option(noRender.entityFire);
        if (!(noEntityFire || ShaderModule.isActive() && state.method_72997())) {
            collector.method_73488(poseStack, state, rotation);
        }
    }
}

