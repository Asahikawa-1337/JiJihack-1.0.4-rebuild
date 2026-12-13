/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_640
 */
package me.alpha432.oyvey.features.modules.client;

import bichi.event.system.Subscribe;
import java.util.concurrent.ThreadLocalRandom;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_640;

public class PingReporterModule
extends Module {
    public static PingReporterModule INSTANCE;
    public final Setting<Double> delay = this.num("Delay", Double.valueOf(10.5), Double.valueOf(1.0), Double.valueOf(60.0), 0.5);
    public final Setting<Boolean> antiSpam = this.bool("AntiSpam", true, "Appends 4 random letters to bypass server spam filters.");
    private final Timer timer = new Timer();

    public PingReporterModule() {
        super("PingReporter", "Automatically reports your current ping in chat periodically.", Module.Category.CLIENT);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.timer.reset();
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (PingReporterModule.nullCheck()) {
            return;
        }
        if (this.timer.passedMs((long)(this.delay.getValue() * 1000.0))) {
            int currentPing = this.getPing();
            Object payload = "MyPing is " + currentPing + "!";
            if (this.antiSpam.getValue().booleanValue()) {
                payload = (String)payload + " " + PingReporterModule.randomLetters();
            }
            if (((String)payload).length() > 256) {
                payload = ((String)payload).substring(0, 256);
            }
            this.sendChatMessage((String)payload);
            this.timer.reset();
        }
    }

    private static String randomLetters() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; ++i) {
            sb.append((char)(97 + ThreadLocalRandom.current().nextInt(26)));
        }
        return sb.toString();
    }

    private int getPing() {
        if (mc.method_1562() == null || PingReporterModule.mc.field_1724 == null) {
            return 0;
        }
        class_640 playerInfo = mc.method_1562().method_2871(PingReporterModule.mc.field_1724.method_5667());
        return playerInfo != null ? playerInfo.method_2959() : 0;
    }

    private void sendChatMessage(String message) {
        if (mc.method_1562() != null) {
            mc.method_1562().method_45729(message);
        }
    }

    @Override
    public String getInfo() {
        return this.getPing() + "ms";
    }
}

