/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_1268
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 *  net.minecraft.class_759
 *  net.minecraft.class_7833
 *  net.minecraft.class_811
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Mutable
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.combat.AutoCrystalModule;
import me.alpha432.oyvey.features.modules.combat.CrystalAuraModule;
import me.alpha432.oyvey.features.modules.render.ViewModelModule;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_759;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_759.class})
public abstract class MixinItemInHandRenderer {
    @Shadow
    @Mutable
    private class_1799 field_4047;
    @Shadow
    @Mutable
    private class_1799 field_4048;
    @Shadow
    @Mutable
    private float field_4043;
    @Shadow
    @Mutable
    private float field_4053;
    @Shadow
    @Mutable
    private float field_4052;
    @Shadow
    @Mutable
    private float field_4051;
    @Unique
    private static final ThreadLocal<class_1268> lalahack$capturedHand = new ThreadLocal();

    @Shadow
    private void method_3218(class_4587 poseStack, float f, class_1306 humanoidArm, class_1799 itemStack, class_1657 player) {
    }

    @Shadow
    private void method_3224(class_4587 poseStack, class_1306 humanoidArm, float f) {
    }

    @ModifyVariable(method={"method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"}, at=@At(value="HEAD"), argsOnly=true, ordinal=2, require=1)
    private float lalahack$limitSwing(float swingProgress) {
        ViewModelModule module = ViewModelModule.getInstance();
        return module != null && module.isEnabled() ? module.getSwingProgress(swingProgress) : swingProgress;
    }

    @Redirect(method={"method_65816(FLnet/minecraft/class_4587;ILnet/minecraft/class_1306;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_46416(FFF)V"), require=1)
    private void lalahack$swingTranslation(class_4587 pose, float x, float y, float z) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module == null || !module.isEnabled() || module.swingAniMode.getValue() == ViewModelModule.SwingAniMode.Vanilla) {
            pose.method_46416(x, y, z);
            return;
        }
        if (module.swingAniMode.getValue() == ViewModelModule.SwingAniMode.Smooth) {
            return;
        }
        pose.method_46416(module.swingX.getValue() != false ? x * module.swingXScale.getValue().floatValue() : 0.0f, module.swingY.getValue() != false ? y * module.swingYScale.getValue().floatValue() : 0.0f, module.swingZ.getValue() != false ? z * module.swingZScale.getValue().floatValue() : 0.0f);
    }

    @Inject(method={"method_3217(Lnet/minecraft/class_4587;Lnet/minecraft/class_1306;F)V"}, at={@At(value="HEAD")}, cancellable=true, require=1)
    private void lalahack$swingRotation(class_4587 pose, class_1306 arm, float swingProgress, CallbackInfo ci) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module == null || !module.isEnabled() || module.swingAniMode.getValue() != ViewModelModule.SwingAniMode.Custom) {
            return;
        }
        float xScale = module.swingRotateX.getValue() != false ? module.swingRotateXScale.getValue().floatValue() : 0.0f;
        float yScale = module.swingRotateY.getValue() != false ? module.swingRotateYScale.getValue().floatValue() : 0.0f;
        float zScale = module.swingRotateZ.getValue() != false ? module.swingRotateZScale.getValue().floatValue() : 0.0f;
        int side = arm == class_1306.field_6183 ? 1 : -1;
        float yawSwing = class_3532.method_15374((double)(swingProgress * swingProgress * (float)Math.PI));
        float swing = class_3532.method_15374((double)(class_3532.method_15355((float)swingProgress) * (float)Math.PI));
        pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees((float)side * (45.0f + yawSwing * -20.0f * yScale)));
        pose.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees((float)side * swing * -20.0f * zScale));
        pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(swing * -80.0f * xScale));
        pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees((float)side * -45.0f));
        ci.cancel();
    }

    @Inject(method={"method_22976"}, at={@At(value="HEAD")})
    private void lalahack$instantSwap(float partialTick, class_4587 pose, class_11659 collector, class_746 player, int light, CallbackInfo ci) {
        class_1799 spoof;
        ViewModelModule module = ViewModelModule.getInstance();
        if (module != null && module.isEnabled()) {
            if (!module.mainhandSwap.getValue().booleanValue()) {
                this.field_4047 = player.method_6047();
                this.field_4043 = 1.0f;
                this.field_4053 = 1.0f;
            }
            if (!module.offhandSwap.getValue().booleanValue()) {
                this.field_4048 = player.method_6079();
                this.field_4052 = 1.0f;
                this.field_4051 = 1.0f;
            }
        }
        if ((spoof = AutoCrystalModule.getSpoofItemStack()) == null) {
            spoof = CrystalAuraModule.getSpoofItemStack();
        }
        if (spoof != null) {
            this.field_4047 = spoof;
        }
    }

    @Inject(method={"method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"}, at={@At(value="HEAD")})
    private void lalahack$captureHand(class_742 player, float partialTick, float pitch, class_1268 hand, float swingProgress, class_1799 item, float equippedProgress, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
        lalahack$capturedHand.set(hand);
    }

    @Inject(method={"method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22903()V", ordinal=0, shift=At.Shift.AFTER)}, require=1)
    private void lalahack$eatingViewOffset(class_742 player, float partialTick, float pitch, class_1268 hand, float swingProgress, class_1799 item, float equippedProgress, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module == null || !module.isEnabled() || !module.eatingTranslate.getValue().booleanValue() || !module.isEating(hand) && !module.isEatingDebug(hand)) {
            return;
        }
        pose.method_46416(module.eatingTranslateX.getValue().floatValue(), module.eatingTranslateY.getValue().floatValue(), module.eatingTranslateZ.getValue().floatValue());
    }

    @Inject(method={"method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_759;method_3233(Lnet/minecraft/class_1309;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V")})
    private void lalahack$applyDebugEat(class_742 player, float partialTick, float pitch, class_1268 hand, float swingProgress, class_1799 item, float equippedProgress, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module != null && module.isEnabled() && module.isEatingDebug(hand) && !player.method_6115()) {
            class_1306 arm = hand == class_1268.field_5808 ? player.method_6068() : player.method_6068().method_5928();
            int side = arm == class_1306.field_6183 ? 1 : -1;
            pose.method_46416(-((float)side) * 0.56f, -(-0.52f + equippedProgress * -0.6f), 0.72f);
            this.method_3218(pose, partialTick, arm, item, (class_1657)player);
            this.method_3224(pose, arm, equippedProgress);
        }
    }

    @Inject(method={"method_22976"}, at={@At(value="RETURN")})
    private void lalahack$clearHand(float partialTick, class_4587 pose, class_11659 collector, class_746 player, int light, CallbackInfo ci) {
        lalahack$capturedHand.remove();
    }

    @Inject(method={"method_3233"}, at={@At(value="HEAD")})
    private void lalahack$transformItem(class_1309 entity, class_1799 stack, class_811 context, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
        ViewModelModule module = ViewModelModule.getInstance();
        class_1268 hand = lalahack$capturedHand.get();
        if (module == null || !module.isEnabled() || hand == null) {
            return;
        }
        if (module.isEating(hand) || module.isEatingDebug(hand)) {
            if (module.eatingScale.getValue().booleanValue()) {
                pose.method_22905(module.eatingScaleX.getValue().floatValue(), module.eatingScaleY.getValue().floatValue(), module.eatingScaleZ.getValue().floatValue());
            }
            if (module.eatingRotate.getValue().booleanValue()) {
                pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(module.eatingRotateX.getValue().floatValue()));
                pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(module.eatingRotateY.getValue().floatValue()));
                pose.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(module.eatingRotateZ.getValue().floatValue()));
            }
            return;
        }
        if (hand == class_1268.field_5808) {
            pose.method_46416(module.positionMainX.getValue().floatValue(), module.positionMainY.getValue().floatValue(), module.positionMainZ.getValue().floatValue());
            pose.method_22905(module.scaleMainX.getValue().floatValue(), module.scaleMainY.getValue().floatValue(), module.scaleMainZ.getValue().floatValue());
            pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(module.rotationMainX.getValue().floatValue()));
            pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(module.rotationMainY.getValue().floatValue()));
            pose.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(module.rotationMainZ.getValue().floatValue()));
        } else {
            pose.method_46416(module.positionOffX.getValue().floatValue(), module.positionOffY.getValue().floatValue(), module.positionOffZ.getValue().floatValue());
            pose.method_22905(module.scaleOffX.getValue().floatValue(), module.scaleOffY.getValue().floatValue(), module.scaleOffZ.getValue().floatValue());
            pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(module.rotationOffX.getValue().floatValue()));
            pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(module.rotationOffY.getValue().floatValue()));
            pose.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(module.rotationOffZ.getValue().floatValue()));
        }
    }

    @Inject(method={"method_3218"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$eatingAnimation(class_4587 pose, float partialTick, class_1306 arm, class_1799 stack, class_1657 player, CallbackInfo ci) {
        float progress;
        float useTicks;
        ViewModelModule module = ViewModelModule.getInstance();
        if (module == null || !module.isEnabled() || !module.eating.getValue().booleanValue()) {
            return;
        }
        ci.cancel();
        if (!player.method_6115() && module.eatAnimiDebug.getValue().booleanValue()) {
            useTicks = (float)player.field_6012 + partialTick;
            progress = 0.0f;
        } else {
            int duration = stack.method_7935((class_1309)player);
            if (duration <= 0) {
                duration = 32;
            }
            useTicks = (float)player.method_6014() - partialTick + 1.0f;
            progress = useTicks / (float)duration;
        }
        if (progress < 0.8f) {
            float jiggle = class_3532.method_15379((float)(class_3532.method_15362((double)(useTicks / 4.0f * (float)Math.PI)) * (module.eatFactor.getValue().floatValue() * 0.001f)));
            pose.method_46416(0.0f, jiggle, 0.0f);
        }
        float f = 1.0f - (float)Math.pow(progress, 27.0);
        int side = arm == class_1306.field_6183 ? 1 : -1;
        pose.method_46416(f * 0.6f * (float)side, f * -0.5f, 0.0f);
        pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees((float)side * f * 90.0f));
        pose.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(f * 10.0f));
        pose.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees((float)side * f * 30.0f));
    }

    @Redirect(method={"method_22976"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_7833;rotationDegrees(F)Lorg/joml/Quaternionf;"))
    private Quaternionf lalahack$noSway(class_7833 axis, float degrees) {
        ViewModelModule module = ViewModelModule.getInstance();
        if (module != null && module.isEnabled() && module.noSway.getValue().booleanValue()) {
            return new Quaternionf();
        }
        return axis.rotationDegrees(degrees);
    }
}

