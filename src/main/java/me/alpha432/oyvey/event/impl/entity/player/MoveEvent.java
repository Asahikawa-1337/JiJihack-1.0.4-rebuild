/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.event.impl.entity.player;

import me.alpha432.oyvey.event.Event;
import net.minecraft.class_243;

public class MoveEvent
extends Event {
    private class_243 vec;
    private boolean stop;

    public MoveEvent(class_243 vec) {
        this(vec, false);
    }

    public MoveEvent(class_243 vec, boolean stop) {
        this.vec = vec;
        this.stop = stop;
    }

    public class_243 getVec() {
        return this.vec;
    }

    public void setVec(class_243 vec) {
        this.vec = vec;
    }

    public double getX() {
        return this.vec.field_1352;
    }

    public double getY() {
        return this.vec.field_1351;
    }

    public double getZ() {
        return this.vec.field_1350;
    }

    public void setX(double x) {
        this.vec = new class_243(x, this.vec.field_1351, this.vec.field_1350);
    }

    public void setY(double y) {
        this.vec = new class_243(this.vec.field_1352, y, this.vec.field_1350);
    }

    public void setZ(double z) {
        this.vec = new class_243(this.vec.field_1352, this.vec.field_1351, z);
    }

    public boolean isStop() {
        return this.stop;
    }

    public void setStop(boolean stop) {
        this.stop = stop;
    }
}

