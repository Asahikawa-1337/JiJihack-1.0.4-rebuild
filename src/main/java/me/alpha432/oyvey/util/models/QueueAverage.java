/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.models;

import java.util.Arrays;

public class QueueAverage {
    private final double[] buf;
    private int idx = 0;
    private int count = 0;
    private double sum = 0.0;
    private final long clearTime;
    private long lastAddTime = System.currentTimeMillis();

    public QueueAverage(int capacity) {
        this.buf = new double[capacity];
        this.clearTime = -1L;
    }

    public QueueAverage(int capacity, long clearTime) {
        this.buf = new double[capacity];
        this.clearTime = clearTime;
    }

    public void add(double v) {
        this.lastAddTime = System.currentTimeMillis();
        if (this.count < this.buf.length) {
            this.buf[this.idx] = v;
            this.sum += v;
            ++this.count;
        } else {
            this.sum -= this.buf[this.idx];
            this.buf[this.idx] = v;
            this.sum += v;
        }
        if (++this.idx == this.buf.length) {
            this.idx = 0;
        }
    }

    public double average() {
        if (this.clearTime != -1L && System.currentTimeMillis() - this.lastAddTime > this.clearTime) {
            this.clear();
        }
        return this.count == 0 ? 0.0 : this.sum / (double)this.count;
    }

    public void clear() {
        this.idx = 0;
        this.count = 0;
        this.sum = 0.0;
        Arrays.fill(this.buf, 0.0);
    }
}

