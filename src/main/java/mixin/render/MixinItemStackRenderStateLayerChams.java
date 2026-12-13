/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_10444$class_10445
 *  net.minecraft.class_10444$class_10446
 *  net.minecraft.class_11659
 *  net.minecraft.class_1921
 *  net.minecraft.class_4587
 *  net.minecraft.class_4722
 *  net.minecraft.class_777
 *  net.minecraft.class_811
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4722;
import net.minecraft.class_777;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_10444.class_10446.class}, priority=1500)
public class MixinItemStackRenderStateLayerChams {
    @WrapOperation(method={"method_65614"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73480(Lnet/minecraft/class_4587;Lnet/minecraft/class_811;III[ILjava/util/List;Lnet/minecraft/class_1921;Lnet/minecraft/class_10444$class_10445;)V")})
    private void lalahack$item(class_11659 collector, class_4587 poseStack, class_811 itemDisplayContext, int light, int overlay, int outlineColor, int[] tintLayers, List<class_777> quads, class_1921 renderType, class_10444.class_10445 foilType, Operation<Void> original) {
        if (RenderSystem.outputColorTextureOverride != null) {
            original.call(new Object[]{collector, poseStack, itemDisplayContext, light, overlay, outlineColor, tintLayers, quads, renderType, foilType});
            return;
        }
        ChamsModule module = ChamsModule.INSTANCE;
        if (module != null && module.shouldApplyItemColor() && itemDisplayContext.method_29998()) {
            int itemColor = module.getItemColor();
            float a = (float)(itemColor >> 24 & 0xFF) / 255.0f;
            float r = (float)(itemColor >> 16 & 0xFF) / 255.0f;
            float g = (float)(itemColor >> 8 & 0xFF) / 255.0f;
            float b = (float)(itemColor & 0xFF) / 255.0f;
            class_1921 targetType = a < 1.0f ? class_4722.method_29382() : renderType;
            collector.method_73483(poseStack, targetType, (pose, vertexConsumer) -> {
                for (class_777 quad : quads) {
                    vertexConsumer.method_22919(pose, quad, r, g, b, a, light, overlay);
                }
            });
        } else {
            original.call(new Object[]{collector, poseStack, itemDisplayContext, light, overlay, outlineColor, tintLayers, quads, renderType, foilType});
        }
    }
}

