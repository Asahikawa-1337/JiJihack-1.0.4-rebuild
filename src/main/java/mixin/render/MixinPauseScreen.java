/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import java.awt.Color;
import java.util.Objects;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_433;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_433.class})
public abstract class MixinPauseScreen
extends class_437 {
    protected MixinPauseScreen(class_2561 component) {
        super(component);
    }

    @Inject(method={"method_25394"}, at={@At(value="RETURN")})
    private void lalahack$renderPoweredBy(class_332 guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        String line1 = "JiJihack";
        String line2 = "Powered By kiss_O_o";
        int w1 = this.field_22793.method_1727(line1);
        int w2 = this.field_22793.method_1727(line2);
        Objects.requireNonNull(this.field_22793);
        int fontH = 9;
        int paddingRight = 5;
        int paddingBottom = 4;
        int lineSpacing = 2;
        int y2 = this.field_22790 - paddingBottom - fontH;
        int y1 = y2 - fontH - lineSpacing;
        int x1 = this.field_22789 - paddingRight - w1;
        int x2 = this.field_22789 - paddingRight - w2;
        this.lalahack$drawBrightRainbowString(guiGraphics, line1, x1, y1, 0L);
        this.lalahack$drawBrightRainbowString(guiGraphics, line2, x2, y2, 180L);
    }

    @Unique
    private void lalahack$drawBrightRainbowString(class_332 graphics, String text, int startX, int y, long offsetMs) {
        long now = System.currentTimeMillis() + offsetMs;
        int curX = startX;
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            String ch = String.valueOf(c);
            float hue = (float)((now + (long)i * 65L) % 1300L) / 1300.0f;
            int color = Color.HSBtoRGB(hue, 0.48f, 1.0f);
            graphics.method_51433(this.field_22793, ch, curX, y, color, true);
            curX += this.field_22793.method_1727(ch);
        }
    }
}

