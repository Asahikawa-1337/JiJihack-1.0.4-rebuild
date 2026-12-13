/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render.sky;

final class SkyUpdateSchedule {
    private static final long MIN_INTERVAL = 8333333L;
    private double credit;
    private double costMillis = 4.0;
    private double displayMillis = 0.2;
    private long lastUpdate;

    SkyUpdateSchedule() {
    }

    boolean update(long now, double budgetMillis, boolean invalid) {
        double extraCost = Math.max(0.05, this.costMillis - this.displayMillis);
        this.credit = Math.min(extraCost * 2.0, this.credit + Math.max(0.01, budgetMillis - this.displayMillis));
        if (invalid || now - this.lastUpdate >= 8333333L && this.credit >= extraCost) {
            this.credit = Math.max(-extraCost, this.credit - extraCost);
            this.lastUpdate = now;
            return true;
        }
        return false;
    }

    void measured(double millis) {
        if (!Double.isFinite(millis) || millis <= 0.0) {
            return;
        }
        this.costMillis = Math.max(0.1, Math.min(100.0, this.costMillis * 0.5 + millis * 0.5));
    }

    void reset() {
        this.credit = 0.0;
        this.costMillis = 4.0;
        this.displayMillis = 0.2;
        this.lastUpdate = 0L;
    }

    void measuredDisplay(double millis) {
        if (!Double.isFinite(millis) || millis <= 0.0) {
            return;
        }
        this.displayMillis = Math.max(0.01, Math.min(20.0, this.displayMillis * 0.8 + millis * 0.2));
    }
}

