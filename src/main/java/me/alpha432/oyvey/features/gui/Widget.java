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
package me.alpha432.oyvey.features.gui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.util.ColorUtil;
import me.alpha432.oyvey.util.animation.AnimationFlag;
import me.alpha432.oyvey.util.animation.Easing;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.ScissorUtil;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_6880;

public class Widget
extends Feature {
    private static final int SEARCH_HEIGHT = 14;
    protected class_332 context;
    private final List<Item> items = new ArrayList<Item>();
    public boolean drag;
    private int x;
    private int y;
    private int x2;
    private int y2;
    private int width;
    private int height;
    private boolean open;
    private boolean hidden = false;
    private final AnimationFlag expandProgress = new AnimationFlag(Easing.OUT_CUBIC, 220.0f);

    public Widget(String name, int x, int y, boolean open) {
        super(name);
        this.x = x;
        this.y = y;
        this.width = 90;
        this.height = 13;
        this.open = open;
    }

    private void drag(int mouseX, int mouseY) {
        if (!this.drag) {
            return;
        }
        this.x = this.x2 + mouseX;
        this.y = this.y2 + mouseY;
    }

    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        this.context = context;
        this.drag(mouseX, mouseY);
        ClickGuiModule settings = ClickGuiModule.getInstance();
        float totalItemHeight = this.layoutItems();
        float progress = this.expandProgress(settings);
        float contentHeight = totalItemHeight * progress;
        int windowHeight = Math.max(1, Math.round((float)this.height + contentHeight));
        if (contentHeight > 0.01f) {
            int bodyBgRgb = settings.backgroundColor.getValue().getRGB();
            if (settings.blur.getValue().booleanValue()) {
                StrinovaBlur.drawRect(context, settings.blurRadius.getValue(), this.x, this.y, this.width, windowHeight, bodyBgRgb, (float)settings.blurStrength.getValue().intValue() / 100.0f);
            } else {
                RenderUtil.rect(context, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + windowHeight), bodyBgRgb);
            }
        }
        int headerColor = settings.rainbow.getValue() != false ? ColorUtil.rainbow(settings.rainbowHue.getValue()).getRGB() : settings.topColor.getValue().getRGB();
        RenderUtil.rect(context, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + this.height), headerColor);
        float textX = (float)this.x + 4.0f;
        if (settings.centerText.getValue().booleanValue()) {
            float textWidth = FontRenderUtil.width(this.getName());
            textX = (float)this.x + ((float)this.width - textWidth) / 2.0f;
        }
        this.drawString(this.getName(), (double)textX, (double)((float)this.y + 2.0f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), -1);
        if (this.isSearchPanel() && contentHeight > 0.01f) {
            int searchY = this.y + this.height + 1;
            int searchColor = OyVeyGui.getClickGui().isSearchFocused() ? -1439682492 : 1998594091;
            RenderUtil.rect(context, (float)(this.x + 2), (float)searchY, (float)(this.x + this.width - 2), (float)(searchY + 14 - 1), searchColor);
            String query = OyVeyGui.getClickGui().getSearchText();
            String label = query.isEmpty() ? "Search..." : query;
            int labelColor = query.isEmpty() ? -7829361 : -1;
            this.drawString(label, (double)(this.x + 5), (double)((float)searchY + 2.0f - (float)OyVeyGui.getClickGui().getTextOffset() - 6.0f), labelColor);
            if (OyVeyGui.getClickGui().isSearchFocused()) {
                int caretX = this.x + 5 + FontRenderUtil.width(label);
                RenderUtil.rect(context, (float)caretX, (float)(searchY + 3), (float)(caretX + 1), (float)(searchY + 14 - 3), settings.color.getValue().getRGB());
            }
        }
        if (contentHeight > 0.01f) {
            int contentTop = this.y + this.height;
            int contentBottom = contentTop + Math.max(1, Math.round(contentHeight));
            int clipTop = contentTop - Math.max(2, OyVeyGui.getClickGui().getTextOffset());
            ScissorUtil.enable(context, this.x, clipTop, this.x + this.width, contentBottom);
            for (Item item : this.getItems()) {
                if (item.isHidden()) continue;
                item.drawScreen(context, mouseX, mouseY, partialTicks);
            }
            ScissorUtil.disable(context);
        }
        if (contentHeight > 0.01f && settings.outline.getValue().booleanValue()) {
            RenderUtil.rect(context, (float)this.x, (float)this.y, (float)(this.x + this.width), (float)(this.y + windowHeight), settings.outlineColor.getValue().getRGB(), 1.0f);
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
            this.x2 = this.x - mouseX;
            this.y2 = this.y - mouseY;
            OyVeyGui.getClickGui().getComponents().forEach(component -> {
                if (component.drag) {
                    component.drag = false;
                }
            });
            this.drag = true;
            return;
        }
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
            this.open = !this.open;
            mc.method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
            return;
        }
        if (!this.open) {
            return;
        }
        if (!this.isContentHovered(mouseX, mouseY)) {
            return;
        }
        this.layoutItems();
        for (Item item : this.getItems()) {
            if (item.isHidden() || !Widget.isItemClickAreaHovered(item, mouseX, mouseY)) continue;
            item.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.drag = false;
        }
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
    }

    public void onKeyTyped(String typedChar, int keyCode) {
        if (!this.open) {
            return;
        }
        this.getItems().forEach(item -> item.onKeyTyped(typedChar, keyCode));
    }

    public boolean onKeyPressed(int key) {
        if (!this.open) {
            return false;
        }
        for (Item item : this.getItems()) {
            if (item.isHidden() || !item.onKeyPressed(key)) continue;
            return true;
        }
        return false;
    }

    public void addButton(Button button) {
        this.items.add(button);
    }

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public boolean isOpen() {
        return this.open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public final List<Item> getItems() {
        return this.items;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth() && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
    }

    public boolean isSearchPanel() {
        return "Client".equalsIgnoreCase(this.getName());
    }

    public boolean isSearchBoxHovered(int mouseX, int mouseY) {
        if (!this.isSearchPanel() || !this.open) {
            return false;
        }
        int searchY = this.y + this.height + 1;
        return mouseX >= this.x + 2 && mouseX <= this.x + this.width - 2 && mouseY >= searchY && mouseY < searchY + 14;
    }

    private int searchOffset() {
        return this.isSearchPanel() && this.open ? 14 : 0;
    }

    private float layoutItems() {
        float itemY = (float)(this.getY() + this.getHeight()) + 1.0f + (float)this.searchOffset();
        for (Item item : this.getItems()) {
            item.update();
            if (item.isHidden()) continue;
            item.setLocation((float)this.x + 1.5f, itemY);
            item.setWidth(this.getWidth() - 3);
            itemY += (float)item.getHeight() + 0.5f;
        }
        return Math.max(0.0f, itemY - (float)(this.getY() + this.getHeight()));
    }

    private boolean isContentHovered(int mouseX, int mouseY) {
        float contentHeight = this.layoutItems() * this.expandProgress(ClickGuiModule.getInstance());
        int contentTop = this.y + this.height;
        return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= contentTop && (float)mouseY < (float)contentTop + contentHeight;
    }

    private static boolean isItemClickAreaHovered(Item item, int mouseX, int mouseY) {
        return (float)mouseX >= item.getX() && (float)mouseX <= item.getX() + (float)item.getWidth() && (float)mouseY >= item.getY() && (float)mouseY < item.getY() + (float)item.getHeight();
    }

    private float expandProgress(ClickGuiModule settings) {
        float target = this.open ? 1.0f : 0.0f;
        switch (settings.animation.getValue()) {
            case NONE: {
                this.expandProgress.force(target);
                return target;
            }
            case EXPO: {
                this.expandProgress.setEasing(Easing.OUT_EXPO);
                break;
            }
            case CUBIC: {
                this.expandProgress.setEasing(Easing.OUT_CUBIC);
            }
        }
        return this.expandProgress.getAndUpdate(target);
    }

    protected void drawString(String text, double x, double y, Color color) {
        this.drawString(text, x, y, color.hashCode());
    }

    protected void drawString(String text, double x, double y, int color) {
        FontRenderUtil.draw(this.context, text, x, y, color, false);
    }
}

