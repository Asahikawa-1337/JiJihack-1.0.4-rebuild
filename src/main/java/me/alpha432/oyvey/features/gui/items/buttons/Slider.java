/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.features.gui.items.buttons;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.gui.items.buttons.StringButton;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_124;
import net.minecraft.class_332;

public class Slider
extends Button {
    private final Number min;
    private final Number max;
    private final double difference;
    public Setting<Number> setting;
    private boolean editing;
    private boolean dragging;
    private String input = "";

    public Slider(Setting<Number> setting) {
        super(setting.getDisplayName());
        this.setting = setting;
        this.min = setting.getSliderMin();
        this.max = setting.getSliderMax();
        this.difference = this.max.doubleValue() - this.min.doubleValue();
        this.height = 11;
    }

    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.offerDescription(this.setting, mouseX, mouseY);
        if (!this.editing && this.dragging) {
            this.dragSetting(mouseX);
        }
        boolean hovering = this.isHovering(mouseX, mouseY);
        RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width, this.y + (float)this.height - 0.5f, hovering ? 0x22FFFFFF : 0xAFFFFFF);
        float fillWidth = this.setting.getValue().floatValue() <= this.min.floatValue() ? 0.0f : (float)this.width * this.partialMultiplier();
        int accent = OyVey.colorManager.getColorWithAlpha(this.y, ClickGuiModule.getInstance().color.getValue().getAlpha());
        RenderUtil.rect(context, this.x, this.y, this.x + fillWidth, this.y + (float)this.height - 0.5f, accent & 0xFFFFFF | 0x33000000);
        if (fillWidth > 1.0f) {
            RenderUtil.rect(context, this.x + fillWidth - 1.0f, this.y, this.x + fillWidth, this.y + (float)this.height - 0.5f, accent);
        }
        String value = this.editing ? this.input + StringButton.getIdleSign() : String.valueOf(this.setting.getValue() instanceof Float ? (Number)this.setting.getValue() : (Number)this.setting.getValue().doubleValue());
        this.drawString(this.setting.getDisplayName() + " " + String.valueOf(class_124.field_1080) + value, (double)(this.x + 3.0f), (double)(this.y + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), -1);
    }

    @Override
    public int getHeight() {
        return 11;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
            this.dragging = false;
            this.editing = true;
            this.input = String.valueOf(this.setting.getValue());
            return;
        }
        if (mouseButton == 0 && !this.editing && this.isHovering(mouseX, mouseY)) {
            this.dragging = true;
            this.setSettingFromX(mouseX);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.dragging = false;
        }
    }

    @Override
    public void onKeyTyped(String typedChar, int keyCode) {
        if (this.editing && typedChar.length() == 1 && "0123456789+-.eE".indexOf(typedChar.charAt(0)) >= 0) {
            this.input = this.input + typedChar;
        }
    }

    @Override
    public boolean onKeyPressed(int key) {
        if (!this.editing) {
            return false;
        }
        if (key == 257 || key == 335) {
            if (this.input.isBlank()) {
                this.setting.reset();
                this.editing = false;
                return true;
            }
            try {
                this.setNumberValue(Double.parseDouble(this.input), false);
                this.editing = false;
            }
            catch (NumberFormatException numberFormatException) {}
        } else if (key == 259) {
            if (!this.input.isEmpty()) {
                this.input = this.input.substring(0, this.input.length() - 1);
            }
        } else if (key == 256) {
            this.editing = false;
        }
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

    @Override
    public void update() {
        this.setHidden(!this.setting.isVisible());
    }

    private void dragSetting(int mouseX) {
        this.setSettingFromX(mouseX);
    }

    private void setSettingFromX(int mouseX) {
        double percent = Math.max(0.0, Math.min(1.0, ((double)mouseX - (double)this.x) / (double)this.width));
        double result = this.min.doubleValue() + this.difference * percent;
        this.setNumberValue(result, true);
    }

    private void setNumberValue(double value, boolean applyStep) {
        double result;
        double d = result = applyStep ? this.snap(value) : value;
        if (this.setting.getValue() instanceof Double) {
            this.setting.setValue(result);
        } else if (this.setting.getValue() instanceof Float) {
            this.setting.setValue(Float.valueOf((float)result));
        } else if (this.setting.getValue() instanceof Integer) {
            this.setting.setValue((int)Math.round(result));
        } else if (this.setting.getValue() instanceof Long) {
            this.setting.setValue(Math.round(result));
        } else if (this.setting.getValue() instanceof Short) {
            this.setting.setValue((short)Math.round(result));
        } else if (this.setting.getValue() instanceof Byte) {
            this.setting.setValue((byte)Math.round(result));
        }
    }

    private double snap(double value) {
        Number step = this.setting.getStep();
        if (step == null || step.doubleValue() <= 0.0) {
            return (double)Math.round(10.0 * value) / 10.0;
        }
        double min = this.min.doubleValue();
        double max = this.max.doubleValue();
        double snapped = min + (double)Math.round((value - min) / step.doubleValue()) * step.doubleValue();
        return Math.max(min, Math.min(max, snapped));
    }

    private float middle() {
        return this.max.floatValue() - this.min.floatValue();
    }

    private float part() {
        return this.setting.getValue().floatValue() - this.min.floatValue();
    }

    private float partialMultiplier() {
        return Math.clamp(this.part() / this.middle(), 0.0f, 1.0f);
    }
}

