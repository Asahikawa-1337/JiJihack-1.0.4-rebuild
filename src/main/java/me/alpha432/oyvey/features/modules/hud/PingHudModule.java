/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.hud.TextHudModule;

public final class PingHudModule
extends TextHudModule {
    public PingHudModule() {
        super("Ping", "Displays the current server latency.", 0.01f, 0.16f);
    }

    @Override
    protected String text() {
        int ping = OyVey.serverManager == null ? 0 : OyVey.serverManager.getPing();
        return "Ping: " + ping + "ms";
    }
}

