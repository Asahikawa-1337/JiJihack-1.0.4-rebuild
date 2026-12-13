/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.event.impl.input;

import me.alpha432.oyvey.event.Event;

public class KeyInputEvent
extends Event {
    private final int key;
    private final int action;

    public KeyInputEvent(int key) {
        this(key, 1);
    }

    public KeyInputEvent(int key, int action) {
        this.key = key;
        this.action = action;
    }

    public int getKey() {
        return this.key;
    }

    public int getAction() {
        return this.action;
    }
}

