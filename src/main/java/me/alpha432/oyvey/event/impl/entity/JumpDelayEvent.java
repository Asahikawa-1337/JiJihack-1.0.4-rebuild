/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.event.impl.entity;

import me.alpha432.oyvey.event.Event;

public class JumpDelayEvent
extends Event {
    private int delay;

    public JumpDelayEvent(int delay) {
        this.delay = delay;
    }

    public int getDelay() {
        return this.delay;
    }

    public void setDelay(int delay) {
        this.delay = delay;
    }
}

