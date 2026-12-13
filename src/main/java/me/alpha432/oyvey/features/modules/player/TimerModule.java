/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.player;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class TimerModule
extends Module {
    public final Setting<Mode> mode = this.mode("Mode", Mode.NORMAL);
    public final Setting<Float> speed = this.num("Speed", Float.valueOf(1.9f), Float.valueOf(0.1f), Float.valueOf(15.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> lag = this.bool("Lag", false);
    public final Setting<Float> threshold = this.num("Threshold", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(10.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> step = this.bool("Step", false);

    public TimerModule() {
        super("Timer", "Speeds up the game", Module.Category.PLAYER);
    }

    @Override
    public void onEnable() {
        this.applyTimer();
    }

    @Override
    public void onTick() {
        this.applyTimer();
    }

    @Override
    public void onDisable() {
        this.releaseTimer();
    }

    private void applyTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.request(this, this.getEffectiveSpeed(), 400);
        }
    }

    private void releaseTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.release(this);
        }
    }

    public float getEffectiveSpeed() {
        float value = this.speed.getValue().floatValue();
        if (this.mode.getValue() == Mode.INTAVE) {
            value = Math.min(value, 1.5f);
        }
        if (this.mode.getValue() == Mode.GRIM) {
            value = Math.min(value, 1.2f);
        }
        return value;
    }

    public static enum Mode {
        NORMAL,
        INTAVE,
        GRIM;

    }
}

