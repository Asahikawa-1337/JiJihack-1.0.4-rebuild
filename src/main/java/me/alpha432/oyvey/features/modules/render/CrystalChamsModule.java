/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10014
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_3879
 */
package me.alpha432.oyvey.features.modules.render;

import java.awt.Color;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_10014;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_3879;

public class CrystalChamsModule
extends Module {
    public static CrystalChamsModule INSTANCE;
    public final Setting<Page> page = this.mode("Page", Page.COLOR);
    public final Setting<Float> scale = this.num("Scale", Float.valueOf(0.8f), Float.valueOf(0.1f), Float.valueOf(4.0f), Float.valueOf(0.1f));
    public final Setting<Integer> modelAlpha = this.num("ModelAlpha", Integer.valueOf(51), Integer.valueOf(0), Integer.valueOf(255), 1);
    public final Setting<Boolean> renderCore = this.bool("VanillaCore", false);
    public final Setting<Float> coreScale = this.num("CoreScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> renderInner = this.bool("VanillaInner", false);
    public final Setting<Float> innerScale = this.num("InnerScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> renderOuter = this.bool("VanillaOuter", false);
    public final Setting<Float> outerScale = this.num("OuterScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> renderBase = this.bool("VanillaBase", false);
    public final Setting<Float> baseScale = this.num("BaseScale", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> fillCore = this.bool("FillCore", true);
    public final Setting<Boolean> fillInner = this.bool("FillInner", true);
    public final Setting<Boolean> fillOuter = this.bool("FillOuter", true);
    public final Setting<Boolean> fillBase = this.bool("FillBase", false);
    public final Setting<Boolean> filledDepth = this.bool("FilledDepth", true);
    public final Setting<Color> filledColor = this.color("FilledColor", 116, 222, 222, 42);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Boolean> outlineCore = this.bool("OutlineCore", true);
    public final Setting<Boolean> outlineInner = this.bool("OutlineInner", true);
    public final Setting<Boolean> outlineOuter = this.bool("OutlineOuter", true);
    public final Setting<Boolean> outlineBase = this.bool("OutlineBase", false);
    public final Setting<Boolean> outlineDepth = this.bool("OutlineDepth", true);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 116, 222, 222, 255);
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.75f), Float.valueOf(0.25f), Float.valueOf(8.0f), Float.valueOf(0.25f));
    public final Setting<Boolean> throughWall = this.bool("ThroughWall", true);
    public final Setting<Double> range = this.num("Range", Double.valueOf(16.0), Double.valueOf(0.0), Double.valueOf(64.0), 0.5);
    public final Setting<Boolean> spin = this.bool("Spin", true);
    public final Setting<Float> spinSpeed = this.num("SpinSpeed", Float.valueOf(1.9f), Float.valueOf(0.0f), Float.valueOf(5.0f), Float.valueOf(0.1f));
    public final Setting<Boolean> bob = this.bool("Bob", true);
    public final Setting<Float> bobHeight = this.num("BobHeight", Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(3.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> baseHeight = this.bool("BaseHeight", true);
    public final Setting<Float> baseHeightOffset = this.num("BaseHeightOffset", Float.valueOf(0.10000002f), Float.valueOf(-1.0f), Float.valueOf(2.0f), Float.valueOf(0.05f));
    private final Set<class_10014> states = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
    private final Map<class_10014, class_3879> baseModels = Collections.synchronizedMap(new WeakHashMap());

    public CrystalChamsModule() {
        super("CrystalChams", "Renders custom chams for end crystals with layer controls.", Module.Category.RENDER);
        INSTANCE = this;
        for (Setting setting : new Setting[]{this.scale, this.modelAlpha, this.renderCore, this.coreScale, this.renderInner, this.innerScale, this.renderOuter, this.outerScale, this.renderBase, this.baseScale, this.filled, this.fillCore, this.fillInner, this.fillOuter, this.fillBase, this.filledDepth, this.filledColor, this.outline, this.outlineCore, this.outlineInner, this.outlineOuter, this.outlineBase, this.outlineDepth, this.outlineColor, this.lineWidth, this.throughWall, this.range}) {
            setting.setVisibility(v -> this.page.getValue() == Page.COLOR);
        }
        this.spin.setVisibility(v -> this.page.getValue() == Page.ANIMATION);
        this.spinSpeed.setVisibility(v -> this.page.getValue() == Page.ANIMATION && this.spin.getValue() != false);
        this.bob.setVisibility(v -> this.page.getValue() == Page.ANIMATION);
        this.bobHeight.setVisibility(v -> this.page.getValue() == Page.ANIMATION && this.bob.getValue() != false);
        this.baseHeight.setVisibility(v -> this.page.getValue() == Page.ANIMATION);
        this.baseHeightOffset.setVisibility(v -> this.page.getValue() == Page.ANIMATION && this.baseHeight.getValue() != false);
        this.coreScale.setParent(this.renderCore);
        this.innerScale.setParent(this.renderInner);
        this.outerScale.setParent(this.renderOuter);
        this.baseScale.setParent(this.renderBase);
        this.fillCore.setParent(this.filled);
        this.fillInner.setParent(this.filled);
        this.fillOuter.setParent(this.filled);
        this.fillBase.setParent(this.filled);
        this.filledDepth.setParent(this.filled);
        this.filledColor.setParent(this.filled);
        this.outlineCore.setParent(this.outline);
        this.outlineInner.setParent(this.outline);
        this.outlineOuter.setParent(this.outline);
        this.outlineBase.setParent(this.outline);
        this.outlineDepth.setParent(this.outline);
        this.outlineColor.setParent(this.outline);
        this.lineWidth.setParent(this.outline);
    }

    public boolean shouldRender(class_1511 crystal) {
        if (!this.isEnabled() || CrystalChamsModule.nullCheck() || crystal == null || !crystal.method_5805()) {
            return false;
        }
        return CrystalChamsModule.mc.field_1724.method_5858((class_1297)crystal) <= this.range.getValue() * this.range.getValue();
    }

    public void markState(class_1511 crystal, Object state) {
        if (!(state instanceof class_10014)) {
            return;
        }
        class_10014 crystalState = (class_10014)state;
        if (this.shouldRender(crystal)) {
            this.states.add(crystalState);
        } else {
            this.states.remove(crystalState);
        }
    }

    public boolean isCrystalState(Object state) {
        class_10014 crystalState;
        return state instanceof class_10014 && this.states.contains(crystalState = (class_10014)state);
    }

    public void markBaseModel(Object state, class_3879 model) {
        if (state instanceof class_10014) {
            class_10014 crystalState = (class_10014)state;
            this.baseModels.put(crystalState, model);
        }
    }

    public boolean isBaseModel(Object state, class_3879 model) {
        class_10014 crystalState;
        return state instanceof class_10014 && this.baseModels.get(crystalState = (class_10014)state) == model;
    }

    public boolean shouldFill() {
        return this.isEnabled() && this.filled.getValue() != false;
    }

    public boolean shouldOutline() {
        return this.isEnabled() && this.outline.getValue() != false;
    }

    public boolean shouldCancelVanilla() {
        return this.isEnabled() && this.renderCore.getValue() == false && this.renderInner.getValue() == false && this.renderOuter.getValue() == false && this.renderBase.getValue() == false;
    }

    public int getFillColor() {
        return this.filledColor.getValue().getRGB();
    }

    public int getOutlineColor() {
        return this.outlineColor.getValue().getRGB();
    }

    public float getScale() {
        return this.scale.getValue().floatValue();
    }

    public float getLineWidth() {
        return this.lineWidth.getValue().floatValue();
    }

    public boolean shouldFillDepth() {
        return this.filledDepth.getValue() != false && this.throughWall.getValue() == false;
    }

    public boolean shouldOutlineDepth() {
        return this.outlineDepth.getValue() != false && this.throughWall.getValue() == false;
    }

    public int getModelAlphaColor() {
        return this.modelAlpha.getValue() << 24 | 0xFFFFFF;
    }

    public static enum Page {
        COLOR,
        ANIMATION;

    }
}

