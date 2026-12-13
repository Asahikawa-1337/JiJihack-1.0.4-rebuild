/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10774
 *  net.minecraft.class_1297
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2560
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.world;

import me.alpha432.oyvey.features.modules.movement.NoWebModule;
import net.minecraft.class_10774;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2560;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_2560.class})
public class MixinWebBlock {
    @Inject(method={"method_9548"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$applyNoWeb(class_2680 state, class_1937 level, class_2338 pos, class_1297 entity, class_10774 effectApplier, boolean ignored, CallbackInfo ci) {
        NoWebModule module = NoWebModule.INSTANCE;
        if (module == null || !module.affects(entity)) {
            return;
        }
        NoWebModule.Mode mode = module.mode.getValue();
        if (mode == NoWebModule.Mode.IGNORE) {
            ci.cancel();
            entity.method_38785();
        } else if (mode == NoWebModule.Mode.CUSTOM) {
            ci.cancel();
            entity.method_5844(state, new class_243(module.xzScale(), module.yScale(), module.xzScale()));
        }
    }
}

