/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_239
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_636
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.class_9334
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.player;

import me.alpha432.oyvey.features.modules.player.MultiTaskModule;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_310.class})
public class MixinMinecraftMultiTask {
    @Shadow
    public class_746 field_1724;
    @Shadow
    public class_638 field_1687;
    @Shadow
    public class_636 field_1761;
    @Shadow
    public class_239 field_1765;
    @Shadow
    public int field_1771;

    @Inject(method={"method_1590"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$multiTaskContinueAttack(boolean breaking, CallbackInfo ci) {
        class_3965 hit;
        class_2338 pos;
        class_239 class_2392;
        if (!MultiTaskModule.isActive() || this.field_1724 == null || this.field_1687 == null || this.field_1761 == null || !this.field_1724.method_6115()) {
            return;
        }
        if (!breaking) {
            this.field_1771 = 0;
        }
        if (this.field_1771 > 0 || this.field_1724.method_5998(class_1268.field_5808).method_57826(class_9334.field_63631)) {
            ci.cancel();
            return;
        }
        if (breaking && (class_2392 = this.field_1765) instanceof class_3965 && !this.field_1687.method_8320(pos = (hit = (class_3965)class_2392).method_17777()).method_26215()) {
            class_2350 side = hit.method_17780();
            if (this.field_1761.method_2902(pos, side)) {
                this.field_1687.method_74254(pos, side);
                this.field_1724.method_6104(class_1268.field_5808);
            }
            ci.cancel();
            return;
        }
        this.field_1761.method_2925();
        ci.cancel();
    }
}

