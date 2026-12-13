/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 */
package me.alpha432.oyvey.features.modules.movement;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;

public final class NoWebModule
extends Module {
    public static NoWebModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.IGNORE);
    public final Setting<Boolean> onlySneak = this.bool("OnlySneak", false);
    public final Setting<Double> xzSpeed = this.num("XZSpeed", Double.valueOf(26.700000000000003), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Double> ySpeed = this.num("YSpeed", Double.valueOf(27.900000000000002), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Double> speed = this.num("Speed", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(8.0), 0.1);
    private boolean working;

    public NoWebModule() {
        super("NoWeb", "Removes or changes cobweb slowdown.", Module.Category.MOVEMENT);
        INSTANCE = this;
        this.xzSpeed.setVisibility(value -> this.mode.getValue() == Mode.CUSTOM);
        this.ySpeed.setVisibility(value -> this.mode.getValue() == Mode.CUSTOM);
        this.speed.setVisibility(value -> this.mode.getValue() == Mode.VANILLA || this.mode.getValue() == Mode.STRICT);
    }

    @Override
    public void onEnable() {
        this.working = false;
        this.releaseTimer();
    }

    @Override
    public void onDisable() {
        this.working = false;
        this.releaseTimer();
    }

    @Override
    public String getDisplayInfo() {
        String name = this.mode.getValue().name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    @Subscribe
    private void onPreTick(TickEvent.Pre event) {
        if (NoWebModule.nullCheck()) {
            this.working = false;
            this.releaseTimer();
            return;
        }
        this.working = this.shouldWork();
        if (!this.working) {
            this.releaseTimer();
            return;
        }
        switch (this.mode.getValue().ordinal()) {
            case 0: {
                NoWebModule.mc.field_1724.method_18800(NoWebModule.mc.field_1724.method_18798().field_1352, -this.speed.getValue().doubleValue(), NoWebModule.mc.field_1724.method_18798().field_1350);
                break;
            }
            case 1: {
                this.requestTimer();
                break;
            }
            case 2: 
            case 3: {
                this.releaseTimer();
            }
        }
    }

    public boolean affects(class_1297 entity) {
        return this.isEnabled() && entity == NoWebModule.mc.field_1724 && this.sneakOk();
    }

    public boolean sneakOk() {
        return !NoWebModule.nullCheck() && (this.onlySneak.getValue() == false || NoWebModule.mc.field_1690.field_1832.method_1434());
    }

    public double xzScale() {
        return this.xzSpeed.getValue() / 100.0;
    }

    public double yScale() {
        return this.ySpeed.getValue() / 100.0;
    }

    private boolean shouldWork() {
        return !NoWebModule.mc.field_1724.method_24828() && this.sneakOk() && this.isInWeb();
    }

    private boolean isInWeb() {
        class_238 box = NoWebModule.mc.field_1724.method_5829();
        class_2338 min = class_2338.method_49637((double)box.field_1323, (double)box.field_1322, (double)box.field_1321);
        class_2338 max = class_2338.method_49637((double)box.field_1320, (double)box.field_1325, (double)box.field_1324);
        for (class_2338 pos : class_2338.method_10097((class_2338)min, (class_2338)max)) {
            if (!NoWebModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343)) continue;
            return true;
        }
        return false;
    }

    private void requestTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.request(this, this.speed.getValue().floatValue(), 50);
        }
    }

    private void releaseTimer() {
        if (OyVey.timerManager != null) {
            OyVey.timerManager.release(this);
        }
    }

    public static enum Mode {
        VANILLA,
        STRICT,
        CUSTOM,
        IGNORE;

    }
}

