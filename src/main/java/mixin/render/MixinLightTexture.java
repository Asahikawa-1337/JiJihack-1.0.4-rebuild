/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_11285
 *  net.minecraft.class_1309
 *  net.minecraft.class_765
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import java.awt.Color;
import me.alpha432.oyvey.features.modules.render.FullbrightModule;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.util.render.LightmapUtil;
import net.minecraft.class_11285;
import net.minecraft.class_1309;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_765.class})
public class MixinLightTexture {
    @Shadow
    @Final
    private class_11285 field_60112;
    @Shadow
    @Final
    private GpuTextureView field_60581;

    @Inject(method={"method_42596"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noDarkness(class_1309 entity, float gamma, float partialTick, CallbackInfoReturnable<Float> cir) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.darkness)) {
            cir.setReturnValue(Float.valueOf(0.0f));
        }
    }

    @Inject(method={"method_3313"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$fullbright(float partialTick, CallbackInfo ci) {
        if (!FullbrightModule.isFullbright() && !FullbrightModule.isModified()) {
            return;
        }
        LightmapUtil.setLightmap(this.field_60112, this.field_60581);
        Color color = FullbrightModule.isModified() ? FullbrightModule.getColor() : Color.WHITE;
        LightmapUtil.writeFullbright(color);
        ci.cancel();
    }
}

