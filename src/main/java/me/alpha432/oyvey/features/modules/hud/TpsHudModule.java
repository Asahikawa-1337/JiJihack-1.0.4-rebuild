/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.hud;

import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.hud.TextHudModule;

public final class TpsHudModule
extends TextHudModule {
    public TpsHudModule() {
        super("TPS", "Displays the server tick rate.", 0.01f, 0.13f);
    }

    @Override
    protected String text() {
        float tps = OyVey.serverManager == null ? 20.0f : OyVey.serverManager.getTps();
        return String.format(Locale.ROOT, "TPS: %.1f", Float.valueOf(tps));
    }
}

