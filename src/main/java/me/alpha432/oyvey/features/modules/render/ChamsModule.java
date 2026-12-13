/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_1297
 *  net.minecraft.class_1308
 *  net.minecraft.class_1429
 *  net.minecraft.class_1511
 *  net.minecraft.class_1621
 *  net.minecraft.class_1657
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
import net.minecraft.class_10042;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1429;
import net.minecraft.class_1511;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_3879;

public class ChamsModule
extends Module {
    public static ChamsModule INSTANCE;
    public final Setting<Boolean> throughWall = this.bool("ThroughWall", true);
    public final Setting<Boolean> cancelVanilla = this.bool("CancelVanilla", false);
    public final Setting<Integer> modelAlpha = this.num("ModelAlpha", Integer.valueOf(91), Integer.valueOf(0), Integer.valueOf(255), 1);
    public final Setting<Boolean> players = this.bool("Players", true);
    public final Setting<Boolean> mobs = this.bool("Mobs", false);
    public final Setting<Boolean> animals = this.bool("Animals", false);
    public final Setting<Boolean> slimes = this.bool("Slimes", false);
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> outline = this.bool("Outline", false);
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.4f), Float.valueOf(0.5f), Float.valueOf(8.0f), Float.valueOf(0.1f));
    public final Setting<Color> fillColor = this.color("FillColor", 255, 255, 255, 64);
    public final Setting<Color> outlineColor = this.color("OutlineColor", 255, 255, 255, 204);
    public final Setting<Color> hand = this.color("Hand", Color.WHITE);
    public final Setting<Color> item = this.color("Item", Color.WHITE);
    private final Set<class_10042> states = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap()));
    private final Map<class_10042, class_3879> baseModels = Collections.synchronizedMap(new WeakHashMap());

    public ChamsModule() {
        super("Chams", "Renders TrollHack-style entity chams.", Module.Category.RENDER);
        INSTANCE = this;
    }

    public boolean shouldRender(class_1297 entity) {
        if (!this.isEnabled() || ChamsModule.nullCheck() || entity == null || entity == ChamsModule.mc.field_1724 || entity instanceof class_1511) {
            return false;
        }
        if (entity instanceof class_1621) {
            return this.slimes.getValue();
        }
        if (entity instanceof class_1657) {
            return this.players.getValue();
        }
        if (entity instanceof class_1429) {
            return this.animals.getValue();
        }
        return entity instanceof class_1308 && this.mobs.getValue() != false;
    }

    public void markState(class_1297 entity, Object state) {
        if (!(state instanceof class_10042)) {
            return;
        }
        class_10042 livingState = (class_10042)state;
        if (this.shouldRender(entity)) {
            this.states.add(livingState);
        } else {
            this.states.remove(livingState);
        }
    }

    public boolean isChamsState(Object state) {
        class_10042 livingState;
        return state instanceof class_10042 && this.states.contains(livingState = (class_10042)state);
    }

    public void markBaseModel(Object state, class_3879 model) {
        if (state instanceof class_10042) {
            class_10042 livingState = (class_10042)state;
            this.baseModels.put(livingState, model);
        }
    }

    public boolean isBaseModel(Object state, class_3879 model) {
        class_10042 livingState;
        return state instanceof class_10042 && this.baseModels.get(livingState = (class_10042)state) == model;
    }

    public boolean shouldFill() {
        return this.isEnabled() && this.filled.getValue() != false;
    }

    public boolean shouldOutline() {
        return this.isEnabled() && this.outline.getValue() != false;
    }

    public boolean shouldCancelVanilla() {
        return this.isEnabled() && this.cancelVanilla.getValue() != false;
    }

    public int getModelAlphaColor() {
        return this.modelAlpha.getValue() << 24 | 0xFFFFFF;
    }

    public int getFillColor() {
        return this.fillColor.getValue().getRGB();
    }

    public int getOutlineColor() {
        return this.outlineColor.getValue().getRGB();
    }

    public float getLineWidth() {
        return this.lineWidth.getValue().floatValue();
    }

    public boolean shouldApplyHandColor() {
        return this.isEnabled() && this.hand.getValue().getRGB() != Color.WHITE.getRGB();
    }

    public int getHandColor() {
        return this.hand.getValue().getRGB();
    }

    public boolean shouldApplyItemColor() {
        return this.isEnabled() && this.item.getValue().getRGB() != Color.WHITE.getRGB();
    }

    public int getItemColor() {
        return this.item.getValue().getRGB();
    }
}

