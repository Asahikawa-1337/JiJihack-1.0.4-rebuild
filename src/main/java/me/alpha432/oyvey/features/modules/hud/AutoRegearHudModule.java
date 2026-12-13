/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1707
 *  net.minecraft.class_1733
 *  net.minecraft.class_1799
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_332
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.ProjectionUtil;
import net.minecraft.class_1707;
import net.minecraft.class_1733;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_332;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class AutoRegearHudModule
extends HudModule {
    public static AutoRegearHudModule INSTANCE;
    private static final int GRID_WIDTH = 162;
    private static final int GRID_HEIGHT = 54;
    private static final int PADDING = 2;
    public final Setting<DisplayMode> displayMode = this.mode("DisplayMode", DisplayMode.WORLD);
    public final Setting<Double> worldYOffset = this.num("WorldYOffset", Double.valueOf(0.8), Double.valueOf(0.0), Double.valueOf(3.0), 0.1);
    public final Setting<Boolean> background = this.bool("Background", true);
    public final Setting<Color> bgColor = this.color("BgColor", 0, 0, 0, 120);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 116, 222, 222, 154);
    public final Setting<Boolean> showTitle = this.bool("Title", true);
    public final Setting<Color> textColor = this.color("TextColor", 255, 255, 255, 255);

    public AutoRegearHudModule() {
        super("Regear", "Displays AutoRegear's silent container contents.", 166.0f, 58.0f);
        INSTANCE = this;
        this.worldYOffset.setVisibility(v -> this.displayMode.getValue() == DisplayMode.WORLD);
        this.bgColor.setParent(this.background);
        this.outlineColor.setParent(this.outline);
        this.textColor.setParent(this.showTitle);
    }

    @Override
    protected void render(Render2DEvent event) {
        int top;
        int left;
        int width = 166;
        int height = 58;
        this.setWidth(width);
        this.setHeight(height);
        super.render(event);
        if (AutoRegearHudModule.nullCheck()) {
            return;
        }
        boolean inEditor = AutoRegearHudModule.mc.field_1755 instanceof HudEditorScreen;
        if (!inEditor && !this.shouldRenderContent()) {
            return;
        }
        if (!(inEditor || AutoRegearHudModule.mc.field_1724.field_7512 instanceof class_1707 || AutoRegearHudModule.mc.field_1724.field_7512 instanceof class_1733)) {
            return;
        }
        if (this.displayMode.getValue() == DisplayMode.WORLD && !inEditor) {
            Matrix4f mvp;
            class_2338 targetBlock = AutoRegearModule.INSTANCE.placePos;
            if (targetBlock == null) {
                return;
            }
            class_243 worldTarget = class_243.method_24953((class_2382)targetBlock).method_1031(0.0, this.worldYOffset.getValue().doubleValue(), 0.0);
            Vector3f screenPos = ProjectionUtil.toScreen(worldTarget, mvp = ProjectionUtil.getMVPMatrix());
            if (screenPos == null) {
                return;
            }
            left = (int)(screenPos.x - (float)width / 2.0f);
            top = (int)(screenPos.y - (float)height);
        } else {
            left = (int)this.getX();
            top = (int)this.getY();
        }
        class_332 graphics = event.getContext();
        if (this.showTitle.getValue().booleanValue()) {
            FontRenderUtil.draw(graphics, "Regear", (double)left, (double)(top - FontRenderUtil.height() - 2), this.textColor.getValue().getRGB(), true);
        }
        if (this.background.getValue().booleanValue()) {
            graphics.method_25294(left, top, left + width, top + height, this.bgColor.getValue().getRGB());
        }
        if (this.outline.getValue().booleanValue()) {
            this.drawRectOutline(graphics, left, top, width, height, this.outlineColor.getValue().getRGB());
        }
        for (int slot = 0; slot < 27; ++slot) {
            class_1799 stack;
            class_1799 class_17992 = stack = inEditor ? class_1799.field_8037 : AutoRegearHudModule.mc.field_1724.field_7512.method_7611(slot).method_7677();
            if (stack.method_7960()) continue;
            int itemX = left + 2 + slot % 9 * 18 + 1;
            int itemY = top + 2 + slot / 9 * 18 + 1;
            graphics.method_51427(stack, itemX, itemY);
            graphics.method_51431(AutoRegearHudModule.mc.field_1772, stack, itemX, itemY);
        }
    }

    private boolean shouldRenderContent() {
        return AutoRegearModule.INSTANCE != null && AutoRegearModule.INSTANCE.isEnabled() && AutoRegearModule.INSTANCE.silentScreenActive;
    }

    private void drawRectOutline(class_332 graphics, int x, int y, int width, int height, int color) {
        graphics.method_25294(x, y, x + width, y + 1, color);
        graphics.method_25294(x, y + height - 1, x + width, y + height, color);
        graphics.method_25294(x, y + 1, x + 1, y + height - 1, color);
        graphics.method_25294(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public static enum DisplayMode {
        TWO_D,
        WORLD;

    }
}

