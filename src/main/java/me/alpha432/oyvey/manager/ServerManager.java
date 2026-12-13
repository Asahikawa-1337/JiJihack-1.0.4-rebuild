/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.manager;

import java.util.Arrays;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.util.models.Timer;

public class ServerManager
extends Feature {
    private final float[] tpsCounts = new float[10];
    private final Timer timer = new Timer();
    private float tps = 20.0f;
    private long lastUpdate = -1L;
    private String serverBrand = "";

    public void onPacketReceived() {
        this.timer.reset();
    }

    public void update() {
        double d;
        float f;
        long currentTime = System.currentTimeMillis();
        if (this.lastUpdate == -1L) {
            this.lastUpdate = currentTime;
            return;
        }
        long timeDiff = currentTime - this.lastUpdate;
        float tickTime = (float)timeDiff / 20.0f;
        if (tickTime == 0.0f) {
            tickTime = 50.0f;
        }
        float tps = 1000.0f / tickTime;
        if (tps > 20.0f) {
            tps = 20.0f;
        }
        System.arraycopy(this.tpsCounts, 0, this.tpsCounts, 1, this.tpsCounts.length - 1);
        this.tpsCounts[0] = tps;
        double total = 0.0;
        for (float f2 : this.tpsCounts) {
            total += (double)f2;
        }
        total /= (double)this.tpsCounts.length;
        if (total > 20.0) {
            total = 20.0;
        }
        this.tps = (float)total;
        this.lastUpdate = currentTime;
    }

    @Override
    public void reset() {
        Arrays.fill(this.tpsCounts, 20.0f);
        this.tps = 20.0f;
    }

    public boolean isServerNotResponding() {
        return this.timer.passedMs(2000L);
    }

    public long serverRespondingTime() {
        return this.timer.getPassedTimeMs();
    }

    public float getTpsFactor() {
        return 20.0f / this.tps;
    }

    public float getTps() {
        return this.tps;
    }

    public String getServerBrand() {
        return this.serverBrand;
    }

    public void setServerBrand(String brand) {
        this.serverBrand = brand;
    }

    public int getPing() {
        if (ServerManager.nullCheck()) {
            return 0;
        }
        try {
            return mc.method_1562().method_2874(ServerManager.mc.field_1724.method_7334().name()).method_2959();
        }
        catch (Throwable e) {
            return 0;
        }
    }
}

