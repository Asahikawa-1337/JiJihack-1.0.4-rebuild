/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2596
 *  net.minecraft.class_2678
 *  net.minecraft.class_2708
 *  net.minecraft.class_2724
 *  net.minecraft.class_2793
 *  net.minecraft.class_2799
 *  net.minecraft.class_2799$class_2800
 *  net.minecraft.class_2828$class_2830
 *  net.minecraft.class_418
 *  net.minecraft.class_634
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_2596;
import net.minecraft.class_2678;
import net.minecraft.class_2708;
import net.minecraft.class_2724;
import net.minecraft.class_2793;
import net.minecraft.class_2799;
import net.minecraft.class_2828;
import net.minecraft.class_418;
import net.minecraft.class_634;
import net.minecraft.class_746;

public class GodModeModule
extends Module {
    public static GodModeModule INSTANCE;
    public final Setting<Boolean> autoRespawn = this.bool("AutoRespawn", false);
    public final Setting<Boolean> moveGhost = this.bool("MoveGhost", true);
    public final Setting<Integer> burstPackets = this.num("BurstPackets", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(50), 1);
    public final Setting<Boolean> cancelTeleport = this.bool("CancelTeleport", true);
    public final Setting<Bind> exitGhostKey = this.key("ExitGhost", Bind.keyboard(71));
    private double savedDeathX;
    private double savedDeathY;
    private double savedDeathZ;
    private double ghostX;
    private double ghostY;
    private double ghostZ;
    private boolean hasSavedDeath = false;
    private boolean isDead = false;
    private boolean isGhost = false;
    private boolean waitingRespawn = false;
    private int pendingTeleportId = -1;

    public GodModeModule() {
        super("GodMode", "Continuously floods offset position packets (+1337 X/Z) upon death.", Module.Category.MISC);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.clearGhostVariables();
    }

    @Override
    public void onDisable() {
        this.performFullRecovery();
    }

    @Subscribe
    public void onTick(TickEvent.Pre event) {
        if (GodModeModule.nullCheck()) {
            return;
        }
        class_746 player = GodModeModule.mc.field_1724;
        if (player == null) {
            return;
        }
        if (player.field_6012 >= 20) {
            boolean isReallyDead;
            boolean bl = isReallyDead = GodModeModule.mc.field_1755 instanceof class_418 || !player.method_5805() && player.method_6032() <= 0.0f;
            if (isReallyDead && !this.isDead && !this.isGhost && !this.waitingRespawn) {
                this.saveDeathCoords(player);
                this.isDead = true;
                this.burstDeathPositions();
                if (this.autoRespawn.getValue().booleanValue()) {
                    this.sendPacket((class_2596<?>)new class_2799(class_2799.class_2800.field_12774));
                    this.waitingRespawn = true;
                }
            }
        }
        if (this.isGhost && this.exitGhostKey.getValue() != null && this.exitGhostKey.getValue().isDown()) {
            this.exitGhostState();
            return;
        }
        if (this.hasSavedDeath && (this.isDead || this.waitingRespawn || this.isGhost)) {
            this.burstDeathPositions();
        }
        if (!this.isGhost) {
            return;
        }
        this.forceClientPosition(this.ghostX, this.ghostY, this.ghostZ);
        if (this.moveGhost.getValue().booleanValue()) {
            this.updateGhostPosition();
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_2596<?> class_25962;
        if (event.getPacket() instanceof class_2678) {
            this.clearGhostVariables();
            return;
        }
        if (GodModeModule.nullCheck()) {
            return;
        }
        if (event.getPacket() instanceof class_2724) {
            if (this.hasSavedDeath && (this.isDead || this.waitingRespawn)) {
                this.burstDeathPositions();
            } else if (!(this.isDead || this.waitingRespawn || this.isGhost)) {
                this.clearGhostVariables();
            }
        }
        if ((class_25962 = event.getPacket()) instanceof class_2708) {
            class_2708 pkt = (class_2708)class_25962;
            if ((this.waitingRespawn || this.isGhost || this.isDead) && this.cancelTeleport.getValue().booleanValue()) {
                this.pendingTeleportId = pkt.comp_3133();
                event.cancel();
                this.isGhost = true;
                this.waitingRespawn = false;
                this.isDead = false;
                this.burstDeathPositions();
                this.forceClientPosition(this.ghostX, this.ghostY, this.ghostZ);
                mc.execute(() -> {
                    if (GodModeModule.mc.field_1755 instanceof class_418) {
                        mc.method_1507(null);
                    }
                });
            }
        }
    }

    @Subscribe
    public void onPacketSend(PacketEvent.Send event) {
        class_2799 packet;
        if (GodModeModule.nullCheck()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2799 && (packet = (class_2799)class_25962).method_12119() == class_2799.class_2800.field_12774) {
            if (!this.hasSavedDeath && GodModeModule.mc.field_1724 != null) {
                this.saveDeathCoords(GodModeModule.mc.field_1724);
            }
            this.isDead = true;
            this.waitingRespawn = true;
            this.burstDeathPositions();
        }
        if (event.getPacket() instanceof class_2793 && this.isGhost && this.cancelTeleport.getValue().booleanValue()) {
            event.cancel();
        }
    }

    private void burstDeathPositions() {
        class_634 connection = mc.method_1562();
        if (connection == null || GodModeModule.mc.field_1724 == null || !this.hasSavedDeath) {
            return;
        }
        double targetX = this.savedDeathX + 1337.0;
        double targetY = this.savedDeathY;
        double targetZ = this.savedDeathZ + 1337.0;
        int count = this.burstPackets.getValue();
        for (int i = 0; i < count; ++i) {
            connection.method_52787((class_2596)new class_2828.class_2830(targetX, targetY, targetZ, GodModeModule.mc.field_1724.method_36454(), GodModeModule.mc.field_1724.method_36455(), true, GodModeModule.mc.field_1724.field_5976));
        }
    }

    private void saveDeathCoords(class_746 player) {
        this.savedDeathX = player.method_23317();
        this.savedDeathY = player.method_23318();
        this.savedDeathZ = player.method_23321();
        this.ghostX = this.savedDeathX;
        this.ghostY = this.savedDeathY;
        this.ghostZ = this.savedDeathZ;
        this.hasSavedDeath = true;
    }

    private void exitGhostState() {
        class_634 connection = mc.method_1562();
        if (GodModeModule.mc.field_1724 == null || connection == null) {
            this.clearGhostVariables();
            return;
        }
        int teleportId = this.pendingTeleportId;
        double targetX = this.ghostX;
        double targetY = this.ghostY;
        double targetZ = this.ghostZ;
        this.clearGhostVariables();
        if (teleportId != -1) {
            connection.method_52787((class_2596)new class_2793(teleportId));
            for (int i = 0; i < 3; ++i) {
                connection.method_52787((class_2596)new class_2828.class_2830(targetX, targetY, targetZ, GodModeModule.mc.field_1724.method_36454(), GodModeModule.mc.field_1724.method_36455(), true, GodModeModule.mc.field_1724.field_5976));
            }
        }
        this.forceClientPosition(targetX, targetY, targetZ);
    }

    private void performFullRecovery() {
        this.exitGhostState();
    }

    private void forceClientPosition(double x, double y, double z) {
        if (GodModeModule.mc.field_1724 == null) {
            return;
        }
        GodModeModule.mc.field_1724.method_5814(x, y, z);
        GodModeModule.mc.field_1724.method_18800(0.0, 0.0, 0.0);
        GodModeModule.mc.field_1724.field_6017 = 0.0;
        GodModeModule.mc.field_1724.field_6014 = x;
        GodModeModule.mc.field_1724.field_6036 = y;
        GodModeModule.mc.field_1724.field_5969 = z;
        GodModeModule.mc.field_1724.method_24830(true);
    }

    private void updateGhostPosition() {
        if (GodModeModule.mc.field_1724 == null) {
            return;
        }
        float yaw = GodModeModule.mc.field_1724.method_36454();
        double radYaw = Math.toRadians(yaw);
        double speed = 0.2;
        if (GodModeModule.mc.field_1690.field_1894.method_1434()) {
            this.ghostX -= Math.sin(radYaw) * speed;
            this.ghostZ += Math.cos(radYaw) * speed;
        }
        if (GodModeModule.mc.field_1690.field_1881.method_1434()) {
            this.ghostX += Math.sin(radYaw) * speed;
            this.ghostZ += Math.cos(radYaw) * speed;
        }
        if (GodModeModule.mc.field_1690.field_1913.method_1434()) {
            this.ghostX += Math.cos(radYaw) * speed;
            this.ghostZ += Math.sin(radYaw) * speed;
        }
        if (GodModeModule.mc.field_1690.field_1849.method_1434()) {
            this.ghostX -= Math.cos(radYaw) * speed;
            this.ghostZ -= Math.sin(radYaw) * speed;
        }
        if (GodModeModule.mc.field_1690.field_1903.method_1434()) {
            this.ghostY += speed;
        }
        if (GodModeModule.mc.field_1690.field_1832.method_1434()) {
            this.ghostY -= speed;
        }
    }

    private void sendPosition(double x, double y, double z) {
        class_634 connection = mc.method_1562();
        if (connection == null || GodModeModule.mc.field_1724 == null) {
            return;
        }
        connection.method_52787((class_2596)new class_2828.class_2830(x, y, z, GodModeModule.mc.field_1724.method_36454(), GodModeModule.mc.field_1724.method_36455(), true, GodModeModule.mc.field_1724.field_5976));
    }

    private void sendPacket(class_2596<?> packet) {
        class_634 connection = mc.method_1562();
        if (connection != null) {
            connection.method_52787(packet);
        }
    }

    private void clearGhostVariables() {
        this.isDead = false;
        this.isGhost = false;
        this.waitingRespawn = false;
        this.hasSavedDeath = false;
        this.pendingTeleportId = -1;
        this.ghostZ = 0.0;
        this.ghostY = 0.0;
        this.ghostX = 0.0;
        this.savedDeathZ = 0.0;
        this.savedDeathY = 0.0;
        this.savedDeathX = 0.0;
    }

    public boolean isGhost() {
        return this.isGhost;
    }
}

