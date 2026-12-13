/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.models;

import java.util.concurrent.CopyOnWriteArrayList;

public class PerSecond {
    private final CopyOnWriteArrayList<Long> counter = new CopyOnWriteArrayList();

    public void count() {
        this.counter.add(System.currentTimeMillis() + 1000L);
    }

    public int getPerSecond() {
        long time = System.currentTimeMillis();
        while (!this.counter.isEmpty() && this.counter.getFirst() != null && this.counter.getFirst() < time) {
            this.counter.remove(0);
        }
        return this.counter.size();
    }
}

