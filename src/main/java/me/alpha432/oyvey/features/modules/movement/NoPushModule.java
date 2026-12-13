/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.PushEvent;
import me.alpha432.oyvey.features.modules.Module;

public class NoPushModule
extends Module {
    private static NoPushModule INSTANCE;

    public NoPushModule() {
        super("NoPush", "Prevents entity and block pushes", Module.Category.MOVEMENT);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Subscribe
    public void onPush(PushEvent event) {
        event.cancel();
    }
}

