/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.manager;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.Feature;
import net.minecraft.class_1297;
import net.minecraft.class_1657;

public class SpeedManager
extends Feature {
    private static final int SPEED_NORMALIZATION = 20;
    private final List<Float> localSpeed = new ArrayList<Float>();
    private float localSpeedNormal = 0.0f;

    public SpeedManager() {
        EVENT_BUS.register(this);
    }

    @Subscribe
    private void onTick(TickEvent.Post event) {
        if (!SpeedManager.nullCheck()) {
            this.update();
        }
    }

    public void update() {
        this.localSpeed.add(Float.valueOf(this.getCurrentSpeed((class_1297)SpeedManager.mc.field_1724)));
        while (this.localSpeed.size() > 20) {
            this.localSpeed.removeFirst();
        }
        this.localSpeedNormal = this.localSpeed.stream().reduce(Float.valueOf(0.0f), Float::sum).floatValue() / (float)this.localSpeed.size();
    }

    public double getSpeed(class_1657 player) {
        if (SpeedManager.mc.field_1724 == player) {
            return this.localSpeedNormal;
        }
        return this.getCurrentSpeed((class_1297)player);
    }

    public double getSpeedBpS(class_1657 player) {
        return this.getSpeed(player) * 20.0 * (double)OyVey.TIMER;
    }

    public double getSpeedKmH(class_1657 player) {
        return this.getSpeedBpS(player) * 3.6;
    }

    public float getCurrentSpeed(class_1297 entity) {
        class_1297 vehicle = entity.method_5854();
        double distTraveledX = entity.method_23317() - entity.field_6014;
        double distTraveledZ = entity.method_23321() - entity.field_5969;
        if (vehicle != null) {
            distTraveledX = vehicle.method_23317() - vehicle.field_6014;
            distTraveledZ = vehicle.method_23321() - vehicle.field_5969;
        }
        return (float)Math.hypot(distTraveledX, distTraveledZ);
    }
}

