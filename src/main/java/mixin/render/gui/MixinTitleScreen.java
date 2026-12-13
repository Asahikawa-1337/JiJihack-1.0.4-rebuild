/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_5250
 *  net.minecraft.class_7077
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.MainMenuLoadingScreen;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.util.compat.IasAccountCompat;
import me.alpha432.oyvey.util.render.menu.MainMenuShaderRenderer;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_5250;
import net.minecraft.class_7077;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_442.class})
public abstract class MixinTitleScreen
extends class_437 {
    @Unique
    private int lalahack$menuBottom = -1;
    @Unique
    private boolean lalahack$bottomLeftApplied;
    @Unique
    private Set<class_339> lalahack$knownWidgets;
    @Unique
    private int lalahack$shiftX;
    @Unique
    private int lalahack$shiftY;
    @Unique
    private Set<class_339> lalahack$shiftedWidgets;

    protected MixinTitleScreen(class_2561 component) {
        super(component);
    }

    @Inject(method={"method_25426"}, at={@At(value="TAIL")})
    private void lalahack$showEarthhackLoadingTransition(CallbackInfo ci) {
        this.lalahack$applyBottomLeftLayout();
        if (MainMenuShaderRenderer.claimLoadingScreen()) {
            class_310.method_1551().method_1507((class_437)new MainMenuLoadingScreen(this));
        }
    }

    @Inject(method={"method_25393"}, at={@At(value="TAIL")})
    private void lalahack$syncBottomLeftLayout(CallbackInfo ci) {
        boolean wanted = ClientSetting.isMainMenuBottomLeft();
        if (wanted == this.lalahack$bottomLeftApplied) {
            return;
        }
        if (wanted) {
            this.lalahack$applyBottomLeftLayout();
        } else {
            this.lalahack$revertBottomLeftLayout();
        }
    }

    @Unique
    private void lalahack$revertBottomLeftLayout() {
        this.lalahack$bottomLeftApplied = false;
        if (this.lalahack$shiftedWidgets != null) {
            for (class_339 widget : this.lalahack$shiftedWidgets) {
                widget.method_46421(widget.method_46426() - this.lalahack$shiftX);
                widget.method_46419(widget.method_46427() - this.lalahack$shiftY);
            }
            this.lalahack$shiftedWidgets.clear();
        }
        this.lalahack$shiftX = 0;
        this.lalahack$shiftY = 0;
        this.lalahack$menuBottom = -1;
    }

    @Unique
    private void lalahack$applyBottomLeftLayout() {
        this.lalahack$bottomLeftApplied = ClientSetting.isMainMenuBottomLeft();
        this.lalahack$menuBottom = -1;
        this.lalahack$shiftX = 0;
        this.lalahack$shiftY = 0;
        if (this.lalahack$knownWidgets == null) {
            this.lalahack$knownWidgets = Collections.newSetFromMap(new IdentityHashMap());
        }
        this.lalahack$knownWidgets.clear();
        if (this.lalahack$shiftedWidgets == null) {
            this.lalahack$shiftedWidgets = Collections.newSetFromMap(new IdentityHashMap());
        }
        this.lalahack$shiftedWidgets.clear();
        if (!this.lalahack$bottomLeftApplied) {
            return;
        }
        ArrayList<class_339> panel = new ArrayList<class_339>();
        int center = this.field_22789 / 2;
        int top = this.field_22790 / 4;
        for (class_364 child : this.method_25396()) {
            class_339 widget;
            if (!(child instanceof class_339) || (widget = (class_339)child) instanceof class_7077 || widget.method_46427() < top || widget.method_46426() < center - 160 || widget.method_55442() > center + 160) continue;
            panel.add(widget);
        }
        this.lalahack$snapshotWidgets();
        if (panel.isEmpty()) {
            return;
        }
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (class_339 widget : panel) {
            minX = Math.min(minX, widget.method_46426());
            minY = Math.min(minY, widget.method_46427());
            maxX = Math.max(maxX, widget.method_55442());
            maxY = Math.max(maxY, widget.method_55443());
        }
        int margin = 6;
        int dx = margin - minX;
        int dy = this.field_22790 - this.lalahack$bottomReserve() - maxY;
        dy = Math.max(dy, -minY);
        dx = Math.min(dx, this.field_22789 - margin - maxX);
        for (class_339 widget : panel) {
            widget.method_46421(widget.method_46426() + dx);
            widget.method_46419(widget.method_46427() + dy);
            this.lalahack$shiftedWidgets.add(widget);
        }
        this.lalahack$menuBottom = maxY + dy;
        this.lalahack$shiftX = dx;
        this.lalahack$shiftY = dy;
    }

    @Unique
    private void lalahack$snapshotWidgets() {
        for (class_364 child : this.method_25396()) {
            if (!(child instanceof class_339)) continue;
            class_339 widget = (class_339)child;
            this.lalahack$knownWidgets.add(widget);
        }
    }

    @Inject(method={"method_25394"}, at={@At(value="HEAD")})
    private void lalahack$shiftLateMenuWidgets(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!this.lalahack$bottomLeftApplied || this.lalahack$knownWidgets == null) {
            return;
        }
        int center = this.field_22789 / 2;
        int top = this.field_22790 / 4;
        for (class_364 child : this.method_25396()) {
            class_339 widget;
            if (!(child instanceof class_339) || !this.lalahack$knownWidgets.add(widget = (class_339)child) || widget instanceof class_7077 || widget.method_46427() < top || widget.method_46426() < center - 160 || widget.method_55442() > center + 160) continue;
            widget.method_46421(widget.method_46426() + this.lalahack$shiftX);
            widget.method_46419(widget.method_46427() + this.lalahack$shiftY);
            this.lalahack$shiftedWidgets.add(widget);
        }
    }

    @Unique
    private int lalahack$bottomReserve() {
        Objects.requireNonNull(this.field_22793);
        return 9 * 3 + 12;
    }

    @Redirect(method={"method_25394"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)V"))
    private void lalahack$cancelVersionDraw(class_332 instance, class_327 font, String text, int x, int y, int color) {
    }

    @Inject(method={"method_25394"}, at={@At(value="RETURN")})
    private void lalahack$renderBottomLeftBrand(class_332 guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (ClientSetting.isMainMenuBottomLeft()) {
            this.lalahack$renderAccountLine(guiGraphics);
        }
        String line1 = "JiJihack";
        String line2 = "Powered By kiss_O_o";
        Objects.requireNonNull(this.field_22793);
        int fontH = 9;
        int paddingLeft = 4;
        int paddingBottom = 4;
        int lineSpacing = 2;
        int y2 = this.field_22790 - paddingBottom - fontH;
        int y1 = y2 - fontH - lineSpacing;
        this.lalahack$drawBrightRainbowString(guiGraphics, line1, paddingLeft, y1, 0L);
        this.lalahack$drawBrightRainbowString(guiGraphics, line2, paddingLeft, y2, 180L);
    }

    @Unique
    private void lalahack$renderAccountLine(class_332 graphics) {
        if (IasAccountCompat.isLoaded() && !IasAccountCompat.isInterceptActive()) {
            return;
        }
        String name = IasAccountCompat.currentAccountName();
        if (name.isEmpty()) {
            return;
        }
        class_5250 line = class_2561.method_43469((String)"lalahack.menu.account", (Object[])new Object[]{name});
        int color = OyVey.colorManager != null ? OyVey.colorManager.getColorWithAlpha(0.0f, 255) : -5745161;
        int baseY = this.lalahack$menuBottom > 0 ? this.lalahack$menuBottom : this.field_22790 - this.lalahack$bottomReserve();
        graphics.method_51439(this.field_22793, (class_2561)line, 6, baseY + 2, color, true);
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

