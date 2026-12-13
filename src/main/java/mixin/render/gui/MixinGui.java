/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_329.class})
public class MixinGui {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"method_1753"}, at={@At(value="RETURN")})
    public void render(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
        boolean debugOpen = Util.mc.field_61504.method_72776();
        if (debugOpen) {
            return;
        }
        if (OyVey.fontRenderManager != null) {
            OyVey.fontRenderManager.beginFrame();
            OyVey.fontRenderManager.beginHudBatch(context);
        }
        try {
            Render2DEvent event = new Render2DEvent(context, tickCounter.method_60637(true));
            Util.EVENT_BUS.post(event);
        }
        finally {
            if (OyVey.fontRenderManager != null) {
                OyVey.fontRenderManager.flushHudBatch();
            }
        }
    }

    @Inject(method={"method_1765"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noPotionIcons(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.potionsIcon)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_1746"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noPortal(class_332 graphics, float partialTick, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.portal)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_61980"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$noNausea(class_332 graphics, float partialTick, CallbackInfo ci) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module != null && NoRenderModule.option(module.nausea)) {
            ci.cancel();
        }
    }
}

