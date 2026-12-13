/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_332
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import org.joml.Vector2f;

public final class InventoryHudModule
extends HudModule {
    private static final int GRID_WIDTH = 162;
    private static final int GRID_HEIGHT = 54;
    private static final int PADDING = 2;
    public final Setting<Boolean> background = this.bool("Background", true);
    public final Setting<Color> bgColor = this.color("BgColor", 0, 0, 0, 100);
    public final Setting<Mode> mode = this.mode("Mode", Mode.LEGACY);
    public final Setting<Double> bgRadius = this.num("BgRadius", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(16.0), 0.5);
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 1, 1, 20);
    public final Setting<Integer> blurStrength = this.num("BlurStrength", 100, 0, 100);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 116, 222, 222, 255);

    public InventoryHudModule() {
        super("Inventory", "Displays the player inventory.", 166.0f, 58.0f);
        this.pos.setValueNoEvent(new Vector2f(0.82604164f, 0.42407408f));
        this.bgColor.setParent(this.background);
        this.bgRadius.setVisibility(v -> this.mode.getValue() == Mode.MODERN && this.background.getValue() != false);
        this.blurRadius.setParent(this.blur);
        this.blurStrength.setParent(this.blur);
        this.outlineColor.setParent(this.outline);
    }

    @Override
    protected void render(Render2DEvent event) {
        int bgArgb;
        int width = 166;
        int height = 58;
        this.setWidth(width);
        this.setHeight(height);
        super.render(event);
        if (InventoryHudModule.nullCheck()) {
            return;
        }
        int left = (int)this.getX();
        int top = (int)this.getY();
        class_332 graphics = event.getContext();
        int n = bgArgb = this.background.getValue() != false ? this.bgColor.getValue().getRGB() : 0;
        if (this.background.getValue().booleanValue() && this.mode.getValue() == Mode.MODERN) {
            float radius = this.bgRadius.getValue().floatValue();
            if (this.blur.getValue().booleanValue()) {
                StrinovaBlur.drawRoundedRectCorners(graphics, this.blurRadius.getValue(), left, top, width, height, radius, radius, radius, radius, bgArgb);
            } else {
                RoundedRect.fillCorners(graphics, left, top, width, height, radius, radius, radius, radius, bgArgb);
            }
        } else if (this.blur.getValue().booleanValue()) {
            float strength = (float)this.blurStrength.getValue().intValue() / 100.0f;
            StrinovaBlur.drawRect(graphics, this.blurRadius.getValue(), left, top, width, height, bgArgb, strength);
        } else if (this.background.getValue().booleanValue()) {
            graphics.method_25294(left, top, left + width, top + height, bgArgb);
        }
        if (this.outline.getValue().booleanValue()) {
            this.drawRectOutline(graphics, left, top, width, height, this.outlineColor.getValue().getRGB());
        }
        for (int index = 0; index < 27; ++index) {
            int itemX = left + 2 + index % 9 * 18 + 1;
            int itemY = top + 2 + index / 9 * 18 + 1;
            this.draw(event, InventoryHudModule.mc.field_1724.method_31548().method_5438(index + 9), itemX, itemY);
        }
    }

    private void draw(Render2DEvent event, class_1799 stack, int x, int y) {
        if (stack.method_7960()) {
            return;
        }
        event.getContext().method_51427(stack, x, y);
        event.getContext().method_51431(InventoryHudModule.mc.field_1772, stack, x, y);
    }

    private void drawRectOutline(class_332 graphics, int x, int y, int width, int height, int color) {
        graphics.method_25294(x, y, x + width, y + 1, color);
        graphics.method_25294(x, y + height - 1, x + width, y + height, color);
        graphics.method_25294(x, y + 1, x + 1, y + height - 1, color);
        graphics.method_25294(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public static enum Mode {
        LEGACY,
        MODERN;

    }
}

