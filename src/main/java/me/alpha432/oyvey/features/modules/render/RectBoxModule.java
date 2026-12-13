/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.CaptureMark;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public class RectBoxModule
extends Module {
    public static RectBoxModule INSTANCE;
    public static class_1297 autoTargetEntity;
    public static List<class_1297> autoTargetEntities;
    public final Setting<Boolean> nurikZapen = this.bool("NurikZapen", true);
    public final Setting<Boolean> players = this.bool("Players", true);
    public final Setting<Boolean> skipFriends = this.bool("SkipFriends", true);
    public final Setting<Boolean> skipDead = this.bool("SkipDead", true);
    public final Setting<Boolean> autoTarget = this.bool("AutoTarget", true);
    public final Setting<Double> range = this.num("Range", Double.valueOf(20.0), Double.valueOf(0.0), Double.valueOf(50.0), 0.1);
    public final Setting<Double> targetCount = this.num("TargetCount", Double.valueOf(1.0), Double.valueOf(1.0), Double.valueOf(10.0), 1.0);
    public final Setting<Boolean> rainbow = this.bool("Rainbow", false);
    public final Setting<Color> color = this.color("Color", 189, 153, 255, 255);

    public RectBoxModule() {
        super("RectBox", "Renders the rotating capture rectangle on players (BULLWW TargetESP port).", Module.Category.RENDER);
        INSTANCE = this;
        this.displayName.setValueNoEvent("\u77e9\u5f62\u6846");
    }

    @Override
    public void onEnable() {
        autoTargetEntities.clear();
        autoTargetEntity = null;
    }

    @Override
    public void onDisable() {
        autoTargetEntities.clear();
        autoTargetEntity = null;
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (RectBoxModule.nullCheck()) {
            return;
        }
        CaptureMark.tick();
        if (!this.autoTarget.getValue().booleanValue()) {
            return;
        }
        autoTargetEntities.clear();
        ArrayList<class_1297> validEntities = new ArrayList<class_1297>();
        for (class_1297 entity : RectBoxModule.mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1657) || entity == RectBoxModule.mc.field_1724 || !this.players.getValue().booleanValue() || this.skipFriends.getValue().booleanValue() && OyVey.friendManager != null && OyVey.friendManager.isFriend((class_1657)entity)) continue;
            double distance = RectBoxModule.mc.field_1724.method_5858(entity);
            if (!(this.range.getValue() <= 0.0) && !(distance <= this.range.getValue() * this.range.getValue())) continue;
            validEntities.add(entity);
        }
        validEntities.sort(Comparator.comparingDouble(e -> RectBoxModule.mc.field_1724.method_5858(e)));
        int count = Math.min(this.targetCount.getValue().intValue(), validEntities.size());
        for (int i = 0; i < count; ++i) {
            autoTargetEntities.add((class_1297)validEntities.get(i));
        }
        autoTargetEntity = autoTargetEntities.isEmpty() ? null : autoTargetEntities.get(0);
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (RectBoxModule.nullCheck() || !this.nurikZapen.getValue().booleanValue() || !this.autoTarget.getValue().booleanValue() || autoTargetEntities.isEmpty()) {
            return;
        }
        for (class_1297 entity : autoTargetEntities) {
            if (!this.players.getValue().booleanValue() || !(entity instanceof class_1657) || !entity.method_5805() || this.skipDead.getValue().booleanValue() && !entity.method_5805() || this.skipFriends.getValue().booleanValue() && OyVey.friendManager != null && OyVey.friendManager.isFriend((class_1657)entity) || this.range.getValue() > 0.0 && RectBoxModule.mc.field_1724.method_5858(entity) > this.range.getValue() * this.range.getValue()) continue;
            CaptureMark.render(entity, this.color.getValue(), this.rainbow.getValue(), event.getDelta());
        }
    }

    static {
        autoTargetEntities = new ArrayList<class_1297>();
    }
}

