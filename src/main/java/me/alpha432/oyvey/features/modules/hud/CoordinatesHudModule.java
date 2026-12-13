/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_3532
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import net.minecraft.class_1937;
import net.minecraft.class_3532;

public class CoordinatesHudModule
extends HudModule {
    public final Setting<Boolean> nether = this.bool("Nether", true);
    public final Setting<Boolean> direction = this.bool("Direction", true);
    public final Setting<Boolean> decimals = this.bool("Decimals", true);
    public final Setting<Color> color = this.color("Color", Color.WHITE);
    public final Setting<Boolean> shadow = this.bool("Shadow", true);

    public CoordinatesHudModule() {
        super("Coordinates", "Display coordinates", 150.0f, 20.0f);
    }

    @Override
    protected void render(Render2DEvent e) {
        super.render(e);
        List<String> lines = this.lines();
        float y = this.getY();
        int width = 0;
        int lineHeight = FontRenderUtil.height();
        for (String line : lines) {
            FontRenderUtil.draw(e.getContext(), line, (double)this.getX(), (double)y, this.color.getValue().getRGB(), (boolean)this.shadow.getValue());
            width = Math.max(width, FontRenderUtil.width(line));
            y += (float)lineHeight;
        }
        this.setWidth(width);
        this.setHeight(Math.max(lineHeight, lines.size() * lineHeight));
    }

    private List<String> lines() {
        if (CoordinatesHudModule.nullCheck()) {
            return List.of("South [+Z]", "XYZ: 0, 0, 0 [0, 0]");
        }
        ArrayList<String> result = new ArrayList<String>();
        if (this.direction.getValue().booleanValue()) {
            result.add(this.facing());
        }
        Object coordinates = this.decimals.getValue() != false ? String.format(Locale.ROOT, "XYZ: %.1f, %.1f, %.1f", CoordinatesHudModule.mc.field_1724.method_23317(), CoordinatesHudModule.mc.field_1724.method_23318(), CoordinatesHudModule.mc.field_1724.method_23321()) : "XYZ: " + CoordinatesHudModule.mc.field_1724.method_31477() + ", " + CoordinatesHudModule.mc.field_1724.method_31478() + ", " + CoordinatesHudModule.mc.field_1724.method_31479();
        if (this.nether.getValue().booleanValue()) {
            boolean inNether = CoordinatesHudModule.mc.field_1687.method_27983().equals(class_1937.field_25180);
            double factor = inNether ? 8.0 : 0.125;
            coordinates = (String)coordinates + String.format(Locale.ROOT, " [%d, %d]", (int)(CoordinatesHudModule.mc.field_1724.method_23317() * factor), (int)(CoordinatesHudModule.mc.field_1724.method_23321() * factor));
        }
        result.add((String)coordinates);
        return result;
    }

    private String facing() {
        float yaw = class_3532.method_15341((float)CoordinatesHudModule.mc.field_1724.method_36454(), (float)360.0f);
        if (yaw >= 337.5f || yaw < 22.5f) {
            return "South [+Z]";
        }
        if (yaw < 67.5f) {
            return "Southwest [-X +Z]";
        }
        if (yaw < 112.5f) {
            return "West [-X]";
        }
        if (yaw < 157.5f) {
            return "Northwest [-X -Z]";
        }
        if (yaw < 202.5f) {
            return "North [-Z]";
        }
        if (yaw < 247.5f) {
            return "Northeast [+X -Z]";
        }
        if (yaw < 292.5f) {
            return "East [+X]";
        }
        return "Southeast [+X +Z]";
    }
}

