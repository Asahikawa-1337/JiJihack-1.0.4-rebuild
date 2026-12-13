/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import me.alpha432.oyvey.features.modules.combat.AntiRegearModule;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_465.class})
public abstract class MixinAbstractContainerScreenAutoRegear {
    @Inject(method={"method_25394"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$hideAutoRegearContainer(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (AutoRegearModule.shouldSilenceContainerScreen() || AntiRegearModule.shouldSilenceContainerScreen()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_25420"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$hideAutoRegearBackground(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (AutoRegearModule.shouldSilenceContainerScreen() || AntiRegearModule.shouldSilenceContainerScreen()) {
            ci.cancel();
        }
    }
}

