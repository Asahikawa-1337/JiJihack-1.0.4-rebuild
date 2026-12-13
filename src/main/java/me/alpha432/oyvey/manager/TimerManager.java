/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.manager;

import java.util.IdentityHashMap;
import java.util.Map;
import me.alpha432.oyvey.OyVey;

public final class TimerManager {
    public static final int PRIORITY_MACE_SPOOF = 500;
    public static final int PRIORITY_TIMER_MODULE = 400;
    public static final int PRIORITY_MACE_GOD = 300;
    public static final int PRIORITY_HOLE_SNAP = 200;
    public static final int PRIORITY_ELYTRA_FLY = 100;
    public static final int PRIORITY_NO_WEB = 50;
    private final Map<Object, Request> requests = new IdentityHashMap<Object, Request>();
    private long sequence;

    public synchronized void request(Object owner, float multiplier, int priority) {
        if (owner == null) {
            return;
        }
        if (!Float.isFinite(multiplier) || multiplier <= 0.0f) {
            this.release(owner);
            return;
        }
        this.requests.put(owner, new Request(multiplier, priority, ++this.sequence));
        this.recalculate();
    }

    public synchronized void release(Object owner) {
        if (owner == null || this.requests.remove(owner) == null) {
            return;
        }
        this.recalculate();
    }

    public synchronized void reset() {
        this.requests.clear();
        OyVey.TIMER = 1.0f;
    }

    private void recalculate() {
        Request selected = null;
        for (Request request : this.requests.values()) {
            if (selected != null && request.priority() <= selected.priority() && (request.priority() != selected.priority() || request.sequence() <= selected.sequence())) continue;
            selected = request;
        }
        OyVey.TIMER = selected == null ? 1.0f : selected.multiplier();
    }

    private record Request(float multiplier, int priority, long sequence) {
    }
}

