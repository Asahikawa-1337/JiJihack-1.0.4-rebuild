/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1429
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_1682
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_1429;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1682;
import net.minecraft.class_746;

public class ShaderModule
extends Module {
    private static ShaderModule INSTANCE;
    public final Setting<Boolean> self = this.bool("Self", true);
    public final Setting<Boolean> crystals = this.bool("Crystals", true);
    public final Setting<Boolean> animals = this.bool("Animals", false);
    public final Setting<Boolean> hostiles = this.bool("Hostiles", false);
    public final Setting<Boolean> thrown = this.bool("Thrown", true);
    public final Setting<Boolean> hands = this.bool("Hands", true);
    public final Setting<Boolean> items = this.bool("Items", false);
    public final Setting<Boolean> invisible = this.bool("Invisible", false);
    public final Setting<Boolean> players = this.bool("Players", true);
    public final Setting<ShaderMode> shader = this.mode("Shader", ShaderMode.COLOR);
    public final Setting<Color> color = this.color("Color", 222, 191, 222, 0);
    public final Setting<Color> color2 = this.color("Color2", 255, 0, 255, 100);
    public final Setting<Color> outline = this.color("Outline", 106, 197, 222, 255);
    public final Setting<Color> outline2 = this.color("Outline2", 255, 0, 255, 255);
    public final Setting<OutlineType> outlineType = this.mode("OutlineType", OutlineType.MULTILAYER);
    public final Setting<Integer> lineWidth = this.num("OutlineWidth", 10, 0, 50);
    public final Setting<Integer> speed = this.num("Speed", 2, 1, 100);
    public final Setting<Float> fractal = this.num("Fractal", Float.valueOf(2.5f), Float.valueOf(0.0f), Float.valueOf(10.0f));
    public final Setting<Float> factor = this.num("Factor", Float.valueOf(2.0f), Float.valueOf(0.0f), Float.valueOf(20.0f));
    public final Setting<Integer> count = this.num("Count", 8, 0, 20);
    public final Setting<Float> steps = this.num("Steps", Float.valueOf(60.0f), Float.valueOf(5.0f), Float.valueOf(100.0f));
    public final Setting<Boolean> ranged = this.bool("Range", true);
    public final Setting<Double> range = this.num("RangeValue", 83.8, 0.1, 300.0);

    public ShaderModule() {
        super("Shader", "Earthhack entity shader effects", Module.Category.RENDER);
        this.color2.setVisibility(value -> this.shader.getValue() == ShaderMode.CIRCLE);
        this.outline2.setVisibility(value -> this.shader.getValue() == ShaderMode.CIRCLE);
        this.fractal.setVisibility(value -> this.shader.getValue() == ShaderMode.GRADIENT);
        this.factor.setVisibility(value -> this.shader.getValue() == ShaderMode.GRADIENT);
        this.count.setVisibility(value -> this.shader.getValue() == ShaderMode.LINES);
        this.steps.setVisibility(value -> this.shader.getValue() == ShaderMode.CIRCLE);
        this.range.setVisibility(value -> this.ranged.getValue());
        INSTANCE = this;
    }

    @Override
    public void onDisable() {
        if (OyVey.shaderManager != null) {
            OyVey.shaderManager.reload();
        }
    }

    public boolean apply(class_1297 entity) {
        if (entity == null) {
            return false;
        }
        if (entity.method_5767() && !this.invisible.getValue().booleanValue()) {
            return false;
        }
        if (this.ranged.getValue().booleanValue() && ShaderModule.mc.field_1724 != null && ShaderModule.mc.field_1724.method_5858(entity) > this.range.getValue() * this.range.getValue()) {
            return false;
        }
        if (entity instanceof class_1657 && !this.players.getValue().booleanValue()) {
            return false;
        }
        if (entity instanceof class_746 && !this.self.getValue().booleanValue()) {
            return false;
        }
        if (entity instanceof class_1511 && !this.crystals.getValue().booleanValue()) {
            return false;
        }
        if (entity instanceof class_1429 && !this.animals.getValue().booleanValue()) {
            return false;
        }
        if (entity instanceof class_1588 && !this.hostiles.getValue().booleanValue()) {
            return false;
        }
        if (entity instanceof class_1682 && !this.thrown.getValue().booleanValue()) {
            return false;
        }
        return !(entity instanceof class_1542) || this.items.getValue() != false;
    }

    public Color createFill() {
        return this.color.getValue();
    }

    public Color createFill2() {
        return this.color2.getValue();
    }

    public Color createOutline() {
        return this.outline.getValue();
    }

    public Color createOutline2() {
        return this.outline2.getValue();
    }

    public float getAlpha() {
        return (float)this.color.getValue().getAlpha() / 255.0f;
    }

    public float getOutlineAlpha() {
        return (float)this.outline.getValue().getAlpha() / 255.0f;
    }

    public static ShaderModule getInstance() {
        return INSTANCE;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static enum ShaderMode {
        COLOR,
        GRADIENT,
        TRUCHET,
        LINES,
        FLOWERS,
        SOUP,
        FLUID,
        CIRCLE,
        NEON,
        TEXTURE,
        SMOOTH;

    }

    public static enum OutlineType {
        SOLID,
        GLOW,
        OVERLAY,
        MULTILAYER;

    }
}

