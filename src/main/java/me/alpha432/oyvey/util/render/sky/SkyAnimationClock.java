/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render.sky;

public final class SkyAnimationClock {
    private long lastNanos;
    private double seconds;
    private boolean started;

    public double advance(long nowNanos, double speed) {
        if (this.started) {
            double delta = Math.clamp((double)(nowNanos - this.lastNanos) / 1.0E9, 0.0, 0.1);
            if (Double.isFinite(speed)) {
                this.seconds += delta * Math.clamp(speed, 0.0, 5.0);
            }
        }
        this.lastNanos = nowNanos;
        this.started = true;
        return this.seconds;
    }

    public void reset() {
        this.lastNanos = 0L;
        this.seconds = 0.0;
        this.started = false;
    }
}

