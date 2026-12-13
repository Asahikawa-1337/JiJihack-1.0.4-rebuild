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
import me.alpha432.oyvey.features.gui.DescriptionOverlay;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_6880;

public class Button
extends Item {
    private boolean state;

    public Button(String name) {
        super(name);
        this.height = 12;
    }

    @Override
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        float textX;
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
            float textWidth = FontRenderUtil.width(this.getName());
            textX = this.x + ((float)this.width - textWidth) / 2.0f;
        } else {
            textX = this.x + 3.5f;
        }
        this.drawString(this.getName(), (double)textX, (double)(this.y + 2.0f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), textColor);
    }

    protected int getSearchAlpha() {
        return 255;
    }

    protected int withSearchTextAlpha(int color) {
        return this.withSearchAlpha(color);
    }

    protected int withSearchAlpha(int color) {
        int alpha = (color >>> 24) * this.getSearchAlpha() / 255;
        return color & 0xFFFFFF | alpha << 24;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
            this.onMouseClick();
        }
    }

    public void onMouseClick() {
        this.state = !this.state;
        this.toggle();
        mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
    }

    public void toggle() {
    }

    public boolean getState() {
        return this.state;
    }

    protected final void offerDescription(Setting<?> setting, int mouseX, int mouseY) {
        if (this.isHovering(mouseX, mouseY)) {
            DescriptionOverlay.offer(setting.getDescription());
        }
    }

    @Override
    public int getHeight() {
        return 12;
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

