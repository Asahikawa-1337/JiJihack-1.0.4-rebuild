/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_332
 *  net.minecraft.class_3417
 *  net.minecraft.class_3532
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.gui.items.buttons;

import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_6880;

public class ColorButton
extends Button {
    private static final int PICKER_SIZE = 84;
    private final Setting<Color> setting;
    private boolean open = false;
    private boolean hoveringHue = false;
    private boolean hoveringColor = false;
    private boolean hoveringAlpha = false;
    private boolean hoveringCopy = false;
    private boolean hoveringPaste = false;
    private boolean draggingHue = false;
    private boolean draggingColor = false;
    private boolean draggingAlpha = false;
    private float[] hsb;

    public ColorButton(Setting<Color> setting) {
        super(setting.getDisplayName());
        this.setting = setting;
        this.width = 15;
        this.hsb = Color.RGBtoHSB(setting.getValue().getRed(), setting.getValue().getGreen(), setting.getValue().getBlue(), null);
    }

    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.offerDescription(this.setting, mouseX, mouseY);
        Color currentColor = this.setting.getValue();
        Color outlineColor = Color.BLACK;
        Color realColor = Color.getHSBColor(this.hsb[0], 1.0f, 1.0f);
        RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width + 7.4f, this.y + (float)this.height - 0.5f, !this.isHovering(mouseX, mouseY) ? 0x11555555 : -2007673515);
        RenderUtil.rect(context, this.x + (float)this.width - 12.0f, this.y + 3.0f, this.x + (float)this.width - 3.0f, this.y + (float)this.height - 2.5f, new Color(currentColor.getRGB(), false).getRGB());
        this.drawString(this.setting.getDisplayName(), (double)(this.x + 2.3f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), -1);
        this.drawString(this.open ? "-" : "+", (double)(this.x + (float)this.width + 0.7f), (double)(this.y - 1.7f - (float)OyVeyGui.getClickGui().getTextOffset()), -1);
        if (this.open) {
            float yOffset = this.height + 1;
            int availableWidth = this.width + 3;
            int pickerWidth = Math.min(84, availableWidth);
            float pickerX = this.x + 2.0f;
            int dragX = class_3532.method_15340((int)(mouseX - (int)pickerX), (int)0, (int)pickerWidth);
            int dragY = class_3532.method_15340((int)(mouseY - (int)(this.getY() + yOffset)), (int)0, (int)pickerWidth);
            float dragHue = Math.max((float)pickerWidth * this.hsb[0] - 0.5f, 1.0f);
            float dragSaturation = Math.max((float)pickerWidth * this.hsb[1] - 1.0f, 2.0f);
            float dragBrightness = Math.max((float)pickerWidth * (1.0f - this.hsb[2]) - 1.0f, 2.0f);
            float dragAlpha = Math.max((float)pickerWidth * ((float)currentColor.getAlpha() / 255.0f) - 0.5f, 1.0f);
            RenderUtil.horizontalGradient(context, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + (float)pickerWidth, Color.WHITE, realColor);
            RenderUtil.verticalGradient(context, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + (float)pickerWidth, new Color(0, 0, 0, 0), Color.BLACK);
            RenderUtil.rect(context, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + (float)pickerWidth, outlineColor.getRGB(), 1.0f);
            this.hoveringColor = this.isHoveringArea(mouseX, mouseY, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + (float)pickerWidth);
            if (dragSaturation < (float)pickerWidth && dragBrightness < (float)pickerWidth) {
                RenderUtil.rect(context, pickerX + dragSaturation - 2.5f, this.y + yOffset + dragBrightness - 2.5f, pickerX + dragSaturation + 0.5f, this.y + yOffset + dragBrightness + 0.5f, outlineColor.getRGB());
                RenderUtil.rect(context, pickerX + dragSaturation - 1.5f, this.y + yOffset + dragBrightness - 1.5f, pickerX + dragSaturation - 0.5f, this.y + yOffset + dragBrightness - 0.5f, Color.WHITE.getRGB());
            }
            if (this.draggingColor) {
                this.hsb[1] = (float)dragX / (float)pickerWidth;
                this.hsb[2] = 1.0f - (float)dragY / (float)pickerWidth;
                this.setColor(this.hsb);
            }
            RenderUtil.horizontalGradient(context, pickerX, this.y + (yOffset += (float)(pickerWidth + 2)), pickerX + (float)pickerWidth, this.y + yOffset + 8.0f, new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 0), new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 255));
            RenderUtil.rect(context, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + 8.0f, outlineColor.getRGB(), 1.0f);
            this.hoveringAlpha = this.isHoveringArea(mouseX, mouseY, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + 8.0f);
            RenderUtil.rect(context, pickerX + dragAlpha - 1.5f, this.y + yOffset - 1.0f, pickerX + dragAlpha + 1.5f, this.y + yOffset + 9.0f, outlineColor.getRGB());
            RenderUtil.rect(context, pickerX + dragAlpha - 0.5f, this.y + yOffset, pickerX + dragAlpha + 0.5f, this.y + yOffset + 8.0f, Color.WHITE.getRGB());
            if (this.draggingAlpha) {
                this.setColor(this.hsb, (int)(255.0f * (float)dragX / (float)pickerWidth));
            }
            yOffset += 10.0f;
            for (float i = 0.0f; i < (float)pickerWidth; i += 0.5f) {
                RenderUtil.rect(context, pickerX + i, this.y + yOffset, pickerX + i + 0.5f, this.y + yOffset + 8.0f, Color.getHSBColor(i / (float)pickerWidth, 1.0f, 1.0f).getRGB());
            }
            RenderUtil.rect(context, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + 8.0f, outlineColor.getRGB(), 1.0f);
            this.hoveringHue = this.isHoveringArea(mouseX, mouseY, pickerX, this.y + yOffset, pickerX + (float)pickerWidth, this.y + yOffset + 8.0f);
            if (dragHue < (float)pickerWidth) {
                RenderUtil.rect(context, pickerX + dragHue - 1.5f, this.y + yOffset - 1.0f, pickerX + dragHue + 1.5f, this.y + yOffset + 9.0f, outlineColor.getRGB());
                RenderUtil.rect(context, pickerX + dragHue - 0.5f, this.y + yOffset, pickerX + dragHue + 0.5f, this.y + yOffset + 8.0f, Color.WHITE.getRGB());
            }
            if (this.draggingHue) {
                this.hsb[0] = (float)dragX / (float)pickerWidth;
                this.setColor(this.hsb);
            }
            int buttonWidth = availableWidth / 2;
            RenderUtil.rect(context, pickerX, this.y + (yOffset += 10.0f), pickerX + (float)buttonWidth, this.y + yOffset + 14.0f, this.hoveringCopy ? OyVey.colorManager.getColorWithAlpha(this.y, ClickGuiModule.getInstance().topColor.getValue().getAlpha()) : 0x11555555);
            this.drawString("Copy", (double)pickerX + (double)buttonWidth / 2.0 - (double)FontRenderUtil.width("Copy") / 2.0, (double)(this.y + yOffset + 3.0f), -1);
            this.hoveringCopy = this.isHoveringArea(mouseX, mouseY, pickerX, this.y + yOffset, pickerX + (float)buttonWidth, this.y + yOffset + 14.0f);
            RenderUtil.rect(context, pickerX + (float)buttonWidth + 1.0f, this.y + yOffset, pickerX + (float)(buttonWidth * 2) + 1.0f, this.y + yOffset + 14.0f, this.hoveringPaste ? OyVey.colorManager.getColorWithAlpha(this.y, ClickGuiModule.getInstance().topColor.getValue().getAlpha()) : 0x11555555);
            this.drawString("Paste", (double)(pickerX + (float)buttonWidth) + (double)buttonWidth / 2.0 - (double)FontRenderUtil.width("Paste") / 2.0 + 1.0, (double)(this.y + yOffset + 3.0f), -1);
            this.hoveringPaste = this.isHoveringArea(mouseX, mouseY, pickerX + (float)buttonWidth + 1.0f, this.y + yOffset, pickerX + (float)(buttonWidth * 2) + 1.0f, this.y + yOffset + 14.0f);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (this.isHovering(mouseX, mouseY) && mouseButton == 1) {
            this.open = !this.open;
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
        }
        if (mouseButton == 0) {
            if (this.hoveringHue) {
                this.draggingHue = true;
            }
            if (this.hoveringColor) {
                this.draggingColor = true;
            }
            if (this.hoveringAlpha) {
                this.draggingAlpha = true;
            }
            if (this.hoveringCopy) {
                OyVeyGui.setColorClipboard(this.setting.getValue());
                mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            }
            if (this.hoveringPaste && OyVeyGui.getColorClipboard() != null) {
                this.setting.setValue(OyVeyGui.getColorClipboard());
                this.hsb = Color.RGBtoHSB(this.setting.getValue().getRed(), this.setting.getValue().getGreen(), this.setting.getValue().getBlue(), null);
                mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            }
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.draggingHue = false;
            this.draggingColor = false;
            this.draggingAlpha = false;
        }
    }

    @Override
    public void update() {
        this.setHidden(!this.setting.isVisible());
    }

    @Override
    public int getHeight() {
        if (!this.open) {
            return 14;
        }
        int pickerWidth = Math.min(84, this.width + 3);
        return 14 + pickerWidth + 8 + 8 + 14 + 8;
    }

    @Override
    public boolean isHovering(int mouseX, int mouseY) {
        for (Widget widget : OyVeyGui.getClickGui().getComponents()) {
            if (!widget.drag) continue;
            return false;
        }
        return (float)mouseX >= this.getX() && (float)mouseX <= this.getX() + (float)this.getWidth() + 8.0f && (float)mouseY >= this.getY() && (float)mouseY < this.getY() + (float)this.height;
    }

    private boolean isHoveringArea(int mouseX, int mouseY, float left, float top, float right, float bottom) {
        for (Widget widget : OyVeyGui.getClickGui().getComponents()) {
            if (!widget.drag) continue;
            return false;
        }
        return left <= (float)mouseX && top <= (float)mouseY && right > (float)mouseX && bottom > (float)mouseY;
    }

    private void setColor(float[] hsb) {
        this.setColor(hsb, this.setting.getValue().getAlpha());
    }

    private void setColor(float[] hsb, int alpha) {
        Color color = new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
        this.setting.setValue(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
    }
}

