/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_2596
 *  net.minecraft.class_2663
 */
package me.alpha432.oyvey.manager;

import bichi.event.system.Subscribe;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.event.impl.entity.DeathEvent;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2596;
import net.minecraft.class_2663;

public class PopManager
implements Util {
    private final Map<String, Integer> popContainer = new ConcurrentHashMap<String, Integer>();
    private final Map<String, Long> lastPop = new ConcurrentHashMap<String, Long>();
    private final Set<UUID> deadPlayers = ConcurrentHashMap.newKeySet();

    public void init() {
        EVENT_BUS.register(this);
    }

    public int getPop(class_1657 player) {
        return this.popContainer.getOrDefault(player.method_5477().getString(), 0);
    }

    public long getLastPopMillis(class_1657 player) {
        return player == null ? 0L : this.lastPop.getOrDefault(player.method_5477().getString(), 0L);
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_2663 packet;
        class_2596<?> class_25962;
        if (PopManager.mc.field_1724 == null || PopManager.mc.field_1687 == null || !((class_25962 = event.getPacket()) instanceof class_2663) || (packet = (class_2663)class_25962).method_11470() != 35) {
            return;
        }
        class_1297 entity = packet.method_11469((class_1937)PopManager.mc.field_1687);
        if (!(entity instanceof class_1657)) {
            return;
        }
        class_1657 player = (class_1657)entity;
        this.popContainer.merge(player.method_5477().getString(), 1, Integer::sum);
        this.lastPop.put(player.method_5477().getString(), System.nanoTime() / 1000000L);
        EVENT_BUS.post(new TotemEvent(player));
    }

    @Subscribe
    public void onTick(TickEvent.Post event) {
        if (PopManager.mc.field_1724 == null || PopManager.mc.field_1687 == null) {
            this.deadPlayers.clear();
            return;
        }
        HashSet<UUID> visiblePlayers = new HashSet<UUID>();
        for (class_1657 player : PopManager.mc.field_1687.method_18456()) {
            UUID uuid = player.method_5667();
            visiblePlayers.add(uuid);
            if (!player.method_29504()) {
                this.deadPlayers.remove(uuid);
                continue;
            }
            if (!this.deadPlayers.add(uuid)) continue;
            EVENT_BUS.post(new DeathEvent((class_1309)player));
            this.popContainer.remove(player.method_5477().getString());
            this.lastPop.remove(player.method_5477().getString());
        }
        this.deadPlayers.retainAll(visiblePlayers);
    }
}

