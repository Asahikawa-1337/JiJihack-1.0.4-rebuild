/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10014
 *  net.minecraft.class_1058
 *  net.minecraft.class_11659
 *  net.minecraft.class_11683$class_11792
 *  net.minecraft.class_12075
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_892
 *  net.minecraft.class_9848
 *  net.minecraft.class_9946
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import net.minecraft.class_10014;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_11683;
import net.minecraft.class_12075;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_892;
import net.minecraft.class_9848;
import net.minecraft.class_9946;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_892.class})
public class MixinEndCrystalRendererChams {
    @Shadow
    @Final
    private class_9946 field_53187;
    @Unique
    private static final class_2960 OYVEY$END_CRYSTAL_TEXTURE = class_2960.method_60656((String)"textures/entity/end_crystal/end_crystal.png");
    @Unique
    private boolean lalahack$crystalChams;

    @Inject(method={"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="HEAD")})
    private void lalahack$capture(class_10014 state, class_4587 pose, class_11659 collector, class_12075 camera, CallbackInfo ci) {
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        this.lalahack$crystalChams = module != null && module.isCrystalState(state);
    }

    @Inject(method={"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at={@At(value="RETURN")})
    private void lalahack$release(class_10014 state, class_4587 pose, class_11659 collector, class_12075 camera, CallbackInfo ci) {
        this.lalahack$crystalChams = false;
    }

    @Redirect(method={"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22905(FFF)V"))
    private void lalahack$scale(class_4587 pose, float x, float y, float z) {
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        if (this.lalahack$crystalChams && module != null) {
            float scale = module.getScale();
            pose.method_22905(x * scale, y * scale, z * scale);
        } else {
            pose.method_22905(x, y, z);
        }
    }

    @Redirect(method={"method_3908(Lnet/minecraft/class_10014;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73489(Lnet/minecraft/class_3879;Ljava/lang/Object;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IIILnet/minecraft/class_11683$class_11792;)V"))
    private void lalahack$model(class_11659 collector, class_3879 model, Object state, class_4587 pose, class_1921 renderType, int light, int overlay, int tint, class_11683.class_11792 crumbling) {
        CrystalChamsModule module = CrystalChamsModule.INSTANCE;
        if (this.lalahack$crystalChams && module != null) {
            module.markBaseModel(state, model);
            boolean origBaseVis = this.field_53187.field_52899.field_3665;
            this.field_53187.field_52899.field_3665 = module.renderBase.getValue() != false && ((class_10014)state).field_53311;
            int alpha = module.getModelAlphaColor();
            if (class_9848.method_61320((int)alpha) < 255) {
                renderType = class_12249.method_76000((class_2960)OYVEY$END_CRYSTAL_TEXTURE);
            }
            collector.method_73490(model, state, pose, renderType, light, overlay, alpha, (class_1058)null, tint, crumbling);
            this.field_53187.field_52899.field_3665 = origBaseVis;
        } else {
            collector.method_73489(model, state, pose, renderType, light, overlay, tint, crumbling);
        }
    }
}

