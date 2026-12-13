/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_124
 *  net.minecraft.class_332
 *  net.minecraft.class_3417
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.gui.items.buttons;

import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.animation.AnimationFlag;
import me.alpha432.oyvey.util.animation.Easing;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.ScissorUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_124;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_6880;

public class EnumButton
extends Button {
    private static final int ROW_HEIGHT = 11;
    public final Setting<Enum<?>> setting;
    private final AnimationFlag expandProgress = new AnimationFlag(Easing.OUT_CUBIC, 180.0f);
    private boolean expanded;

    public EnumButton(Setting<Enum<?>> setting) {
        super(setting.getDisplayName());
        this.setting = setting;
        this.height = 11;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.offerDescription(this.setting, mouseX, mouseY);
        boolean hovering = this.isHovering(mouseX, mouseY);
        RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width, this.y + (float)this.height - 0.5f, hovering ? 0x22FFFFFF : 0xAFFFFFF);
        this.drawString(this.setting.getDisplayName() + " " + String.valueOf(class_124.field_1080) + this.setting.currentEnumName(), (double)(this.x + 3.0f), (double)(this.y + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), -1);
        ClickGuiModule settings = ClickGuiModule.getInstance();
        int indicatorColor = settings != null ? settings.subIndicatorColor.getValue().getRGB() : -3618616;
        this.drawString(this.expanded ? "-" : "+", (double)(this.x + (float)this.width - 6.5f), (double)(this.y + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), indicatorColor);
        float visibleHeight = this.getVisibleOptionHeight();
        if (visibleHeight <= 0.01f) {
            return;
        }
        int clipTop = Math.round(this.y + 11.0f);
        int clipBottom = clipTop + Math.max(1, Math.round(visibleHeight));
        ScissorUtil.enable(context, Math.round(this.x), clipTop, Math.round(this.x + (float)this.width), clipBottom);
        try {
            Enum<?> current = this.setting.getValue();
            float rowY = this.y + 11.0f;
            for (Enum<?> value : this.enumValues()) {
                boolean selected = value == current;
                boolean rowHovered = this.isOptionHovered(mouseX, mouseY, rowY, visibleHeight);
                int color = selected ? 0x25FFFFFF : (rowHovered ? 0x1AFFFFFF : 0x7FFFFFF);
                RenderUtil.rect(context, this.x, rowY, this.x + (float)this.width, rowY + 11.0f - 0.5f, color);
                if (selected) {
                    int accent = OyVey.colorManager.getColorWithAlpha(rowY, ClickGuiModule.getInstance().color.getValue().getAlpha());
                    RenderUtil.rect(context, this.x, rowY, this.x + 1.5f, rowY + 11.0f - 0.5f, accent);
                }
                this.drawString(this.displayName(value), (double)(this.x + 4.5f), (double)(rowY + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), selected ? -1 : -8750464);
                rowY += 11.0f;
            }
        }
        finally {
            ScissorUtil.disable(context);
        }
    }

    @Override
    public void update() {
        boolean visible = this.setting.isVisible();
        this.setHidden(!visible);
        if (!visible) {
            this.expanded = false;
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        float visibleHeight = this.getVisibleOptionHeight();
        if (this.expanded && mouseButton == 0 && this.isOptionAreaHovered(mouseX, mouseY, visibleHeight)) {
            int option = (int)(((float)mouseY - (this.y + 11.0f)) / 11.0f);
            Enum<?>[] values = this.enumValues();
            if (option >= 0 && option < values.length) {
                this.setting.setValue(values[option]);
                this.expanded = false;
                this.playClickSound();
            }
            return;
        }
        if (!this.isHovering(mouseX, mouseY)) {
            return;
        }
        if (mouseButton == 0) {
            this.setting.increaseEnum();
            this.playClickSound();
        } else if (mouseButton == 1) {
            this.expanded = !this.expanded;
            this.playClickSound();
        }
    }

    @Override
    public int getHeight() {
        return 11 + Math.round(this.getVisibleOptionHeight());
    }

    @Override
    public boolean getState() {
        return true;
    }

    @Override
    public boolean isHovering(int mouseX, int mouseY) {
        for (Widget widget : OyVeyGui.getClickGui().getComponents()) {
            if (!widget.drag) continue;
            return false;
        }
        return (float)mouseX >= this.getX() && (float)mouseX <= this.getX() + (float)this.getWidth() && (float)mouseY >= this.getY() && (float)mouseY < this.getY() + (float)this.height;
    }

    private float getVisibleOptionHeight() {
        return (float)(this.enumValues().length * 11) * this.expandProgress();
    }

    private float expandProgress() {
        float target = this.expanded ? 1.0f : 0.0f;
        ClickGuiModule settings = ClickGuiModule.getInstance();
        if (settings == null || settings.animation.getValue() == ClickGuiModule.AnimationMode.NONE) {
            this.expandProgress.force(target);
            return target;
        }
        this.expandProgress.setEasing(settings.animation.getValue() == ClickGuiModule.AnimationMode.EXPO ? Easing.OUT_EXPO : Easing.OUT_CUBIC);
        return this.expandProgress.getAndUpdate(target);
    }

    private boolean isOptionAreaHovered(int mouseX, int mouseY, float visibleHeight) {
        return (float)mouseX >= this.x && (float)mouseX <= this.x + (float)this.width && (float)mouseY >= this.y + 11.0f && (float)mouseY < this.y + 11.0f + visibleHeight;
    }

    private boolean isOptionHovered(int mouseX, int mouseY, float rowY, float visibleHeight) {
        return this.isOptionAreaHovered(mouseX, mouseY, visibleHeight) && (float)mouseY >= rowY && (float)mouseY < rowY + 11.0f;
    }

    private Enum<?>[] enumValues() {
        Enum<?> current = this.setting.getValue();
        return current == null ? new Enum[]{} : (Enum[])current.getDeclaringClass().getEnumConstants();
    }

    private String displayName(Enum<?> value) {
        String text = value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        StringBuilder result = new StringBuilder(text.length());
        boolean capitalize = true;
        for (int index = 0; index < text.length(); ++index) {
            char character = text.charAt(index);
            result.append(capitalize ? Character.toUpperCase(character) : character);
            capitalize = character == ' ';
        }
        return result.toString();
    }

    private void playClickSound() {
        mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
    }
}

