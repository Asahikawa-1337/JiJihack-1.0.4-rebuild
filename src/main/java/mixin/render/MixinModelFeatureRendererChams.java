/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_11661$class_11670
 *  net.minecraft.class_11683
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_4618
 *  net.minecraft.class_630$class_593
 *  net.minecraft.class_630$class_618
 *  net.minecraft.class_9848
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Matrix4fStack
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import me.alpha432.oyvey.util.render.ChamsRenderQueue;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_11661;
import net.minecraft.class_11683;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4618;
import net.minecraft.class_630;
import net.minecraft.class_9848;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_11683.class})
public abstract class MixinModelFeatureRendererChams {
    @Shadow
    @Final
    private class_4587 field_61827;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"method_73000"}, at={@At(value="HEAD")}, cancellable=true)
    private <S> void lalahack$renderChams(class_11661.class_11670<S> submit, class_1921 renderType, class_4588 vertexConsumer, class_4618 outlineBuffer, class_4597.class_4598 bufferSource, CallbackInfo ci) {
        boolean isCrystal;
        ChamsModule module = ChamsModule.INSTANCE;
        CrystalChamsModule crystal = CrystalChamsModule.INSTANCE;
        boolean isChams = module != null && module.isEnabled() && module.isChamsState(submit.comp_4506()) && module.isBaseModel(submit.comp_4506(), submit.comp_4505());
        boolean bl = isCrystal = crystal != null && crystal.isEnabled() && crystal.isCrystalState(submit.comp_4506()) && crystal.isBaseModel(submit.comp_4506(), submit.comp_4505());
        if (!isChams && !isCrystal) {
            return;
        }
        if (ChamsRenderQueue.isActive() && ChamsRenderQueue.isShadowPass()) {
            return;
        }
        class_3879 model = submit.comp_4505();
        this.field_61827.method_22903();
        this.field_61827.method_23760().method_66521(submit.comp_4504());
        try {
            int outlineColor;
            
            boolean outline;
            boolean deferred = ChamsRenderQueue.isActive();
            if (deferred) {
                Matrix4fStack modelView = RenderSystem.getModelViewStack();
                this.field_61827.method_23760().method_23761().mulLocal((Matrix4fc)modelView);
                this.field_61827.method_23760().method_23762().mulLocal((Matrix3fc)modelView.normal(new Matrix3f()));
            }
            model.method_2819(submit.comp_4506());
            boolean fill = isChams ? module.shouldFill() : crystal.shouldFill();
            boolean bl2 = outline = isChams ? module.shouldOutline() : crystal.shouldOutline();
            boolean fillThroughWall = isChams ? module.throughWall.getValue() : !crystal.shouldFillDepth();
            boolean outlineThroughWall = isChams ? module.throughWall.getValue() : !crystal.shouldOutlineDepth();
            int fillColor = isChams ? module.getFillColor() : crystal.getFillColor();
            int n = outlineColor = isChams ? module.getOutlineColor() : crystal.getOutlineColor();
            if (fill) {
                this.renderFilled(model, deferred ? ChamsRenderQueue.buffer(false, !fillThroughWall) : bufferSource.method_73477(fillThroughWall ? Layers.quads() : class_12249.method_76023()), fillColor, isCrystal, crystal);
            }
            if (outline) {
                this.renderOutline(model, deferred ? ChamsRenderQueue.buffer(true, !outlineThroughWall) : bufferSource.method_73477(outlineThroughWall ? Layers.lines() : class_12249.method_76015()), outlineColor, isChams ? module.getLineWidth() : crystal.getLineWidth(), isCrystal, crystal);
            }
        }
        finally {
            this.field_61827.method_22909();
        }
        if (isChams ? module.shouldCancelVanilla() : crystal.shouldCancelVanilla()) {
            ci.cancel();
        }
    }

    private void renderFilled(class_3879 model, class_4588 consumer, int color, boolean isCrystal, CrystalChamsModule crystal) {
        if (class_9848.method_61320((int)color) == 0) {
            return;
        }
        model.method_63512().method_35745(this.field_61827, (pose, path, index, cube) -> {
            if (MixinModelFeatureRendererChams.isPlayerOuterLayer(path)) {
                return;
            }
            if (isCrystal && MixinModelFeatureRendererChams.shouldSkipFill(path, crystal)) {
                return;
            }
            float comp = isCrystal ? MixinModelFeatureRendererChams.getScaleCompensation(path, crystal) : 1.0f;
            this.field_61827.method_22903();
            if (comp != 1.0f) {
                this.field_61827.method_22905(comp, comp, comp);
            }
            class_4587.class_4665 currentPose = this.field_61827.method_23760();
            for (class_630.class_593 polygon : cube.field_3649) {
                for (class_630.class_618 vertex : polygon.comp_3184()) {
                    consumer.method_56824(currentPose, vertex.method_74250(), vertex.method_74251(), vertex.method_74252()).method_39415(color);
                }
            }
            this.field_61827.method_22909();
        });
    }

    private void renderOutline(class_3879 model, class_4588 consumer, int color, float width, boolean isCrystal, CrystalChamsModule crystal) {
        if (class_9848.method_61320((int)color) == 0) {
            return;
        }
        model.method_63512().method_35745(this.field_61827, (pose, path, index, cube) -> {
            if (MixinModelFeatureRendererChams.isPlayerOuterLayer(path)) {
                return;
            }
            if (isCrystal && MixinModelFeatureRendererChams.shouldSkipOutline(path, crystal)) {
                return;
            }
            float comp = isCrystal ? MixinModelFeatureRendererChams.getScaleCompensation(path, crystal) : 1.0f;
            this.field_61827.method_22903();
            if (comp != 1.0f) {
                this.field_61827.method_22905(comp, comp, comp);
            }
            class_4587.class_4665 currentPose = this.field_61827.method_23760();
            for (class_630.class_593 polygon : cube.field_3649) {
                class_630.class_618[] vertices = polygon.comp_3184();
                for (int i = 0; i < vertices.length; ++i) {
                    float dz;
                    float dy;
                    class_630.class_618 from = vertices[i];
                    class_630.class_618 to = vertices[(i + 1) % vertices.length];
                    float dx = to.method_74250() - from.method_74250();
                    float length = (float)Math.sqrt(dx * dx + (dy = to.method_74251() - from.method_74251()) * dy + (dz = to.method_74252() - from.method_74252()) * dz);
                    if (length == 0.0f) continue;
                    consumer.method_56824(currentPose, from.method_74250(), from.method_74251(), from.method_74252()).method_39415(color).method_60831(currentPose, dx / length, dy / length, dz / length).method_75298(width);
                    consumer.method_56824(currentPose, to.method_74250(), to.method_74251(), to.method_74252()).method_39415(color).method_60831(currentPose, dx / length, dy / length, dz / length).method_75298(width);
                }
            }
            this.field_61827.method_22909();
        });
    }

    private static float getScaleCompensation(String path, CrystalChamsModule crystal) {
        if (crystal == null) {
            return 1.0f;
        }
        String p = path.toLowerCase(Locale.ROOT);
        if (p.endsWith("cube") && !crystal.renderCore.getValue().booleanValue()) {
            return Math.max(0.01f, crystal.coreScale.getValue().floatValue()) / 1.0E-5f;
        }
        if (p.endsWith("inner_glass") && !crystal.renderInner.getValue().booleanValue()) {
            return Math.max(0.01f, crystal.innerScale.getValue().floatValue()) / 1.0E-5f;
        }
        if (p.endsWith("outer_glass") && !crystal.renderOuter.getValue().booleanValue()) {
            return Math.max(0.01f, crystal.outerScale.getValue().floatValue()) / 1.0E-5f;
        }
        if (p.contains("base") && !crystal.renderBase.getValue().booleanValue()) {
            return Math.max(0.01f, crystal.baseScale.getValue().floatValue()) / 1.0E-5f;
        }
        return 1.0f;
    }

    private static boolean shouldSkipFill(String path, CrystalChamsModule crystal) {
        if (crystal == null) {
            return false;
        }
        String p = path.toLowerCase(Locale.ROOT);
        if (p.contains("base")) {
            return crystal.fillBase.getValue() == false;
        }
        if (p.endsWith("cube")) {
            return crystal.fillCore.getValue() == false;
        }
        if (p.endsWith("inner_glass")) {
            return crystal.fillInner.getValue() == false;
        }
        if (p.endsWith("outer_glass")) {
            return crystal.fillOuter.getValue() == false;
        }
        return false;
    }

    private static boolean shouldSkipOutline(String path, CrystalChamsModule crystal) {
        if (crystal == null) {
            return false;
        }
        String p = path.toLowerCase(Locale.ROOT);
        if (p.contains("base")) {
            return crystal.outlineBase.getValue() == false;
        }
        if (p.endsWith("cube")) {
            return crystal.outlineCore.getValue() == false;
        }
        if (p.endsWith("inner_glass")) {
            return crystal.outlineInner.getValue() == false;
        }
        if (p.endsWith("outer_glass")) {
            return crystal.outlineOuter.getValue() == false;
        }
        return false;
    }

    private static boolean isPlayerOuterLayer(String path) {
        String value = path.toLowerCase(Locale.ROOT);
        return value.contains("hat") || value.contains("jacket") || value.contains("sleeve") || value.contains("pants");
    }
}

