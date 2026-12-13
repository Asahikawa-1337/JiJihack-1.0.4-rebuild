/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.util.input.ImeOverlay;
import me.alpha432.oyvey.util.render.menu.MainMenuShaderRenderer;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_437.class})
public abstract class MixinScreen {
    @Shadow
    @Final
    protected class_310 field_22787;

    @Shadow
    public abstract boolean method_25421();

    @Inject(method={"method_25420"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noInGameScreenBackground(class_332 guiGraphics, int i, int j, float f, CallbackInfo ci) {
        if (this.field_22787.field_1687 != null && this.lalahack$shouldCancelScreenBackground()) {
            this.field_22787.field_1705.method_72738();
            ci.cancel();
        }
    }

    @Inject(method={"method_52752"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noTransparentBackground(class_332 guiGraphics, CallbackInfo ci) {
        if (this.field_22787.field_1687 != null && this.lalahack$shouldCancelScreenBackground()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_57734"}, at={@At(value="HEAD")}, cancellable=true)
    private void didahack$skipVanillaMenuBlur(class_332 graphics, CallbackInfo ci) {
        if (MainMenuShaderRenderer.isMenuBackgroundActive() || this.field_22787.field_1687 != null && this.method_25421() && NoRenderModule.noPauseBackground()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_57735(Lnet/minecraft/class_332;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void didahack$skipVanillaMenuTexture(class_332 graphics, CallbackInfo ci) {
        if (MainMenuShaderRenderer.isMenuBackgroundActive() || this.field_22787.field_1687 != null && this.method_25421() && NoRenderModule.noPauseBackground()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_47413"}, at={@At(value="RETURN")})
    private void lalahack$drawImeOverlay(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ImeOverlay.render(graphics);
    }

    @Inject(method={"method_57728"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$drawEarthhackTitleBackground(class_332 graphics, float partialTick, CallbackInfo ci) {
        if (MainMenuShaderRenderer.drawTitleBackground(graphics)) {
            ci.cancel();
        }
    }

    @Unique
    private boolean lalahack$shouldCancelScreenBackground() {
        boolean isContainer = (Object)this instanceof class_465;
        boolean isPause = this.method_25421();
        return isContainer && NoRenderModule.noContainerBackground() || isPause && NoRenderModule.noPauseBackground();
    }
}

