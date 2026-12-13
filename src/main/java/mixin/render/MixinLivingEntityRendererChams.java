/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_1058
 *  net.minecraft.class_11659
 *  net.minecraft.class_11683$class_11792
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_922
 *  net.minecraft.class_9848
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.DeadESPModule;
import net.minecraft.class_10042;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_11683;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_922;
import net.minecraft.class_9848;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_922.class})
public abstract class MixinLivingEntityRendererChams {
    @Shadow
    protected abstract class_2960 method_3885(class_10042 var1);

    @Redirect(method={"method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73490(Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IIILnet/minecraft/class_1058;ILnet/minecraft/class_11683$class_11792;)V"))
    private void lalahack$recordBaseModel(class_11659 collector, class_3879 model, Object state, class_4587 pose, class_1921 renderType, int light, int overlay, int tint, class_1058 sprite, int outlineColor, class_11683.class_11792 crumbling) {
        Integer deadAlpha = DeadESPModule.getStateAlpha(state);
        if (deadAlpha != null) {
            if (deadAlpha <= 0) {
                return;
            }
            if (deadAlpha < 255 && state instanceof class_10042) {
                class_10042 living = (class_10042)state;
                renderType = class_12249.method_75980((class_2960)(Object)this.method_3885(living), (boolean)true);
            }
            tint = class_9848.method_61322((int)tint, (int)class_9848.method_61324((int)deadAlpha, (int)255, (int)255, (int)255));
            collector.method_73490(model, state, pose, renderType, light, overlay, tint, sprite, outlineColor, crumbling);
            return;
        }
        ChamsModule module = ChamsModule.INSTANCE;
        if (module != null && module.isChamsState(state)) {
            module.markBaseModel(state, model);
            int alphaColor = module.getModelAlphaColor();
            if (class_9848.method_61320((int)alphaColor) < 255 && state instanceof class_10042) {
                class_10042 living = (class_10042)state;
                renderType = class_12249.method_75980((class_2960)(Object)this.method_3885(living), (boolean)true);
            }
            tint = class_9848.method_61322((int)tint, (int)alphaColor);
        }
        collector.method_73490(model, state, pose, renderType, light, overlay, tint, sprite, outlineColor, crumbling);
    }
}

