/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4588
 *  net.minecraft.class_919
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package mixin.render;

import java.awt.Color;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import net.minecraft.class_4588;
import net.minecraft.class_919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_919.class})
public class MixinLightningBoltRenderer {
    @Redirect(method={"method_23183"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4588;method_22915(FFFF)Lnet/minecraft/class_4588;"))
    private static class_4588 lalahack$lightningColor(class_4588 consumer, float red, float green, float blue, float alpha) {
        AmbienceModule module = AmbienceModule.INSTANCE;
        if (module == null || !module.isEnabled() || !module.lightning.getValue().booleanValue()) {
            return consumer.method_22915(red, green, blue, alpha);
        }
        Color color = module.lightningColor.getValue();
        return consumer.method_22915((float)color.getRed() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getBlue() / 255.0f, (float)color.getAlpha() / 255.0f);
    }
}

