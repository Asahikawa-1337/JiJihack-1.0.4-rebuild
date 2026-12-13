/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_408
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.client;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_408;
import org.joml.Vector2f;

public abstract class HudModule
extends Module {
    public final Setting<Vector2f> pos = this.vec2f("Position", 0.5f, 0.5f);
    private float dragX;
    private float dragY;
    private float width;
    private float height;
    private boolean dragging;
    private boolean button;

    public HudModule(String name, String description, float width, float height) {
        super(name, description, Module.Category.HUD);
        this.width = width;
        this.height = height;
    }

    public float getX() {
        float anchor = (float)mc.method_22683().method_4486() * this.pos.getValue().x();
        return this.isRightAligned() ? anchor - this.width : anchor;
    }

    public float getY() {
        float heightWithChat = mc.method_22683().method_4502() - 14;
        float baseY = (float)mc.method_22683().method_4502() * this.pos.getValue().y();
        float combined = baseY + this.getHeight();
        if (HudModule.mc.field_1755 instanceof class_408) {
            baseY = Math.min(combined, heightWithChat) - this.getHeight();
        }
        return baseY;
    }

    @Subscribe
    public void onRender2DHud(Render2DEvent e) {
        this.render(e);
    }

    @Subscribe
    public void onMouse(MouseInputEvent e) {
        if (!(HudModule.mc.field_1755 instanceof HudEditorScreen) || HudModule.nullCheck()) {
            return;
        }
        if (e.getAction() == 0) {
            this.button = false;
            this.dragging = false;
            HudEditorScreen.getInstance().currentDragging = null;
        }
        if (e.getAction() == 1 && this.isHovering()) {
            this.button = true;
        }
    }

    protected void render(Render2DEvent e) {
        boolean shouldDrawDescription;
        if (!(HudModule.mc.field_1755 instanceof HudEditorScreen) || HudModule.nullCheck()) {
            return;
        }
        float x = this.getX();
        float y = this.getY();
        if (this.button) {
            if (!this.dragging && this.isHovering() && HudEditorScreen.getInstance().currentDragging == null) {
                this.dragX = (float)this.getMouseX() - x;
                this.dragY = (float)this.getMouseY() - y;
                this.dragging = true;
                HudEditorScreen.getInstance().currentDragging = this;
            }
            if (this.dragging) {
                float finalX = Math.min(Math.max((float)this.getMouseX() - this.dragX, 0.0f), (float)mc.method_22683().method_4486() - this.width);
                float finalY = Math.min(Math.max((float)this.getMouseY() - this.dragY, 0.0f), (float)mc.method_22683().method_4502() - this.height);
                float anchorX = this.isRightAligned() ? finalX + this.width : finalX;
                this.pos.getValue().x = anchorX / (float)mc.method_22683().method_4486();
                this.pos.getValue().y = finalY / (float)mc.method_22683().method_4502();
            }
        } else {
            this.dragging = false;
        }
        boolean bl = shouldDrawDescription = this.isHovering() && !HudEditorScreen.getInstance().anyHover;
        if (HudEditorScreen.getInstance().currentDragging != null) {
            boolean bl2 = shouldDrawDescription = HudEditorScreen.getInstance().currentDragging == this;
        }
        if (shouldDrawDescription) {
            int textWidth = FontRenderUtil.width(this.getName());
            int textHeight = FontRenderUtil.height();
            float textX = x + this.width + 5.0f;
            if (textX + (float)textWidth > (float)mc.method_22683().method_4486()) {
                textX = x - 5.0f - (float)textWidth;
            }
            FontRenderUtil.draw(e.getContext(), this.getName(), (double)textX, (double)(y + this.height / 2.0f - (float)textHeight / 2.0f), -1, true);
            HudEditorScreen.getInstance().anyHover = true;
        }
        RenderUtil.rect(e.getContext(), x - 1.0f, y - 1.0f, x + this.width + 1.0f, y + this.height + 1.0f, OyVey.colorManager.getColor().getRGB(), 1.0f);
    }

    public int getMouseX() {
        return (int)(HudModule.mc.field_1729.method_1603() / (double)mc.method_22683().method_4495());
    }

    public int getMouseY() {
        return (int)(HudModule.mc.field_1729.method_1604() / (double)mc.method_22683().method_4495());
    }

    public void setBounds(float x, float y, float width, float height) {
        this.width = width;
        this.height = height;
        float anchorX = this.isRightAligned() ? x + width : x;
        this.pos.getValue().x = anchorX / (float)mc.method_22683().method_4486();
        this.pos.getValue().y = y / (float)mc.method_22683().method_4502();
    }

    public boolean isHovering() {
        float x = this.getX();
        float y = this.getY();
        int mouseX = this.getMouseX();
        int mouseY = this.getMouseY();
        return (float)mouseX >= x - 1.0f && (float)mouseX <= x + this.width + 1.0f && (float)mouseY >= y - 1.0f && (float)mouseY <= y + this.height + 1.0f;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    protected boolean isRightAligned() {
        return false;
    }
}

