/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_241;
import net.minecraft.class_243;

public final class FlightModule
extends Module {
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(0.6), Double.valueOf(0.0), Double.valueOf(5.0), 0.05);
    public final Setting<Double> verticalSpeed = this.num("VerticalSpeed", Double.valueOf(0.5), Double.valueOf(0.0), Double.valueOf(5.0), 0.05);
    private boolean previousNoGravity;

    public FlightModule() {
        super("Flight", "Moves freely in the air while the module is enabled.", Module.Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        boolean bl = this.previousNoGravity = FlightModule.mc.field_1724 != null && FlightModule.mc.field_1724.method_5740();
        if (FlightModule.mc.field_1724 != null) {
            FlightModule.mc.field_1724.method_5875(true);
        }
    }

    @Override
    public void onDisable() {
        if (FlightModule.mc.field_1724 != null) {
            FlightModule.mc.field_1724.method_5875(this.previousNoGravity);
            class_243 velocity = FlightModule.mc.field_1724.method_18798();
            FlightModule.mc.field_1724.method_18800(velocity.field_1352, 0.0, velocity.field_1350);
        }
    }

    @Subscribe
    private void onTick(TickEvent.Pre event) {
        if (FlightModule.nullCheck()) {
            return;
        }
        FlightModule.mc.field_1724.method_5875(true);
    }

    @Subscribe
    private void onMove(MoveEvent event) {
        if (FlightModule.nullCheck()) {
            return;
        }
        class_241 input = FlightModule.mc.field_1724.field_3913.method_3128();
        double forward = input.field_1342;
        double strafe = input.field_1343;
        double length = Math.sqrt(forward * forward + strafe * strafe);
        if (length > 1.0) {
            forward /= length;
            strafe /= length;
        }
        double radians = Math.toRadians(FlightModule.mc.field_1724.method_36454());
        double horizontalSpeed = this.speed.getValue();
        double x = forward * horizontalSpeed * -Math.sin(radians) + strafe * horizontalSpeed * Math.cos(radians);
        double z = forward * horizontalSpeed * Math.cos(radians) - strafe * horizontalSpeed * -Math.sin(radians);
        double y = 0.0;
        if (FlightModule.mc.field_1690.field_1903.method_1434()) {
            y += this.verticalSpeed.getValue().doubleValue();
        }
        if (FlightModule.mc.field_1690.field_1832.method_1434()) {
            y -= this.verticalSpeed.getValue().doubleValue();
        }
        event.setVec(new class_243(x, y, z));
    }
}

