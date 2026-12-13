/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1735
 *  net.minecraft.class_332
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import me.alpha432.oyvey.features.modules.misc.TooltipsModule;
import net.minecraft.class_1735;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_465.class})
public abstract class MixinAbstractContainerScreenTooltip {
    @Shadow
    protected class_1735 field_2787;

    @Inject(method={"method_2380"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$renderShulkerTooltip(class_332 graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.field_2787 != null && this.field_2787.method_7681() && TooltipsModule.renderHoveredShulker(graphics, this.field_2787.method_7677(), mouseX, mouseY)) {
            ci.cancel();
        }
    }
}

