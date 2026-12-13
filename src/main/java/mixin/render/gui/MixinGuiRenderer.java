/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.minecraft.class_11228
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import java.awt.Color;
import me.alpha432.oyvey.features.modules.render.FullbrightModule;
import me.alpha432.oyvey.util.render.LightmapUtil;
import net.minecraft.class_11228;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_11228.class})
public class MixinGuiRenderer {
    @Inject(method={"method_70890"}, at={@At(value="HEAD")})
    private void lalahack$resetFullbrightForGui(GpuBufferSlice gpuBufferSlice, CallbackInfo ci) {
        if (MixinGuiRenderer.isFullbrightLightmapActive() && class_310.method_1551().field_1687 != null) {
            LightmapUtil.writeFullbright(Color.WHITE);
        }
    }

    @Inject(method={"method_70890"}, at={@At(value="TAIL")})
    private void lalahack$restoreFullbrightAfterGui(GpuBufferSlice gpuBufferSlice, CallbackInfo ci) {
        if (MixinGuiRenderer.isFullbrightLightmapActive() && class_310.method_1551().field_1687 != null) {
            LightmapUtil.writeFullbright(FullbrightModule.isModified() ? FullbrightModule.getColor() : Color.WHITE);
        }
    }

    private static boolean isFullbrightLightmapActive() {
        return (FullbrightModule.isFullbright() || FullbrightModule.isModified()) && LightmapUtil.isAvailable();
    }
}

