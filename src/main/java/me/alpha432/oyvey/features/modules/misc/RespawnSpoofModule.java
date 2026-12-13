/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2678
 *  net.minecraft.class_2724
 *  net.minecraft.class_2799
 *  net.minecraft.class_2799$class_2800
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_5892
 *  net.minecraft.class_634
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_2596;
import net.minecraft.class_2678;
import net.minecraft.class_2724;
import net.minecraft.class_2799;
import net.minecraft.class_2828;
import net.minecraft.class_5892;
import net.minecraft.class_634;
import net.minecraft.class_746;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public class RespawnSpoofModule
extends Module {
    public static RespawnSpoofModule INSTANCE;
    public final Setting<Boolean> autoRespawn = this.bool("AutoRespawn", false);
    public final Setting<Integer> respawnDelay = this.num("RespawnDelay", Integer.valueOf(5), Integer.valueOf(1), Integer.valueOf(20), 1);
    public final Setting<Integer> sendExtraPos = this.num("SendExtraPos", Integer.valueOf(10), Integer.valueOf(5), Integer.valueOf(20), 1);
    public final Setting<Integer> sendTick = this.num("SendTick", Integer.valueOf(18), Integer.valueOf(1), Integer.valueOf(100), 1);
    private volatile double deathX;
    private volatile double deathY;
    private volatile double deathZ;
    private volatile float deathYaw;
    private volatile float deathPitch;
    private volatile boolean deathOnGround;
    private volatile boolean deathHorizontalCollision;
    private volatile boolean isDead;
    private volatile boolean pendingRespawn;
    private volatile boolean waitingRespawn;
    private volatile int respawnDelayTicks;
    private volatile int sendTicksLeft;

    public RespawnSpoofModule() {
        super("RespawnSpoof", "Respawns at the death position by asserting death coords after respawn.", Module.Category.MISC);
        INSTANCE = this;
        this.respawnDelay.setVisibility(v -> this.autoRespawn.getValue());
    }

    @Override
    @Oa7hExclude
    public void onEnable() {
        this.resetState();
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.resetState();
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof class_2678) {
            this.resetState();
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_5892) {
            class_5892 packet = (class_5892)class_25962;
            class_746 player = RespawnSpoofModule.mc.field_1724;
            if (player == null || packet.comp_2275() != player.method_5628()) {
                return;
            }
            this.deathX = player.method_23317();
            this.deathY = player.method_23318();
            this.deathZ = player.method_23321();
            this.deathYaw = player.method_36454();
            this.deathPitch = player.method_36455();
            this.deathOnGround = player.method_24828();
            this.deathHorizontalCollision = player.field_5976;
            this.isDead = true;
            this.pendingRespawn = this.autoRespawn.getValue();
            this.waitingRespawn = false;
            this.respawnDelayTicks = 0;
            this.sendTicksLeft = 0;
            return;
        }
        if (event.getPacket() instanceof class_2724 && !this.isDead && !this.waitingRespawn && this.sendTicksLeft <= 0) {
            this.resetState();
        }
    }

    @Subscribe
    @Oa7hExclude
    private void onPacketSend(PacketEvent.Send event) {
        class_2596<?> class_25962 = event.getPacket();
        if (!(class_25962 instanceof class_2799)) {
            return;
        }
        class_2799 packet = (class_2799)class_25962;
        if (packet.method_12119() != class_2799.class_2800.field_12774) {
            return;
        }
        if (!this.isDead) {
            return;
        }
        this.pendingRespawn = false;
        this.waitingRespawn = true;
        this.sendTicksLeft = this.sendTick.getValue();
    }

    @Subscribe
    @Oa7hExclude
    private void onTick(TickEvent.Post event) {
        if (RespawnSpoofModule.nullCheck()) {
            return;
        }
        if (this.pendingRespawn && this.isDead && !this.waitingRespawn) {
            if (++this.respawnDelayTicks < this.respawnDelay.getValue()) {
                return;
            }
            this.respawnDelayTicks = 0;
            this.send(new class_2799(class_2799.class_2800.field_12774));
            return;
        }
        if (this.waitingRespawn && this.sendTicksLeft > 0) {
            this.sendDeathPositions();
            --this.sendTicksLeft;
            if (this.sendTicksLeft <= 0) {
                this.finishSpoof();
            }
        }
    }

    @Oa7hExclude
    private void sendDeathPositions() {
        class_634 connection = mc.method_1562();
        if (connection == null) {
            return;
        }
        for (int i = 0; i < this.sendExtraPos.getValue(); ++i) {
            connection.method_52787((class_2596)new class_2828.class_2830(this.deathX, this.deathY, this.deathZ, this.deathYaw, this.deathPitch, this.deathOnGround, this.deathHorizontalCollision));
        }
    }

    @Oa7hExclude
    private void send(class_2799 packet) {
        class_634 connection = mc.method_1562();
        if (connection != null) {
            connection.method_52787((class_2596)packet);
        }
    }

    private void finishSpoof() {
        this.isDead = false;
        this.pendingRespawn = false;
        this.waitingRespawn = false;
        this.respawnDelayTicks = 0;
        this.sendTicksLeft = 0;
    }

    private void resetState() {
        this.isDead = false;
        this.pendingRespawn = false;
        this.waitingRespawn = false;
        this.respawnDelayTicks = 0;
        this.sendTicksLeft = 0;
    }
}

