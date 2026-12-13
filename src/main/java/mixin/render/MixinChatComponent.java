/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.class_2561
 *  net.minecraft.class_303
 *  net.minecraft.class_303$class_7590
 *  net.minecraft.class_310
 *  net.minecraft.class_338
 *  net.minecraft.class_338$class_12233
 *  net.minecraft.class_3532
 *  net.minecraft.class_7469
 *  net.minecraft.class_7591
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package mixin.render;

import com.llamalad7.mixinextras.sugar.Local;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.ducks.render.IChatComponent;
import me.alpha432.oyvey.features.modules.misc.ChatModule;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_310;
import net.minecraft.class_338;
import net.minecraft.class_3532;
import net.minecraft.class_7469;
import net.minecraft.class_7591;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_338.class})
public abstract class MixinChatComponent
implements IChatComponent {
    @Final
    @Shadow
    private class_310 field_2062;
    @Final
    @Shadow
    private List<class_303> field_2061;
    @Final
    @Shadow
    private List<class_303.class_7590> field_2064;
    @Shadow
    private int field_2066;
    @Shadow
    private boolean field_2067;
    @Unique
    private int lalahack$scrollBeforeMessage;
    @Unique
    private class_338.class_12233 lalahack$currentAccess;
    @Unique
    private float lalahack$currentXOffset;
    @Unique
    private static final Map<class_303.class_7590, Long> lalahack$animStartTimes = Collections.synchronizedMap(new WeakHashMap());

    @Shadow
    private void method_44813() {
    }

    @Shadow
    public abstract int method_1813();

    @Inject(method={"method_71990"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$protectForEachLine(@Coerce Object alphaCalculator, @Coerce Object lineConsumer, CallbackInfoReturnable<Integer> cir) {
        if (this.field_2064 == null || this.field_2064.isEmpty()) {
            this.field_2066 = 0;
            cir.setReturnValue(0);
            return;
        }
        int maxScroll = Math.max(0, this.field_2064.size() - this.method_1813());
        if (this.field_2066 < 0 || this.field_2066 > maxScroll) {
            this.field_2066 = class_3532.method_15340((int)this.field_2066, (int)0, (int)maxScroll);
        }
    }

    @Inject(method={"method_1808"}, at={@At(value="RETURN")})
    private void lalahack$onClearMessages(boolean bl, CallbackInfo ci) {
        this.field_2066 = 0;
        this.lalahack$scrollBeforeMessage = 0;
        lalahack$animStartTimes.clear();
    }

    @Inject(method={"method_1805(Lnet/minecraft/class_338$class_12233;IIZ)V"}, at={@At(value="HEAD")})
    private void lalahack$captureAccess(class_338.class_12233 chatGraphicsAccess, int i, int j, boolean bl, CallbackInfo ci) {
        this.lalahack$currentAccess = chatGraphicsAccess;
        this.lalahack$currentXOffset = 0.0f;
    }

    @Inject(method={"method_1805(Lnet/minecraft/class_338$class_12233;IIZ)V"}, at={@At(value="RETURN")})
    private void lalahack$releaseAccess(class_338.class_12233 chatGraphicsAccess, int i, int j, boolean bl, CallbackInfo ci) {
        this.lalahack$currentAccess = null;
        this.lalahack$currentXOffset = 0.0f;
    }

    @Inject(method={"method_71990"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_338$class_11511;accept(Lnet/minecraft/class_303$class_7590;IF)V")})
    private void lalahack$beforeLineAccept(@Coerce Object alphaCalculator, @Coerce Object lineConsumer, CallbackInfoReturnable<Integer> cir, @Local class_303.class_7590 line) {
        if (this.lalahack$currentAccess == null || line == null) {
            return;
        }
        ChatModule module = OyVey.moduleManager.getModuleByClass(ChatModule.class);
        if (module == null || !module.isEnabled() || !module.animation.getValue().booleanValue()) {
            return;
        }
        if (this.field_2062.field_1705.method_1738() - line.comp_895() > 10) {
            return;
        }
        long animStart = lalahack$animStartTimes.computeIfAbsent(line, l -> System.currentTimeMillis());
        long elapsed = System.currentTimeMillis() - animStart;
        long animDuration = 300L;
        if (elapsed >= 0L && elapsed < animDuration) {
            float xOffset;
            double progress = (double)elapsed / (double)animDuration;
            double ease = 1.0 - Math.pow(1.0 - progress, 3.0);
            double fade = 1.0 - ease;
            this.lalahack$currentXOffset = xOffset = (float)(fade * -50.0);
            this.lalahack$currentAccess.method_75811(matrix -> matrix.translate(xOffset, 0.0f));
        } else {
            this.lalahack$currentXOffset = 0.0f;
        }
    }

    @Inject(method={"method_71990"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_338$class_11511;accept(Lnet/minecraft/class_303$class_7590;IF)V", shift=At.Shift.AFTER)})
    private void lalahack$afterLineAccept(@Coerce Object alphaCalculator, @Coerce Object lineConsumer, CallbackInfoReturnable<Integer> cir) {
        if (this.lalahack$currentAccess != null && this.lalahack$currentXOffset != 0.0f) {
            float revert = -this.lalahack$currentXOffset;
            this.lalahack$currentAccess.method_75811(matrix -> matrix.translate(revert, 0.0f));
            this.lalahack$currentXOffset = 0.0f;
        }
    }

    @Inject(method={"method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"}, at={@At(value="HEAD")})
    private void lalahack$rememberScroll(class_2561 component, class_7469 messageSignature, class_7591 guiMessageTag, CallbackInfo ci) {
        this.lalahack$scrollBeforeMessage = this.field_2066;
    }

    @Inject(method={"method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"}, at={@At(value="RETURN")})
    private void lalahack$restoreScroll(class_2561 component, class_7469 messageSignature, class_7591 guiMessageTag, CallbackInfo ci) {
        ChatModule module = OyVey.moduleManager.getModuleByClass(ChatModule.class);
        if (module != null && module.isEnabled() && module.antiScroll.getValue().booleanValue() && this.lalahack$scrollBeforeMessage > 0) {
            if (this.field_2064 == null || this.field_2064.isEmpty()) {
                this.field_2066 = 0;
            } else {
                int maxScroll = Math.max(0, this.field_2064.size() - this.method_1813());
                this.field_2066 = class_3532.method_15340((int)this.lalahack$scrollBeforeMessage, (int)0, (int)maxScroll);
                this.field_2067 = true;
            }
        }
    }

    @ModifyVariable(method={"method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"}, at=@At(value="HEAD"), argsOnly=true)
    private class_2561 lalahack$timestamp(class_2561 message) {
        ChatModule module = OyVey.moduleManager.getModuleByClass(ChatModule.class);
        if (module != null && module.isEnabled() && module.timeStamps.getValue().booleanValue() && message != null) {
            return class_2561.method_43470((String)("[" + String.valueOf(LocalTime.now().withNano(0)) + "] ")).method_10852(message);
        }
        return message;
    }

    @Override
    public void lalahack$addMessage(class_303 message) {
        if (this.field_2062 != null && !this.field_2062.method_18854()) {
            this.field_2062.execute(() -> this.lalahack$addMessage(message));
            return;
        }
        this.field_2061.add(0, message);
        this.method_44813();
    }

    @Override
    public void lalahack$removeMessage(class_7469 signature) {
        if (this.field_2062 != null && !this.field_2062.method_18854()) {
            this.field_2062.execute(() -> this.lalahack$removeMessage(signature));
            return;
        }
        this.field_2061.removeIf(message -> signature.equals((Object)message.comp_915()));
        this.method_44813();
    }
}

