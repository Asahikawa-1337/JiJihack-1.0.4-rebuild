/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_11659
 *  net.minecraft.class_276
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 *  net.minecraft.class_759
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 */
package mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import me.alpha432.oyvey.util.render.IrisHandShaderCompat;
import net.minecraft.class_11659;
import net.minecraft.class_276;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_759.class})
public abstract class MixinHandShaderRenderer {
    @Unique
    private boolean lalahack$handMaskFailureLogged;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapMethod(method={"method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_746;I)V"})
    private void lalahack$renderShaderHands(float partialTick, class_4587 poseStack, class_11659 collector, class_746 player, int packedLight, Operation<Void> original) {
        block15: {
            GpuTextureView depthTarget;
            ShaderModule module = ShaderModule.getInstance();
            boolean captureHands = module != null && module.isEnabled() && module.hands.getValue() != false && OyVey.shaderManager != null;
            class_4587 maskPose = null;
            if (captureHands) {
                maskPose = new class_4587();
                maskPose.method_23760().method_66521(poseStack.method_23760());
            }
            original.call(new Object[]{Float.valueOf(partialTick), poseStack, collector, player, packedLight});
            if (!(captureHands && module.isEnabled() && module.hands.getValue().booleanValue())) {
                return;
            }
            class_276 target = OyVey.shaderManager.getHandMaskTarget();
            GpuTextureView colorTarget = target == null ? null : target.method_71639();
            GpuTextureView gpuTextureView = depthTarget = target == null || !target.field_1478 ? null : target.method_71640();
            if (colorTarget == null || target.field_1478 && depthTarget == null) {
                return;
            }
            GpuTextureView previousColor = RenderSystem.outputColorTextureOverride;
            GpuTextureView previousDepth = RenderSystem.outputDepthTextureOverride;
            try (IrisHandShaderCompat.Scope ignored = IrisHandShaderCompat.pauseShaderOverrides();){
                try {
                    RenderSystem.outputColorTextureOverride = colorTarget;
                    RenderSystem.outputDepthTextureOverride = depthTarget;
                    original.call(new Object[]{Float.valueOf(partialTick), maskPose, collector, player, packedLight});
                    OyVey.shaderManager.markHandMaskReady();
                }
                finally {
                    RenderSystem.outputColorTextureOverride = previousColor;
                    RenderSystem.outputDepthTextureOverride = previousDepth;
                }
                this.lalahack$handMaskFailureLogged = false;
            }
            catch (Throwable throwable) {
                if (this.lalahack$handMaskFailureLogged) break block15;
                this.lalahack$handMaskFailureLogged = true;
                OyVey.LOGGER.error("Failed to render the Earthhack hand shader mask", throwable);
            }
        }
    }
}

