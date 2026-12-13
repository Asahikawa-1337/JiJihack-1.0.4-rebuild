/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.JumpDelayEvent;
import me.alpha432.oyvey.features.modules.Module;

public class NoJumpDelayModule
extends Module {
    public NoJumpDelayModule() {
        super("NoJumpDelay", "Disables jump delay", Module.Category.MOVEMENT);
    }

    @Subscribe
    public void onJumpDelay(JumpDelayEvent event) {
        event.setDelay(0);
    }
}

