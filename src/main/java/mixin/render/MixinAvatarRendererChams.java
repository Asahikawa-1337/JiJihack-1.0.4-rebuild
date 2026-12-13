/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1007
 *  net.minecraft.class_1058
 *  net.minecraft.class_11659
 *  net.minecraft.class_1921
 *  net.minecraft.class_4587
 *  net.minecraft.class_630
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.render.ChamsModule;
import net.minecraft.class_1007;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1007.class})
public class MixinAvatarRendererChams {
    @Redirect(method={"method_23205"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11659;method_73491(Lnet/minecraft/class_630;Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;IILnet/minecraft/class_1058;)V"))
    private void lalahack$hand(class_11659 collector, class_630 part, class_4587 pose, class_1921 type, int light, int overlay, class_1058 sprite) {
        ChamsModule module = ChamsModule.INSTANCE;
        if (module != null && module.shouldApplyHandColor()) {
            collector.method_73494(part, pose, type, light, overlay, sprite, false, false, module.getHandColor(), null, 0);
        } else {
            collector.method_73491(part, pose, type, light, overlay, sprite);
        }
    }
}

