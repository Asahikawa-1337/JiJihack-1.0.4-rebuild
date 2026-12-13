/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2658
 *  net.minecraft.class_2761
 *  net.minecraft.class_8709
 *  net.minecraft.class_8710
 */
package me.alpha432.oyvey.manager;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.input.KeyInputEvent;
import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.event.impl.network.ChatEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.util.compat.EntityCullingCompat;
import net.minecraft.class_2596;
import net.minecraft.class_2658;
import net.minecraft.class_2761;
import net.minecraft.class_8709;
import net.minecraft.class_8710;

public class EventManager
extends Feature {
    public static float tickRate = 20.0f;
    private static long lastTimeUpdate = 0L;
    private static final float[] samples = new float[20];
    private static int sampleIndex = 0;

    private static void updateTps() {
        float elapsed;
        long now = System.currentTimeMillis();
        if (lastTimeUpdate != 0L && (elapsed = (float)(now - lastTimeUpdate) / 1000.0f) > 0.1f && elapsed < 5.0f) {
            float tps;
            EventManager.samples[EventManager.sampleIndex] = tps = Math.min(20.0f, 20.0f / elapsed);
            sampleIndex = (sampleIndex + 1) % samples.length;
            float sum = 0.0f;
            int count = 0;
            for (float s : samples) {
                if (!(s > 0.0f)) continue;
                sum += s;
                ++count;
            }
            if (count > 0) {
                tickRate = sum / (float)count;
            }
        }
        lastTimeUpdate = now;
    }

    public void init() {
        EVENT_BUS.register(this);
    }

    public void onUnload() {
        EVENT_BUS.unregister(this);
    }

    @Subscribe
    public void onTick(TickEvent.Post post) {
        EntityCullingCompat.tick();
        if (EventManager.nullCheck()) {
            return;
        }
        OyVey.moduleManager.onTick();
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        block6: {
            class_8710 payload;
            Object object;
            OyVey.serverManager.onPacketReceived();
            class_2596<?> class_25962 = event.getPacket();
            if (class_25962 instanceof class_2761) {
                class_2761 packet = (class_2761)class_25962;
                OyVey.serverManager.update();
                EventManager.updateTps();
                if (AmbienceModule.INSTANCE != null) {
                    AmbienceModule.INSTANCE.handleTimePacket(packet);
                    if (AmbienceModule.INSTANCE.shouldCancelTimePacket()) {
                        event.cancel();
                    }
                }
            }
            if (!((object = event.getPacket()) instanceof class_2658)) break block6;
            class_2658 class_26582 = (class_2658)object;
            try {
                class_8710 class_87102;
                payload = class_87102 = class_26582.comp_1646();
            }
            catch (Throwable throwable) {
                throw new MatchException(throwable.toString(), throwable);
            }
            if (!(payload instanceof class_8709)) break block6;
            class_8709 class_87092 = (class_8709)payload;
            Object brand = object = class_87092.comp_1677();
            OyVey.serverManager.setServerBrand((String)brand);
        }
    }

    @Subscribe
    public void onWorldRender(Render3DEvent event) {
        OyVey.moduleManager.onRender3D(event);
    }

    @Subscribe
    public void onRenderGameOverlayEvent(Render2DEvent event) {
        OyVey.moduleManager.onRender2D(event);
    }

    @Subscribe
    public void onKeyInput(KeyInputEvent event) {
        OyVey.moduleManager.onKeyInput(event.getKey(), event.getAction());
    }

    @Subscribe
    public void onMouseInput(MouseInputEvent event) {
        OyVey.moduleManager.onMouseInput(event.getButton(), event.getAction());
    }

    @Subscribe
    public void onChatSent(ChatEvent event) {
        String message = event.getMessage();
        if (!message.startsWith(OyVey.commandManager.getCommandPrefix())) {
            return;
        }
        event.cancel();
        OyVey.commandManager.onChatSent(message);
    }
}

