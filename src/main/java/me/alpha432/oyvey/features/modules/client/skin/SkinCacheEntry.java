/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package me.alpha432.oyvey.features.modules.client.skin;

import net.minecraft.class_2960;

public final class SkinCacheEntry {
    private static final long EXPIRE_TIME = 1800000L;
    private final class_2960 identifier;
    private final boolean slim;
    private final String playerName;
    private final long timestamp;
    private volatile boolean registered;

    public SkinCacheEntry(class_2960 identifier, boolean slim, String playerName, long timestamp) {
        this.identifier = identifier;
        this.slim = slim;
        this.playerName = playerName;
        this.timestamp = timestamp;
    }

    public class_2960 identifier() {
        return this.identifier;
    }

    public boolean slim() {
        return this.slim;
    }

    public String playerName() {
        return this.playerName;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - this.timestamp > 1800000L;
    }

    public boolean isRegistered() {
        return this.registered;
    }

    public void markRegistered() {
        this.registered = true;
    }
}

