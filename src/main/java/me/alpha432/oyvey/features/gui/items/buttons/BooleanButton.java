/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_332
 *  net.minecraft.class_3417
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.gui.items.buttons;

import java.awt.Color;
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
import net.minecraft.class_6880;

public class BooleanButton
extends Button {
    private final Setting<Boolean> setting;

    public BooleanButton(Setting<Boolean> setting) {
        super(setting.getDisplayName());
        this.setting = setting;
        this.height = 11;
    }

    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        float textX;
        this.offerDescription(this.setting, mouseX, mouseY);
        boolean hovering = this.isHovering(mouseX, mouseY);
        ClickGuiModule settings = ClickGuiModule.getInstance();
        Color idle = settings != null ? settings.moduleColor.getValue() : new Color(0, 0, 0, 0);
        int idleAlpha = hovering ? Math.min(255, idle.getAlpha() + 30) : idle.getAlpha();
        int idleRgb = this.withSearchAlpha(new Color(idle.getRed(), idle.getGreen(), idle.getBlue(), idleAlpha).getRGB());
        RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width, this.y + (float)this.height - 0.5f, idleRgb);
        if (this.getState() && settings != null) {
            int baseAlpha;
            Color act = settings.activeColor.getValue();
            int n = baseAlpha = hovering ? Math.min(255, act.getAlpha() + 25) : act.getAlpha();
            if (settings.enableRenderMode.getValue() == ClickGuiModule.EnableRenderMode.FILL) {
                int fillRgb = this.withSearchAlpha(new Color(act.getRed(), act.getGreen(), act.getBlue(), baseAlpha).getRGB());
                RenderUtil.rect(context, this.x, this.y, this.x + (float)this.width, this.y + (float)this.height - 0.5f, fillRgb);
            } else {
                Color startColor = new Color(act.getRed(), act.getGreen(), act.getBlue(), baseAlpha);
                Color endColor = new Color(act.getRed(), act.getGreen(), act.getBlue(), 0);
                float fadeMultiplier = settings.fadeLength.getValue().floatValue();
                float fadeEnd = this.x + (float)this.width * fadeMultiplier;
                RenderUtil.horizontalGradient(context, this.x, this.y, fadeEnd, this.y + (float)this.height - 0.5f, startColor, endColor);
                int barAlpha = Math.min(255, baseAlpha + 40);
                int barRgb = this.withSearchAlpha(new Color(act.getRed(), act.getGreen(), act.getBlue(), barAlpha).getRGB());
                RenderUtil.rect(context, this.x, this.y, this.x + 1.5f, this.y + (float)this.height - 0.5f, barRgb);
            }
        }
        int textColor = this.getState() ? (settings != null ? settings.enabledTextColor.getValue().getRGB() : -1) : (settings != null ? settings.disabledTextColor.getValue().getRGB() : (hovering ? -3092272 : -7434605));
        textColor = this.withSearchTextAlpha(textColor);
        if (settings != null && settings.centerText.getValue().booleanValue()) {
            float textWidth = FontRenderUtil.width(this.setting.getDisplayName());
            textX = this.x + ((float)this.width - textWidth) / 2.0f;
        } else {
            textX = this.x + 3.5f;
        }
        this.drawString(this.setting.getDisplayName(), (double)textX, (double)(this.y + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), textColor);
        if (this.setting.hasChildren()) {
            int indicatorColor = settings != null ? settings.subIndicatorColor.getValue().getRGB() : -3618616;
            this.drawString(this.setting.isExpanded() ? "-" : "+", (double)(this.x + (float)this.width - 6.5f), (double)(this.y + 1.5f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), this.withSearchTextAlpha(indicatorColor));
        }
    }

    @Override
    public int getHeight() {
        return 11;
    }

    @Override
    public void update() {
        this.setHidden(!this.setting.isVisible());
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY) && this.setting.hasChildren()) {
            this.setting.toggleExpanded();
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.isHovering(mouseX, mouseY)) {
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
        }
    }

    @Override
    public void toggle() {
        this.setting.setValue(this.setting.getValue() == false);
    }

    @Override
    public boolean getState() {
        return this.setting.getValue();
    }

    @Override
    public boolean isHovering(int mouseX, int mouseY) {
        for (Widget widget : OyVeyGui.getClickGui().getComponents()) {
            if (!widget.drag) continue;
            return false;
        }
        return (float)mouseX >= this.getX() && (float)mouseX <= this.getX() + (float)this.getWidth() && (float)mouseY >= this.getY() && (float)mouseY < this.getY() + (float)this.height;
    }
}

