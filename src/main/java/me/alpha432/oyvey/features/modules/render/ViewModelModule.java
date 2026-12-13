/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.render;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1268;
import net.minecraft.class_9334;

public class ViewModelModule
extends Module {
    private static ViewModelModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.General);
    public final Setting<Boolean> noSway = this.bool("NoSway", true);
    public final Setting<Boolean> mainhandSwap = this.bool("MainhandSwap", false);
    public final Setting<Boolean> offhandSwap = this.bool("OffhandSwap", false);
    public final Setting<Float> scaleMainX = this.num("ScaleMainX", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> scaleMainY = this.num("ScaleMainY", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> scaleMainZ = this.num("ScaleMainZ", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionMainX = this.num("PositionMainX", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionMainY = this.num("PositionMainY", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionMainZ = this.num("PositionMainZ", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationMainX = this.num("RotationMainX", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationMainY = this.num("RotationMainY", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationMainZ = this.num("RotationMainZ", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<Float> scaleOffX = this.num("ScaleOffX", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> scaleOffY = this.num("ScaleOffY", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> scaleOffZ = this.num("ScaleOffZ", Float.valueOf(0.65f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionOffX = this.num("PositionOffX", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionOffY = this.num("PositionOffY", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> positionOffZ = this.num("PositionOffZ", Float.valueOf(0.0f), Float.valueOf(-3.0f), Float.valueOf(3.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationOffX = this.num("RotationOffX", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationOffY = this.num("RotationOffY", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<Float> rotationOffZ = this.num("RotationOffZ", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f));
    public final Setting<SwingAniMode> swingAniMode = this.mode("SwingAniMode", SwingAniMode.Vanilla);
    public final Setting<Boolean> slowAnimation = this.bool("SwingSpeed", true);
    public final Setting<Integer> slowAnimationVal = this.num("Value", Integer.valueOf(15), Integer.valueOf(1), Integer.valueOf(50), 1);
    public final Setting<Integer> swingRange = this.num("SwingRange", Integer.valueOf(100), Integer.valueOf(0), Integer.valueOf(100), 1);
    public final Setting<Boolean> swingX = this.bool("SwingX", true).description("Enable left/right swing translation in Custom mode.");
    public final Setting<Float> swingXScale = this.num("SwingXScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Left/right swing amplitude multiplier; 1 is vanilla.");
    public final Setting<Boolean> swingY = this.bool("SwingY", true).description("Enable up/down swing translation in Custom mode.");
    public final Setting<Float> swingYScale = this.num("SwingYScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Up/down swing amplitude multiplier; 1 is vanilla.");
    public final Setting<Boolean> swingZ = this.bool("SwingZ", true).description("Enable forward/back swing translation in Custom mode.");
    public final Setting<Float> swingZScale = this.num("SwingZScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Forward/back swing amplitude multiplier; 1 is vanilla.");
    public final Setting<Boolean> swingRotateX = this.bool("SwingRotateX", true).description("Enable pitch rotation during a Custom swing.");
    public final Setting<Float> swingRotateXScale = this.num("SwingRotateXScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Swing pitch amplitude multiplier; 1 is vanilla.");
    public final Setting<Boolean> swingRotateY = this.bool("SwingRotateY", true).description("Enable yaw rotation during a Custom swing.");
    public final Setting<Float> swingRotateYScale = this.num("SwingRotateYScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Swing yaw amplitude multiplier; 1 is vanilla. Keeps the resting grip unchanged.");
    public final Setting<Boolean> swingRotateZ = this.bool("SwingRotateZ", true).description("Enable roll rotation during a Custom swing.");
    public final Setting<Float> swingRotateZScale = this.num("SwingRotateZScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.01f)).description("Swing roll amplitude multiplier; 1 is vanilla.");
    public final Setting<Boolean> eating = this.bool("Eating", true);
    public final Setting<Boolean> eatAnimiDebug = this.bool("EatAnimiDebug", false);
    public final Setting<Boolean> eatingTranslate = this.bool("EatingTranslate", true);
    public final Setting<Float> eatingTranslateX = this.num("EatingTranslateX", Float.valueOf(-0.12000011f), Float.valueOf(-5.0f), Float.valueOf(5.0f), Float.valueOf(0.005f)).sliderRange(Float.valueOf(-0.5f), Float.valueOf(0.5f)).description("View-relative horizontal offset; positive moves right.");
    public final Setting<Float> eatingTranslateY = this.num("EatingTranslateY", Float.valueOf(-0.12000011f), Float.valueOf(-5.0f), Float.valueOf(5.0f), Float.valueOf(0.005f)).sliderRange(Float.valueOf(-0.5f), Float.valueOf(0.5f)).description("View-relative vertical offset; positive moves up.");
    public final Setting<Float> eatingTranslateZ = this.num("EatingTranslateZ", Float.valueOf(0.05f), Float.valueOf(-5.0f), Float.valueOf(5.0f), Float.valueOf(0.005f)).sliderRange(Float.valueOf(-0.5f), Float.valueOf(0.5f)).description("View-relative depth offset; positive moves closer, negative moves away.");
    public final Setting<Boolean> eatingRotate = this.bool("EatingRotate", true);
    public final Setting<Float> eatingRotateX = this.num("EatingRotateX", Float.valueOf(12.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(-45.0f), Float.valueOf(45.0f));
    public final Setting<Float> eatingRotateY = this.num("EatingRotateY", Float.valueOf(4.339996f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(-45.0f), Float.valueOf(45.0f));
    public final Setting<Float> eatingRotateZ = this.num("EatingRotateZ", Float.valueOf(17.349995f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(-45.0f), Float.valueOf(45.0f));
    public final Setting<Boolean> eatingScale = this.bool("EatingScale", true);
    public final Setting<Float> eatingScaleX = this.num("EatingScaleX", Float.valueOf(0.6f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(0.1f), Float.valueOf(1.5f));
    public final Setting<Float> eatingScaleY = this.num("EatingScaleY", Float.valueOf(0.6f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(0.1f), Float.valueOf(1.5f));
    public final Setting<Float> eatingScaleZ = this.num("EatingScaleZ", Float.valueOf(0.6f), Float.valueOf(0.1f), Float.valueOf(5.0f), Float.valueOf(0.01f)).sliderRange(Float.valueOf(0.1f), Float.valueOf(1.5f));
    public final Setting<Float> eatFactor = this.num("EatingFactor", Float.valueOf(6.2000003f), Float.valueOf(0.1f), Float.valueOf(500.0f), Float.valueOf(0.1f)).sliderRange(Float.valueOf(0.1f), Float.valueOf(20.0f));

    public ViewModelModule() {
        super("ViewModel", "First-person held item transform editor.", Module.Category.RENDER);
        INSTANCE = this;
        for (Setting setting : new Setting[]{this.noSway, this.mainhandSwap, this.offhandSwap, this.scaleMainX, this.scaleMainY, this.scaleMainZ, this.positionMainX, this.positionMainY, this.positionMainZ, this.rotationMainX, this.rotationMainY, this.rotationMainZ, this.scaleOffX, this.scaleOffY, this.scaleOffZ, this.positionOffX, this.positionOffY, this.positionOffZ, this.rotationOffX, this.rotationOffY, this.rotationOffZ}) {
            setting.setVisibility(v -> this.page.getValue() == Page.General);
        }
        for (Setting setting : new Setting[]{this.swingAniMode, this.slowAnimation, this.swingRange}) {
            setting.setVisibility(v -> this.page.getValue() == Page.Swing);
        }
        this.slowAnimationVal.setVisibility(v -> this.page.getValue() == Page.Swing && this.slowAnimation.getValue() != false);
        for (Setting setting : new Setting[]{this.swingX, this.swingY, this.swingZ, this.swingRotateX, this.swingRotateY, this.swingRotateZ}) {
            setting.setVisibility(v -> this.isCustomSwingPage());
        }
        this.swingXScale.setVisibility(v -> this.isCustomSwingPage() && this.swingX.getValue() != false);
        this.swingYScale.setVisibility(v -> this.isCustomSwingPage() && this.swingY.getValue() != false);
        this.swingZScale.setVisibility(v -> this.isCustomSwingPage() && this.swingZ.getValue() != false);
        this.swingRotateXScale.setVisibility(v -> this.isCustomSwingPage() && this.swingRotateX.getValue() != false);
        this.swingRotateYScale.setVisibility(v -> this.isCustomSwingPage() && this.swingRotateY.getValue() != false);
        this.swingRotateZScale.setVisibility(v -> this.isCustomSwingPage() && this.swingRotateZ.getValue() != false);
        this.eating.setVisibility(v -> this.page.getValue() == Page.Eating);
        for (Setting setting : new Setting[]{this.eatAnimiDebug, this.eatingTranslate, this.eatingRotate, this.eatingScale, this.eatFactor}) {
            setting.setVisibility(v -> this.page.getValue() == Page.Eating && this.eating.getValue() != false);
        }
        for (Setting setting : new Setting[]{this.eatingTranslateX, this.eatingTranslateY, this.eatingTranslateZ}) {
            setting.setVisibility(v -> this.page.getValue() == Page.Eating && this.eating.getValue() != false && this.eatingTranslate.getValue() != false);
        }
        for (Setting setting : new Setting[]{this.eatingRotateX, this.eatingRotateY, this.eatingRotateZ}) {
            setting.setVisibility(v -> this.page.getValue() == Page.Eating && this.eating.getValue() != false && this.eatingRotate.getValue() != false);
        }
        for (Setting setting : new Setting[]{this.eatingScaleX, this.eatingScaleY, this.eatingScaleZ}) {
            setting.setVisibility(v -> this.page.getValue() == Page.Eating && this.eating.getValue() != false && this.eatingScale.getValue() != false);
        }
    }

    private boolean isCustomSwingPage() {
        return this.page.getValue() == Page.Swing && this.swingAniMode.getValue() == SwingAniMode.Custom;
    }

    public boolean isEating(class_1268 hand) {
        return this.eating.getValue() != false && ViewModelModule.mc.field_1724 != null && ViewModelModule.mc.field_1724.method_6115() && hand == ViewModelModule.mc.field_1724.method_6058() && ViewModelModule.mc.field_1724.method_6030().method_57826(class_9334.field_50075);
    }

    public boolean isEatingDebug(class_1268 hand) {
        if (!this.eating.getValue().booleanValue() || !this.eatAnimiDebug.getValue().booleanValue() || ViewModelModule.mc.field_1724 == null) {
            return false;
        }
        if (ViewModelModule.mc.field_1724.method_6079().method_57826(class_9334.field_50075) && !ViewModelModule.mc.field_1724.method_6047().method_57826(class_9334.field_50075)) {
            return hand == class_1268.field_5810;
        }
        return hand == class_1268.field_5808;
    }

    public static ViewModelModule getInstance() {
        return INSTANCE;
    }

    public float getSwingProgress(float progress) {
        float limit = Math.clamp((float)this.swingRange.getValue().intValue() / 100.0f, 0.0f, 1.0f);
        if (limit >= 1.0f) {
            return progress;
        }
        if (limit <= 0.0f) {
            return 0.0f;
        }
        float phase = Math.clamp(progress, 0.0f, 1.0f);
        if (phase <= limit) {
            float t = phase / limit;
            return limit * (t + t * t - t * t * t);
        }
        float t = (phase - limit) / (1.0f - limit);
        return limit * (1.0f - t * t * (3.0f - 2.0f * t));
    }

    public static enum Page {
        General,
        Swing,
        Eating;

    }

    public static enum SwingAniMode {
        Vanilla,
        Smooth,
        Custom;

    }
}

