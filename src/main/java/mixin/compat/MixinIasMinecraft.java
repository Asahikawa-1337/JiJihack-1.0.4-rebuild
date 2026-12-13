/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.compat;

import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.util.compat.IasAccountCompat;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"ru/vidtu/ias/IASMinecraft"}, remap=false)
public class MixinIasMinecraft {
    @Inject(method={"onDraw"}, at={@At(value="HEAD")}, cancellable=true, require=0, remap=false)
    private static void lalahack$hideIasAccountLine(class_437 screen, class_327 font, class_332 graphics, CallbackInfo ci) {
        if (!(screen instanceof class_442) || !ClientSetting.isMainMenuBottomLeft()) {
            return;
        }
        IasAccountCompat.markIntercepted();
        ci.cancel();
    }
}

