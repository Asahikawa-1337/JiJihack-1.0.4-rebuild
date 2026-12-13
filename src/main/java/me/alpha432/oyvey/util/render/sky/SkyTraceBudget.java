/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render.sky;

final class SkyTraceBudget {
    static final int MIN_STRIDE = 2;
    static final int MAX_STRIDE = 4;
    private int stride = 4;
    private int phase;
    private int underBudget;

    SkyTraceBudget() {
    }

    int stride() {
        return this.stride;
    }

    void measured(double traceMillis, double totalMillis, double budgetMillis, int measuredStride) {
        if (!Double.isFinite(traceMillis) || !Double.isFinite(totalMillis) || traceMillis <= 0.0 || measuredStride != this.stride) {
            return;
        }
        double available = Math.max(0.5, budgetMillis * 4.0 - Math.max(0.0, totalMillis - traceMillis));
        if (traceMillis > available * 1.3 && this.stride < 4) {
            this.stride *= 2;
            this.underBudget = 0;
            this.phase = 0;
        } else if (traceMillis * 4.0 < available * 0.8 && this.stride > 2) {
            if (++this.underBudget >= 8) {
                this.stride /= 2;
                this.underBudget = 0;
                this.phase = 0;
            }
        } else {
            this.underBudget = 0;
        }
    }

    int offsetX() {
        return SkyTraceBudget.offset(this.phase, this.stride, 0);
    }

    int offsetY() {
        return SkyTraceBudget.offset(this.phase, this.stride, 1);
    }

    void advance() {
        this.phase = (this.phase + 1) % (this.stride * this.stride);
    }

    static int offset(int phase, int stride, int axis) {
        int value = 0;
        int bit = stride >> 1;
        int source = axis;
        while (bit > 0) {
            if ((phase & 1 << source) != 0) {
                value |= bit;
            }
            bit >>= 1;
            source += 2;
        }
        return value;
    }

    void reset() {
        this.stride = 4;
        this.underBudget = 0;
        this.phase = 0;
    }
}

