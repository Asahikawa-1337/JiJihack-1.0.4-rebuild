/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10014
 *  net.minecraft.class_10017
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1665
 *  net.minecraft.class_1681
 *  net.minecraft.class_1683
 *  net.minecraft.class_1686
 *  net.minecraft.class_4604
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import me.alpha432.oyvey.features.modules.combat.AutoCrystalModule;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import me.alpha432.oyvey.features.modules.render.DeadESPModule;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import net.minecraft.class_10014;
import net.minecraft.class_10017;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1665;
import net.minecraft.class_1681;
import net.minecraft.class_1683;
import net.minecraft.class_1686;
import net.minecraft.class_4604;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_897.class})
public class MixinEntityRenderer {
    @Inject(method={"method_62354"}, at={@At(value="TAIL")})
    private void lalahack$noEntityEffects(class_1297 entity, class_10017 state, float partialTick, CallbackInfo ci) {
        NoRenderModule module;
        ChamsModule chams = ChamsModule.INSTANCE;
        if (chams != null && !DeadESPModule.isFakeEntity(entity)) {
            chams.markState(entity, state);
        }
        DeadESPModule.markAlphaState(entity, state, 255);
        CrystalChamsModule crystalChams = CrystalChamsModule.INSTANCE;
        if (crystalChams != null && entity instanceof class_1511) {
            class_1511 crystal = (class_1511)entity;
            if (state instanceof class_10014) {
                crystalChams.markState(crystal, state);
            }
        }
        if ((module = NoRenderModule.getInstance()) == null || !module.isEnabled()) {
            return;
        }
        if (module.entityFire.getValue().booleanValue()) {
            state.field_53335 = false;
        }
        if (module.invisible.getValue().booleanValue()) {
            state.field_53333 = false;
        }
    }

    @Inject(method={"method_3933(Lnet/minecraft/class_1297;Lnet/minecraft/class_4604;DDD)Z"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noEntityTypes(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        boolean hide;
        if (entity instanceof class_1511 && AutoCrystalModule.isHiddenCrystal(entity.method_5628())) {
            cir.setReturnValue(false);
            return;
        }
        NoRenderModule module = NoRenderModule.getInstance();
        if (module == null || !module.isEnabled()) {
            return;
        }
        boolean bl = hide = module.potions.getValue() != false && entity instanceof class_1686 || module.xp.getValue() != false && entity instanceof class_1683 || module.arrows.getValue() != false && entity instanceof class_1665 || module.eggs.getValue() != false && entity instanceof class_1681 || module.items.getValue() != false && entity instanceof class_1542;
        if (hide) {
            cir.setReturnValue(false);
        }
    }
}

