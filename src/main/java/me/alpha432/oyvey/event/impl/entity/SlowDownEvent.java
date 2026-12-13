/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.event.impl.entity;

import me.alpha432.oyvey.event.Event;

public class SlowDownEvent
extends Event {
    private float factor;

    public SlowDownEvent(float factor) {
        this.factor = factor;
    }

    public float getFactor() {
        return this.factor;
    }

    public void setFactor(float factor) {
        this.factor = factor;
    }
}

