/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_4264
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import me.alpha432.oyvey.util.render.menu.MainMenuShaderRenderer;
import net.minecraft.class_332;
import net.minecraft.class_4264;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_4264.class})
public abstract class MixinAbstractButton {
    @Inject(method={"method_75794"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$drawEarthhackTitleButton(class_332 graphics, CallbackInfo ci) {
        class_4264 button = (class_4264)(Object)this;
        if (MainMenuShaderRenderer.drawButton(graphics, button.method_46426(), button.method_46427(), button.method_25368(), button.method_25364(), button.method_75798())) {
            ci.cancel();
        }
    }
}

