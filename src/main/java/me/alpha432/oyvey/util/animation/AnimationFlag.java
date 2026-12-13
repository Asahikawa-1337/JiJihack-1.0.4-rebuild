/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.animation;

import me.alpha432.oyvey.util.animation.Easing;

public final class AnimationFlag {
    private Easing easing;
    private final float length;
    private float previous;
    private float current;
    private long time = System.currentTimeMillis();

    public AnimationFlag(Easing easing, float length) {
        this.easing = easing;
        this.length = length;
    }

    public float getAndUpdate(float value) {
        float rendered = this.get();
        if (!Float.isNaN(value) && this.current != value) {
            this.previous = rendered;
            this.current = value;
            this.time = System.currentTimeMillis();
        }
        return rendered;
    }

    public float get() {
        return this.easing.incOrDec(Easing.toDelta(this.time, this.length), this.previous, this.current);
    }

    public void force(float value) {
        this.previous = value;
        this.current = value;
        this.time = System.currentTimeMillis();
    }

    public void setEasing(Easing easing) {
        this.easing = easing;
    }
}

