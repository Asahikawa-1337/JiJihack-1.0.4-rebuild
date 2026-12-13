/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.entity;

import me.alpha432.oyvey.features.modules.player.GhostHandModule;
import me.alpha432.oyvey.util.GhostHandClipContext;
import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_1297.class})
public class MixinEntityGhostHand {
    @Inject(method={"method_5745"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$ghostHandBlocks(double range, float partialTick, boolean includeFluids, CallbackInfoReturnable<class_239> cir) {
        if (!GhostHandModule.ignoresBlocks()) {
            return;
        }
        class_1297 entity = (class_1297)(Object)this;
        if (entity != class_310.method_1551().method_1560()) {
            return;
        }
        class_243 from = entity.method_5836(partialTick);
        class_243 look = entity.method_5828(partialTick);
        class_243 to = from.method_1031(look.field_1352 * range, look.field_1351 * range, look.field_1350 * range);
        cir.setReturnValue(entity.method_73183().method_17742((class_3959)new GhostHandClipContext(from, to, includeFluids, entity)));
    }
}

