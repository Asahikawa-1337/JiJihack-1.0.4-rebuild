/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.sugar.Local
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.class_10151
 *  net.minecraft.class_11658
 *  net.minecraft.class_11659
 *  net.minecraft.class_12076
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_2960
 *  net.minecraft.class_3695
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_761
 *  net.minecraft.class_7833
 *  net.minecraft.class_9779
 *  net.minecraft.class_9922
 *  net.minecraft.class_9975
 *  org.joml.Matrix4f
 *  org.joml.Quaternionfc
 *  org.joml.Vector4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.event.impl.render.RenderBlockOutlineEvent;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.features.modules.render.DeadESPModule;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import me.alpha432.oyvey.util.render.ShaderSkyRenderer;
import me.alpha432.oyvey.util.traits.Util;
import mixin.render.AccessorLevelRenderer;
import net.minecraft.class_10151;
import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_12076;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_3695;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_761;
import net.minecraft.class_7833;
import net.minecraft.class_9779;
import net.minecraft.class_9922;
import net.minecraft.class_9975;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_761.class})
public class MixinLevelRenderer {
    private static final class_2960 ENTITY_OUTLINE_POST_CHAIN = class_2960.method_60655((String)"minecraft", (String)"entity_outline");

    @Inject(method={"method_22710"}, at={@At(value="HEAD")})
    private void lalahack$captureSkyProjection(class_9922 allocator, class_9779 tickCounter, boolean renderBlockOutline, class_4184 camera, Matrix4f positionMatrix, Matrix4f matrix4f, Matrix4f projectionMatrix, GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        ShaderSkyRenderer.setViewProjection(positionMatrix, matrix4f);
    }

    @WrapMethod(method={"method_62215"})
    private static void lalahack$renderPeakSky(GpuBufferSlice fogBuffer, class_12076 state, class_9975 renderer, Operation<Void> original) {
        AmbienceModule module = AmbienceModule.INSTANCE;
        if (module != null && module.isEnabled() && module.isNewSkySelected()) {
            RenderSystem.setShaderFog((GpuBufferSlice)fogBuffer);
            if (ShaderSkyRenderer.renderNew(module, () -> original.call(new Object[]{fogBuffer, state, renderer}))) {
                return;
            }
        }
        original.call(new Object[]{fogBuffer, state, renderer});
    }

    @Inject(method={"method_62215"}, at={@At(value="HEAD")}, cancellable=true)
    private static void lalahack$renderShaderSky(GpuBufferSlice fogBuffer, class_12076 state, class_9975 renderer, CallbackInfo ci) {
        AmbienceModule ambience = AmbienceModule.INSTANCE;
        if (ambience == null || !ambience.isEnabled() || !ambience.sky.getValue().booleanValue() || ambience.skyMode.getValue() == AmbienceModule.SkyMode.COLOR || ambience.skyMode.getValue() == AmbienceModule.SkyMode.New) {
            return;
        }
        if (ambience.skyMode.getValue() == AmbienceModule.SkyMode.TEXTURE && !ShaderSkyRenderer.isIrisActive()) {
            return;
        }
        if (ambience.skyMode.getValue() == AmbienceModule.SkyMode.SHADER && ambience.shaderStyle.getValue() == AmbienceModule.ShaderStyle.BLACKHOLE2) {
            ci.cancel();
            return;
        }
        if (ShaderSkyRenderer.render(ambience, ambience.skyMode.getValue() == AmbienceModule.SkyMode.SHADER)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_62214"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_11532;method_72170(Lnet/minecraft/class_11531;Lnet/minecraft/class_12137;)V", ordinal=0, shift=At.Shift.AFTER)})
    private void lalahack$renderBlackHoleAfterOpaqueTerrain(CallbackInfo ci) {
        AmbienceModule ambience = AmbienceModule.INSTANCE;
        if (ambience != null && ambience.isEnabled() && ambience.sky.getValue().booleanValue() && ambience.skyMode.getValue() == AmbienceModule.SkyMode.SHADER && ambience.shaderStyle.getValue() == AmbienceModule.ShaderStyle.BLACKHOLE2) {
            ShaderSkyRenderer.renderBlackHole2(ambience, null, null);
        }
    }

    @Inject(method={"method_72916"}, at={@At(value="HEAD")})
    private void lalahack$submitDeadEspGhosts(class_4587 pose, class_11658 levelState, class_11659 collector, CallbackInfo ci) {
        DeadESPModule.onSubmitEntities(pose, levelState.field_63082, collector);
    }

    @Inject(method={"method_62210"}, at={@At(value="HEAD")}, cancellable=true)
    public void renderBlockOutline(class_4597.class_4598 bufferSource, class_4587 poseStack, boolean bl, class_11658 levelRenderState, CallbackInfo ci) {
        if (Util.EVENT_BUS.post(new RenderBlockOutlineEvent())) {
            ci.cancel();
        }
    }

    @Inject(method={"method_22710"}, at={@At(value="RETURN")})
    private void render(class_9922 allocator, class_9779 tickCounter, boolean renderBlockOutline, class_4184 camera, Matrix4f positionMatrix, Matrix4f matrix4f, Matrix4f projectionMatrix, GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky, CallbackInfo ci, @Local class_3695 profiler) {
        class_4587 stack = new class_4587();
        stack.method_22903();
        stack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(Util.mc.field_1773.method_19418().method_19329()));
        stack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(Util.mc.field_1773.method_19418().method_19330() + 180.0f));
        profiler.method_15396("oyvey-render-3d");
        Render3DEvent event = new Render3DEvent(stack, tickCounter.method_60637(true));
        Util.EVENT_BUS.post(event);
        stack.method_22909();
        profiler.method_15407();
        AmbienceModule ambience = AmbienceModule.INSTANCE;
        if (ambience != null && ambience.isEnabled() && ambience.bloom.getValue().booleanValue() && OyVey.shaderManager != null) {
            OyVey.shaderManager.renderAmbienceBloom(ambience.blur.getValue().floatValue(), ambience.intensity.getValue().floatValue());
        }
    }

    @Redirect(method={"method_22710"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_10151;method_62941(Lnet/minecraft/class_2960;Ljava/util/Set;)Lnet/minecraft/class_279;"))
    private class_279 lalahack$skipVanillaOutlinePost(class_10151 shaderManager, class_2960 identifier, Set<class_2960> targets) {
        if (ENTITY_OUTLINE_POST_CHAIN.equals((Object)identifier) && ShaderModule.isActive()) {
            return null;
        }
        return shaderManager.method_62941(identifier, targets);
    }

    @Inject(method={"method_3254"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$renderEarthhackOutline(CallbackInfo ci) {
        ShaderModule module = ShaderModule.getInstance();
        if (module == null || !module.isEnabled() || OyVey.shaderManager == null) {
            return;
        }
        class_761 renderer = (class_761)(Object)this;
        class_276 target = ((AccessorLevelRenderer)renderer).lalahack$getPersistentEntityOutlineTarget();
        if (OyVey.shaderManager.renderEntityOutline(module, target)) {
            ci.cancel();
        }
    }
}

