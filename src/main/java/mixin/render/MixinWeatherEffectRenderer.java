/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12077
 *  net.minecraft.class_1920
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4597
 *  net.minecraft.class_5365
 *  net.minecraft.class_5819
 *  net.minecraft.class_761
 *  net.minecraft.class_765
 *  net.minecraft.class_9976
 *  net.minecraft.class_9976$class_9977
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.features.modules.render.WeatherModule;
import net.minecraft.class_12077;
import net.minecraft.class_1920;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4597;
import net.minecraft.class_5365;
import net.minecraft.class_5819;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_9976.class})
public class MixinWeatherEffectRenderer {
    @Inject(method={"method_62315(Lnet/minecraft/class_1937;IFLnet/minecraft/class_243;Lnet/minecraft/class_12077;)V"}, at={@At(value="RETURN")})
    private void lalahack$extractEarthhackWeather(class_1937 level, int ticks, float partialTicks, class_243 cameraPos, class_12077 state, CallbackInfo ci) {
        int radius;
        WeatherModule weather = OyVey.moduleManager.getModuleByClass(WeatherModule.class);
        if (weather == null || !weather.isEnabled()) {
            return;
        }
        state.field_63104 = radius = class_310.method_1551().field_1690.method_75329().method_41753() == class_5365.field_25427 ? 5 : 10;
        state.field_63103 = weather.strength.getValue().floatValue();
        state.field_63101.clear();
        state.field_63102.clear();
        int centerX = class_3532.method_15357((double)cameraPos.field_1352);
        int centerY = class_3532.method_15357((double)cameraPos.field_1351);
        int centerZ = class_3532.method_15357((double)cameraPos.field_1350);
        int configuredHeight = weather.height.getValue();
        class_2338.class_2339 mutable = new class_2338.class_2339();
        class_5819 random = class_5819.method_43047();
        for (int z = centerZ - radius; z <= centerZ + radius; ++z) {
            for (int x = centerX - radius; x <= centerX + radius; ++x) {
                if (!level.method_8398().method_12123(x >> 4, z >> 4)) continue;
                int top = centerY + radius;
                int bottom = Math.max(level.method_31607(), Math.min(centerY - radius, configuredHeight));
                if (top <= bottom) {
                    top = bottom + 16;
                }
                int seed = x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761;
                random.method_43052((long)seed);
                int light = class_761.method_23794((class_1920)level, (class_2338)mutable.method_10103(x, Math.max(centerY, configuredHeight), z));
                if (weather.snow.getValue().booleanValue()) {
                    float time = (float)(ticks & 0x1FF) + partialTicks;
                    float u = (float)(random.method_43058() * (double)((float)centerY + time) * 0.01 * random.method_43059());
                    float v = (float)((double)(-((float)(ticks & 0x1FF) + partialTicks)) / 512.0 + random.method_43058() * (double)((float)centerY + time) * random.method_43059() * 0.001);
                    int snowLight = class_765.method_23687((int)((class_765.method_24186((int)light) * 3 + 15) / 4), (int)((class_765.method_24187((int)light) * 3 + 15) / 4));
                    state.field_63102.add(new class_9976.class_9977(x, z, bottom, top, u, v, snowLight));
                    continue;
                }
                int offset = ticks + seed & 0x1F;
                float scroll = -(((float)offset + partialTicks) / 32.0f) * (3.0f + random.method_43057());
                state.field_63101.add(new class_9976.class_9977(x, z, bottom, top, 0.0f, scroll % 32.0f, light));
            }
        }
    }

    @Inject(method={"method_62320(Lnet/minecraft/class_4597;Lnet/minecraft/class_243;Lnet/minecraft/class_12077;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noWeather(class_4597 buffer, class_243 cameraPos, class_12077 state, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.weather)) {
            ci.cancel();
        }
    }
}

