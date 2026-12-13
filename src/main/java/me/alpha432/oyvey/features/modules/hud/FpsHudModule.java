/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.features.modules.hud.TextHudModule;

public final class FpsHudModule
extends TextHudModule {
    public FpsHudModule() {
        super("FPS", "Displays the current client frame rate.", 0.01f, 0.1f);
    }

    @Override
    protected String text() {
        return "FPS: " + mc.method_47599();
    }
}

