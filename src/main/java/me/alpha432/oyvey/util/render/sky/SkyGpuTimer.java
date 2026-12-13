/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL33C
 */
package me.alpha432.oyvey.util.render.sky;

import me.alpha432.oyvey.util.render.sky.SkyTraceBudget;
import me.alpha432.oyvey.util.render.sky.SkyUpdateSchedule;
import org.lwjgl.opengl.GL33C;

final class SkyGpuTimer
implements AutoCloseable {
    private static final int CAPACITY = 4;
    private final int[][] queries = new int[4][3];
    private final int[] strides = new int[4];
    private int read;
    private int write;
    private int pending;
    private boolean recording;

    SkyGpuTimer() {
        for (int[] frame : this.queries) {
            GL33C.glGenQueries((int[])frame);
        }
    }

    void poll(SkyTraceBudget policy, SkyUpdateSchedule schedule, double budgetMillis) {
        if (this.pending == 0 || GL33C.glGetQueryObjecti((int)this.queries[this.read][2], (int)34919) == 0) {
            return;
        }
        long start = GL33C.glGetQueryObjecti64((int)this.queries[this.read][0], (int)34918);
        long traceEnd = GL33C.glGetQueryObjecti64((int)this.queries[this.read][1], (int)34918);
        long end = GL33C.glGetQueryObjecti64((int)this.queries[this.read][2], (int)34918);
        if (this.strides[this.read] == 0) {
            schedule.measuredDisplay((double)(end - start) / 1000000.0);
        } else {
            policy.measured((double)(traceEnd - start) / 1000000.0, (double)(end - start) / 1000000.0, budgetMillis, this.strides[this.read]);
            schedule.measured((double)(end - start) / 1000000.0);
        }
        this.read = (this.read + 1) % 4;
        --this.pending;
    }

    void begin(int stride) {
        boolean bl = this.recording = this.pending < 4;
        if (!this.recording) {
            return;
        }
        this.strides[this.write] = stride;
        GL33C.glQueryCounter((int)this.queries[this.write][0], (int)36392);
    }

    void endTrace() {
        if (this.recording) {
            GL33C.glQueryCounter((int)this.queries[this.write][1], (int)36392);
        }
    }

    void end() {
        if (!this.recording) {
            return;
        }
        GL33C.glQueryCounter((int)this.queries[this.write][2], (int)36392);
        this.write = (this.write + 1) % 4;
        ++this.pending;
        this.recording = false;
    }

    @Override
    public void close() {
        for (int[] frame : this.queries) {
            GL33C.glDeleteQueries((int[])frame);
        }
    }
}

